package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import nonamecrackers2.witherstormmod.common.blockentity.SuperBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.SuperSupportBeaconBlockEntity;
import org.joml.Quaternionf;

/**
 * Shared visual for the Withered Beacon crystals. Three textured cubes are
 * crossed at different angles, then animated around the beacon's centre.
 */
final class SuperBeaconCrystalRenderer {
   private static final ResourceLocation MAIN_SPRITE = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "block/tainted_dust_block");
   private static final ResourceLocation DIAMOND_TEXTURE = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/block/support_beacon_diamond.png");
   private static final ResourceLocation EMERALD_TEXTURE = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/block/support_beacon_emerald.png");
   private static final ResourceLocation IRON_TEXTURE = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/block/support_beacon_iron.png");
   private static final ResourceLocation REDSTONE_TEXTURE = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/block/support_beacon_redstone.png");

   private SuperBeaconCrystalRenderer() {
   }

   static void renderMain(SuperBeaconBlockEntity beacon, float partialTick, PoseStack poseStack,
         MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
      float ticks = beacon.getTicks() + partialTick;
      float activation = beacon.getActivateAnimation(partialTick);
      float pulse = (Mth.sin(ticks * 0.1F) + 10.0F) * 0.05F;
      float scale = Mth.lerp(activation, 0.4F, pulse);
      float speed = Mth.lerp(activation, 0.1F, 1.0F);

      TextureAtlasSprite sprite = Minecraft.getInstance()
         .getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(MAIN_SPRITE);
      // The original main crystal trims three texels from every edge of this
      // 16x16 block sprite to avoid sampling neighbouring atlas content.
      float insetU = (sprite.getU1() - sprite.getU0()) * (3.0F / 16.0F);
      float insetV = (sprite.getV1() - sprite.getV0()) * (3.0F / 16.0F);
      renderCrystal(TextureAtlas.LOCATION_BLOCKS,
         sprite.getU0() + insetU, sprite.getV0() + insetV,
         sprite.getU1() - insetU, sprite.getV1() - insetV,
         scale, ticks, speed, false, poseStack, bufferSource, packedLight, packedOverlay);
   }

   static void renderSupport(SuperSupportBeaconBlockEntity support, float partialTick,
         PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
      float ticks = support.getTicks() + partialTick;
      float activation = support.getActivateAnimation(partialTick);
      float pulse = (Mth.sin(ticks * 0.1F) + 10.0F) * 0.035F;
      float scale = Mth.lerp(activation, 0.2F, pulse);
      float speed = Mth.lerp(activation, 0.2F, 1.0F);

      // The original support crystals use the centred 25% UV window.
      renderCrystal(textureFor(support.getColor()), 0.375F, 0.375F, 0.625F, 0.625F,
         scale, ticks, speed, true, poseStack, bufferSource, packedLight, packedOverlay);
   }

   private static ResourceLocation textureFor(SuperBeaconBlockEntity.Color color) {
      if (color == null) {
         return IRON_TEXTURE;
      }
      return switch (color) {
         case AQUA -> DIAMOND_TEXTURE;
         case GREEN -> EMERALD_TEXTURE;
         case RED -> REDSTONE_TEXTURE;
         case GRAY -> IRON_TEXTURE;
      };
   }

   private static void renderCrystal(ResourceLocation texture, float minU, float minV, float maxU, float maxV,
         float scale, float ticks, float speed, boolean support, PoseStack poseStack,
         MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
      VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(texture));
      poseStack.pushPose();
      poseStack.translate(0.5D, 0.5D, 0.5D);

      // The reference wraps the tick angle before applying its rotation
      // multipliers. Keep the quaternion inputs bounded during long sessions.
      float rotationTicks = Mth.wrapDegrees(ticks);
      if (support) {
         poseStack.mulPose(new Quaternionf().rotationY((float) Math.toRadians(rotationTicks * 4.0F * speed)));
         poseStack.mulPose(new Quaternionf().rotationX((float) Math.toRadians(rotationTicks * 8.0F * speed)));
      } else {
         poseStack.mulPose(new Quaternionf().rotationY((float) Math.toRadians(rotationTicks * 5.0F * speed)));
         poseStack.mulPose(new Quaternionf().rotationZ((float) Math.toRadians(rotationTicks * 12.0F * speed)));
      }

      float half = scale * 0.5F;
      renderCrossCube(poseStack, consumer, half, minU, minV, maxU, maxV,
         packedLight, packedOverlay, 0);
      renderCrossCube(poseStack, consumer, half, minU, minV, maxU, maxV,
         packedLight, packedOverlay, 1);
      renderCrossCube(poseStack, consumer, half, minU, minV, maxU, maxV,
         packedLight, packedOverlay, 2);
      poseStack.popPose();
   }

   private static void renderCrossCube(PoseStack poseStack, VertexConsumer consumer, float half,
         float minU, float minV, float maxU, float maxV, int packedLight, int packedOverlay, int axis) {
      poseStack.pushPose();
      Quaternionf rotation = switch (axis) {
         case 0 -> new Quaternionf().rotationY((float) Math.toRadians(45.0F));
         case 1 -> new Quaternionf().rotationX((float) Math.toRadians(45.0F));
         default -> new Quaternionf().rotationZ((float) Math.toRadians(45.0F));
      };
      poseStack.mulPose(rotation);
      drawCube(poseStack, consumer, half, minU, minV, maxU, maxV, packedLight, packedOverlay);
      poseStack.popPose();
   }

   private static void drawCube(PoseStack poseStack, VertexConsumer consumer,
         float h, float minU, float minV, float maxU, float maxV,
         int packedLight, int packedOverlay) {
      PoseStack.Pose pose = poseStack.last();

      // Front and back faces.
      quad(consumer, pose, packedLight, packedOverlay, 0.0F, 0.0F, -1.0F,
         minU, minV, maxU, maxV,
         -h,-h,-h,0,0,  -h,h,-h,0,1,  h,h,-h,1,1,  h,-h,-h,1,0);
      quad(consumer, pose, packedLight, packedOverlay, 0.0F, 0.0F, 1.0F,
         minU, minV, maxU, maxV,
         h,-h,h,0,0,  h,h,h,0,1,  -h,h,h,1,1,  -h,-h,h,1,0);

      // Left and right faces.
      quad(consumer, pose, packedLight, packedOverlay, -1.0F, 0.0F, 0.0F,
         minU, minV, maxU, maxV,
         -h,-h,h,0,0,  -h,h,h,0,1,  -h,h,-h,1,1,  -h,-h,-h,1,0);
      quad(consumer, pose, packedLight, packedOverlay, 1.0F, 0.0F, 0.0F,
         minU, minV, maxU, maxV,
         h,-h,-h,0,0,  h,h,-h,0,1,  h,h,h,1,1,  h,-h,h,1,0);

      // Top and bottom faces.
      quad(consumer, pose, packedLight, packedOverlay, 0.0F, 1.0F, 0.0F,
         minU, minV, maxU, maxV,
         -h,h,-h,0,0,  -h,h,h,0,1,  h,h,h,1,1,  h,h,-h,1,0);
      quad(consumer, pose, packedLight, packedOverlay, 0.0F, -1.0F, 0.0F,
         minU, minV, maxU, maxV,
         -h,-h,h,0,0,  -h,-h,-h,0,1,  h,-h,-h,1,1,  h,-h,h,1,0);
   }

   private static void quad(VertexConsumer consumer, PoseStack.Pose pose,
         int packedLight, int packedOverlay, float nx, float ny, float nz,
         float minU, float minV, float maxU, float maxV,
         float x1, float y1, float z1, float u1, float v1,
         float x2, float y2, float z2, float u2, float v2,
         float x3, float y3, float z3, float u3, float v3,
         float x4, float y4, float z4, float u4, float v4) {
      vertex(consumer, pose, packedLight, packedOverlay, nx, ny, nz, minU, minV, maxU, maxV,
         x1, y1, z1, u1, v1);
      vertex(consumer, pose, packedLight, packedOverlay, nx, ny, nz, minU, minV, maxU, maxV,
         x2, y2, z2, u2, v2);
      vertex(consumer, pose, packedLight, packedOverlay, nx, ny, nz, minU, minV, maxU, maxV,
         x3, y3, z3, u3, v3);
      vertex(consumer, pose, packedLight, packedOverlay, nx, ny, nz, minU, minV, maxU, maxV,
         x4, y4, z4, u4, v4);
   }

   private static void vertex(VertexConsumer consumer, PoseStack.Pose pose,
         int packedLight, int packedOverlay, float nx, float ny, float nz,
         float minU, float minV, float maxU, float maxV,
         float x, float y, float z, float u, float v) {
      consumer.addVertex(pose.pose(), x, y, z)
         .setColor(255, 255, 255, 255)
         .setUv(Mth.lerp(u, minU, maxU), Mth.lerp(v, minV, maxV))
         .setOverlay(packedOverlay)
         .setLight(packedLight)
         .setNormal(pose, nx, ny, nz);
   }
}
