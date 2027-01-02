package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.logging.LogUtils;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.model.data.ModelData;
import nonamecrackers2.crackerslib.common.compat.CompatHelper;
import nonamecrackers2.witherstormmod.common.config.FormidibombClientConfig;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;
import org.slf4j.Logger;

@EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT)
public class BlockClusterRenderer extends EntityRenderer<BlockClusterEntity> {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Map<BlockClusterEntity, RenderCache> RENDER_CACHE = new HashMap<>();
   private static long lastCacheCleanupTick = Long.MIN_VALUE;

   // CPU mesh generation is isolated from the render thread. GPU objects are only
   // created/uploaded by getRenderCache(), which is called from the renderer.
   private static final ExecutorService MESH_BUILDERS = new ThreadPoolExecutor(
      2, 2, 30L, TimeUnit.SECONDS, new ArrayBlockingQueue<>(32), task -> {
         Thread thread = new Thread(task, "WitherStorm-ClusterMesh");
         thread.setDaemon(true);
         return thread;
      }, new ThreadPoolExecutor.AbortPolicy()) {{
         allowCoreThreadTimeOut(true);
      }};

   private record BlockEntry(BlockPos relativePos, BlockState state) {
   }

   private static final class RenderCache {
      private long revision = Long.MIN_VALUE;
      private BlockPos startPos = BlockPos.ZERO;
      private Map<RenderType, VertexBuffer> buffers = new LinkedHashMap<>();
      private CompletableFuture<Map<RenderType, MeshData>> pending;
      private AtomicBoolean pendingCancellation;
      private long pendingRevision = Long.MIN_VALUE;
      private BlockPos pendingStartPos;
      private long failedRevision = Long.MIN_VALUE;
      private BlockPos failedStartPos;
      private long lastRenderedTick;
      private boolean closed;
      private boolean shaderLighting;
      private boolean pendingShaderLighting;
      private long queueSaturatedTick = Long.MIN_VALUE;

      private void closeBuffers() {
         for (VertexBuffer buffer : this.buffers.values()) {
            buffer.close();
         }
         this.buffers.clear();
      }

      private void close() {
         this.closed = true;
         this.closeBuffers();
         if (this.pendingCancellation != null) this.pendingCancellation.set(true);
         if (this.pending != null) {
            this.pending.whenComplete((meshes, error) -> {
               if (meshes != null) {
                  closeMeshes(meshes);
               }
            });
            this.pending = null;
         }
      }
   }

   private static void closeMeshes(Map<RenderType, MeshData> meshes) {
      for (MeshData mesh : meshes.values()) {
         mesh.close();
      }
   }

   private static void clearRenderCache() {
      for (RenderCache cache : RENDER_CACHE.values()) {
         cache.close();
      }
      RENDER_CACHE.clear();
      lastCacheCleanupTick = Long.MIN_VALUE;
   }

