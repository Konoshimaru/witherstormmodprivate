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
   private static final Map<SpellKey, Loop> SPELLS = new HashMap<>();
   private static final Map<WitheredSymbiontEntity, Loop> HEARTBEATS = new HashMap<>();

   private WitheredSymbiontSpellLoop() { }

   @SubscribeEvent
   public static void onClientTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      SPELLS.entrySet().removeIf(entry -> entry.getValue().isStopped()
         || !mc.getSoundManager().isActive(entry.getValue()));
      HEARTBEATS.values().removeIf(loop -> loop.isStopped() || !mc.getSoundManager().isActive(loop));
      if (mc.level == null) return;

      for (var entity : mc.level.entitiesForRendering()) {
         if (!(entity instanceof WitheredSymbiontEntity symbiont) || !symbiont.isAlive()) continue;
         SpellType spell = symbiont.getSpell();
         SpellKey key = new SpellKey(symbiont, spell);
         if (!SPELLS.containsKey(key) && symbiont.getSyncedCastingTicks() > 0 && spell.spellLoop().isPresent()) {
            Loop loop = new Loop(symbiont, spell.spellLoop().get().get(), 1.0F,
               () -> symbiont.getSpell() == spell && symbiont.getSyncedCastingTicks() > 0);
            SPELLS.put(key, loop);
            mc.getSoundManager().play(loop);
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

   private record SpellKey(WitheredSymbiontEntity entity, SpellType spell) { }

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
         this.x = entity.getX();
         this.y = entity.getY();
         this.z = entity.getZ();
      }

      @Override
      public boolean canStartSilent() { return true; }

      @Override
      public void tick() {
         this.x = this.entity.getX();
         this.y = this.entity.getY();
         this.z = this.entity.getZ();
         if (this.entity.isRemoved() || !this.entity.isAlive() || !this.keepPlaying.getAsBoolean())
            this.stopping = true;
         this.fade = this.stopping ? this.fade - 1 : Math.min(FADE, this.fade + 1);
         if (this.stopping && this.fade <= 0) {
            this.stop();
            return;
         }
         this.volume = this.maximum * this.fade / FADE;
      }
   }
}
