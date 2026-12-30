package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.config.FormidibombClientConfig;

/**
 * The 100 clumps of debris orbiting an evolved Storm. Their motion only depends on the tick count,
 * so they are rebuilt from the Storm's UUID each frame instead of being stored and ticked.
 */
public final class DebrisCloudRenderer {
   private static final ResourceLocation TEXTURE =
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/wither_storm/wither_storm.png");

   private DebrisCloudRenderer() {
   }

   public static void render(WitherStormEntity storm, float pt, PoseStack stack, MultiBufferSource buffer, int light) {
      if (!FormidibombClientConfig.RENDER_DEBRIS_CLOUD.get()
            || storm.getPhase() < 4 || storm.isSegmentEntity()) return;
      if (storm.isDistantRenderReplica() && !FormidibombClientConfig.RENDER_DISTANT_DEBRIS.get()) return;
      // Original: clumps drop out of the cloud over the 360 ticks of its death.
      float remaining = Math.max(0.0F, (360.0F - storm.deathTime) / 360.0F);
      RandomSource random = RandomSource.create(storm.getUUID().getLeastSignificantBits());
      float time = storm.tickCount + pt;
      VertexConsumer builder = buffer.getBuffer(RenderType.entityCutout(TEXTURE));
      for (int i = 0; i < 100; i++) {
         float orbit = random.nextFloat() * 360.0F;
         float height = random.nextFloat() * 100.0F;
         float radius = 40.0F + random.nextFloat() * 160.0F;
         float speed = random.nextFloat() * 2.0F - 1.0F;
         float xRot = random.nextFloat() * 360.0F, yRot = random.nextFloat() * 360.0F;
         float xSpin = random.nextFloat() * 10.0F - 5.0F, ySpin = random.nextFloat() * 10.0F - 5.0F;
         float[] pieces = new float[60];
         for (int p = 0; p < 60; p += 4) {
            for (int axis = 0; axis < 3; axis++) pieces[p + axis] = random.nextFloat() * 36.0F - 18.0F;
            pieces[p + 3] = 0.3F + random.nextFloat() * 0.3F;
         }
         boolean glowing = random.nextInt(20) == 0 && storm.getPhase() > 5;
         int phase = radius > 80.0F ? 6 : height < 60.0F ? 4 : height < 80.0F ? 5 : 6;
         if (phase > storm.getPhase() || i >= remaining * 100.0F || !storm.isDebrisClusterEnabled(i)) continue;
         float u = glowing ? 0.3125F : 0.9F, v = glowing ? 0.3125F : 0.8F;
         float u2 = glowing ? 0.375F : 1.0F, v2 = glowing ? 0.375F : 0.9F;
         stack.pushPose();
         stack.translate(0.0F, height, 0.0F);
         stack.mulPose(Axis.YP.rotationDegrees(orbit + speed * time));
         stack.translate(radius, 0.0F, 0.0F);
         stack.mulPose(Axis.XP.rotationDegrees(xRot + xSpin * time));
         stack.mulPose(Axis.YP.rotationDegrees(yRot + ySpin * time));
         for (int p = 0; p < 60; p += 4) {
            cube(builder, stack.last(), pieces[p], pieces[p + 1], pieces[p + 2], pieces[p + 3], u, v, u2, v2,
               glowing ? LightTexture.FULL_BRIGHT : light);
         }
         stack.popPose();
      }
   }

   private static void cube(VertexConsumer builder, PoseStack.Pose pose, float x, float y, float z, float s,
         float u, float v, float u2, float v2, int light) {
      for (int axis = 0; axis < 3; axis++) {
         for (int side = -1; side <= 1; side += 2) {
            for (int corner = 0; corner < 4; corner++) {
               float a = corner == 1 || corner == 2 ? s : -s;
               float b = corner >= 2 ? s : -s;
               if (side < 0) a = -a;
               float[] p = new float[3], n = new float[3];
               p[axis] = side * s;
               p[(axis + 1) % 3] = a;
               p[(axis + 2) % 3] = b;
               n[axis] = side;
               builder.addVertex(pose, x + p[0], y + p[1], z + p[2]).setColor(255, 255, 255, 255)
                  .setUv(corner == 1 || corner == 2 ? u2 : u, corner >= 2 ? v2 : v).setOverlay(OverlayTexture.NO_OVERLAY)
                  .setLight(light).setNormal(pose, n[0], n[1], n[2]);
            }
         }
      }
   }
}
