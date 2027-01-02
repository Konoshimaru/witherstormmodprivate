package nonamecrackers2.witherstormmod.client;

import java.util.Comparator;
import java.util.stream.StreamSupport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import nonamecrackers2.witherstormmod.common.config.FormidibombClientConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

/** The Wither Storm's boss themes, chosen as in the original and crossfaded. */
@EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT)
public final class WitherStormMusic {
   private static final float FADE_STEP = 1.0F / 240.0F;
   private static Theme active;

   private WitherStormMusic() {
   }

   @SubscribeEvent
   public static void tick(ClientTickEvent.Post event) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.isPaused()) return;
      if (minecraft.level == null || minecraft.player == null) {
         if (active != null) active.halt();
         active = null;
         return;
      }
      WitherStormEntity storm = null;
      if (FormidibombClientConfig.PLAY_WITHER_STORM_THEME.get()) {
         storm = StreamSupport.stream(minecraft.level.entitiesForRendering().spliterator(), false)
            .filter(entity -> entity instanceof WitherStormEntity && !(entity instanceof WitherStormSegmentEntity))
            .map(WitherStormEntity.class::cast)
            .filter(WitherStormMusic::audible)
            .min(Comparator.comparingDouble((WitherStormEntity found) -> found.distanceToSqr(minecraft.player)))
            .orElse(null);
      }
      SoundEvent wanted = storm == null ? null : theme(storm);
      // The final fight's theme takes priority once the Command Block has been damaged.
      if (FormidibombClientConfig.PLAY_WITHER_STORM_THEME.get() && finalFight(minecraft)) {
         wanted = WitherStormModSoundEvents.WITHER_STORM_FINAL_BOSS_THEME.get();
      }
      // The old loop fades itself out while its replacement fades in.
      // Also restart a theme the sound engine dropped, for example after a resource reload.
      boolean dropped = active != null && ++active.age > 40 && !minecraft.getSoundManager().isActive(active)
         && minecraft.options.getSoundSourceVolume(SoundSource.MUSIC) > 0.0F
         && minecraft.options.getSoundSourceVolume(SoundSource.MASTER) > 0.0F;
      if (active != null && (active.sound != wanted || active.isStopped() || dropped)) {
         active.fading = true;
         active = null;
      }
      if (wanted != null && active == null) {
         active = new Theme(wanted);
         minecraft.getSoundManager().play(active);
      }
      // Vanilla background music must not play over the boss theme.
      if (active != null) minecraft.getMusicManager().stopPlaying();
   }

   private static boolean finalFight(Minecraft minecraft) {
      for (var entity : minecraft.level.entitiesForRendering()) {
         if (entity instanceof nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity block && block.isAlive()
               && block.getState() == nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity.State.BOSSFIGHT
               && block.getHealth() < block.getMaxHealth()) return true;
      }
      return false;
   }

   private static boolean audible(WitherStormEntity storm) {
      return storm.isAlive() && !storm.isNoAi() && !storm.isSilent() && !storm.isDeadOrPlayingDead();
   }

   private static SoundEvent theme(WitherStormEntity storm) {
      if (storm.playsRevivalTheme()) return WitherStormModSoundEvents.WITHER_STORM_REVIVAL_THEME.get();
      if (storm.getPhase() == 5 && storm.getRequirement(5) < storm.getConsumedEntities()) {
         return WitherStormModSoundEvents.WITHER_STORM_FORMIDIBOMB_THEME.get();
      }
      return storm.isBeingTornApart()
         ? WitherStormModSoundEvents.WITHER_STORM_BOWELS_EXPOSED_THEME.get()
         : WitherStormModSoundEvents.WITHER_STORM_BOSS_THEME.get();
   }

   private static final class Theme extends AbstractTickableSoundInstance {
      private final SoundEvent sound;
      private boolean fading;
      private int age;

      private Theme(SoundEvent sound) {
         super(sound, SoundSource.MUSIC, SoundInstance.createUnseededRandom());
         this.sound = sound;
         this.looping = true;
         this.delay = 0;
         this.relative = true;
         this.attenuation = SoundInstance.Attenuation.NONE;
         // Sounds started at zero volume are dropped by the engine.
         this.volume = FADE_STEP;
      }

      private void halt() {
         stop();
      }

      @Override
      public void tick() {
         if (Minecraft.getInstance().level == null) {
            stop();
         } else if (fading) {
            volume = Math.max(0.0F, volume - FADE_STEP);
            if (volume <= 0.0F) stop();
         } else {
            volume = Math.min(1.0F, volume + FADE_STEP);
         }
      }
   }
}
