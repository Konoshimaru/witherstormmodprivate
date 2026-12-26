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
      IDLE, HIT, MOVE, WAVE_3, PROTECT, IDLE, DEATH};
   private static final int DEATH_INDEX = ORDER.length - 1;
   private static final double[][] TENTACLES = {{2, -2, 3, -110}, {0, -2, 4, -90}, {-2, -2, 3, -70},
      {2, -2, -3, 110}, {0, -2, -4, 90}, {-2, -2, -3, 70}};

   private final CommandBlockEntity block;
   private final List<UUID> tentacles = new ArrayList<>();
   private int index;
   private int ticks;

   BowelsBossFight(CommandBlockEntity block) {
      this.block = block;
   }

   private int stage() { return ORDER[index]; }

   boolean isVulnerable() { return stage() == IDLE || stage() == PROTECT; }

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
            block.shake(120.0F, 12.0F);
            block.sound(WitherStormModSoundEvents.LOUD_TREMBLE.get(), 1.0F);
         }
         case WAVE_1, WAVE_2, WAVE_3 -> {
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
            block.shake(240.0F, 14.0F);
            block.sound(WitherStormModSoundEvents.LOUD_TREMBLE.get(), 5.0F);
            block.sound(WitherStormModSoundEvents.BOWELS_LOUD_HURT.get(), 5.0F);
            block.sound(WitherStormModSoundEvents.COMMAND_BLOCK_DESTRUCT.get(), 64.0F);
            liveTentacles(level).forEach(TentacleEntity::thrashForever);
            AABB area = block.getBoundingBox().inflate(50.0);
            level.getEntitiesOfClass(Mob.class, area, mob -> mob instanceof WitherSickened || mob instanceof WitheredSymbiontEntity).forEach(Mob::kill);
         }
         default -> { }
      }
   }

   private void finish(ServerLevel level) {
      if (stage() == PROTECT) liveTentacles(level).forEach(TentacleEntity::stopCurling);
      if (stage() == WAVE_1 || stage() == WAVE_2 || stage() == WAVE_3)
         block.sound(WitherStormModSoundEvents.COMMAND_BLOCK_POWER_DOWN.get(), stage() == WAVE_3 ? 6.0F : 5.0F);
      if (stage() == WAVE_2) summonSymbiont(level);
   }

   void tick(ServerLevel level) {
      if (!level.hasChunksAt(block.blockPosition().offset(-32, 0, -32), block.blockPosition().offset(32, 0, 32))) return;
      maintainTentacles(level);
      ticks++;
      int stage = stage();
      boolean playersNear = !level.getEntitiesOfClass(ServerPlayer.class, block.getBoundingBox().inflate(128.0)).isEmpty();
      int hits = block.getHits();
      if (playersNear && hits > 0) {
         int health = 4 - hits;
         if (health > 0 && block.tickCount % (health * 20) == 0) dropCeiling(level, 8.0F, 24.0F);
         if (health > 0 && block.tickCount % (health * 4) == 0) dropCeiling(level, 32.0F, 80.0F);
      }
      if (playersNear && stage != DEATH && block.tickCount % 100 == 0 && block.getRandom().nextDouble() <= 0.25)
         summon(level, wave1(), 32, -1.0);
      switch (stage) {
         case HIT -> { if (ticks > 60) set(level, index + 1); }
         case MOVE -> {
            if (ticks % 20 == 0) raisePodium(level);
            if (ticks > 100) set(level, index + 1);
         }
         case WAIT -> { if (ticks > 20) set(level, index + 1); }
         case WAVE_1 -> {
            if (ticks % 8 == 0) summon(level, wave1(), 50, 2.0);
            if (ticks > 100) set(level, index + 1);
         }
         case WAVE_2 -> {
            if (ticks % 10 == 0) summon(level, wave2(), 50, 4.0);
            if (ticks > 100) set(level, index + 1);
         }
         case WAVE_3 -> {
            if (ticks % 5 == 0) summon(level, wave3(), 50, 8.0);
            if (ticks > 120) set(level, index + 1);
         }
         case PROTECT -> {
            if (ticks % 40 == 0) liveTentacles(level).forEach(t -> t.curlAround(block.position()));
            if (ticks % 20 == 0 && level.getEntitiesOfClass(WitheredSymbiontEntity.class, block.getBoundingBox().inflate(50.0), Mob::isAlive).isEmpty())
               set(level, index + 1);
         }
         case DEATH -> {
            block.setDeathTicks(ticks);
            if (ticks <= 160) dropCeiling(level, 8.0F, 24.0F);
            if (ticks == 161) win(level);
            if (ticks > 240) { removeTentacles(); block.discard(); }
         }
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

   private Mob summon(ServerLevel level, SimpleWeightedRandomList<EntityType<? extends Mob>> types, int diameter, double extraHealth) {
      var random = block.getRandom();
      EntityType<? extends Mob> type = types.getRandomValue(random).orElse(null);
      if (type == null) return null;
      Mob mob = type.create(level);
      BlockPos pos = nearbyPos(level, type, diameter);
      if (mob == null || pos == null) return null;
      mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
      if (!level.noCollision(mob)) return null;
      EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
      AttributeInstance health = mob.getAttribute(Attributes.MAX_HEALTH);
      if (health != null) {
         health.addOrUpdateTransientModifier(new AttributeModifier(
            ResourceLocation.fromNamespaceAndPath("witherstormmod", "bossfight_health"), extraHealth, AttributeModifier.Operation.ADD_VALUE));
         mob.setHealth(mob.getMaxHealth());
      }
      if (mob instanceof Monster && extraHealth > 0 && (extraHealth > 2.0 || random.nextBoolean())) {
         if (random.nextBoolean()) mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
         if (random.nextBoolean()) mob.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
      }
      mob.setPersistenceRequired();
      mob.spawnAnim();
      mob.playAmbientSound();
      level.sendParticles(WitherStormModParticleTypes.COMMAND_BLOCK.get(), mob.getX(), mob.getEyeY(), mob.getZ(), 20, 0.5, 0.5, 0.5, 0.2);
      level.sendParticles(ParticleTypes.LARGE_SMOKE, mob.getX(), mob.getEyeY(), mob.getZ(), 20, 0.5, 0.5, 0.5, 0.01);
      level.addFreshEntityWithPassengers(mob);
      return mob;
   }

   private BlockPos nearbyPos(ServerLevel level, EntityType<?> type, int diameter) {
      var random = block.getRandom();
      for (int i = 0; i < 5; i++) {
         BlockPos pos = block.blockPosition().offset(random.nextInt(diameter) - diameter / 2, 0, random.nextInt(diameter) - diameter / 2);
         for (int j = 0; j < 30 && level.getBlockState(pos.below()).isAir(); j++) pos = pos.below();
         if (SpawnPlacements.isSpawnPositionOk(type, level, pos) && pos.distSqr(block.blockPosition()) > 36.0) return pos;
      }
      return null;
   }

   private void summonSymbiont(ServerLevel level) {
      EntityType<WitheredSymbiontEntity> type = WitherStormModEntityTypes.WITHERED_SYMBIONT.get();
      BlockPos pos = nearbyPos(level, type, 50);
      if (pos == null) pos = block.blockPosition().above();
      WitheredSymbiontEntity symbiont = type.spawn(level, pos, MobSpawnType.EVENT);
      if (symbiont == null) return;
      AttributeInstance health = symbiont.getAttribute(Attributes.MAX_HEALTH);
      if (health != null) {
         health.addOrReplacePermanentModifier(new AttributeModifier(
            ResourceLocation.fromNamespaceAndPath("witherstormmod", "final_fight_low_health"), -0.5,
            AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
         symbiont.setHealth(symbiont.getMaxHealth());
      }
      symbiont.setPersistenceRequired();
      symbiont.playSound(WitherStormModSoundEvents.WITHERED_SYMBIONT_SPAWN.get(), 4.0F, 1.0F);
   }

   private void dropCeiling(ServerLevel level, float near, float far) {
      var random = block.getRandom();
      float angle = random.nextFloat() * net.minecraft.util.Mth.TWO_PI;
      float distance = near + random.nextFloat() * (far - near);
      BlockPos pos = block.blockPosition().offset((int) (Math.cos(angle) * distance), 10, (int) (Math.sin(angle) * distance));
      if (!level.isLoaded(pos)) return;
      for (int i = 0; i < 64 && level.getBlockState(pos).isAir(); i++) pos = pos.above();
      if (level.getBlockState(pos).isAir() || !level.getBlockState(pos.below()).isAir()) return;
      BlockClusterEntity cluster = WitherStormModEntityTypes.BLOCK_CLUSTER.get().create(level);
      if (cluster == null) return;
      cluster.populateWithRadius(pos, 2.0F);
      cluster.setRotationDelta(10.0F * (random.nextFloat() - 0.5F), 10.0F * (random.nextFloat() - 0.5F));
      level.addFreshEntity(cluster);
   }

   private void raisePodium(ServerLevel level) {
      BlockPos base = block.blockPosition();
      AABB area = new AABB(base.getX() - 5, base.getY() - 13, base.getZ() - 5, base.getX() + 6, base.getY() + 7, base.getZ() + 6);
      for (int y = 6; y >= -13; y--) {
         for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
               BlockPos from = base.offset(x, y, z);
               BlockState state = level.getBlockState(from);
               if (!state.isAir() && level.getBlockEntity(from) == null) level.setBlock(from.above(), state, 2);
            }
         }
      }
      for (var entity : level.getEntities(block, area, e -> !(e instanceof TentacleEntity)))
         entity.teleportTo(entity.getX(), entity.getY() + 1.0, entity.getZ());
      block.setPos(block.getX(), block.getY() + 1.0, block.getZ());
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
      for (UUID id : tentacles)
         if (level.getEntity(id) instanceof TentacleEntity tentacle && tentacle.isAlive()) found.add(tentacle);
      return found;
   }

   private void maintainTentacles(ServerLevel level) {
      if (!tentacles.isEmpty() || block.tickCount < 20) return;
      for (double[] offset : TENTACLES) {
         TentacleEntity tentacle = WitherStormModEntityTypes.TENTACLE.get().create(level);
         if (tentacle == null) continue;
         Vec3 at = block.position().add(offset[0], offset[1], offset[2]);
         tentacle.moveTo(at.x, at.y, at.z, (float) offset[3], 0.0F);
         tentacle.setBaseYaw((float) offset[3]);
         tentacle.setPersistenceRequired();
         if (level.addFreshEntity(tentacle)) tentacles.add(tentacle.getUUID());
      }
   }

   void removeTentacles() {
      if (block.level() instanceof ServerLevel level) liveTentacles(level).forEach(TentacleEntity::discard);
   }

   void save(CompoundTag tag) {
      tag.putInt("FightIndex", index);
      tag.putInt("FightTicks", ticks);
      net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
      tentacles.forEach(id -> list.add(NbtUtils.createUUID(id)));
      tag.put("Tentacles", list);
   }

   void load(CompoundTag tag) {
      index = Math.floorMod(tag.getInt("FightIndex"), ORDER.length);
      ticks = tag.getInt("FightTicks");
      block.setFightPhase(index);
      tentacles.clear();
      for (var id : tag.getList("Tentacles", net.minecraft.nbt.Tag.TAG_INT_ARRAY)) tentacles.add(NbtUtils.loadUUID(id));
   }
}
