package nonamecrackers2.witherstormmod.client;

import java.util.Comparator;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;

/** Selects the highest-priority nearby Symbiont and manages its client-only music loop. */
@EventBusSubscriber(modid = "witherstormmod", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class WitheredSymbiontMusicEvents {
   private static WitheredSymbiontBossThemeSound activeTheme;

   private WitheredSymbiontMusicEvents() {
   }

   @SubscribeEvent
   public static void onClientTick(ClientTickEvent.Post event) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level == null || minecraft.player == null
            || minecraft.options.getSoundSourceVolume(SoundSource.MUSIC) <= 0.0F) {
         fadeOutCurrent();
         return;
      }

      WitheredSymbiontEntity candidate = minecraft.level.getEntitiesOfClass(
            WitheredSymbiontEntity.class,
            minecraft.player.getBoundingBox().inflate(45.0D),
            entity -> entity.shouldPlayBossTheme()
               && entity.distanceToSqr(minecraft.player)
                  < entity.getBossThemeDistance() * entity.getBossThemeDistance())
         .stream()
         .max(Comparator.comparingInt(WitheredSymbiontEntity::getBossThemePriority)
            .thenComparingDouble(entity -> -entity.distanceToSqr(minecraft.player)))
         .orElse(null);

      SoundEvent candidateTheme = candidate == null ? null : candidate.getBossTheme();
      if (activeTheme != null
            && (!minecraft.getSoundManager().isActive(activeTheme)
               || !activeTheme.matches(candidate, candidateTheme))) {
         fadeOutCurrent();
      }

      if (activeTheme == null && candidate != null && candidateTheme != null) {
         activeTheme = new WitheredSymbiontBossThemeSound(candidate, candidateTheme);
         minecraft.getSoundManager().play(activeTheme);
      }
   }

   private static void fadeOutCurrent() {
      if (activeTheme != null) {
         activeTheme.fadeOut();
         activeTheme = null;
      }
   }
}
