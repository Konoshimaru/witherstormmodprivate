package nonamecrackers2.witherstormmod.client;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

@EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT)
public final class WitheredSymbiontSpellLoop {
   private static final Map<WitheredSymbiontEntity, Loop> SPELLS = new HashMap<>();
   private static final Map<WitheredSymbiontEntity, Loop> HEARTBEATS = new HashMap<>();
   private WitheredSymbiontSpellLoop() { }

   @SubscribeEvent
   public static void onClientTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      SPELLS.values().removeIf(loop -> loop.isStopped() || !mc.getSoundManager().isActive(loop));
      HEARTBEATS.values().removeIf(loop -> loop.isStopped() || !mc.getSoundManager().isActive(loop));
      if (mc.level == null) return;
      for (var entity : mc.level.entitiesForRendering()) {
         if (!(entity instanceof WitheredSymbiontEntity symbiont) || !symbiont.isAlive()) continue;
         SpellType spell = symbiont.getSpell();
         if (!SPELLS.containsKey(symbiont) && symbiont.getSyncedCastingTicks() > 0 && spell.spellLoop().isPresent()) {
            start(mc, SPELLS, symbiont, new Loop(symbiont, spell.spellLoop().get().get(), 1.0F,
               () -> symbiont.getSpell() == spell && symbiont.getSyncedCastingTicks() > 0));
         }
         if (!HEARTBEATS.containsKey(symbiont) && symbiont.isVulnerable()) {
            start(mc, HEARTBEATS, symbiont, new Loop(symbiont,
               WitherStormModSoundEvents.WITHERED_SYMBIONT_HEART_BEAT.get(), 7.0F, symbiont::isVulnerable));
         }
      }
   }

   private static void start(Minecraft mc, Map<WitheredSymbiontEntity, Loop> loops,
         WitheredSymbiontEntity entity, Loop loop) {
      loops.put(entity, loop);
      mc.getSoundManager().play(loop);
   }

   private static final class Loop extends AbstractTickableSoundInstance {
      private static final int FADE = 20;
      private final WitheredSymbiontEntity entity;
      private final BooleanSupplier keepPlaying;
      private final float maximum;
      private int fade;
      private boolean stopping;
      private Loop(WitheredSymbiontEntity entity, SoundEvent sound, float maximum, BooleanSupplier keepPlaying) {
         super(sound, SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
         this.entity = entity;
         this.maximum = maximum;
         this.keepPlaying = keepPlaying;
         this.looping = true;
         this.volume = 0.0F;
         this.x = entity.getX(); this.y = entity.getY(); this.z = entity.getZ();
      }
      @Override public boolean canStartSilent() { return true; }
      @Override public void tick() {
         x = entity.getX(); y = entity.getY(); z = entity.getZ();
         if (entity.isRemoved() || !entity.isAlive() || !keepPlaying.getAsBoolean()) stopping = true;
         fade = stopping ? fade - 1 : Math.min(FADE, fade + 1);
         if (stopping && fade <= 0) { stop(); return; }
         volume = maximum * fade / FADE;
      }
   }
}
