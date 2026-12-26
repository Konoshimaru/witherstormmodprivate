package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import nonamecrackers2.witherstormmod.common.config.FormidibombClientConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;

/**
 * Passive, client-only version of the original Wither Storm sky-fog ambience.
 * This only tints the fog color; it does not affect the world, entities or AI.
 */
@EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT)
public final class WitherStormSkyFogEffects {
   private static final int COLOR_TRANSITION_TICKS = 40;
   private static final double FULL_EFFECT_DISTANCE = 200.0D;
   private static final double DISTANCE_FADE_RANGE = 200.0D;

   private static float alpha = 1.0F;
   private static float alphaO = 1.0F;
   private static int colorTransitionTime;
   private static BowelsFogColorManager.StormFogColors currentColors =
      BowelsFogColorManager.getStormFogColors(0);
   private static BowelsFogColorManager.StormFogColors previousColors = currentColors;

   private WitherStormSkyFogEffects() {
   }

   @SubscribeEvent
   public static void tick(ClientTickEvent.Post event) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.isPaused()) {
         return;
      }

      alphaO = alpha;
      if (!FormidibombClientConfig.RENDER_SKY_AMBIENCE.get()
            || minecraft.level == null || minecraft.player == null
            || minecraft.gameRenderer == null
            || !minecraft.gameRenderer.getMainCamera().isInitialized()) {
         alpha += (1.0F - alpha) / 100.0F;
         if (colorTransitionTime > 0) {
            colorTransitionTime--;
         }
         return;
      }

      ClientLevel level = minecraft.level;
      WitherStormEntity nearestStrongest = null;
      for (net.minecraft.world.entity.Entity entity : level.entitiesForRendering()) {
         if (!(entity instanceof WitherStormEntity storm)
               || entity instanceof WitherStormSegmentEntity
               || storm.getType() != WitherStormModEntityTypes.WITHER_STORM.get()
               || !storm.isAlive() || storm.isDeadOrPlayingDead()) {
            continue;
         }

         if (nearestStrongest == null
               || storm.getConsumedEntities() > nearestStrongest.getConsumedEntities()) {
            nearestStrongest = storm;
         }
      }

      if (nearestStrongest == null) {
         alpha += (1.0F - alpha) / 100.0F;
         if (colorTransitionTime > 0) {
            colorTransitionTime--;
         }
         return;
      }

      Vec3 cameraPosition = minecraft.gameRenderer.getMainCamera().getPosition();
      double distance = cameraPosition.distanceTo(nearestStrongest.position());
      float distanceFade = Mth.clamp(
         (float)((distance - FULL_EFFECT_DISTANCE) / DISTANCE_FADE_RANGE), 0.0F, 1.0F);

      float targetAlpha;
      int phase = nearestStrongest.getPhase();
      if (phase < 5) {
         targetAlpha = 1.0F;
      } else if (phase == 5) {
         float remainingPhase = 1.0F - nearestStrongest.getPhaseProgressPercent() / 100.0F;
         targetAlpha = Math.min(distanceFade + Mth.clamp(remainingPhase, 0.15F, 1.0F), 1.0F);
      } else {
         targetAlpha = Math.min(distanceFade + 0.15F, 1.0F);
      }

      alpha += (targetAlpha - alpha) / 25.0F;

      BowelsFogColorManager.StormFogColors nextColors =
         BowelsFogColorManager.getStormFogColors(phase);
      if (!nextColors.equals(currentColors)) {
         previousColors = currentColors;
         currentColors = nextColors;
         colorTransitionTime = COLOR_TRANSITION_TICKS;
      }

      if (colorTransitionTime > 0) {
         colorTransitionTime--;
      }
   }

   @SubscribeEvent
   public static void computeFogColor(ViewportEvent.ComputeFogColor event) {
      if (!FormidibombClientConfig.RENDER_SKY_AMBIENCE.get()) {
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      ClientLevel level = minecraft.level;
      if (level == null || minecraft.player == null) {
         return;
      }

      float partialTick = (float)event.getPartialTick();
      float transition = colorTransitionTime <= 0
         ? 1.0F
         : 1.0F - Mth.clamp(
            (colorTransitionTime - partialTick) / (float)COLOR_TRANSITION_TICKS, 0.0F, 1.0F);

      float sunAngle = level.getSunAngle(partialTick);
      float sunBrightness = Mth.sin(sunAngle) * 2.0F + 0.5F;
      float nightLerp = 1.0F - Mth.clamp(sunBrightness + 0.5F, 0.0F, 1.0F);

      Vec3 previousColor = colorAtTime(previousColors, nightLerp);
      Vec3 currentColor = colorAtTime(currentColors, nightLerp);
      Vec3 stormColor = previousColor.lerp(currentColor, transition);

      float blend = Mth.clamp(
         Mth.lerp(partialTick, alphaO, alpha), 0.0F, 1.0F);
      // Alpha 1 keeps the original environment color; alpha 0 fully applies
      // the resource-pack Storm fog color.
      event.setRed(Mth.lerp(blend, (float)stormColor.x, event.getRed()));
      event.setGreen(Mth.lerp(blend, (float)stormColor.y, event.getGreen()));
      event.setBlue(Mth.lerp(blend, (float)stormColor.z, event.getBlue()));
   }

   private static Vec3 colorAtTime(BowelsFogColorManager.StormFogColors colors, float nightLerp) {
      return colors.night() == null
         ? colors.day()
         : colors.day().lerp(colors.night(), nightLerp);
   }
}
