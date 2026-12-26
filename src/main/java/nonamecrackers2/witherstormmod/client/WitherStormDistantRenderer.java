package nonamecrackers2.witherstormmod.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import nonamecrackers2.witherstormmod.common.config.FormidibombClientConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.network.DistantStormSnapshotPayload;

/**
 * Renders detached, client-only Storm replicas received from the server.
 * Replicas are never inserted into ClientLevel and are never ticked, so they cannot
 * participate in targeting, collisions, AI, or other world behaviour.
 */
@EventBusSubscriber(modid = "witherstormmod", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class WitherStormDistantRenderer {
   private static final int SNAPSHOT_INTERVAL_TICKS = 2;
   private static final int STALE_AFTER_TICKS = 40;
   private static final Map<Integer, RemoteStorm> REPLICAS = new HashMap<>();
   private static ClientLevel currentLevel;

   private WitherStormDistantRenderer() {
   }

   public static void accept(DistantStormSnapshotPayload payload) {
      Minecraft minecraft = Minecraft.getInstance();
      ClientLevel level = minecraft.level;
      if (level == null || !FormidibombClientConfig.DISTANT_STORM_RENDERER.get()
            || !level.dimension().location().equals(payload.dimension())) {
         return;
      }

      if (currentLevel != level) {
         REPLICAS.clear();
         currentLevel = level;
      }

      // When vanilla tracking takes over, its actual entity wins and the detached copy is removed.
      if (level.getEntity(payload.entityId()) != null) {
         REPLICAS.remove(payload.entityId());
         return;
      }

      long gameTime = level.getGameTime();
      RemoteStorm remote = REPLICAS.get(payload.entityId());
      if (remote == null) {
         WitherStormEntity replica = new WitherStormEntity(
            WitherStormModEntityTypes.WITHER_STORM.get(), level);
         replica.setId(payload.entityId());
         replica.markDistantRenderReplica();
         replica.applyDistantRenderSnapshot(payload.snapshot());
         remote = new RemoteStorm(replica, payload.snapshot(), gameTime);
         REPLICAS.put(payload.entityId(), remote);
      } else {
         remote.update(payload.snapshot(), gameTime);
      }
      remote.lastSeenGameTime = gameTime;
   }

   /** Remote copies are also considered by the phase-based sky ambience effect. */
   public static List<WitherStormEntity> getKnown(ClientLevel level) {
      if (level != currentLevel || !FormidibombClientConfig.DISTANT_STORM_RENDERER.get()) {
         return List.of();
      }
      List<WitherStormEntity> known = new ArrayList<>(REPLICAS.size());
      for (RemoteStorm remote : REPLICAS.values()) {
         known.add(remote.entity);
      }
      return List.copyOf(known);
   }

   @SubscribeEvent
   public static void onClientTick(ClientTickEvent.Post event) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.isPaused()) {
         return;
      }

      ClientLevel level = minecraft.level;
      if (level != currentLevel) {
         REPLICAS.clear();
         currentLevel = level;
      }
      if (level == null || !FormidibombClientConfig.DISTANT_STORM_RENDERER.get()) {
         REPLICAS.clear();
         return;
      }

      long gameTime = level.getGameTime();
      Iterator<Map.Entry<Integer, RemoteStorm>> iterator = REPLICAS.entrySet().iterator();
      while (iterator.hasNext()) {
         Map.Entry<Integer, RemoteStorm> entry = iterator.next();
         if (level.getEntity(entry.getKey()) != null
               || gameTime - entry.getValue().lastSeenGameTime > STALE_AFTER_TICKS) {
            iterator.remove();
         }
      }
   }

   @SubscribeEvent
   public static void renderDistantStorms(RenderLevelStageEvent event) {
      if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES
            || event.getPoseStack() == null
            || !FormidibombClientConfig.DISTANT_STORM_RENDERER.get()) {
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      ClientLevel level = minecraft.level;
      if (level == null || level != currentLevel || REPLICAS.isEmpty()) {
         return;
      }

      Camera camera = event.getCamera();
      Vec3 cameraPosition = camera.getPosition();
      float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
      double renderTime = level.getGameTime() + partialTick;
      EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();
      MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();

      for (Map.Entry<Integer, RemoteStorm> entry : List.copyOf(REPLICAS.entrySet())) {
         if (level.getEntity(entry.getKey()) != null) {
            REPLICAS.remove(entry.getKey());
            continue;
         }

         RemoteStorm remote = entry.getValue();
         WitherStormEntity storm = remote.entity;
         remote.applyInterpolatedTransform(renderTime);
         AABB bounds = storm.getMultipartBoundingBox().inflate(2.0D);
         if (!event.getFrustum().isVisible(bounds)) {
            continue;
         }

         // Call the renderer directly after frustum culling. This intentionally bypasses the
         // vanilla distance check that would defeat the distant renderer's purpose.
         double x = storm.getX() - cameraPosition.x;
         double y = storm.getY() - cameraPosition.y;
         double z = storm.getZ() - cameraPosition.z;
         float yaw = storm.getYRot();
         int packedLight = dispatcher.getPackedLightCoords(storm, partialTick);
         dispatcher.render(storm, x, y, z, yaw, partialTick,
            event.getPoseStack(), buffers, packedLight);
      }
      buffers.endBatch();
   }

   private static final class RemoteStorm {
      private final WitherStormEntity entity;
      private Vec3 fromPosition;
      private Vec3 toPosition;
      private float fromYaw;
      private float toYaw;
      private float fromPitch;
      private float toPitch;
      private float fromBodyYaw;
      private float toBodyYaw;
      private float fromHeadYaw;
      private float toHeadYaw;
      private long interpolationStart;
      private long lastSeenGameTime;

      private RemoteStorm(WitherStormEntity entity, CompoundTag snapshot, long gameTime) {
         this.entity = entity;
         Vec3 position = positionFrom(snapshot);
         this.fromPosition = position;
         this.toPosition = position;
         this.fromYaw = this.toYaw = snapshot.getFloat("YRot");
         this.fromPitch = this.toPitch = snapshot.getFloat("XRot");
         this.fromBodyYaw = this.toBodyYaw = snapshot.getFloat("BodyRot");
         this.fromHeadYaw = this.toHeadYaw = snapshot.getFloat("HeadRot");
         this.interpolationStart = gameTime;
         this.lastSeenGameTime = gameTime;
      }

      private void update(CompoundTag snapshot, long gameTime) {
         // Start the next interpolation from the pose currently on screen, not from an old packet.
         float progress = interpolationProgress(gameTime);
         this.fromPosition = this.fromPosition.lerp(this.toPosition, progress);
         this.fromYaw = Mth.rotLerp(progress, this.fromYaw, this.toYaw);
         this.fromPitch = Mth.lerp(progress, this.fromPitch, this.toPitch);
         this.fromBodyYaw = Mth.rotLerp(progress, this.fromBodyYaw, this.toBodyYaw);
         this.fromHeadYaw = Mth.rotLerp(progress, this.fromHeadYaw, this.toHeadYaw);

         this.entity.applyDistantRenderSnapshot(snapshot);
         this.toPosition = positionFrom(snapshot);
         this.toYaw = snapshot.getFloat("YRot");
         this.toPitch = snapshot.getFloat("XRot");
         this.toBodyYaw = snapshot.getFloat("BodyRot");
         this.toHeadYaw = snapshot.getFloat("HeadRot");
         this.interpolationStart = gameTime;
         this.lastSeenGameTime = gameTime;
      }

      private float interpolationProgress(double renderTime) {
         return Mth.clamp(
            (float)((renderTime - this.interpolationStart) / SNAPSHOT_INTERVAL_TICKS), 0.0F, 1.0F);
      }

      private void applyInterpolatedTransform(double renderTime) {
         float progress = interpolationProgress(renderTime);
         Vec3 position = this.fromPosition.lerp(this.toPosition, progress);
         float yaw = Mth.rotLerp(progress, this.fromYaw, this.toYaw);
         float pitch = Mth.lerp(progress, this.fromPitch, this.toPitch);
         float bodyYaw = Mth.rotLerp(progress, this.fromBodyYaw, this.toBodyYaw);
         float headYaw = Mth.rotLerp(progress, this.fromHeadYaw, this.toHeadYaw);
         this.entity.setDistantRenderTransform(position, yaw, pitch, bodyYaw, headYaw);
      }

      private static Vec3 positionFrom(CompoundTag snapshot) {
         return new Vec3(snapshot.getDouble("X"), snapshot.getDouble("Y"), snapshot.getDouble("Z"));
      }
   }
}
