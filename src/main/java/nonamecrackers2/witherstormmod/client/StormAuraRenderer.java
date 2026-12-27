package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/** Debris rings and the night shine. Both fade out when the Storm plays dead. */
public final class StormAuraRenderer {
   private static final ResourceLocation DEBRIS = tex("debris.png");
   private static final ResourceLocation SHINE = tex("shine.png");
   /** segments, bottom radius, top radius, y, height, speed, direction, phase */
   private static final float[][] RINGS = {
      {16, 100, 60, 30, 25, 0.02F, 1, 4}, {24, 160, 120, 10, 50, 0.005F, -1, 4}, {24, 180, 100, 30, 60, 0.001F, 1, 4},
      {24, 130, 50, 80, 10, 0.008F, -1, 4}, {36, 240, 200, 0, 40, 0.002F, 1, 6}, {36, 250, 210, -30, 10, 0.001F, 1, 6}};

   private StormAuraRenderer() {
   }

   private static ResourceLocation tex(String name) {
      return ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/wither_storm/" + name);
   }

   public static void render(WitherStormEntity storm, float pt, PoseStack stack, MultiBufferSource buffer, int light) {
      if (storm.isSegmentEntity()) return;
      float fade = storm.getAuraAlpha(pt);
      if (fade <= 0.0F) return;
      renderRings(storm, pt, fade, stack, buffer, light);
      renderShine(storm, pt, fade, stack, buffer);
   }

   private static void renderRings(WitherStormEntity storm, float pt, float fade, PoseStack stack, MultiBufferSource buffer, int light) {
      double distance = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(storm.position());
      int alpha = (int) (fade * Mth.clamp((float) (400.0 - distance) * 0.005F, 0.2F, 0.5F) * 255.0F);
      VertexConsumer builder = buffer.getBuffer(RenderType.entityTranslucentCull(DEBRIS));
      PoseStack.Pose pose = stack.last();
      for (float[] ring : RINGS) {
         if (storm.getPhase() < ring[7]) continue;
         float spin = (storm.tickCount + pt) * ring[5] * ring[6];
         float theta = Mth.TWO_PI / ring[0];
         for (int i = 0; i < ring[0]; i++) {
            float x = Mth.cos(theta * i + spin), z = Mth.sin(theta * i + spin);
            float x2 = Mth.cos(theta * (i + 1) + spin), z2 = Mth.sin(theta * (i + 1) + spin);
            float top = ring[3] + ring[4];
            float[][] quad = {{x * ring[1], ring[3], z * ring[1], 0, 0}, {x * ring[2], top, z * ring[2], 0, 1},
               {x2 * ring[2], top, z2 * ring[2], 1, 1}, {x2 * ring[1], ring[3], z2 * ring[1], 1, 0}};
            for (float[] v : quad) vertex(builder, pose, v, 255, 255, 255, alpha, light);
            for (int k = 3; k >= 0; k--) vertex(builder, pose, quad[k], 255, 255, 255, alpha, light);
         }
      }
   }

   private static void renderShine(WitherStormEntity storm, float pt, float fade, PoseStack stack, MultiBufferSource buffer) {
      float cos = Mth.cos(storm.level().getTimeOfDay(pt) * Mth.TWO_PI) * 2.0F + 0.5F;
      float night = 1.0F - Mth.clamp(cos + 0.5F, 0.0F, 1.0F);
      int alpha = Mth.floor(75.0F * night * fade);
      if (alpha <= 0 || storm.getPhase() < 1) return;
      Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
      Vec3 dir = camera.subtract(storm.getEyePosition(pt)).normalize();
      float height = storm.getBbHeight();
      float factor = storm.getPhase() - storm.getPhaseProgressPercent() / 100.0F;
      float scale = height * (10.0F / Math.max(0.1F, factor));
      float wide = scale * (storm.getPhase() > 5 ? 1.5F : 1.0F);
      stack.pushPose();
      stack.translate(0.0F, height / 2.0F, 0.0F);
      stack.mulPose(Axis.YP.rotation((float) Math.atan2(dir.x, dir.z)));
      stack.mulPose(Axis.XN.rotation((float) Math.asin(dir.y)));
      stack.translate(0.0F, 0.0F, -scale / 2.0F);
      VertexConsumer builder = buffer.getBuffer(RenderType.entityTranslucent(SHINE));
      float[][] quad = {{-wide / 2, -scale / 2, 0, 0, 0}, {wide / 2, -scale / 2, 0, 1, 0},
         {wide / 2, scale / 2, 0, 1, 1}, {-wide / 2, scale / 2, 0, 0, 1}};
      for (float[] v : quad) vertex(builder, stack.last(), v, 150, 59, 255, alpha, LightTexture.FULL_BRIGHT);
      stack.popPose();
   }

   private static void vertex(VertexConsumer builder, PoseStack.Pose pose, float[] v, int r, int g, int b, int a, int light) {
      builder.addVertex(pose, v[0], v[1], v[2]).setColor(r, g, b, a).setUv(v[3], v[4])
         .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
   }
}
