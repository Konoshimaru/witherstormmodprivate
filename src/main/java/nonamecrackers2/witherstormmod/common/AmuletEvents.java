package nonamecrackers2.witherstormmod.common;

import java.util.Comparator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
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

      // The selected colour decides what the Storm is drawn towards.
      String slot = AmuletItem.TRACKING[Math.max(1, Math.min(4, binding.getInt(AmuletItem.SELECTED_INDEX)))];
      Entity target = null;
      if (binding.getBoolean("TrackEntityTypes") && !binding.getString(slot + "Type").isEmpty()) {
         String type = binding.getString(slot + "Type");
         target = level.getEntities(selectedPlayer,
               selectedPlayer.getBoundingBox().inflate(500.0D),
               candidate -> BuiltInRegistries.ENTITY_TYPE.getKey(candidate.getType()).toString().equals(type))
            .stream()
            .min(Comparator.comparingDouble(selectedPlayer::distanceToSqr))
            .orElse(null);
      } else if (binding.hasUUID(slot)) {
         target = level.getEntity(binding.getUUID(slot));
      }
      if (target != null && target.isAlive()) storm.setUltimateTargetOverride(target.getUUID());
   }

   private static boolean hasBoundAmulet(ItemStack stack) {
      return stack.is(WitherStormModItems.AMULET.get()) && AmuletItem.isBound(stack);
   }
}
