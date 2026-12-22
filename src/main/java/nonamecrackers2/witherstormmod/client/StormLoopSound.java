package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

/** A looping sound that follows the storm and fades in and out with the listener's distance. */
public class StormLoopSound extends AbstractTickableSoundInstance {
   private final WitherStormEntity storm;
   private final double fadeInDistance;
   private final double fullVolumeStart;
   private final double fullVolumeEnd;
   private final double silentDistance;

   private StormLoopSound(SoundEvent sound, WitherStormEntity storm,
         double fadeInDistance, double fullVolumeStart, double fullVolumeEnd, double silentDistance) {
      super(sound, SoundSource.HOSTILE, SoundInstance.createUnseededRandom());
      this.storm = storm;
      this.fadeInDistance = fadeInDistance;
      this.fullVolumeStart = fullVolumeStart;
      this.fullVolumeEnd = fullVolumeEnd;
      this.silentDistance = silentDistance;
      this.looping = true;
      this.delay = 0;
      this.attenuation = SoundInstance.Attenuation.NONE;
      this.volume = 0.01F;
      this.x = storm.getX();
      this.y = storm.getY();
      this.z = storm.getZ();
   }

   public static void start(WitherStormEntity storm) {
      Minecraft mc = Minecraft.getInstance();
      // Crossfade the three distance layers instead of playing all of them at full volume nearby.
      mc.getSoundManager().play(new StormLoopSound(
         WitherStormModSoundEvents.WITHER_STORM_CLOSE_LOOP.get(), storm, 0.0, 0.0, 40.0, 160.0));
      mc.getSoundManager().play(new StormLoopSound(
         WitherStormModSoundEvents.WITHER_STORM_DISTANT_LOOP.get(), storm, 40.0, 160.0, 160.0, 400.0));
      mc.getSoundManager().play(new StormLoopSound(
         WitherStormModSoundEvents.WITHER_STORM_FAR_LOOP.get(), storm, 160.0, 400.0, 400.0, 900.0));
   }

   @Override
   public void tick() {
      if (storm.isRemoved()) {
         stop();
         return;
      }
      this.x = storm.getX();
      this.y = storm.getY();
      this.z = storm.getZ();
      Player player = Minecraft.getInstance().player;
      if (player == null) return;
      double distance = player.position().distanceTo(storm.position());
      double layerVolume;
      if (distance < fadeInDistance || distance >= silentDistance) {
         layerVolume = 0.0;
      } else if (distance < fullVolumeStart) {
         double fadeInLength = fullVolumeStart - fadeInDistance;
         layerVolume = fadeInLength <= 0.0 ? 1.0 : (distance - fadeInDistance) / fadeInLength;
      } else if (distance <= fullVolumeEnd) {
         layerVolume = 1.0;
      } else {
         double fadeOutLength = silentDistance - fullVolumeEnd;
         layerVolume = fadeOutLength <= 0.0 ? 0.0 : (silentDistance - distance) / fadeOutLength;
      }
      this.volume = (float) Mth.clamp(layerVolume, 0.0, 1.0) * 0.8F;
   }
}
