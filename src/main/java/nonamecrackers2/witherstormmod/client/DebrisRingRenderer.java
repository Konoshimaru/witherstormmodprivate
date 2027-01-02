package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import nonamecrackers2.witherstormmod.common.config.FormidibombClientConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/** The original's textured, slowly turning debris rings around a large Wither Storm. */
public final class DebrisRingRenderer {
   /** Segments, bottom radius, top radius, base height, thickness, speed, direction, required phase. */
   private static final float[][] RINGS = {
      {16, 100.0F, 60.0F, 30.0F, 25.0F, 0.02F, 1.0F, 4},
      {24, 160.0F, 120.0F, 10.0F, 50.0F, 0.005F, -1.0F, 4},
      {24, 180.0F, 100.0F, 30.0F, 60.0F, 0.001F, 1.0F, 4},
      {24, 130.0F, 50.0F, 80.0F, 10.0F, 0.008F, -1.0F, 4},
      {36, 240.0F, 200.0F, 0.0F, 40.0F, 0.002F, 1.0F, 6},
      {36, 250.0F, 210.0F, -30.0F, 10.0F, 0.001F, 1.0F, 6}
   };

   private DebrisRingRenderer() {
   }

   public static void render(WitherStormEntity storm, float pt, PoseStack stack, MultiBufferSource buffer, int light) {
      int phase = storm.getPhase();
      if (!FormidibombClientConfig.RENDER_DEBRIS_RINGS.get() || storm.isSegmentEntity() || storm.isDeadOrPlayingDead()
            || phase < 4 || FormidibombClientConfig.HIDE_DEBRIS_RINGS_UNTIL_SPLIT.get() && phase <= 5) return;
      double distance = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(storm.position());
      float alpha = Mth.clamp((float) (400.0 - distance) * 0.005F, 0.2F, 0.5F);
      VertexConsumer builder = buffer.getBuffer(
         RenderType.entityTranslucentCull(BowelsFogColorManager.getDebrisRingTexture(phase)));
      PoseStack.Pose pose = stack.last();
      for (float[] ring : RINGS) {
         if (phase < ring[7]) continue;
         int segments = (int) ring[0];
         float bottom = ring[1], top = ring[2], low = ring[3], high = ring[3] + ring[4];
         float turn = (storm.tickCount + pt) * ring[5] * ring[6];
         float step = Mth.TWO_PI / segments;
         for (int i = 0; i < segments; i++) {
            float x = Mth.cos(step * i + turn), z = Mth.sin(step * i + turn);
            float x2 = Mth.cos(step * (i + 1) + turn), z2 = Mth.sin(step * (i + 1) + turn);
            // Both windings, as in the original, so each band is visible from inside and outside.
            vertex(builder, pose, x * bottom, low, z * bottom, 0, 0, alpha, light);
            vertex(builder, pose, x * top, high, z * top, 0, 1, alpha, light);
            vertex(builder, pose, x2 * top, high, z2 * top, 1, 1, alpha, light);
            vertex(builder, pose, x2 * bottom, low, z2 * bottom, 1, 0, alpha, light);
            vertex(builder, pose, x2 * bottom, low, z2 * bottom, 1, 1, alpha, light);
            vertex(builder, pose, x2 * top, high, z2 * top, 1, 0, alpha, light);
            vertex(builder, pose, x * top, high, z * top, 0, 0, alpha, light);
            vertex(builder, pose, x * bottom, low, z * bottom, 0, 1, alpha, light);
         }
      }
   }

   private static void vertex(VertexConsumer builder, PoseStack.Pose pose, float x, float y, float z,
         float u, float v, float alpha, int light) {
      builder.addVertex(pose, x, y, z).setColor(1.0F, 1.0F, 1.0F, alpha).setUv(u, v)
         .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, -1.0F, 0.0F);
   }
}
