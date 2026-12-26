package nonamecrackers2.witherstormmod.client;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

/** Loops the tremble for as long as a Storm is falling. */
@EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT)
public final class PlayDeadSounds {
   private static final Set<Integer> PLAYING = new HashSet<>();

   private PlayDeadSounds() {
   }

   @SubscribeEvent
   public static void tick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null) {
         PLAYING.clear();
         return;
      }
      for (var entity : mc.level.entitiesForRendering()) {
         if (entity instanceof nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity symbiont
               && isPulling(symbiont) && PLAYING.add(symbiont.getId())) {
            mc.getSoundManager().play(new PullLoop(symbiont));
         }
         if (entity instanceof WitherStormEntity storm && storm.getPlayDeadState() == WitherStormEntity.PlayDead.FALLING
               && PLAYING.add(storm.getId())) {
            mc.getSoundManager().play(new Tremble(storm));
         }
      }
   }

   private static boolean isPulling(nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity symbiont) {
      return symbiont.getSyncedCastingTicks() > 0
         && symbiont.getSpell() == nonamecrackers2.witherstormmod.common.init.WitherStormModSymbiontSpellTypes.PULL;
   }

   private static class PullLoop extends AbstractTickableSoundInstance {
      private final nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity symbiont;

      private PullLoop(nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity symbiont) {
         super(WitherStormModSoundEvents.WITHERED_SYMBIONT_PULL.get(), SoundSource.HOSTILE, SoundInstance.createUnseededRandom());
         this.symbiont = symbiont;
         this.looping = true;
         this.volume = 4.0F;
         tick();
      }

      @Override
      public void tick() {
         if (symbiont.isRemoved() || !isPulling(symbiont)) {
            PLAYING.remove(symbiont.getId());
            stop();
            return;
         }
         x = symbiont.getX();
         y = symbiont.getY();
         z = symbiont.getZ();
      }
   }

   private static class Tremble extends AbstractTickableSoundInstance {
      private final WitherStormEntity storm;

      private Tremble(WitherStormEntity storm) {
         super(WitherStormModSoundEvents.WITHER_STORM_TREMBLE.get(), SoundSource.HOSTILE, SoundInstance.createUnseededRandom());
         this.storm = storm;
         this.looping = true;
         this.attenuation = SoundInstance.Attenuation.NONE;
         tick();
      }

      @Override
      public void tick() {
         var player = Minecraft.getInstance().player;
         if (player == null || storm.isRemoved() || storm.getPlayDeadState() != WitherStormEntity.PlayDead.FALLING) {
            PLAYING.remove(storm.getId());
            stop();
            return;
         }
         x = storm.getX();
         y = storm.getY();
         z = storm.getZ();
         volume = Mth.clamp(1.0F - (player.distanceTo(storm) - 80.0F) / 240.0F, 0.01F, 1.0F);
      }
   }
}
