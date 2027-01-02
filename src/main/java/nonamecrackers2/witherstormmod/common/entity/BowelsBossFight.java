package nonamecrackers2.witherstormmod.common.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.world.BowelsFight;

/** The original BowelsBossFightStages, in the original phase order. */
class BowelsBossFight {
   private static final int IDLE = 0, HIT = 1, MOVE = 2, WAIT = 3, WAVE_1 = 4, WAVE_2 = 5, WAVE_3 = 6, PROTECT = 7, DEATH = 8;
   private static final int[] ORDER = {IDLE, HIT, MOVE, WAIT, WAVE_1, IDLE, HIT, MOVE, WAIT, WAVE_2, PROTECT,
      IDLE, HIT, MOVE, WAVE_3, PROTECT, IDLE, DEATH, IDLE};
   private static final int DEATH_INDEX = ORDER.length - 2;
   // x, y, z, xCurl, yCurl, baseXRot, baseYRot from the reference TentacleOffsets.
   private static final double[][] TENTACLES = {
      {2.0, -2.0, 3.0, 1.45, 1.0, 40.0, -70.0},
      {0.0, -2.0, 4.0, 1.40, 1.0, 35.0, -90.0},
      {-2.0, -2.0, 3.0, 1.45, 1.0, 40.0, -110.0},
      {2.0, -2.0, -3.0, 1.45, 1.0, 40.0, 70.0},
      {0.0, -2.0, -4.0, 1.40, 1.0, 35.0, 90.0},
      {-2.0, -2.0, -3.0, 1.45, 1.0, 40.0, 110.0}
   };
   private static final ResourceLocation TENTACLE_KNOCKBACK_MODIFIER =
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "command_block_tentacle_knockback");

   private final int[] missingTentacleTicks = new int[6];
   private final CommandBlockEntity block;
   private final UUID[] tentacles = new UUID[TENTACLES.length];
   private int index;
   private int ticks;
   private int specialDeathTicks;
   private boolean deathStarted;
   private boolean winHandled;

   BowelsBossFight(CommandBlockEntity block) {
      this.block = block;
   }

   private int stage() { return ORDER[index]; }

   boolean isVulnerable() { return stage() == IDLE && !deathStarted; }
   boolean isDeathStarted() { return deathStarted; }

   // ADDITION (not in the original mod): used by the /witherstormmod test commands.
   void testSummonSymbiont(ServerLevel level) {
      summonSymbiont(level);
   }

   void hit() {
      int hits = block.getHits() + 1;
      block.setHits(hits);
      ServerLevel level = (ServerLevel) block.level();
      block.sound(WitherStormModSoundEvents.COMMAND_BLOCK_DAMAGE.get(), 16.0F);
      block.sound(WitherStormModSoundEvents.COMMAND_BLOCK_CRACKS.get(), 16.0F);
      level.sendParticles(WitherStormModParticleTypes.COMMAND_BLOCK.get(), block.getX(), block.getY() + 0.5, block.getZ(), 100, 0.3, 0.3, 0.3, 0.5);
      for (BlockClusterEntity cluster : level.getEntitiesOfClass(BlockClusterEntity.class, block.getBoundingBox().inflate(100.0))) cluster.dropAll();
      set(level, hits >= 4 ? DEATH_INDEX : index + 1);
   }

   private void set(ServerLevel level, int next) {
      finish(level);
      index = next % ORDER.length;
      ticks = 0;
      block.setFightPhase(index);
      start(level);
   }

   private void start(ServerLevel level) {
      switch (stage()) {
         case HIT -> {
            block.shake(240.0F, 12.0F);
            block.sound(WitherStormModSoundEvents.LOUD_TREMBLE.get(), 1.0F);
            block.sound(WitherStormModSoundEvents.BOWELS_LOUD_HURT.get(), 1.0F);
            if (block.getHits() <= 1) block.sound(WitherStormModSoundEvents.WITHER_STORM_REACTIVATES.get(), 64.0F);
            liveTentacles(level).forEach(TentacleEntity::awaken);
         }
         case MOVE -> {
            block.createPodiumCluster();
            block.shake(120.0F, 12.0F);
            block.sound(WitherStormModSoundEvents.LOUD_TREMBLE.get(), 1.0F);
         }
         case WAVE_1, WAVE_2, WAVE_3 -> {
            if (stage() == WAVE_3) {
               heads(level).forEach(head -> {
                  head.setActive(true);
                  head.roar(40);
               });
            }
            if (stage() != WAVE_1) {
               block.shake(120.0F, stage() == WAVE_2 ? 8.0F : 16.0F);
               liveTentacles(level).forEach(TentacleEntity::awaken);
            }
            block.sound(WitherStormModSoundEvents.COMMAND_BLOCK_ACTIVATES.get(), stage() == WAVE_3 ? 6.0F : 5.0F);
            level.sendParticles(WitherStormModParticleTypes.COMMAND_BLOCK.get(), block.getX(), block.getY() + 0.5, block.getZ(),
               stage() == WAVE_3 ? 80 : 60, 1.0, 1.0, 1.0, 0.2);
         }
         case PROTECT -> liveTentacles(level).forEach(t -> t.curlAround(block.position()));
         case DEATH -> {
            deathStarted = true;
            specialDeathTicks = 0;
            winHandled = false;
            block.shake(240.0F, 14.0F);
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntity(block,
               new nonamecrackers2.witherstormmod.common.network.BlindScreenPayload(240, 120, 80));
            block.sound(WitherStormModSoundEvents.LOUD_TREMBLE.get(), 5.0F);
            block.sound(WitherStormModSoundEvents.BOWELS_LOUD_HURT.get(), 5.0F);
            block.sound(WitherStormModSoundEvents.COMMAND_BLOCK_DESTRUCT.get(), 64.0F);
            liveTentacles(level).forEach(TentacleEntity::thrashForever);
            AABB area = block.getBoundingBox().inflate(50.0);
            level.getEntitiesOfClass(Mob.class, area, mob -> mob instanceof WitherSickened || mob instanceof WitheredSymbiontEntity).forEach(Mob::kill);
            heads(level).forEach(WitherStormHeadEntity::kill);
         }
         default -> { }
      }
   }

   private void finish(ServerLevel level) {
      if (stage() == MOVE) block.stopPodiumCluster();
      if (stage() == PROTECT) liveTentacles(level).forEach(TentacleEntity::stopCurling);
      if (stage() == WAVE_1 || stage() == WAVE_2 || stage() == WAVE_3)
         block.sound(WitherStormModSoundEvents.COMMAND_BLOCK_POWER_DOWN.get(), stage() == WAVE_3 ? 6.0F : 5.0F);
      if (stage() == WAVE_2) summonSymbiont(level);
   }

   void tick(ServerLevel level) {
      if (!level.hasChunksAt(block.blockPosition().offset(-8, 0, -8), block.blockPosition().offset(8, 0, 8))) return;
      maintainTentacles(level);
      if (deathStarted) {
         specialDeathTicks++;
         block.setDeathTicks(specialDeathTicks);
         if (specialDeathTicks <= 160) dropPrimaryCeilingCluster(level);
         if (specialDeathTicks == 161 && !winHandled) {
            winHandled = true;
            nonamecrackers2.witherstormmod.common.world.BowelsFight.markDefeated(level, block.getOwner());
            win(level);
            set(level, DEATH_INDEX + 1);
         }
         if (specialDeathTicks > 240) {
            removeTentacles();
            block.updateBossBar(false);
            block.discard();
         }
         return;
      }
      ticks++;
      int stage = stage();
      boolean playersNear = !level.getEntitiesOfClass(ServerPlayer.class, block.getBoundingBox().inflate(128.0)).isEmpty();
      int hits = block.getHits();
      block.updateBossBar(stage != IDLE || hits > 0);
      if (playersNear && hits > 0) {
         float healthPercent = Math.max(0.0F, (4.0F - hits) / 4.0F);
         int interval = (int)(healthPercent * 80.0F);
         int secondaryInterval = (int)(healthPercent * 16.0F);
         if (interval > 0 && block.tickCount % interval == 0) dropPrimaryCeilingCluster(level);
         if (secondaryInterval > 0 && block.tickCount % secondaryInterval == 0) dropSecondaryCeilingCluster(level);
      }
      if (playersNear && level.dimension() == BowelsFight.BOWELS && block.tickCount % 100 == 0
            && block.getRandom().nextDouble() <= 0.25) summon(level, idleMobs(), 8, 16);
      switch (stage) {
         case HIT -> { if (ticks > 60) set(level, index + 1); }
         case MOVE -> {
            block.movePodiumCluster(new Vec3(0.0D, 0.05D, 0.0D));
            if (ticks > 100) set(level, index + 1);
         }
         case WAIT -> { if (ticks > 20) set(level, index + 1); }
         case WAVE_1 -> {
            if (ticks % 8 == 0) summon(level, wave1(), 8, 50);
            if (ticks > 100) set(level, index + 1);
         }
         case WAVE_2 -> {
            if (ticks % 10 == 0) summon(level, wave2(), 8, 50);
            if (ticks > 100) set(level, index + 1);
         }
         case WAVE_3 -> {
            if (ticks % 5 == 0) summon(level, wave3(), 8, 50);
            if (ticks > 120) set(level, index + 1);
         }
         case PROTECT -> {
            if (ticks % 40 == 0) liveTentacles(level).forEach(t -> t.curlAround(block.position()));
            if (ticks % 20 == 0 && level.getEntitiesOfClass(WitheredSymbiontEntity.class, block.getBoundingBox().inflate(50.0), Mob::isAlive).isEmpty()
                  && heads(level).stream().noneMatch(head -> head.isAlive() && head.isActive() && !head.isHurt()))
               set(level, index + 1);
         }
         case DEATH -> { block.setDeathTicks(specialDeathTicks); }
         default -> { }
      }
   }

   private static SimpleWeightedRandomList<EntityType<? extends Mob>> wave1() {
      return SimpleWeightedRandomList.<EntityType<? extends Mob>>builder()
         .add(WitherStormModEntityTypes.SICKENED_ZOMBIE.get(), 15)
         .add(WitherStormModEntityTypes.SICKENED_SKELETON.get(), 10)
         .add(WitherStormModEntityTypes.SICKENED_SPIDER.get(), 8)
         .add(WitherStormModEntityTypes.SICKENED_CREEPER.get(), 2)
         .add(WitherStormModEntityTypes.SICKENED_VILLAGER.get(), 1)
         .add(WitherStormModEntityTypes.SICKENED_PHANTOM.get(), 1)
         .add(WitherStormModEntityTypes.SICKENED_CHICKEN.get(), 6)
         .add(WitherStormModEntityTypes.SICKENED_COW.get(), 6)
         .add(WitherStormModEntityTypes.SICKENED_MUSHROOM_COW.get(), 1)
         .add(WitherStormModEntityTypes.SICKENED_PIG.get(), 6)
         .add(WitherStormModEntityTypes.SICKENED_BEE.get(), 3)
         .add(WitherStormModEntityTypes.SICKENED_PARROT.get(), 2)
         .add(WitherStormModEntityTypes.SICKENED_WOLF.get(), 2)
         .add(WitherStormModEntityTypes.SICKENED_CAT.get(), 2)
         .add(WitherStormModEntityTypes.SICKENED_PILLAGER.get(), 4)
         .add(WitherStormModEntityTypes.SICKENED_VINDICATOR.get(), 2)
         .build();
   }

   private static SimpleWeightedRandomList<EntityType<? extends Mob>> wave2() {
      return SimpleWeightedRandomList.<EntityType<? extends Mob>>builder()
         .add(WitherStormModEntityTypes.SICKENED_ZOMBIE.get(), 10)
         .add(WitherStormModEntityTypes.SICKENED_SKELETON.get(), 10)
         .add(WitherStormModEntityTypes.SICKENED_SPIDER.get(), 8)
         .add(WitherStormModEntityTypes.SICKENED_CREEPER.get(), 6)
         .add(WitherStormModEntityTypes.SICKENED_VILLAGER.get(), 4)
         .add(WitherStormModEntityTypes.SICKENED_PHANTOM.get(), 2)
         .add(WitherStormModEntityTypes.SICKENED_CHICKEN.get(), 4)
         .add(WitherStormModEntityTypes.SICKENED_COW.get(), 4)
         .add(WitherStormModEntityTypes.SICKENED_MUSHROOM_COW.get(), 1)
         .add(WitherStormModEntityTypes.SICKENED_PIG.get(), 4)
         .add(WitherStormModEntityTypes.SICKENED_BEE.get(), 6)
         .add(WitherStormModEntityTypes.SICKENED_PARROT.get(), 4)
         .add(WitherStormModEntityTypes.SICKENED_WOLF.get(), 3)
         .add(WitherStormModEntityTypes.SICKENED_CAT.get(), 3)
         .add(WitherStormModEntityTypes.SICKENED_PILLAGER.get(), 8)
         .add(WitherStormModEntityTypes.SICKENED_VINDICATOR.get(), 4)
         .add(WitherStormModEntityTypes.SICKENED_IRON_GOLEM.get(), 4)
         .build();
   }

   private static SimpleWeightedRandomList<EntityType<? extends Mob>> wave3() {
      return SimpleWeightedRandomList.<EntityType<? extends Mob>>builder()
         .add(WitherStormModEntityTypes.SICKENED_ZOMBIE.get(), 10)
         .add(WitherStormModEntityTypes.SICKENED_SKELETON.get(), 10)
         .add(WitherStormModEntityTypes.SICKENED_SPIDER.get(), 4)
         .add(WitherStormModEntityTypes.SICKENED_CREEPER.get(), 6)
         .add(WitherStormModEntityTypes.SICKENED_VILLAGER.get(), 6)
         .add(WitherStormModEntityTypes.SICKENED_PHANTOM.get(), 4)
         .add(WitherStormModEntityTypes.SICKENED_CHICKEN.get(), 1)
         .add(WitherStormModEntityTypes.SICKENED_COW.get(), 1)
         .add(WitherStormModEntityTypes.SICKENED_MUSHROOM_COW.get(), 1)
         .add(WitherStormModEntityTypes.SICKENED_PIG.get(), 1)
         .add(WitherStormModEntityTypes.SICKENED_BEE.get(), 8)
         .add(WitherStormModEntityTypes.SICKENED_PARROT.get(), 6)
         .add(WitherStormModEntityTypes.SICKENED_WOLF.get(), 5)
         .add(WitherStormModEntityTypes.SICKENED_CAT.get(), 5)
         .add(WitherStormModEntityTypes.SICKENED_PILLAGER.get(), 10)
         .add(WitherStormModEntityTypes.SICKENED_VINDICATOR.get(), 5)
         .add(WitherStormModEntityTypes.SICKENED_IRON_GOLEM.get(), 6)
         .build();
   }

   private static SimpleWeightedRandomList<EntityType<? extends Mob>> idleMobs() {
      return SimpleWeightedRandomList.<EntityType<? extends Mob>>builder()
         .add(WitherStormModEntityTypes.SICKENED_ZOMBIE.get(), 10)
         .add(WitherStormModEntityTypes.SICKENED_SKELETON.get(), 10)
         .add(WitherStormModEntityTypes.SICKENED_SPIDER.get(), 6)
         .add(WitherStormModEntityTypes.SICKENED_CREEPER.get(), 1)
         .add(WitherStormModEntityTypes.SICKENED_CHICKEN.get(), 4)
         .add(WitherStormModEntityTypes.SICKENED_COW.get(), 4)
         .add(WitherStormModEntityTypes.SICKENED_PIG.get(), 4)
         .add(WitherStormModEntityTypes.SICKENED_PARROT.get(), 2)
         .add(WitherStormModEntityTypes.SICKENED_WOLF.get(), 1)
         .add(WitherStormModEntityTypes.SICKENED_CAT.get(), 1)
         .add(WitherStormModEntityTypes.SICKENED_BEE.get(), 1)
         .add(WitherStormModEntityTypes.SICKENED_PILLAGER.get(), 3)
         .add(WitherStormModEntityTypes.SICKENED_VINDICATOR.get(), 1)
         .add(WitherStormModEntityTypes.SICKENED_VILLAGER.get(), 3)
         .build();
   }

   private Mob summon(ServerLevel level, SimpleWeightedRandomList<EntityType<? extends Mob>> types, int minRadius, int maxRadius) {
      for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, block.getBoundingBox().inflate(128.0D))) {
         EntityType<? extends Mob> type = types.getRandomValue(block.getRandom()).orElse(null);
         if (type == null) continue;
         Mob mob = type.create(level);
         if (mob == null) continue;
         BlockPos pos = randomPosAroundPlayer(level, type, player.blockPosition(), minRadius, maxRadius, 10);
         if (pos == null) { mob.discard(); continue; }
         mob.moveTo(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
            block.getRandom().nextFloat() * 360.0F, 0.0F);
         if (!level.noCollision(mob)) { mob.discard(); continue; }
         EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
         if (mob instanceof Monster || mob instanceof net.minecraft.world.entity.animal.AbstractGolem) addSpeedAttribute(mob);
         addHealthAttribute(mob);
         mob.setPersistenceRequired();
         mob.spawnAnim();
         mob.playAmbientSound();
         level.sendParticles(WitherStormModParticleTypes.COMMAND_BLOCK.get(), mob.getX(), mob.getEyeY(), mob.getZ(),
            20, block.getRandom().nextGaussian(), block.getRandom().nextGaussian(), block.getRandom().nextGaussian(), 0.2D);
         level.sendParticles(ParticleTypes.LARGE_SMOKE, mob.getX(), mob.getEyeY(), mob.getZ(),
            20, block.getRandom().nextGaussian(), block.getRandom().nextGaussian(), block.getRandom().nextGaussian(), 0.01D);
         level.addFreshEntityWithPassengers(mob);
         return mob;
      }
      return null;
   }

   private BlockPos randomPosAroundPlayer(ServerLevel level, EntityType<?> type, BlockPos playerPos,
         int minDistance, int maxDistance, int attempts) {
      for (int attempt = 0; attempt < attempts; attempt++) {
         BlockPos pos = playerPos.offset(
            block.getRandom().nextInt(maxDistance * 2 + 1) - maxDistance,
            block.getRandom().nextInt(maxDistance + 1),
            block.getRandom().nextInt(maxDistance * 2 + 1) - maxDistance);
         double distanceSqr = playerPos.distSqr(pos);
         if (distanceSqr < (double)(minDistance * minDistance) || distanceSqr > (double)(maxDistance * maxDistance)) continue;
         for (int i = 0; i < 30 && level.getBlockState(pos.below()).isAir(); i++) pos = pos.below();
         if (!SpawnPlacements.isSpawnPositionOk(type, level, pos)) continue;
         if (Math.sqrt(playerPos.distSqr(pos)) <= 6.0D) continue;
         return pos;
      }
      return null;
   }

   private void addHealthAttribute(Mob mob) {
      AttributeInstance health = mob.getAttribute(Attributes.MAX_HEALTH);
      if (health == null) return;
      double reduction = (block.getRandom().nextDouble() + 0.5D) * 2.0D;
      health.addOrUpdateTransientModifier(new AttributeModifier(
         ResourceLocation.fromNamespaceAndPath("witherstormmod", "bossfight_health"),
         -reduction, AttributeModifier.Operation.ADD_VALUE));
      mob.setHealth(mob.getMaxHealth());
   }

   private void addSpeedAttribute(Mob mob) {
      AttributeInstance speed = mob.getAttribute(Attributes.MOVEMENT_SPEED);
      if (speed == null) return;
      double reduction = mob instanceof nonamecrackers2.witherstormmod.common.entity.SickenedVindicator
            || mob instanceof nonamecrackers2.witherstormmod.common.entity.SickenedIronGolem ? 0.08D : 0.06D;
      speed.addOrUpdateTransientModifier(new AttributeModifier(
         ResourceLocation.fromNamespaceAndPath("witherstormmod", "bossfight_speed"),
         -reduction, AttributeModifier.Operation.ADD_VALUE));
   }

   private java.util.List<WitherStormHeadEntity> heads(ServerLevel level) {
      return level.getEntitiesOfClass(WitherStormHeadEntity.class, block.getBoundingBox().inflate(50.0));
   }

   private void summonSymbiont(ServerLevel level) {
      EntityType<WitheredSymbiontEntity> type = WitherStormModEntityTypes.WITHERED_SYMBIONT.get();
      // Only accept open spots near the Command Block's height, so it cannot appear in the ceiling.
      BlockPos pos = null;
      for (int attempt = 0; attempt < 20 && pos == null; attempt++) {
         BlockPos found = randomPosAroundPlayer(level, type, block.blockPosition(), 8, 24, 1);
         if (found != null && found.getY() <= block.getBlockY() + 4 && level.noCollision(type.getSpawnAABB(
               found.getX() + 0.5D, found.getY(), found.getZ() + 0.5D))) pos = found;
      }
      if (pos == null) pos = block.blockPosition().above();
      WitheredSymbiontEntity symbiont = type.spawn(level, pos, MobSpawnType.EVENT);
      if (symbiont == null) return;
      // Weakened, fast variant: no summoning phase, no half-health limit, short death.
      symbiont.setNonBossMode(true);
      symbiont.setRushMode(true);
      var random = symbiont.getRandom();
      level.sendParticles(nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes.COMMAND_BLOCK.get(),
         symbiont.getX(), symbiont.getEyeY(), symbiont.getZ(), 40,
         random.nextGaussian(), random.nextGaussian(), random.nextGaussian(), 0.2);
      level.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE,
         symbiont.getX(), symbiont.getEyeY(), symbiont.getZ(), 40,
         random.nextGaussian(), random.nextGaussian(), random.nextGaussian(), 0.01);
      AttributeInstance health = symbiont.getAttribute(Attributes.MAX_HEALTH);
      if (health != null) {
         health.addOrReplacePermanentModifier(new AttributeModifier(
            ResourceLocation.fromNamespaceAndPath("witherstormmod", "final_fight_low_health"), -0.5,
            AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
         symbiont.setHealth(symbiont.getMaxHealth());
      }
      symbiont.setOwner(block.findStorm(level));
      symbiont.setPersistenceRequired();
      symbiont.playSound(WitherStormModSoundEvents.WITHERED_SYMBIONT_SPAWN.get(), 4.0F, 1.0F);
   }

   private void dropPrimaryCeilingCluster(ServerLevel level) {
      BlockPos center = block.blockPosition();
      if (!level.hasChunksAt(center.offset(-2, 0, -2), center.offset(2, 0, 2))) return;
      float angle = block.getRandom().nextFloat() * net.minecraft.util.Mth.TWO_PI;
      float distance = 8.0F + block.getRandom().nextFloat() * 24.0F;
      int x = center.getX() + net.minecraft.util.Mth.floor(net.minecraft.util.Mth.cos(angle) * distance);
      int z = center.getZ() + net.minecraft.util.Mth.floor(net.minecraft.util.Mth.sin(angle) * distance);
      BlockPos pos = findCeiling(level, x, z, center.getY() + 10);
      if (pos == null || !level.getBlockState(pos.below()).isAir()) return;
      BlockClusterEntity cluster = WitherStormModEntityTypes.BLOCK_CLUSTER.get().create(level);
      if (cluster == null) return;
      cluster.populateWithRadius(pos, 1.0F, true);
      cluster.setRotationDelta(10.0F * (block.getRandom().nextFloat() - 0.5F),
         10.0F * (block.getRandom().nextFloat() - 0.5F));
      level.addFreshEntity(cluster);
   }

   private void dropSecondaryCeilingCluster(ServerLevel level) {
      BlockPos center = block.blockPosition();
      if (!level.hasChunksAt(center.offset(-8, 0, -8), center.offset(8, 0, 8))) return;
      for (int attempt = 0; attempt < 128; attempt++) {
         float angle = block.getRandom().nextFloat() * net.minecraft.util.Mth.TWO_PI;
         float distance = 32.0F + block.getRandom().nextFloat() * 80.0F;
         int x = center.getX() + net.minecraft.util.Mth.floor(net.minecraft.util.Mth.cos(angle) * distance);
         int z = center.getZ() + net.minecraft.util.Mth.floor(net.minecraft.util.Mth.sin(angle) * distance);
         int startY = center.getY() + block.getRandom().nextInt(49) - 24;
         if (!level.hasChunkAt(new BlockPos(x, startY, z))) continue;
         BlockPos pos = findCeiling(level, x, z, startY);
         if (pos == null || !level.getBlockState(pos.below()).isAir()) continue;
         BlockClusterEntity cluster = WitherStormModEntityTypes.BLOCK_CLUSTER.get().create(level);
         if (cluster == null) return;
         cluster.populateWithRadius(pos, 1.0F, true);
         cluster.setRotationDelta(10.0F * (block.getRandom().nextFloat() - 0.5F),
            10.0F * (block.getRandom().nextFloat() - 0.5F));
         level.addFreshEntity(cluster);
         return;
      }
   }

   private BlockPos findCeiling(ServerLevel level, int x, int z, int startY) {
      int y = Math.max(level.getMinBuildHeight(), startY);
      int maxY = level.getMaxBuildHeight() - 1;
      while (y <= maxY && level.getBlockState(new BlockPos(x, y, z)).isAir()) y++;
      if (y > maxY) return null;
      return new BlockPos(x, y, z);
   }

   private void win(ServerLevel level) {
      WitherStormEntity storm = block.findStorm(level);
      if (storm != null) storm.hurt(storm.damageSources().genericKill(), Float.MAX_VALUE);
      AABB area = block.getBoundingBox().inflate(150.0);
      List<TamableAnimal> pets = level.getEntitiesOfClass(TamableAnimal.class, area);
      for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, area)) {
         if (storm != null && !player.getUUID().equals(block.getKiller())) player.awardStat(Stats.ENTITY_KILLED.get(storm.getType()));
         if (player.getRespawnDimension() == BowelsFight.BOWELS)
            player.setRespawnPosition(level.getServer().overworld().dimension(), null, 0.0F, false, false);
         player.removeEffect(nonamecrackers2.witherstormmod.common.init.WitherStormModEffects.WITHER_SICKNESS);
         WitherSicknessTracker.beginCure(player);
         player.getInventory().placeItemBackInInventory(new ItemStack(WitherStormModItems.WITHERED_NETHER_STAR.get()));
         BowelsFight.leave(player);
         for (TamableAnimal pet : pets) {
            if (player.getUUID().equals(pet.getOwnerUUID()))
               pet.teleportTo(player.serverLevel(), player.getX(), player.getY(), player.getZ(), java.util.Set.of(), pet.getYRot(), pet.getXRot());
         }
         player.playNotifySound(WitherStormModSoundEvents.WITHER_STORM_DEATH.get(), net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 1.0F);
      }
   }

   private List<TentacleEntity> liveTentacles(ServerLevel level) {
      List<TentacleEntity> found = new ArrayList<>();
      for (UUID id : tentacles) {
         if (id != null && level.getEntity(id) instanceof TentacleEntity tentacle && tentacle.isAlive()) {
            found.add(tentacle);
         }
      }
      return found;
   }

   /**
    * Mirrors the original TentacleManager's per-slot recovery. A missing tentacle must not
    * prevent the other five from being retained, and replacements keep the same arena offset.
    */
   private void maintainTentacles(ServerLevel level) {
      for (int i = 0; i < TENTACLES.length; i++) {
         UUID id = tentacles[i];
         if (id != null && level.getEntity(id) instanceof TentacleEntity existing && existing.isAlive()) {
            applyTentacleOffset(existing, i);
            continue;
         }

         TentacleEntity tentacle = WitherStormModEntityTypes.TENTACLE.get().create(level);
         if (tentacle == null) continue;

         applyTentacleOffset(tentacle, i);
         // A tentacle that is merely still loading must not be spawned a second time.
         if (!level.areEntitiesLoaded(tentacle.chunkPosition().toLong())) continue;
         if (id != null && ++missingTentacleTicks[i] < 60) continue;
         missingTentacleTicks[i] = 0;
         tentacle.setDormant(true);
         // The original manager protects arena tentacles from ordinary damage.
         tentacle.setInvulnerable(true);
         tentacle.setCanStrangle(false);
         tentacle.setAnimationOffset(block.getRandom().nextInt(35) * 10000);

         AttributeInstance knockback = tentacle.getAttribute(Attributes.ATTACK_KNOCKBACK);
         if (knockback != null) {
            knockback.addOrUpdateTransientModifier(new AttributeModifier(
               TENTACLE_KNOCKBACK_MODIFIER, 5.0D, AttributeModifier.Operation.ADD_VALUE));
         }

         tentacle.setPersistenceRequired();
         if (level.addFreshEntity(tentacle)) {
            tentacles[i] = tentacle.getUUID();
         }
      }
   }

   /**
    * Port of TentacleOffsets.apply(): rotate the configured X/Z anchor around the
    * Command Block's body yaw, then apply its original curl and rotation offsets.
    */
   private void applyTentacleOffset(TentacleEntity tentacle, int index) {
      double[] offset = TENTACLES[index];
      double horizontalDistance = Math.sqrt(offset[0] * offset[0] + offset[2] * offset[2]);
      double angle = Math.atan2(offset[0], offset[2]);
      double rotation = -Math.toRadians(block.yBodyRot);
      double x = Math.cos(rotation + angle) * horizontalDistance;
      double z = Math.sin(rotation + angle) * horizontalDistance;

      tentacle.setPos(block.getX() + x, block.getY() + offset[1], block.getZ() + z);
      tentacle.setHomeYaw((float) offset[6] - block.yBodyRot);
      tentacle.setBaseXRot((float) offset[5]);
      tentacle.setBaseXCurl((float) offset[3]);
      tentacle.setBaseYCurl((float) offset[4]);
   }

   void removeTentacles() {
      if (block.level() instanceof ServerLevel level) liveTentacles(level).forEach(TentacleEntity::discard);
   }

   void save(CompoundTag tag) {
      tag.putInt("FightIndex", index);
      tag.putInt("FightTicks", ticks);
      tag.putInt("SpecialDeathTicks", specialDeathTicks);
      tag.putBoolean("DeathStarted", deathStarted);
      tag.putBoolean("WinHandled", winHandled);
      // Preserve the original manager slot assignments. Also keep the compact legacy list
      // so saves from the earlier port can still be read.
      net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
      for (int i = 0; i < tentacles.length; i++) {
         UUID id = tentacles[i];
         if (id != null) {
            tag.putUUID("Tentacle" + i, id);
            list.add(NbtUtils.createUUID(id));
         }
      }
      tag.put("Tentacles", list);
   }

   void load(CompoundTag tag) {
      index = Math.floorMod(tag.getInt("FightIndex"), ORDER.length);
      ticks = tag.getInt("FightTicks");
      specialDeathTicks = tag.getInt("SpecialDeathTicks");
      deathStarted = tag.getBoolean("DeathStarted") || index == DEATH_INDEX;
      winHandled = tag.getBoolean("WinHandled");
      block.setFightPhase(index);
      java.util.Arrays.fill(tentacles, null);
      boolean hasSlotData = false;
      for (int i = 0; i < tentacles.length; i++) {
         String key = "Tentacle" + i;
         if (tag.hasUUID(key)) {
            tentacles[i] = tag.getUUID(key);
            hasSlotData = true;
         }
      }
      // Older port saves stored a compact UUID list without slot indices.
      if (!hasSlotData) {
         var oldList = tag.getList("Tentacles", net.minecraft.nbt.Tag.TAG_INT_ARRAY);
         for (int i = 0; i < Math.min(oldList.size(), tentacles.length); i++) {
            tentacles[i] = NbtUtils.loadUUID(oldList.get(i));
         }
      }
   }
}
