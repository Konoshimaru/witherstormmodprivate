package nonamecrackers2.witherstormmod.common;

import java.util.Comparator;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.item.AmuletItem;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;

/**
 * Applies a held, bound Amulet to the Storm's long-range destination. The
 * short-range head targets and all attack behaviour remain independent.
 */
@EventBusSubscriber(modid = "witherstormmod")
public final class AmuletEvents {
   private static final double TYPE_TRACKING_RANGE = 256.0D;

   private AmuletEvents() {
   }

   @SubscribeEvent
   public static void updateStormTarget(EntityTickEvent.Post event) {
      if (!(event.getEntity() instanceof WitherStormEntity storm)
            || !(storm.level() instanceof ServerLevel level)
            || storm.tickCount % 20 != 0) {
         return;
      }

      ServerPlayer selectedPlayer = level.players().stream()
         .filter(player -> hasBoundAmulet(player.getMainHandItem())
            || hasBoundAmulet(player.getOffhandItem()))
         .min(Comparator.comparingDouble(storm::distanceToSqr))
         .orElse(null);
      if (selectedPlayer == null) {
         return;
      }

      ItemStack stack = hasBoundAmulet(selectedPlayer.getMainHandItem())
         ? selectedPlayer.getMainHandItem() : selectedPlayer.getOffhandItem();
      CompoundTag binding = AmuletItem.getBinding(stack);

      if (binding.hasUUID("TargetUUID")) {
         UUID target = binding.getUUID("TargetUUID");
         storm.setUltimateTargetOverride(target);
         return;
      }

      String targetType = binding.getString("TargetType");
      if (targetType.isEmpty()) {
         return;
      }

      AABB searchBounds = storm.getBoundingBox().inflate(TYPE_TRACKING_RANGE);
      LivingEntity target = level.getEntitiesOfClass(LivingEntity.class, searchBounds,
            candidate -> candidate != storm && candidate.isAlive()
               && BuiltInRegistries.ENTITY_TYPE.getKey(candidate.getType()).toString().equals(targetType))
         .stream()
         .min(Comparator.comparingDouble(storm::distanceToSqr))
         .orElse(null);
      if (target != null) {
         storm.setUltimateTargetOverride(target.getUUID());
      }
   }

   private static boolean hasBoundAmulet(ItemStack stack) {
      return stack.is(WitherStormModItems.AMULET.get()) && AmuletItem.isBound(stack);
   }
}
