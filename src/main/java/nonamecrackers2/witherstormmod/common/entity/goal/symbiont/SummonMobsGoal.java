package nonamecrackers2.witherstormmod.common.entity.goal.symbiont;

import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;
import nonamecrackers2.witherstormmod.common.entity.SickenedZombie;
import nonamecrackers2.witherstormmod.common.entity.SickenedSkeleton;
import nonamecrackers2.witherstormmod.common.entity.SickenedVillager;
import nonamecrackers2.witherstormmod.common.entity.SickenedPillager;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.neoforged.neoforge.event.EventHooks;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

public final class SummonMobsGoal extends Goal {
   private static final SimpleWeightedRandomList<EntityType<? extends Mob>> NORMAL =
      SimpleWeightedRandomList.<EntityType<? extends Mob>>builder()
         .add(WitherStormModEntityTypes.SICKENED_ZOMBIE.get(), 8)
         .add(WitherStormModEntityTypes.SICKENED_VILLAGER.get(), 4)
         .add(WitherStormModEntityTypes.SICKENED_SKELETON.get(), 8)
         .add(WitherStormModEntityTypes.SICKENED_SPIDER.get(), 4)
         .add(WitherStormModEntityTypes.SICKENED_CREEPER.get(), 1)
         .add(WitherStormModEntityTypes.SICKENED_SNOW_GOLEM.get(), 2)
         .add(WitherStormModEntityTypes.SICKENED_CHICKEN.get(), 3)
         .add(WitherStormModEntityTypes.SICKENED_COW.get(), 3)
         .add(WitherStormModEntityTypes.SICKENED_MUSHROOM_COW.get(), 1)
         .add(WitherStormModEntityTypes.SICKENED_PIG.get(), 3)
         .add(WitherStormModEntityTypes.SICKENED_BEE.get(), 4)
         .add(WitherStormModEntityTypes.SICKENED_PARROT.get(), 4)
         .add(WitherStormModEntityTypes.SICKENED_WOLF.get(), 4)
         .add(WitherStormModEntityTypes.SICKENED_CAT.get(), 4)
         .add(WitherStormModEntityTypes.SICKENED_PILLAGER.get(), 3)
         .add(WitherStormModEntityTypes.SICKENED_VINDICATOR.get(), 3).build();
   private static final SimpleWeightedRandomList<EntityType<? extends Mob>> HARDER =
      SimpleWeightedRandomList.<EntityType<? extends Mob>>builder()
         .add(WitherStormModEntityTypes.SICKENED_ZOMBIE.get(), 8)
         .add(WitherStormModEntityTypes.SICKENED_VILLAGER.get(), 6)
         .add(WitherStormModEntityTypes.SICKENED_SKELETON.get(), 8)
         .add(WitherStormModEntityTypes.SICKENED_SPIDER.get(), 6)
         .add(WitherStormModEntityTypes.SICKENED_CREEPER.get(), 1)
         .add(WitherStormModEntityTypes.SICKENED_SNOW_GOLEM.get(), 1)
         .add(WitherStormModEntityTypes.SICKENED_PHANTOM.get(), 3)
         .add(WitherStormModEntityTypes.SICKENED_BEE.get(), 6)
         .add(WitherStormModEntityTypes.SICKENED_PARROT.get(), 1)
         .add(WitherStormModEntityTypes.SICKENED_WOLF.get(), 2)
         .add(WitherStormModEntityTypes.SICKENED_CAT.get(), 2)
         .add(WitherStormModEntityTypes.SICKENED_PILLAGER.get(), 3)
         .add(WitherStormModEntityTypes.SICKENED_VINDICATOR.get(), 6).build();
   private final WitheredSymbiontEntity entity;
   private int time;
   public SummonMobsGoal(WitheredSymbiontEntity entity) {
      this.entity = entity;
      setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.TARGET, Goal.Flag.LOOK));
   }
   @Override public boolean canUse() {
      return entity.getStage() == WitheredSymbiontEntity.BossfightStage.SUMMONING
         && entity.getTarget() != null && entity.getTarget().isAlive();
   }
   @Override public boolean canContinueToUse() { return canUse() && time > 0; }
   @Override public void start() {
      time = 60 + entity.getRandom().nextInt(60) + (entity.shouldIncreaseDifficulty() ? 40 : 0);
      entity.playSound(WitherStormModSoundEvents.WITHERED_SYMBIONT_SUMMON.get(), 4.0F, 1.0F);
   }
   @Override public void tick() {
      if (time <= 0) return;
      time--;
      if (time % 10 == 0 && entity.level() instanceof ServerLevel level) {
         summonRandomMob(level, entity.blockPosition(), entity.getRandom(), 16,
            entity.shouldIncreaseDifficulty() ? HARDER : NORMAL,
            entity.shouldIncreaseDifficulty());
      }
   }
   @Override public void stop() {
      if (!entity.isTransitioning() && entity.getStage() == WitheredSymbiontEntity.BossfightStage.SUMMONING) entity.nextStage();
   }
   public static Mob summonRandomMob(ServerLevel level, BlockPos center, RandomSource random, int radius,
         SimpleWeightedRandomList<EntityType<? extends Mob>> types, boolean advanced) {
      EntityType<? extends Mob> type = types.getRandomValue(random).orElse(null);
      if (type == null) return null;
      Mob mob = type.create(level);
      if (mob == null) return null;
      BlockPos spawn = null;
      for (int attempt = 0; attempt < 5; attempt++) {
         int x = center.getX() + random.nextInt(radius) - radius / 2;
         int z = center.getZ() + random.nextInt(radius) - radius / 2;
         BlockPos candidate = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
         if (SpawnPlacementTypes.ON_GROUND.isSpawnPositionOk(level, candidate, type) && candidate.distSqr(center) > 6.0D) {
            spawn = candidate;
            break;
         }
      }
      if (spawn == null || !hasSpace(level, type, spawn)) { mob.discard(); return null; }
      mob.moveTo(spawn.getX() + 0.5D, spawn.getY() + 1.0D, spawn.getZ() + 0.5D, random.nextFloat() * 360.0F, 0.0F);
      EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(spawn), MobSpawnType.TRIGGERED, null);
      // Matches WitherSickened.CAN_WEAR_ARMOR.
      if (mob instanceof SickenedZombie || mob instanceof SickenedSkeleton
            || mob instanceof SickenedVillager || mob instanceof SickenedPillager) {
         SymbiontSummonEquipment.apply(mob, level.getCurrentDifficultyAt(spawn),
            advanced);
      }
      AttributeInstance health = mob.getAttribute(Attributes.MAX_HEALTH);
      if (health != null) {
         health.addOrReplacePermanentModifier(new AttributeModifier(ResourceLocation.fromNamespaceAndPath("witherstormmod", "symbiont_summon_health"),
            -(random.nextDouble() + 0.5D) * 2.0D, AttributeModifier.Operation.ADD_VALUE));
         mob.setHealth(mob.getMaxHealth());
      }
      AttributeInstance speed = mob.getAttribute(Attributes.MOVEMENT_SPEED);
      if (speed != null) speed.addOrReplacePermanentModifier(new AttributeModifier(
         ResourceLocation.fromNamespaceAndPath("witherstormmod", "symbiont_summon_speed"), -0.08D, AttributeModifier.Operation.ADD_VALUE));
      mob.setPersistenceRequired();
      mob.playAmbientSound();
      mob.spawnAnim();
      puff(level, mob, WitherStormModParticleTypes.COMMAND_BLOCK.get(), 0.2D);
      puff(level, mob, ParticleTypes.LARGE_SMOKE, 0.01D);
      level.addFreshEntityWithPassengers(mob);
      return mob;
   }

   private static boolean hasSpace(ServerLevel level, EntityType<?> type, BlockPos pos) {
      var size = type.getDimensions();
      for (BlockPos block : BlockPos.betweenClosed(pos,
            pos.offset(BlockPos.containing(size.width(), size.height(), size.width())))) {
         if (!level.getBlockState(block).getCollisionShape(level, block).isEmpty()) return false;
      }
      return true;
   }

   private static void puff(ServerLevel level, Mob mob, ParticleOptions particle, double speed) {
      level.sendParticles(particle, mob.getX(), mob.getEyeY(), mob.getZ(), 20,
         mob.getRandom().nextGaussian(), mob.getRandom().nextGaussian(), mob.getRandom().nextGaussian(), speed);
   }
}
