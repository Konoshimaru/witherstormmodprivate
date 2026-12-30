package nonamecrackers2.witherstormmod.common;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.util.ClusterBuilderHelper;

@EventBusSubscriber(modid = "witherstormmod")
public final class PhlegmGravestoneEvents {
   private static final Map<UUID, PendingCluster> PENDING_EXPERIENCE = new HashMap<>();

   private PhlegmGravestoneEvents() {
   }

   @SubscribeEvent
   public static void onLivingDrops(LivingDropsEvent event) {
      LivingEntity victim = event.getEntity();
      Level level = victim.level();
      if (level.isClientSide || !(event.getSource().getEntity() instanceof WitherStormEntity storm)
            || !storm.isAlive()) {
         return;
      }
      if (!(victim instanceof Player) && !WitherStormModConfig.PRESERVE_DROPS_FOR_ALL_MOBS.get()) {
         return;
      }

      PENDING_EXPERIENCE.entrySet().removeIf(entry ->
         entry.getValue().cluster().isRemoved()
            || entry.getValue().level().getGameTime() - entry.getValue().createdAt() > 200L
      );

      List<ItemStack> drops = new ArrayList<>();
      for (ItemEntity item : event.getDrops()) {
         if (item != null && item.isAlive() && !item.getItem().isEmpty()) {
            drops.add(item.getItem().copy());
         }
      }
      if (drops.isEmpty()) {
         return;
      }

      Vec3 spawnPosition = findClosestHeadOrVictim(storm, victim);
      BlockClusterEntity cluster = ClusterBuilderHelper.buildPhlegmClusterWithItems(
         level, victim.getRandom(), drops, victim.getDisplayName(), 0
      );
      if (cluster == null || cluster.getBlockCount() == 0) {
         return;
      }

      cluster.setPos(spawnPosition.x, spawnPosition.y, spawnPosition.z);
      cluster.setDeltaMovement(
         victim.getRandom().nextGaussian() * 0.3D,
         0.0D,
         victim.getRandom().nextGaussian() * 0.3D
      );
      cluster.setRotationDelta(
         victim.getRandom().nextInt(20) * 0.3F / 2.0F,
         victim.getRandom().nextInt(20) * 0.3F / 2.0F
      );
      cluster.setSink(1);
      cluster.setAntiStacking(true);
      if (level.addFreshEntity(cluster)) {
         event.getDrops().clear();
         PENDING_EXPERIENCE.put(victim.getUUID(), new PendingCluster(cluster, level, level.getGameTime()));
      }
   }

   @SubscribeEvent
   public static void onExperienceDrop(LivingExperienceDropEvent event) {
      PendingCluster pending = PENDING_EXPERIENCE.remove(event.getEntity().getUUID());
      if (pending == null || pending.level() != event.getEntity().level()
            || pending.cluster().isRemoved() || event.getDroppedExperience() <= 0) {
         return;
      }

      pending.cluster().addStoredExperience(event.getDroppedExperience());
      event.setDroppedExperience(0);
   }

   private static Vec3 findClosestHeadOrVictim(WitherStormEntity storm, LivingEntity victim) {
      Vec3 victimPosition = victim.getEyePosition();
      Vec3 closest = null;
      double closestDistance = 30.0D * 30.0D;
      for (int head = 0; head < 3; head++) {
         Vec3 position = storm.getHeadPos(head);
         double distance = position.distanceToSqr(victimPosition);
         if (distance < closestDistance) {
            closestDistance = distance;
            closest = position;
         }
      }
      return closest != null ? closest : victimPosition;
   }

   private record PendingCluster(BlockClusterEntity cluster, Level level, long createdAt) {
   }
}
