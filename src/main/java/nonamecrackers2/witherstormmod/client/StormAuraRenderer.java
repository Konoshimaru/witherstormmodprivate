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
   private StormAuraRenderer() {
   }

   private static ResourceLocation tex(String name) {
      return ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/wither_storm/" + name);
   }

   public static void render(WitherStormEntity storm, float pt, PoseStack stack, MultiBufferSource buffer, int light) {
      if (storm.isSegmentEntity() || storm.getPhase() <= 3) return;
      if (FormidibombClientConfig.RENDER_SHINE.get()) {
         // The reference shine is independent of the play-dead aura fade. Tying it to
         // getAuraAlpha made the billboard pop in/out during unrelated play-dead states.
         renderShine(storm, pt, stack, buffer);
      }
   }

   private static void renderShine(WitherStormEntity storm, float pt, PoseStack stack, MultiBufferSource buffer) {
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
      int alpha = Mth.floor(baseAlpha * night * distanceLerp);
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
