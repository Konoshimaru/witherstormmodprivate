package nonamecrackers2.witherstormmod.client;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.StreamSupport;

import java.util.Comparator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import nonamecrackers2.witherstormmod.common.config.FormidibombClientConfig;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

/** Client-side, non-combat music loop for the Withered Symbiont. */
@EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT)
public final class WitheredSymbiontMusic {
   private static final double PLAY_RANGE = 45.0D;
   private static final double PLAY_RANGE_SQUARED = PLAY_RANGE * PLAY_RANGE;
   private static final float FADE_STEP = 1.0F / 120.0F;
   private static MusicLoop active;
   private static final List<MusicLoop> fadingLoops = new ArrayList<>();

   private WitheredSymbiontMusic() {
   }

   @SubscribeEvent
   public static void tick(ClientTickEvent.Post event) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.isPaused()) {
         return;
      }

      WitheredSymbiontEntity candidate = null;
      if (minecraft.level != null && minecraft.player != null
            && FormidibombClientConfig.PLAY_SYMBIONT_THEME.get()) {
         candidate = StreamSupport.stream(minecraft.level.entitiesForRendering().spliterator(), false)
            .filter(WitheredSymbiontEntity.class::isInstance)
            .map(WitheredSymbiontEntity.class::cast)
            .filter(WitheredSymbiontEntity::isAlive)
            .filter(entity -> minecraft.player.distanceToSqr(entity) <= PLAY_RANGE_SQUARED)
            .min(Comparator.comparingDouble(entity -> minecraft.player.distanceToSqr(entity)))
            .orElse(null);
      }

      // A world transition must not leave a music instance attached to the
      // previous client level. Normal target/config changes use a short fade.
      if (minecraft.level == null || minecraft.player == null) {
         if (active != null) {
            active.stopImmediately();
            active = null;
         }
         for (MusicLoop loop : fadingLoops) {
            loop.stopImmediately();
         }
         fadingLoops.clear();
         return;
      }

      if (active != null && (candidate != active.entity
            || active.intense != candidate.shouldIncreaseDifficulty()
            || active.isFadingOut() || active.isFinished())) {
         active.fadeOut();
         fadingLoops.add(active);
         active = null;
      }

      // Start the replacement immediately while the previous theme fades out.
      // This preserves the reference's overlapping theme transition rather than
      // introducing a silent gap between normal and intense tracks.
      if (candidate != null && active == null) {
         active = new MusicLoop(candidate);
         minecraft.getSoundManager().play(active);
      }

      fadingLoops.removeIf(MusicLoop::isFinished);
   }

   private static final class MusicLoop extends AbstractTickableSoundInstance {
      private final WitheredSymbiontEntity entity;
      private boolean fadingOut;
      private boolean finished;
      private final boolean intense;

      private MusicLoop(WitheredSymbiontEntity entity) {
         super(entity.shouldIncreaseDifficulty() ? WitherStormModSoundEvents.WITHERED_SYMBIONT_INTENSE_THEME.get()
               : WitherStormModSoundEvents.WITHERED_SYMBIONT_THEME.get(),
            SoundSource.MUSIC, SoundInstance.createUnseededRandom());
         this.entity = entity;
         this.intense = entity.shouldIncreaseDifficulty();
         this.looping = true;
         this.delay = 0;
         this.attenuation = SoundInstance.Attenuation.NONE;
         this.volume = 0.0F;
      }

      private void fadeOut() {
         this.fadingOut = true;
      }

      private boolean isFadingOut() {
         return this.fadingOut;
      }

      private boolean isFinished() {
         return this.finished;
      }

      private void stopImmediately() {
         this.finished = true;
         this.volume = 0.0F;
         this.stop();
      }

      @Override
      public void tick() {
         Minecraft minecraft = Minecraft.getInstance();
         if (!this.fadingOut && (this.entity.isRemoved() || !this.entity.isAlive()
               || minecraft.player == null
               || minecraft.player.distanceToSqr(this.entity) > PLAY_RANGE_SQUARED)) {
            this.fadingOut = true;
         }

         if (this.fadingOut) {
            this.volume = Math.max(0.0F, this.volume - FADE_STEP);
            if (this.volume <= 0.0F) {
               this.finished = true;
               this.stop();
            }
         } else {
            this.volume = Math.min(1.0F, this.volume + FADE_STEP);
         }
      }
   }
}
