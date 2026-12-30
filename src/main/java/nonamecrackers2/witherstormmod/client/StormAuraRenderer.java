package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.config.FormidibombClientConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity;

/** Configurable debris rings and phase-colored night shine, matching the original aura renderer. */
public final class StormAuraRenderer {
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
      if (FormidibombClientConfig.RENDER_DEBRIS_RINGS.get()
            && (!FormidibombClientConfig.HIDE_DEBRIS_RINGS_UNTIL_SPLIT.get() || storm.getPhase() >= 6)) {
         renderRings(storm, pt, stack, buffer, light);
      }
      if (FormidibombClientConfig.RENDER_SHINE.get()) {
         renderShine(storm, pt, fade, stack, buffer);
      }
   }

   private static void renderRings(WitherStormEntity storm, float pt, PoseStack stack, MultiBufferSource buffer, int light) {
      double distance = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(storm.position());
      int alpha = Mth.floor(Mth.clamp((float) (400.0 - distance) * 0.005F, 0.2F, 0.5F) * 255.0F);
      ResourceLocation ringTexture = BowelsFogColorManager.getDebrisRingTexture(storm.getPhase());
      VertexConsumer builder = buffer.getBuffer(RenderType.entityTranslucentCull(ringTexture));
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
            for (float[] v : quad) vertex(builder, pose, v, 255, 255, 255, alpha, light, 0.0F, -1.0F, 0.0F);
            // The reverse face uses the reference back-face UV assignment.
            float[][] backFace = {
               {quad[3][0], quad[3][1], quad[3][2], 1, 1},
               {quad[2][0], quad[2][1], quad[2][2], 1, 0},
               {quad[1][0], quad[1][1], quad[1][2], 0, 0},
               {quad[0][0], quad[0][1], quad[0][2], 0, 1}
            };
            for (float[] v : backFace) vertex(builder, pose, v, 255, 255, 255, alpha, light, 0.0F, -1.0F, 0.0F);
         }
      }
   }

   private static void renderShine(WitherStormEntity storm, float pt, float fade, PoseStack stack, MultiBufferSource buffer) {
      float nightCurve = Mth.sin(storm.level().getTimeOfDay(pt) * Mth.TWO_PI) * 2.0F + 0.5F;
      float night = 1.0F - Mth.clamp(nightCurve + 0.5F, 0.0F, 1.0F);
      float distanceLerp = 1.0F;
      if (storm.getPhase() > 5
            || storm.getConsumedEntities() >= WitherStormEntity.getConsumptionAmountForPhase(5)) {
         float renderDistance = Minecraft.getInstance().options.renderDistance().get() / 8.0F;
         double distance = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(storm.position());
         distanceLerp = Mth.clamp((float) (distance - 200.0F * renderDistance) * 0.005F, 0.0F, 1.0F);
      }
      Color shineColor = BowelsFogColorManager.getNightShineColor(storm.getPhase());
      int red = shineColor.getRed();
      int green = shineColor.getGreen();
      int blue = shineColor.getBlue();
      int baseAlpha = shineColor.getAlpha();
      if (hasRainbowShineName(storm)) {
         float[] rainbow = getRainbowColor(storm, 0, pt);
         red = (int) (rainbow[0] * 255.0F);
         green = (int) (rainbow[1] * 255.0F);
         blue = (int) (rainbow[2] * 255.0F);
         baseAlpha = 75;
      }
      int alpha = Mth.floor(baseAlpha * night * distanceLerp * fade);
      if (alpha <= 0 || storm.getPhase() <= 3) return;
      Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
      Vec3 dir = camera.subtract(storm.getEyePosition(pt)).normalize();
      float height = storm.getUnmodifiedHeight();
      float factor = storm.getPhase() - storm.getPhaseProgressPercent() / 100.0F;
      float scale = height * (10.0F / factor);
      float wide = scale * (storm.getPhase() > 5 ? 1.5F : 1.0F);
      float pitch = (float) Math.asin(dir.y);
      float yaw = (float) Math.atan2(dir.x, dir.z);
      stack.pushPose();
      // Match the reference billboard orientation, translation and scaling.
      stack.mulPose(Axis.ZP.rotation((float) Math.PI));
      stack.mulPose(Axis.YP.rotation(yaw));
      stack.mulPose(Axis.XP.rotation(pitch));
      stack.translate(-wide / 2.0F, height / 2.0F - scale / 2.0F, scale / 2.0F);
      stack.scale(wide, scale, 1.0F);
      VertexConsumer builder = buffer.getBuffer(RenderType.entityTranslucent(SHINE));
      float[][] quad = {{0, 0, 0, 0, 0}, {0, 1, 0, 0, 1},
         {1, 1, 0, 1, 1}, {1, 0, 0, 1, 0}};
      for (float[] v : quad) vertex(builder, stack.last(), v, red, green, blue, alpha, LightTexture.FULL_BRIGHT, 0.0F, 1.0F, 1.0F);
      stack.popPose();
   }

   private static boolean hasRainbowShineName(WitherStormEntity storm) {
      if (isJebNamed(storm)) {
         return true;
      }
      if (storm instanceof WitherStormSegmentEntity segment) {
         return isJebNamed(segment.getParent());
      }
      return false;
   }

   private static boolean isJebNamed(WitherStormEntity storm) {
      return storm != null && storm.hasCustomName()
         && "jeb_".equals(storm.getCustomName().getString());
   }

   /** Original 25-tick interpolation between successive sheep dye colors. */
   private static float[] getRainbowColor(WitherStormEntity entity, int offset, float partialTick) {
      int tickCount = entity.tickCount / 25 + entity.getId() + offset;
      int colorCount = DyeColor.values().length;
      int firstIndex = tickCount % colorCount;
      int secondIndex = (tickCount + 1) % colorCount;
      float progress = ((float) (entity.tickCount % 25) + partialTick) / 25.0F;
      int firstColor = Sheep.getColor(DyeColor.byId(firstIndex));
      int secondColor = Sheep.getColor(DyeColor.byId(secondIndex));
      float[] first = {
         ((firstColor >> 16) & 0xFF) / 255.0F,
         ((firstColor >> 8) & 0xFF) / 255.0F,
         (firstColor & 0xFF) / 255.0F
      };
      float[] second = {
         ((secondColor >> 16) & 0xFF) / 255.0F,
         ((secondColor >> 8) & 0xFF) / 255.0F,
         (secondColor & 0xFF) / 255.0F
      };
      return new float[]{
         Mth.lerp(progress, first[0], second[0]),
         Mth.lerp(progress, first[1], second[1]),
         Mth.lerp(progress, first[2], second[2])
      };
   }

   private static void vertex(VertexConsumer builder, PoseStack.Pose pose, float[] v, int r, int g, int b, int a, int light) {
      vertex(builder, pose, v, r, g, b, a, light, 0.0F, 1.0F, 0.0F);
   }

   private static void vertex(VertexConsumer builder, PoseStack.Pose pose, float[] v,
         int r, int g, int b, int a, int light, float nx, float ny, float nz) {
      builder.addVertex(pose, v[0], v[1], v[2]).setColor(r, g, b, a).setUv(v[3], v[4])
         .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
   }
}
