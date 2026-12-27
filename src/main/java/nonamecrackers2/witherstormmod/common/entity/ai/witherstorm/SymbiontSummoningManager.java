package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.EventHooks;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.entity.FormidibombEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.item.FormidibombItem;
import nonamecrackers2.witherstormmod.common.world.BowelsFight;

/** Ported from the original 4.2.1 SymbiontSummoningManager. */
public final class SymbiontSummoningManager {
   private static final TagKey<Item> COMMAND_BLOCK_TOOLS = TagKey.create(Registries.ITEM,
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "command_block_tools"));

   private final WitherStormEntity storm;
   private int delay;

   public SymbiontSummoningManager(WitherStormEntity storm) {
      this.storm = storm;
   }

   public int getSummoningDelay() { return delay; }
   public void setSummoningDelay(int value) { delay = value; }
+   public void tick() {
      if (delay > 0) delay--;
      if (!(storm.level() instanceof ServerLevel level) || !WitherStormModConfig.CAN_SUMMON_SYMBIONT.get()) return;
      if (storm.tickCount % (WitherStormModConfig.SYMBIONT_CHECK_SECONDS.get() * 20) != 0 || !canSummon(level)) return;
      level.players().stream()
         .filter(player -> storm.getSearchBox().contains(player.position()) && isApplicable(player))
         .min(java.util.Comparator.comparingDouble(player -> player.distanceToSqr(storm)))
         .ifPresent(player -> summon(level, player));
   }

   private boolean canSummon(ServerLevel level) {
      if (delay > 0 || storm.isDeadOrPlayingDead() || !storm.isAlive() || storm.isAttractingFormidibomb()
            || storm.hasRecentlyBeenRevived() || storm.getPhase() < 5
            || storm.getConsumedEntities() < WitherStormEntity.getConsumptionAmountForPhase(5)) return false;
      AABB box = storm.getSearchBox().inflate(50.0D);
      if (!level.getEntitiesOfClass(WitheredSymbiontEntity.class, box, WitheredSymbiontEntity::isAlive).isEmpty()) return false;
      if (!level.getEntitiesOfClass(FormidibombEntity.class, box, bomb -> bomb.isAlive() && bomb.getStartFuse() > 0).isEmpty()) {
         return false;
      }
      ServerLevel bowels = level.getServer().getLevel(BowelsFight.BOWELS);
      if (bowels != null && storm.getCommandBlockId() != null
            && bowels.getEntity(storm.getCommandBlockId()) instanceof CommandBlockEntity block) {
         if (block.getHealth() < block.getMaxHealth()) return false;
         if (bowels.players().stream().anyMatch(player -> player.distanceToSqr(block) <= 2500.0D)) return false;
      }
      return true;
   }

   private boolean isApplicable(Player player) {
      if (player.isSpectator() || player.isCreative() || !player.isAlive()) return false;
      if (player.position().subtract(storm.position()).horizontalDistance()
            > storm.getAttributeValue(Attributes.FOLLOW_RANGE)) return false;
      for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
         ItemStack stack = player.getInventory().getItem(slot);
         if (stack.is(WitherStormModItems.COMMAND_BLOCK_BOOK.get())) return false;
         if (stack.getItem() instanceof FormidibombItem) {
            if (FormidibombItem.getStartFuse(stack) > 0) return false;
         } else if (storm.getPhase() > 5 && stack.is(COMMAND_BLOCK_TOOLS)) {
            return false;
         }
      }
      return !SymbiontPlayerData.hasKilledRecently(player) && !SymbiontPlayerData.isOnCooldown(player, storm);
   }

   /** Appears on high ground about 30 blocks from the Storm, towards the player. */
   private void summon(ServerLevel level, Player player) {
      // Same angle arithmetic as the original.
      float angle = -(float) Math.atan2(player.getX() - storm.getX(), player.getZ() - storm.getZ());
      float centreX = Mth.cos(angle) * 30.0F + (float) storm.getX();
      float centreZ = Mth.sin(angle) * 30.0F + (float) storm.getZ();
      var type = WitherStormModEntityTypes.WITHERED_SYMBIONT.get();
      for (int attempt = 0; attempt < 10; attempt++) {
         int baseX = Mth.floor(centreX) + (int) (10.0D * storm.getRandom().nextGaussian()) + 5;
         int baseZ = Mth.floor(centreZ) + (int) (10.0D * storm.getRandom().nextGaussian()) + 5;
         BlockPos highest = null;
         for (int x = baseX - 5; x <= baseX + 5; x++) {
            for (int z = baseZ - 5; z <= baseZ + 5; z++) {
               int height = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
               if (highest == null || height > highest.getY()) highest = new BlockPos(x, height, z);
            }
         }
         var state = level.getBlockState(highest);
         if (!state.isFaceSturdy(level, highest, Direction.UP) || !state.isValidSpawn(level, highest, type)) continue;
         var shape = state.getCollisionShape(level, highest);
         if (shape.isEmpty()) continue;
         double y = highest.getY() + shape.max(Direction.Axis.Y);
         if (!SpawnPlacementTypes.ON_GROUND.isSpawnPositionOk(level,
               BlockPos.containing(highest.getX() + 0.5D, y, highest.getZ() + 0.5D), type)) continue;
         WitheredSymbiontEntity symbiont = type.create(level);
         if (symbiont == null) return;
         symbiont.setPos(highest.getX() + 0.5D, y, highest.getZ() + 0.5D);
         double dx = player.getX() - symbiont.getX();
         double dy = player.getEyeY() - symbiont.getEyeY();
         double dz = player.getZ() - symbiont.getZ();
         float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
         symbiont.setYRot(yaw);
         symbiont.setYBodyRot(yaw);
         symbiont.setXRot((float) -(Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * Mth.RAD_TO_DEG));
         symbiont.setOwner(storm);
         EventHooks.finalizeMobSpawn(symbiont, level, level.getCurrentDifficultyAt(highest), MobSpawnType.TRIGGERED, null);
         level.addFreshEntity(symbiont);
         for (ServerPlayer nearby : level.players()) {
            if (storm.getSearchBox().contains(nearby.position())) {
               net.minecraft.advancements.CriteriaTriggers.SUMMONED_ENTITY.trigger(nearby, symbiont);
            }
         }
         symbiont.spawnAnim();
         level.sendParticles(WitherStormModParticleTypes.COMMAND_BLOCK.get(), symbiont.getX(), symbiont.getEyeY(),
            symbiont.getZ(), 20, 1.0D, 1.0D, 1.0D, 0.2D);
         level.sendParticles(ParticleTypes.LARGE_SMOKE, symbiont.getX(), symbiont.getEyeY(), symbiont.getZ(),
            20, 1.0D, 1.0D, 1.0D, 0.01D);
         delay = WitherStormModConfig.STORM_SUMMONING_MINUTES.get() * 1200 + storm.getRandom().nextInt(12000);
         SymbiontPlayerData.markSummoned(player, storm);
         storm.playSound(WitherStormModSoundEvents.COMMAND_BLOCK_SUMMON.get(), 15.0F, 1.0F);
         symbiont.playSound(WitherStormModSoundEvents.WITHERED_SYMBIONT_SPAWN.get(), 12.0F, 1.0F);
         return;
      }
   }
}
