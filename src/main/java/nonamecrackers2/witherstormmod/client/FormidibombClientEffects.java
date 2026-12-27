package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import nonamecrackers2.witherstormmod.common.config.FormidibombClientConfig;
import nonamecrackers2.witherstormmod.common.entity.FormidibombEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

/** Camera shake, blinding flash, colour distortion and music for the Formidibomb, with the original values. */
@EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT)
public final class FormidibombClientEffects {
   private static float shakeTime, shakeLength, shakePower, xShake, yShake, xShakeO, yShakeO;
   private static int blind, fadeIn, fadeOut;
   private static float fade, fadeO;
   private static PostChain distortion;
   private static boolean distortionFailed;
   private static int width, height;
   private static Theme theme;

   private FormidibombClientEffects() {
   }

   public static void shake(float duration, float power) {
      if (!FormidibombClientConfig.CAMERA_SHAKE.get()) return;
      shakeTime = shakeLength = duration;
      shakePower = power;
   }

   public static void blast(double x, double y, double z) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player == null) return;
      mc.getSoundManager().play(SimpleSoundInstance.forUI((FormidibombClientConfig.EAR_RINGING.get()
         ? WitherStormModSoundEvents.FORMIDIBOMB_EXPLOSION : WitherStormModSoundEvents.FORMIDIBOMB_EXPLOSION_QUIET).get(), 1.0F, 1.0F));
      if (FormidibombClientConfig.CAMERA_SHAKE.get()) {
         shakeTime = shakeLength = 100.0F;
         shakePower = 7.5F;
      }
      if (FormidibombClientConfig.BLINDING.get() && mc.player.distanceToSqr(x, y, z) <= 250.0 * 250.0) {
         blind = 260;
         fadeIn = 40;
         fadeOut = 240;
      }
      if (theme != null) theme.end();
   }

   @SubscribeEvent
   public static void tick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null || mc.player == null) {
         shakeTime = 0;
         blind = fadeIn = fadeOut = 0;
         fade = fadeO = xShake = yShake = xShakeO = yShakeO = 0;
         theme = null;
         return;
      }
      if (mc.isPaused()) return;
      xShakeO = xShake;
      yShakeO = yShake;
      if (shakeTime > 0) {
         float power = mc.player.onGround() ? shakePower * (shakeTime / shakeLength) : 0.0F;
         xShake = power * (mc.player.getRandom().nextFloat() * 2.0F - 1.0F);
         yShake = power * (mc.player.getRandom().nextFloat() * 2.0F - 1.0F);
         shakeTime--;
      } else {
         xShake = yShake = 0;
      }
      fadeO = fade;
      if (fadeIn > 0) {
         fade += (1.0F - fade) / fadeIn;
         fadeIn--;
      } else if (blind > 0) {
         blind--;
      } else if (fadeOut > 0) {
         fade -= fade / fadeOut;
         fadeOut--;
      }
      tickTheme(mc);
   }

   /** The original theme plays while a phase 5 Storm is fully fed. */
   private static void tickTheme(Minecraft mc) {
      if (theme != null && !mc.getSoundManager().isActive(theme)) theme = null;
      if (theme != null) return;
      for (Entity entity : mc.level.entitiesForRendering()) {
         if (entity instanceof WitherStormEntity storm && storm.isFormidibombThemeReady()) {
            theme = new Theme(storm);
            mc.getSoundManager().play(theme);
            return;
         }
      }
   }

   public static float xShake(float pt) {
      return Mth.lerp(pt, xShakeO, xShake);
   }

   public static float yShake(float pt) {
      return Mth.lerp(pt, yShakeO, yShake);
   }

   public static float blindness(float pt) {
      return FormidibombClientConfig.BLINDING.get() ? Mth.lerp(pt, fadeO, fade) : 0.0F;
   }

   /** Red and blue split further apart toward the screen edges as the fuse runs down. */
   public static void renderDistortion(float pt) {
      Minecraft mc = Minecraft.getInstance();
      if (!FormidibombClientConfig.CHROMATIC_ABERRATION.get() || mc.level == null || distortionFailed) return;
      float most = 0.0F;
      for (Entity entity : mc.level.entitiesForRendering()) {
         if (entity instanceof FormidibombEntity bomb && bomb.getStartFuse() > 0) {
            most = Math.max(most, (bomb.getStartFuse() - bomb.getFuse()) / (float) bomb.getStartFuse());
         }
      }
      if (most <= 0.0F) return;
      try {
         if (distortion == null) {
            distortion = new PostChain(mc.getTextureManager(), mc.getResourceManager(), mc.getMainRenderTarget(),
               ResourceLocation.fromNamespaceAndPath("witherstormmod", "shaders/post/aberration.json"));
            width = height = 0;
         }
         if (width != mc.getWindow().getWidth() || height != mc.getWindow().getHeight()) {
            width = mc.getWindow().getWidth();
            height = mc.getWindow().getHeight();
            distortion.resize(width, height);
         }
         distortion.setUniform("Multiplier", most * 0.1F);
         distortion.process(pt);
         mc.getMainRenderTarget().bindWrite(false);
      } catch (Exception e) {
         distortionFailed = true;
         com.mojang.logging.LogUtils.getLogger().warn("Failed to load the Formidibomb distortion shader", e);
      }
   }

   private static final class Theme extends AbstractTickableSoundInstance {
      private final WitherStormEntity storm;

      private Theme(WitherStormEntity storm) {
         super(WitherStormModSoundEvents.WITHER_STORM_FORMIDIBOMB_THEME.get(), SoundSource.RECORDS, SoundInstance.createUnseededRandom());
         this.storm = storm;
         this.looping = true;
         this.relative = true;
         this.attenuation = SoundInstance.Attenuation.NONE;
      }

      private void end() {
         stop();
      }

      @Override
      public void tick() {
         if (storm.isRemoved() || !storm.isFormidibombThemeReady()) stop();
      }
   }
}
