package nonamecrackers2.witherstormmod.common;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModTriggers;

/**
 * Original MixinLivingEntity totem hook: an invulnerable Storm that would die
 * before phase 4 jumps to phase 4 at full health instead.
 */
@EventBusSubscriber(modid = "witherstormmod")
public final class StormDeathProtectionEvents {
   private StormDeathProtectionEvents() {
   }

   @SubscribeEvent
   public static void onDeath(LivingDeathEvent event) {
      if (!(event.getEntity() instanceof WitherStormEntity storm) || storm.level().isClientSide
            || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
            || !storm.isCompletelyInvulnerable() || storm.getPhase() >= 4) return;
      event.setCanceled(true);
      storm.evolveToPhase(4);
      storm.setHealth(storm.getMaxHealth());
      if (event.getSource().getEntity() instanceof ServerPlayer player) {
         WitherStormModTriggers.NEARLY_KILL_WITHER_STORM.get().trigger(player);
      }
   }
}
