package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.Iterator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.LevelRenderer;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;
import nonamecrackers2.crackerslib.common.compat.CompatHelper;
import nonamecrackers2.witherstormmod.common.config.FormidibombClientConfig;

@EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT)
public class BlockClusterRenderer extends EntityRenderer<BlockClusterEntity> {
   // The reference caches GPU vertex buffers per cluster and render layer. Rebuilding
   // every block model through renderBatched every frame was the main cluster FPS cost.
   private static final Map<BlockClusterEntity, RenderCache> RENDER_CACHE = new HashMap<>();
   private static long lastCacheCleanupTick = Long.MIN_VALUE;

   private static final class RenderCache {
      private final long revision;
      private final BlockPos startPos;
      private final Map<RenderType, VertexBuffer> buffers;
      private long lastRenderedTick;

      private RenderCache(long revision, BlockPos startPos, Map<RenderType, VertexBuffer> buffers, long lastRenderedTick) {
         this.revision = revision;
         this.startPos = startPos.immutable();
         this.buffers = buffers;
         this.lastRenderedTick = lastRenderedTick;
      }

      private void close() {
         for (VertexBuffer buffer : this.buffers.values()) {
            buffer.close();
         }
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

   private static RenderCache getRenderCache(BlockClusterEntity entity,
         net.minecraft.client.renderer.block.BlockRenderDispatcher dispatcher, BlockAndTintGetter blockGetter) {
      long revision = entity.getBlocksRevision();
      BlockPos startPos = entity.getStartPos();
      long now = entity.level().getGameTime();
      RenderCache cached = RENDER_CACHE.get(entity);
      if (cached != null && cached.revision == revision && cached.startPos.equals(startPos)) {
         cached.lastRenderedTick = now;
         return cached;
      }
      if (cached != null) cached.close();

      // Pre-create layers in the engine's canonical chunk order. Inserting a
      // layer only when its first block is encountered can put translucent
      // geometry ahead of solid/cutout geometry when a cluster starts with glass.
      Map<RenderType, Map<BlockPos, BlockState>> grouped = new LinkedHashMap<>();
      for (RenderType renderType : RenderType.chunkBufferLayers()) {
         grouped.put(renderType, new LinkedHashMap<>());
      }
      Map<BlockPos, BlockState> blocks = entity.getBlocks();
      for (Map.Entry<BlockPos, BlockState> entry : blocks.entrySet()) {
         BlockState state = entry.getValue();
         if (state.getRenderShape() != RenderShape.MODEL) continue;
         var model = dispatcher.getBlockModel(state);
         var random = RandomSource.create(state.getSeed(entity.getStartPos()));
         var renderTypes = model.getRenderTypes(state, random, ModelData.EMPTY);
         for (RenderType renderType : RenderType.chunkBufferLayers()) {
            if (renderTypes.contains(renderType)) {
               grouped.get(renderType).put(entry.getKey(), state);
            }
         }
      }

      Map<RenderType, VertexBuffer> buffers = new LinkedHashMap<>();
      for (Map.Entry<RenderType, Map<BlockPos, BlockState>> layer : grouped.entrySet()) {
         if (layer.getValue().isEmpty()) continue;
         RenderType renderType = layer.getKey();
         BufferBuilder builder = Tesselator.getInstance().begin(renderType.mode(), renderType.format());
         PoseStack blockStack = new PoseStack();
         for (Map.Entry<BlockPos, BlockState> entry : layer.getValue().entrySet()) {
            BlockPos relative = entry.getKey();
            BlockState state = entry.getValue();
            BlockPos worldPos = entity.getStartPos().offset(relative);
            blockStack.pushPose();
            blockStack.translate(relative.getX(), relative.getY() + entity.getBbHeight() / 2.0D, relative.getZ());
            dispatcher.renderBatched(state, worldPos, blockGetter, blockStack, builder, true,
               RandomSource.create(state.getSeed(entity.getStartPos())), ModelData.EMPTY, renderType);
            blockStack.popPose();
         }

         try (MeshData mesh = builder.buildOrThrow()) {
            VertexBuffer vertexBuffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
            vertexBuffer.bind();
            vertexBuffer.upload(mesh);
            VertexBuffer.unbind();
            buffers.put(renderType, vertexBuffer);
         }
      }

      RenderCache rebuilt = new RenderCache(revision, startPos, buffers, now);
      RENDER_CACHE.put(entity, rebuilt);
      return rebuilt;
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
            vertexBuffer.drawWithShader(stack.last().pose(), RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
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
      private final BlockPos.MutableBlockPos relativePos = new BlockPos.MutableBlockPos();

      private BlockClusterWorld(net.minecraft.world.level.Level wrapped, BlockClusterEntity cluster) {
         this.wrapped = wrapped;
         this.blocks = cluster.getBlocks();
         this.startPos = cluster.getStartPos();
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
         return this.wrapped.getHeight();
      }

      @Override
      public int getMinBuildHeight() {
         return this.wrapped.getMinBuildHeight();
      }

      @Override
      public float getShade(Direction direction, boolean shaded) {
         return this.wrapped.getShade(direction, shaded);
      }

      @Override
      public LevelLightEngine getLightEngine() {
         return this.wrapped.getLightEngine();
      }

      @Override
      public int getBlockTint(BlockPos pos, ColorResolver resolver) {
         return this.wrapped.getBlockTint(pos, resolver);
      }

      // Match the reference: carried terrain is full-bright normally, but
      // shader packs use the BlockAndTintGetter light implementation.
      @Override
      public int getRawBrightness(BlockPos pos, int ambientDarkness) {
         return CompatHelper.areShadersRunning()
            ? BlockAndTintGetter.super.getRawBrightness(pos, ambientDarkness) : 15;
      }

      @Override
      public int getBrightness(LightLayer layer, BlockPos pos) {
         return CompatHelper.areShadersRunning()
            ? BlockAndTintGetter.super.getBrightness(layer, pos) : 15;
      }
   }

   @Override
   public ResourceLocation getTextureLocation(BlockClusterEntity entity) {
      return TextureAtlas.LOCATION_BLOCKS;
   }
}
