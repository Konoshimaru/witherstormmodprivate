package nonamecrackers2.witherstormmod.common.entity.goal.symbiont;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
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
            entity.shouldIncreaseDifficulty() ? HARDER : NORMAL);
      }
   }
   @Override public void stop() {
      if (!entity.isTransitioning() && entity.getStage() == WitheredSymbiontEntity.BossfightStage.SUMMONING) entity.nextStage();
   }
   public static Mob summonRandomMob(ServerLevel level, BlockPos center, RandomSource random, int radius,
         SimpleWeightedRandomList<EntityType<? extends Mob>> types) {
      EntityType<? extends Mob> type = types.getRandomValue(random).orElse(null);
      if (type == null) return null;
      Mob mob = type.create(level);
      if (mob == null) return null;
      BlockPos spawn = null;
      for (int attempt = 0; attempt < 10; attempt++) {
         BlockPos candidate = center.offset(random.nextInt(radius * 2 + 1) - radius,
            random.nextInt(radius + 1), random.nextInt(radius * 2 + 1) - radius);
         for (int down = 0; down < 30 && level.getBlockState(candidate.below()).isAir(); down++) candidate = candidate.below();
         if (!SpawnPlacements.isSpawnPositionOk(type, level, candidate)) continue;
         mob.moveTo(candidate.getX() + 0.5D, candidate.getY() + 1.0D, candidate.getZ() + 0.5D,
            random.nextFloat() * 360.0F, 0.0F);
         if (!level.noCollision(mob)) continue;
         spawn = candidate;
         break;
      }
      if (spawn == null) { mob.discard(); return null; }
      EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(spawn), MobSpawnType.EVENT, null);
      AttributeInstance health = mob.getAttribute(Attributes.MAX_HEALTH);
      if (health != null) {
         health.addOrUpdateTransientModifier(new AttributeModifier(ResourceLocation.fromNamespaceAndPath("witherstormmod", "symbiont_summon_health"),
            -(random.nextDouble() + 0.5D) * 2.0D, AttributeModifier.Operation.ADD_VALUE));
         mob.setHealth(mob.getMaxHealth());
      }
      AttributeInstance speed = mob.getAttribute(Attributes.MOVEMENT_SPEED);
      if (speed != null) speed.addOrUpdateTransientModifier(new AttributeModifier(
         ResourceLocation.fromNamespaceAndPath("witherstormmod", "symbiont_summon_speed"), -0.08D, AttributeModifier.Operation.ADD_VALUE));
      mob.setPersistenceRequired();
      mob.spawnAnim();
      level.addFreshEntityWithPassengers(mob);
      return mob;
   }
}
