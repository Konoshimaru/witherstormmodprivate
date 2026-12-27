package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Draws the narrow animated support-to-main-beacon connector. */
final class SuperBeaconConnectionRenderer {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/misc/beam.png");
   private static final int FULL_BRIGHT = 15728880;

   private SuperBeaconConnectionRenderer() {
   }

   /**
    * @param offset vector from the support beacon centre to the main beacon centre
    * @param width half-width of each crossed ribbon
    */
   static void render(PoseStack poseStack, MultiBufferSource bufferSource, Vec3 offset,
         float width, int red, int green, int blue, int alpha) {
      double length = offset.length();
      if (length < 0.001D || width <= 0.0F || alpha <= 0) {
         return;
      }

      Vec3 direction = offset.scale(1.0D / length);
      Vec3 referenceUp = Math.abs(direction.y) > 0.98D
         ? new Vec3(1.0D, 0.0D, 0.0D)
         : new Vec3(0.0D, 1.0D, 0.0D);
      Vec3 side = direction.cross(referenceUp).normalize().scale(width);
      Vec3 secondSide = direction.cross(side.normalize()).normalize().scale(width);

      VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityTranslucent(TEXTURE));
      poseStack.pushPose();
      poseStack.translate(0.5D, 0.6D, 0.5D);
      drawRibbon(poseStack, consumer, side, offset, red, green, blue, alpha);
      drawRibbon(poseStack, consumer, secondSide, offset, red, green, blue, alpha);
      poseStack.popPose();
   }

   private static void drawRibbon(PoseStack poseStack, VertexConsumer consumer, Vec3 side, Vec3 end,
         int red, int green, int blue, int alpha) {
      Vec3 startA = side;
      Vec3 startB = side.scale(-1.0D);
      Vec3 endA = end.add(side);
      Vec3 endB = end.subtract(side);
      PoseStack.Pose pose = poseStack.last();
      Matrix4f matrix = pose.pose();

      vertex(consumer, matrix, pose, red, green, blue, alpha, startB, 0.0F, 0.0F);
      vertex(consumer, matrix, pose, red, green, blue, alpha, startA, 1.0F, 0.0F);
      vertex(consumer, matrix, pose, red, green, blue, alpha, endA, 1.0F, 1.0F);
      vertex(consumer, matrix, pose, red, green, blue, alpha, endB, 0.0F, 1.0F);
   }

   private static void vertex(VertexConsumer consumer, Matrix4f matrix, PoseStack.Pose pose,
         int red, int green, int blue, int alpha, Vec3 point, float u, float v) {
      consumer.addVertex(matrix, (float) point.x, (float) point.y, (float) point.z)
         .setColor(red, green, blue, alpha)
         .setUv(u, v)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(FULL_BRIGHT)
         .setNormal(pose, 0.0F, 1.0F, 0.0F);
   }
}
