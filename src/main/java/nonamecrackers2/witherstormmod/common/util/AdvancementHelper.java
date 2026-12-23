package nonamecrackers2.witherstormmod.common.util;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;

/** Safe achievement awards for the non-Storm systems ported in this branch. */
public final class AdvancementHelper {
   private AdvancementHelper() {
   }

   public static void award(ServerPlayer player, String advancementPath, String criterion) {
      if (player.getServer() == null) {
         return;
      }

      ResourceLocation id = ResourceLocation.fromNamespaceAndPath("witherstormmod", advancementPath);
      AdvancementHolder advancement = player.getServer().getAdvancements().get(id);
      if (advancement != null) {
         player.getAdvancements().award(advancement, criterion);
      }
   }

   public static void awardNearby(ServerLevel level, BlockPos center, double radius,
         String advancementPath, String criterion) {
      double radiusSqr = radius * radius;
      var centerPosition = center.getCenter();
      for (ServerPlayer player : level.players()) {
         if (player.distanceToSqr(centerPosition) <= radiusSqr) {
            award(player, advancementPath, criterion);
         }
      }
   }
}