   @SubscribeEvent
   public static void onClientTick(ClientTickEvent.Post event) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level == null) {
         clearRenderCache();
      } else {
         cleanupRenderCache(minecraft.level);
      }
   }

   private static void cleanupRenderCache(net.minecraft.world.level.Level level) {
      long now = level.getGameTime();
      if (now == lastCacheCleanupTick) return;
      lastCacheCleanupTick = now;
      Iterator<Map.Entry<BlockClusterEntity, RenderCache>> iterator = RENDER_CACHE.entrySet().iterator();
      while (iterator.hasNext()) {
         Map.Entry<BlockClusterEntity, RenderCache> entry = iterator.next();
         BlockClusterEntity entity = entry.getKey();
         RenderCache cache = entry.getValue();
         if (entity.isRemoved() || entity.level() != level || now - cache.lastRenderedTick > 2L) {
            cache.close();
            iterator.remove();
         }
      }
   }

   private static Map<RenderType, List<BlockEntry>> collectRenderLayers(
         BlockClusterEntity entity, net.minecraft.client.renderer.block.BlockRenderDispatcher dispatcher) {
      Map<RenderType, List<BlockEntry>> grouped = new LinkedHashMap<>();
      for (RenderType renderType : RenderType.chunkBufferLayers()) {
         grouped.put(renderType, new ArrayList<>());
      }

      BlockPos seedPos = entity.getStartPos();
      // Copy keys as immutable positions so the worker never observes mutations
      // to the entity's synchronized block map.
      for (Map.Entry<BlockPos, BlockState> entry : entity.getBlocks().entrySet()) {
         BlockPos relative = entry.getKey().immutable();
         BlockState state = entry.getValue();
         if (state.getRenderShape() != RenderShape.MODEL) continue;
         var model = dispatcher.getBlockModel(state);
         var random = RandomSource.create(state.getSeed(seedPos));
         var renderTypes = model.getRenderTypes(state, random, ModelData.EMPTY);
         for (RenderType renderType : RenderType.chunkBufferLayers()) {
            if (renderTypes.contains(renderType)) {
               grouped.get(renderType).add(new BlockEntry(relative, state));
            }
         }
      }

      grouped.entrySet().removeIf(entry -> entry.getValue().isEmpty());
      return grouped;
   }

   private static Map<RenderType, MeshData> buildMeshes(
         Map<RenderType, List<BlockEntry>> grouped,
         BlockPos startPos,
         float halfHeight,
         net.minecraft.client.renderer.block.BlockRenderDispatcher dispatcher,
         BlockAndTintGetter blockGetter, AtomicBoolean cancelled) {
      Map<RenderType, MeshData> meshes = new LinkedHashMap<>();
      try {
         for (Map.Entry<RenderType, List<BlockEntry>> layer : grouped.entrySet()) {
            if (cancelled.get() || Thread.currentThread().isInterrupted()) {
               throw new java.util.concurrent.CancellationException("Cluster mesh build interrupted");
            }

            RenderType renderType = layer.getKey();
            // Do not use the global Tesselator here: worker builds must own their
            // byte buffer and BufferBuilder independently of the render thread.
            BufferBuilder builder = new BufferBuilder(
               new ByteBufferBuilder(256 * 1024), renderType.mode(), renderType.format());
            PoseStack blockStack = new PoseStack();

            for (BlockEntry entry : layer.getValue()) {
               if (cancelled.get() || Thread.currentThread().isInterrupted()) {
                  throw new java.util.concurrent.CancellationException("Cluster mesh build cancelled");
               }
               BlockPos relative = entry.relativePos();
               BlockState state = entry.state();
               BlockPos worldPos = startPos.offset(relative);
               blockStack.pushPose();
               blockStack.translate(relative.getX(), relative.getY() + halfHeight, relative.getZ());
               dispatcher.renderBatched(state, worldPos, blockGetter, blockStack, builder, true,
                  RandomSource.create(state.getSeed(startPos)), ModelData.EMPTY, renderType);
               blockStack.popPose();
            }

            MeshData mesh = builder.build();
            if (mesh != null) meshes.put(renderType, mesh);
         }
         return meshes;
      } catch (Throwable throwable) {
         closeMeshes(meshes);
         throw throwable;
      }
   }

   private static void uploadMeshes(RenderCache cache, Map<RenderType, MeshData> meshes,
         long revision, BlockPos startPos, boolean shaderLighting) {
      Map<RenderType, VertexBuffer> uploaded = new LinkedHashMap<>();
      try {
         for (Map.Entry<RenderType, MeshData> entry : meshes.entrySet()) {
            VertexBuffer vertexBuffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
            try {
               vertexBuffer.bind();
               vertexBuffer.upload(entry.getValue());
               VertexBuffer.unbind();
               uploaded.put(entry.getKey(), vertexBuffer);
            } catch (Throwable throwable) {
               vertexBuffer.close();
               throw throwable;
            }
         }
         closeMeshes(meshes);
      } catch (Throwable throwable) {
         VertexBuffer.unbind();
         for (VertexBuffer buffer : uploaded.values()) {
            buffer.close();
         }
         closeMeshes(meshes);
         throw throwable;
      }

      cache.closeBuffers();
      cache.buffers = uploaded;
      cache.revision = revision;
      cache.startPos = startPos.immutable();
      cache.shaderLighting = shaderLighting;
      cache.failedRevision = Long.MIN_VALUE;
      cache.failedStartPos = null;
   }

   private static RenderCache getRenderCache(BlockClusterEntity entity,
         net.minecraft.client.renderer.block.BlockRenderDispatcher dispatcher, BlockAndTintGetter blockGetter) {
      long revision = entity.getBlocksRevision();
      BlockPos startPos = entity.getStartPos().immutable();
      long now = entity.level().getGameTime();
      boolean shaderLighting = CompatHelper.areShadersRunning();
      RenderCache cache = RENDER_CACHE.computeIfAbsent(entity, ignored -> new RenderCache());
      cache.lastRenderedTick = now;

      // Completed CPU work is collected and uploaded here, on the render thread.
      CompletableFuture<Map<RenderType, MeshData>> completed = cache.pending;
      if (completed != null && completed.isDone()) {
         cache.pending = null;
         cache.pendingCancellation = null;
         try {
            Map<RenderType, MeshData> meshes = completed.join();
            if (!cache.closed && cache.pendingRevision == revision
                  && startPos.equals(cache.pendingStartPos)
                  && cache.pendingShaderLighting == shaderLighting) {
               uploadMeshes(cache, meshes, revision, startPos, cache.pendingShaderLighting);
            } else {
               closeMeshes(meshes);
            }
         } catch (java.util.concurrent.CancellationException ignored) {
            // Cancellation is expected when a newer revision or shader mode supersedes this job.
         } catch (CompletionException exception) {
            Throwable cause = exception.getCause();
            if (!(cause instanceof java.util.concurrent.CancellationException)) {
               cache.failedRevision = cache.pendingRevision;
               cache.failedStartPos = cache.pendingStartPos;
               LOGGER.error("Failed to build block-cluster mesh asynchronously", cause);
            }
         }
         cache.pendingStartPos = null;
      }

      boolean current = cache.revision == revision && cache.startPos.equals(startPos)
         && cache.shaderLighting == shaderLighting;
      boolean requestMatches = cache.pending != null && cache.pendingRevision == revision
         && startPos.equals(cache.pendingStartPos)
         && cache.pendingShaderLighting == shaderLighting;
      boolean recentlyFailed = cache.failedRevision == revision && startPos.equals(cache.failedStartPos);
      if (!current && !requestMatches && !recentlyFailed && !cache.closed
            && cache.queueSaturatedTick != now) {
         // Superseded jobs may still finish; their CPU meshes are disposed instead
         // of being uploaded after a newer block revision has arrived.
         if (cache.pending != null) {
            if (cache.pendingCancellation != null) cache.pendingCancellation.set(true);
            cache.pending.whenComplete((meshes, error) -> {
               if (meshes != null) closeMeshes(meshes);
            });
         }

         Map<RenderType, List<BlockEntry>> grouped = collectRenderLayers(entity, dispatcher);
         // Shader lighting consults the live LevelLightEngine. Keep that path on the
         // render thread; the ordinary path below uses an immutable biome/shade snapshot.
         if (shaderLighting) {
            // A previously queued non-shader build may still be completing. Detach
            // it before doing the shader-lighting build synchronously on this thread.
            cache.pending = null;
            cache.pendingCancellation = null;
            cache.pendingRevision = Long.MIN_VALUE;
            cache.pendingStartPos = null;
            Map<RenderType, MeshData> meshes = buildMeshes(grouped, startPos,
               entity.getBbHeight() / 2.0F, dispatcher, blockGetter, new AtomicBoolean(false));
            uploadMeshes(cache, meshes, revision, startPos, true);
            return cache;
         }
         Map<RenderType, List<BlockEntry>> immutableLayers = new LinkedHashMap<>();
         for (Map.Entry<RenderType, List<BlockEntry>> entry : grouped.entrySet()) {
            immutableLayers.put(entry.getKey(), List.copyOf(entry.getValue()));
         }
         Map<RenderType, List<BlockEntry>> layerSnapshot = Collections.unmodifiableMap(immutableLayers);
         Map<BlockPos, BlockState> blockSnapshot = new HashMap<>();
         Map<BlockPos, Biome> biomeSnapshot = new HashMap<>();
         for (Map.Entry<BlockPos, BlockState> entry : entity.getBlocks().entrySet()) {
            BlockPos relative = entry.getKey().immutable();
            blockSnapshot.put(relative, entry.getValue());
            BlockPos worldPos = startPos.offset(relative).immutable();
            // Biome tint is resolved before dispatching the job. Worker threads must
            // not query the live Level for biome data while models are being baked.
            biomeSnapshot.put(worldPos, entity.level().getBiome(worldPos).value());
         }
         float[][] shadeSnapshot = new float[Direction.values().length][2];
         for (Direction direction : Direction.values()) {
            shadeSnapshot[direction.ordinal()][0] = entity.level().getShade(direction, false);
            shadeSnapshot[direction.ordinal()][1] = entity.level().getShade(direction, true);
         }
         BlockAndTintGetter snapshotWorld = new BlockClusterWorld(
            entity.level(), Map.copyOf(blockSnapshot), startPos, Map.copyOf(biomeSnapshot),
            shadeSnapshot, entity.level().getHeight(), entity.level().getMinBuildHeight(), shaderLighting);
         float halfHeight = entity.getBbHeight() / 2.0F;
         cache.pendingRevision = revision;
         cache.pendingStartPos = startPos;
         cache.pendingShaderLighting = shaderLighting;
         AtomicBoolean cancelled = new AtomicBoolean(false);
         cache.pendingCancellation = cancelled;
         try {
            cache.pending = CompletableFuture.supplyAsync(
               () -> buildMeshes(layerSnapshot, startPos, halfHeight, dispatcher, snapshotWorld, cancelled), MESH_BUILDERS);
         } catch (RejectedExecutionException saturated) {
            // Never run expensive mesh generation on the render thread when the
            // bounded worker queue is full. Keep the previous mesh and retry next tick.
            cache.pending = null;
            cache.pendingCancellation = null;
            cache.pendingRevision = Long.MIN_VALUE;
            cache.pendingStartPos = null;
            cache.pendingShaderLighting = false;
            cache.queueSaturatedTick = now;
         }
      }

      return cache;
   }

   public BlockClusterRenderer(EntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public boolean shouldRender(BlockClusterEntity entity, net.minecraft.client.renderer.culling.Frustum frustum, double x, double y, double z) {
      // Match the reference client option, including the per-entity force-render override.
      if (!FormidibombClientConfig.BLOCK_CLUSTER_RENDERING.get() && !entity.forceRender()) {
         return false;
      }
      // Use the reference entity-frustum test after applying the two visibility gates above.
      return super.shouldRender(entity, frustum, x, y, z);
   }

   @Override
   public void render(BlockClusterEntity entity, float yaw, float partialTicks, PoseStack stack, MultiBufferSource buffer, int packedLight) {
      stack.pushPose();
      // The reference rotates only by its accumulated rotation delta and shake.
      // Clusters without a configured delta remain still instead of free-spinning.
      // Rotation is around the centre of the sized bounds, not the entity's feet.
      float shakeX = entity.getShakeX(partialTicks);
      float shakeZ = entity.getShakeZ(partialTicks);
      stack.translate(0.0, 0.5, 0.0);
      stack.mulPose(Axis.YP.rotationDegrees(-entity.getSpinY(partialTicks) - shakeX * 50.0F));
      stack.mulPose(Axis.XP.rotationDegrees(entity.getSpinX(partialTicks) - shakeZ * 30.0F));
      stack.translate(0.0, -0.5, 0.0);

      double xOffset = -0.5 + (Math.round(entity.getBoundingBox().getXsize()) % 2L == 0L ? -0.5 : 0.0);
      double yOffset = -0.5 + (Math.round(entity.getBoundingBox().getYsize()) % 2L == 0L ? -0.5 : 0.0);
      double zOffset = -0.5 + (Math.round(entity.getBoundingBox().getZsize()) % 2L == 0L ? -0.5 : 0.0);
      stack.translate(xOffset, yOffset, zOffset);

      // Match the reference renderer: a 0.8-1.0 scale and RGB fade tint.
      // The reference passes alpha=1.0; this is not an alpha/transparency fade.
      float fade = entity.getFadeAmount(partialTicks);
      float scale = Math.max(0.8F, fade * 0.5F + 0.5F);
      stack.scale(scale, scale, scale);
      stack.translate(shakeX, 0.0, shakeZ);

      MultiBufferSource.BufferSource immediate = buffer instanceof MultiBufferSource.BufferSource source ? source : null;
      if (immediate != null) immediate.endBatch();
      RenderSystem.setShaderColor(Math.min(1.0F, fade + 0.1F), fade, Math.min(1.0F, fade + 0.2F), 1.0F);
      try {
         Minecraft minecraft = Minecraft.getInstance();
         // The original renderer exposes the carried blocks as a virtual world. This
         // preserves neighbour lookups, biome tint and the block model's render-layer split.
         cleanupRenderCache(entity.level());
         BlockAndTintGetter blockGetter = new BlockClusterWorld(entity.level(), entity);
         var dispatcher = minecraft.getBlockRenderer();
         RenderCache renderCache = getRenderCache(entity, dispatcher, blockGetter);
         for (Map.Entry<RenderType, VertexBuffer> layer : renderCache.buffers.entrySet()) {
            RenderType renderType = layer.getKey();
            VertexBuffer vertexBuffer = layer.getValue();
            renderType.setupRenderState();
            vertexBuffer.bind();
            vertexBuffer.drawWithShader(new org.joml.Matrix4f(RenderSystem.getModelViewMatrix()).mul(stack.last().pose()), RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
            VertexBuffer.unbind();
            renderType.clearRenderState();
         }

         // The original renderer draws animated block entities in a separate pass.
         // Their full NBT is synchronized with the cluster and rebound to the
         // block's current render position before constructing the client instance.
         for (Map.Entry<BlockPos, CompoundTag> entry : entity.getBlockEntityData().entrySet()) {
            BlockPos relative = entry.getKey();
            BlockState state = entity.getBlocks().get(relative);
            if (state == null || state.getRenderShape() != RenderShape.ENTITYBLOCK_ANIMATED) {
               continue;
            }

            BlockPos renderPos = BlockPos.containing(
               entity.getX() + relative.getX(),
               entity.getY() + relative.getY() + entity.getBbHeight() / 2.0D - 0.5D,
               entity.getZ() + relative.getZ());
            CompoundTag data = entry.getValue().copy();
            ResourceLocation typeId = ResourceLocation.tryParse(data.getString("id"));
            if (typeId == null) {
               continue;
            }
            BlockEntityType<?> blockEntityType = BuiltInRegistries.BLOCK_ENTITY_TYPE.get(typeId);
            if (blockEntityType == null) {
               continue;
            }
            BlockEntity blockEntity = blockEntityType.create(renderPos, state);
            if (blockEntity == null) {
               continue;
            }

            data.putInt("x", renderPos.getX());
            data.putInt("y", renderPos.getY());
            data.putInt("z", renderPos.getZ());
            BlockEntity.addEntityType(data, blockEntity.getType());
            blockEntity.setLevel(entity.level());
            blockEntity.loadWithComponents(data, entity.level().registryAccess());

            BlockEntityRenderer renderer = minecraft.getBlockEntityRenderDispatcher().getRenderer(blockEntity);
            if (renderer != null) {
               stack.pushPose();
               stack.translate(relative.getX(), relative.getY() + entity.getBbHeight() / 2.0D, relative.getZ());
               renderer.render(blockEntity, partialTicks, stack, buffer,
                  LevelRenderer.getLightColor(blockGetter, renderPos), OverlayTexture.NO_OVERLAY);
               stack.popPose();
            }
         }
      } finally {
         if (immediate != null) immediate.endBatch();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      }
      stack.popPose();
      // The reference invokes EntityRenderer's base pass after the cluster model,
      // preserving standard name-tag and renderer-level behavior.
      super.render(entity, yaw, partialTicks, stack, buffer, packedLight);
   }

   
   /**
    * Read-only block view of the cluster, matching the original BlockClusterWorld:
    * world coordinates are translated back into the cluster's stored relative map.
    */
   private static final class BlockClusterWorld implements BlockAndTintGetter {
      private final net.minecraft.world.level.Level wrapped;
      private final Map<BlockPos, BlockState> blocks;
      private final BlockPos startPos;
      private final Map<BlockPos, Biome> biomeSnapshot;
      private final float[][] shadeSnapshot;
      private final int height;
      private final int minBuildHeight;
      private final boolean shaderLighting;
      private final BlockPos.MutableBlockPos relativePos = new BlockPos.MutableBlockPos();

      private BlockClusterWorld(net.minecraft.world.level.Level wrapped, BlockClusterEntity cluster) {
         this(wrapped, cluster.getBlocks(), cluster.getStartPos(), null, null,
            wrapped.getHeight(), wrapped.getMinBuildHeight(), CompatHelper.areShadersRunning());
      }

      private BlockClusterWorld(net.minecraft.world.level.Level wrapped,
            Map<BlockPos, BlockState> blocks, BlockPos startPos, Map<BlockPos, Biome> biomeSnapshot,
            float[][] shadeSnapshot, int height, int minBuildHeight, boolean shaderLighting) {
         this.wrapped = wrapped;
         this.blocks = blocks;
         this.startPos = startPos.immutable();
         this.biomeSnapshot = biomeSnapshot;
         this.shadeSnapshot = shadeSnapshot;
         this.height = height;
         this.minBuildHeight = minBuildHeight;
         this.shaderLighting = shaderLighting;
      }

      @Override
      public BlockEntity getBlockEntity(BlockPos pos) {
         return null;
      }

      @Override
      public BlockState getBlockState(BlockPos pos) {
         // Reuse a mutable lookup position instead of allocating a new BlockPos for
         // every neighbour query made by every carried block model.
         this.relativePos.set(pos.getX() - this.startPos.getX(),
            pos.getY() - this.startPos.getY(), pos.getZ() - this.startPos.getZ());
         BlockState state = this.blocks.get(this.relativePos);
         return state == null ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : state;
      }

      @Override
      public FluidState getFluidState(BlockPos pos) {
         return getBlockState(pos).getFluidState();
      }

      @Override
      public int getHeight() {
         return this.height;
      }

      @Override
      public int getMinBuildHeight() {
         return this.minBuildHeight;
      }

      @Override
      public float getShade(Direction direction, boolean shaded) {
         return this.shadeSnapshot == null
            ? this.wrapped.getShade(direction, shaded)
            : this.shadeSnapshot[direction.ordinal()][shaded ? 1 : 0];
      }

      @Override
      public LevelLightEngine getLightEngine() {
         return this.wrapped.getLightEngine();
      }

      @Override
      public int getBlockTint(BlockPos pos, ColorResolver resolver) {
         if (this.biomeSnapshot == null) {
            return this.wrapped.getBlockTint(pos, resolver);
         }
         Biome biome = this.biomeSnapshot.get(pos);
         // Model tint queries are made for the block currently being tessellated;
         // an absent entry is deliberately neutral rather than reading the live world.
         return biome == null ? 0xFFFFFF : resolver.getColor(biome, pos.getX(), pos.getZ());
      }

      // Match the reference: carried terrain is full-bright normally, but
      // shader packs use the BlockAndTintGetter light implementation.
      @Override
      public int getRawBrightness(BlockPos pos, int ambientDarkness) {
         return this.shaderLighting
            ? BlockAndTintGetter.super.getRawBrightness(pos, ambientDarkness) : 15;
      }

      @Override
      public int getBrightness(LightLayer layer, BlockPos pos) {
         return this.shaderLighting
            ? BlockAndTintGetter.super.getBrightness(layer, pos) : 15;
      }
   }

   @Override
   public ResourceLocation getTextureLocation(BlockClusterEntity entity) {
      return TextureAtlas.LOCATION_BLOCKS;
   }
}
