package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/**
 * Adds the multipart head AABBs to Minecraft's normal F3+B debug view.
 * The vanilla EntityRenderDispatcher only draws the parent entity's box; NeoForge
 * PartEntity children are not iterated by that debug renderer.
 */
@EventBusSubscriber(modid = "witherstormmod", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class WitherStormHitboxDebugRenderer {
   private WitherStormHitboxDebugRenderer() {
   }

   @SubscribeEvent
   public static void renderHeadHitboxes(RenderLevelStageEvent event) {
      if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level == null || !minecraft.getEntityRenderDispatcher().shouldRenderHitBoxes()) {
         return;
      }

      PoseStack poseStack = event.getPoseStack();
      if (poseStack == null) {
         return;
      }

      Vec3 camera = event.getCamera().getPosition();
      MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
      VertexConsumer lines = buffers.getBuffer(RenderType.lines());

      poseStack.pushPose();
      poseStack.translate(-camera.x, -camera.y, -camera.z);

      for (Entity entity : minecraft.level.entitiesForRendering()) {
         if (!(entity instanceof WitherStormEntity storm)) {
            continue;
         }

         for (int head = 0; head < 3; head++) {
            AABB box = storm.getHeadBoundingBox(head).inflate(0.002);
            boolean recentlyHit = storm.getHeadShakeAnim(head, 0.0F) > 0.0F;
            if (recentlyHit) {
               LevelRenderer.renderLineBox(poseStack, lines, box, 1.0F, 0.05F, 0.05F, 1.0F);
            } else {
               LevelRenderer.renderLineBox(poseStack, lines, box, 0.15F, 0.85F, 0.95F, 1.0F);
            }
         }
      }

      poseStack.popPose();
      buffers.endBatch(RenderType.lines());
   }
}
