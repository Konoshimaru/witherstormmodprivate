package nonamecrackers2.witherstormmod.common.blockentity;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;
import nonamecrackers2.witherstormmod.common.tags.WitherStormModBlockTags;
import nonamecrackers2.witherstormmod.common.recipe.BeaconItemCraftingReloadListener;
import nonamecrackers2.witherstormmod.common.util.AdvancementHelper;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import net.minecraft.core.particles.ParticleTypes;

public class SuperBeaconBlockEntity extends AbstractSuperBeaconBlockEntity implements WorldlyContainer {
   public static final int INVENTORY_SIZE = 16;
   private static final int[] SLOTS = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15};
   private final NonNullList<ItemStack> items = NonNullList.withSize(INVENTORY_SIZE, ItemStack.EMPTY);
   public static final int EFFECT_RADIUS = 128;
   private static final int EFFECT_DURATION = 205;
   private final Map<Color, BlockPos> connected = new EnumMap<>(Color.class);
   private int resummonTicks;
   private EntityType<?> resummoningEntity;
   private CompoundTag resummoningData = new CompoundTag();

   public SuperBeaconBlockEntity(BlockPos pos, BlockState state) {
      super(WitherStormModBlockEntityTypes.SUPER_BEACON.get(), pos, state);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.level == null) {
         return;
      }

      int nextLevel = this.calculateBeaconLevel();
      if (nextLevel != this.beaconLevel) {
         boolean wasActive = this.isActive;
         this.beaconLevel = nextLevel;
         this.isActive = nextLevel > 0;
         if (this.effect == null && this.isActive) {
            this.cycleEffect();
         }
         if (!wasActive && this.isActive) {
            this.activate();
         } else if (wasActive && !this.isActive) {
            this.deactivate();
         }
         this.markUpdated();
      }

      // The reference scans support beacons every tick on both logical sides.
      this.scanSupportBeacons();
      if (this.level.isClientSide) {
         // The countdown is sent once when it starts, so the client advances it for the animation.
         if (this.resummonTicks > 0) this.resummonTicks--;
         return;
      }

      if (this.resummonTicks > 0) {
         if (this.resummoningEntity == nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.WITHER_STORM.get()) {
            this.tickStormResummon((ServerLevel) this.level);
            return;
         }
         this.resummonTicks--;
         if (this.resummonTicks == 0) {
            this.finishResummoning();
         }
         return;
      }

      if (!this.tryStartResummoning()) {
         this.tryCraftItem();
      }
   }

   private void tryCraftItem() {
      if (!(this.level instanceof ServerLevel serverLevel) || this.isEmpty() || this.isPoweringUp() || this.resummonTicks > 0) {
         return;
      }

      ItemStack result = BeaconItemCraftingReloadListener.INSTANCE.findCraftResult(this);
      if (result.isEmpty()) {
         return;
      }

      Vec3 center = Vec3.atCenterOf(this.getBlockPos());
      serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE,
         center.x, center.y + 2.0D, center.z, 20, 1.0D, 1.0D, 1.0D, 0.01D);
      serverLevel.sendParticles(WitherStormModParticleTypes.COMMAND_BLOCK.get(),
         center.x, center.y + 2.0D, center.z, 50, 1.0D, 1.0D, 1.0D, 0.015D);
      this.level.playSound(null, this.getBlockPos(), WitherStormModSoundEvents.COMMAND_BLOCK_ACTIVATES.get(),
         SoundSource.BLOCKS, 10.0F, 1.0F);

      ItemEntity output = new ItemEntity(this.level, center.x, center.y + 2.0D, center.z, result);
      output.setGlowingTag(true);
      if (this.level.addFreshEntity(output)) {
         this.clearContent();
      }
   }

   private boolean tryStartResummoning() {
      if (!(this.level instanceof ServerLevel) || this.isEmpty() || this.isPoweringUp() || this.resummonTicks > 0) {
         return false;
      }

      BeaconItemCraftingReloadListener.ResummonResult result =
         BeaconItemCraftingReloadListener.INSTANCE.findResummonResult(this);
      if (result == null) {
         return false;
      }

      this.resummoningEntity = result.entityType();
      this.resummoningData = result.entityData().copy();
      boolean storm = this.resummoningEntity
         == nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.WITHER_STORM.get();
      this.resummonTicks = storm ? STORM_RESUMMON_TIME : 60;
      this.level.playSound(null, this.getBlockPos(),
         WitherStormModSoundEvents.COMMAND_BLOCK_SUMMON.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
      this.markUpdated();
      return true;
   }


   private static final int STORM_RESUMMON_TIME = 373;
   private final java.util.List<nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity> resummonClusters =
      new java.util.ArrayList<>();

   /** The original 372 tick sequence: the landscape is torn up and drawn in before the Storm returns. */
   private void tickStormResummon(ServerLevel level) {
      this.resummonTicks--;
      int elapsed = STORM_RESUMMON_TIME - this.resummonTicks;
      BlockPos origin = this.getBlockPos();
      Vec3 center = Vec3.atCenterOf(origin);
      Vec3 core = center.add(0.0D, 3.0D, 0.0D);
      if (elapsed == 60) {
         this.clearContent();
         level.sendParticles(ParticleTypes.LARGE_SMOKE, center.x, center.y, center.z, 20, 1.0D, 1.0D, 1.0D, 0.01D);
         level.sendParticles(WitherStormModParticleTypes.COMMAND_BLOCK.get(), core.x, core.y, core.z, 50, 1.0D, 1.0D, 1.0D, 0.015D);
         level.playSound(null, origin.above(3), WitherStormModSoundEvents.COMMAND_BLOCK_ACTIVATES.get(), SoundSource.BLOCKS, 10.0F, 1.0F);
         level.playSound(null, origin.above(3), WitherStormModSoundEvents.COMMAND_BLOCK_BUILD.get(), SoundSource.BLOCKS, 10.0F, 1.0F);
      }
      if (elapsed > 60) {
         level.sendParticles(WitherStormModParticleTypes.COMMAND_BLOCK.get(), core.x, core.y, core.z, 2, 1.0D, 1.0D, 1.0D, 0.0D);
         if (elapsed % 40 == 0) {
            level.playSound(null, origin, WitherStormModSoundEvents.BOWELS_LOUD_HURT.get(), SoundSource.BLOCKS, 10.0F, 1.0F);
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayersNear(level, null, center.x, center.y, center.z, 20.0D,
               new nonamecrackers2.witherstormmod.common.network.ShakeScreenPayload(80.0F, 4.0F));
         }
         int interval = Math.max(1, 372 / elapsed);
         if (elapsed % interval == 0 && elapsed < 352
               && level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)) {
            for (int i = 0; i < 2; i++) this.pullUpCluster(level, elapsed);
         }
         this.resummonClusters.removeIf(cluster -> !cluster.isAlive());
         for (var cluster : this.resummonClusters) {
            if (cluster.isShaking()) continue;
            if (new AABB(cluster.blockPosition()).contains(core)) cluster.discard();
            else cluster.setDeltaMovement(core.subtract(cluster.position()).normalize().scale(0.5D));
         }
      }
      if (this.resummonTicks % 20 == 0) this.setChanged();
      if (elapsed > 372) this.finishStormResummon(level, center);
   }

   private void pullUpCluster(ServerLevel level, int elapsed) {
      BlockPos origin = this.getBlockPos();
      BlockPos pos = new BlockPos(origin.getX() + level.getRandom().nextInt(97) - 48, origin.getY() + 3,
         origin.getZ() + level.getRandom().nextInt(97) - 48);
      for (int i = 0; i < 30 && level.getBlockState(pos.below()).isAir(); i++) pos = pos.below();
      pos = pos.below();
      BlockState state = level.getBlockState(pos);
      if (state.isAir() || level.getBlockEntity(pos) != null || state.is(BlockTags.BEACON_BASE_BLOCKS)
            || state.is(WitherStormModBlockTags.WITHERED_BEACON_BASE)) return;
      var cluster = nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.BLOCK_CLUSTER.get().create(level);
      if (cluster == null) return;
      cluster.populateWithRadius(pos, 1.0F);
      if (cluster.getBlockCount() <= 0) return;
      cluster.setCountsAsConsumption(false);
      cluster.setFadePos(origin);
      cluster.setTime(200);
      cluster.setRotationDelta(level.getRandom().nextInt(20) * 0.05F, level.getRandom().nextInt(20) * 0.05F);
      if (elapsed % 40 == 0) cluster.playSound(WitherStormModSoundEvents.BLOCK_CLUSTER_SHAKE.get(), 2.0F, 1.0F);
      level.addFreshEntity(cluster);
      this.resummonClusters.add(cluster);
   }

   private void finishStormResummon(ServerLevel level, Vec3 center) {
      BlockPos origin = this.getBlockPos();
      var storm = nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.WITHER_STORM.get().create(level);
      this.resummonClusters.forEach(net.minecraft.world.entity.Entity::discard);
      this.resummonClusters.clear();
      var supports = java.util.List.copyOf(this.getConnected().values());
      this.clearResummonState();
      if (storm == null) return;
      level.removeBlock(origin, false);
      for (BlockPos support : supports) level.removeBlock(support, false);
      level.explode(null, center.x, center.y, center.z, 8.0F, net.minecraft.world.level.Level.ExplosionInteraction.BLOCK);
      // Flag first: the phase's starting consumption depends on it.
      storm.setResummoned();
      storm.setPhase(nonamecrackers2.witherstormmod.common.config.WitherStormModConfig.RESUMMONED_PHASE.get());
      storm.moveTo(center.x, center.y, center.z, 0.0F, 0.0F);
      level.addFreshEntity(storm);
      level.playSound(null, origin, WitherStormModSoundEvents.WITHER_STORM_EVOLVES.get(), SoundSource.HOSTILE, 16.0F, 1.0F);
      for (var player : level.getEntitiesOfClass(net.minecraft.server.level.ServerPlayer.class, new AABB(origin).inflate(100.0D))) {
         net.minecraft.advancements.CriteriaTriggers.SUMMONED_ENTITY.trigger(player, storm);
      }
      AdvancementHelper.awardNearby(level, origin, 100.0D, "main/resummon_wither_storm", "summoned_wither_storm");
   }

   private void finishResummoning() {
      if (!(this.level instanceof ServerLevel serverLevel) || this.resummoningEntity == null) {
         this.clearResummonState();
         return;
      }

      Entity created = this.resummoningEntity.create(serverLevel);
      if (created instanceof Mob mob) {
         mob.load(this.resummoningData.copy());
         Vec3 center = Vec3.atCenterOf(this.getBlockPos());
         mob.moveTo(center.x, this.getBlockPos().getY() + 3.0D, center.z,
            serverLevel.getRandom().nextFloat() * 360.0F, 0.0F);
         if (serverLevel.addFreshEntity(mob)) {
            AdvancementHelper.awardNearby(serverLevel, this.getBlockPos(), 48.0D,
               "main/summon_mob_withered_beacon", "summoned_mob");
            if (mob instanceof nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity) {
               AdvancementHelper.awardNearby(serverLevel, this.getBlockPos(), 48.0D,
                  "main/resummon_withered_symbiont", "summoned_withered_symbiont");
            }
            this.clearContent();
            serverLevel.sendParticles(ParticleTypes.POOF,
               center.x, center.y + 1.0D, center.z, 24, 0.6D, 0.8D, 0.6D, 0.06D);
            serverLevel.sendParticles(WitherStormModParticleTypes.COMMAND_BLOCK.get(),
               center.x, center.y + 1.0D, center.z, 18, 0.5D, 0.6D, 0.5D, 0.02D);
         }
      }

      // Failed creation/spawn leaves the ingredients in the inventory so the
      // owner can fix the obstruction and try again.
      this.clearResummonState();
   }

   private void clearResummonState() {
      this.resummonTicks = 0;
      this.resummoningEntity = null;
      this.resummoningData = new CompoundTag();
      this.markUpdated();
   }

   /** Ticks since the resummoning began, which is what the original's animations count. */
   public int getResummonElapsed() {
      if (this.resummonTicks <= 0) return 0;
      return (isResummoningStorm() ? STORM_RESUMMON_TIME : 60) - this.resummonTicks;
   }

   public boolean isResummoningStorm() {
      return this.resummoningEntity == nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.WITHER_STORM.get();
   }

   public int getResummonTicks() {
      return this.resummonTicks;
   }


   @Override
   public boolean startPowerUpSequence() {
      if (!this.isActive || this.connected.size() != 4 || this.resummonTicks > 0 || !super.startPowerUpSequence()) {
         return false;
      }
      for (BlockPos supportPos : this.connected.values()) {
         if (this.level.getBlockEntity(supportPos) instanceof SuperSupportBeaconBlockEntity support) {
            support.startPowerUpAnimationFromMain();
         }
      }
      return true;
   }

   @Override
   protected void onPowerUpClimax() {
      if (this.level instanceof ServerLevel serverLevel) {
         AdvancementHelper.awardNearby(serverLevel, this.getBlockPos(), 64.0D,
            "main/activate_super_beacon", "activate_super_beacon");
      }
   }

   @Override
   public int getContainerSize() {
      return INVENTORY_SIZE;
   }

   @Override
   public boolean isEmpty() {
      for (ItemStack stack : this.items) {
         if (!stack.isEmpty()) {
            return false;
         }
      }
      return true;
   }

   @Override
   public ItemStack getItem(int slot) {
      return slot >= 0 && slot < this.items.size() ? this.items.get(slot) : ItemStack.EMPTY;
   }

   @Override
   public ItemStack removeItem(int slot, int amount) {
      if (slot < 0 || slot >= this.items.size() || amount <= 0) {
         return ItemStack.EMPTY;
      }
      ItemStack removed = ContainerHelper.removeItem(this.items, slot, amount);
      if (!removed.isEmpty()) {
         this.markUpdated();
      }
      return removed;
   }

   @Override
   public ItemStack removeItemNoUpdate(int slot) {
      return slot >= 0 && slot < this.items.size()
         ? ContainerHelper.takeItem(this.items, slot) : ItemStack.EMPTY;
   }

   @Override
   public void setItem(int slot, ItemStack stack) {
      if (slot < 0 || slot >= this.items.size()) {
         return;
      }
      ItemStack stored = stack;
      if (stored.getCount() > this.getMaxStackSize()) {
         stored = stored.copy();
         stored.setCount(this.getMaxStackSize());
      }
      this.items.set(slot, stored);
      this.markUpdated();
   }

   @Override
   public void clearContent() {
      for (int slot = 0; slot < this.items.size(); slot++) {
         this.items.set(slot, ItemStack.EMPTY);
      }
      this.markUpdated();
   }

   @Override
   public boolean stillValid(Player player) {
      return Container.stillValidBlockEntity(this, player);
   }

   @Override
   public int[] getSlotsForFace(Direction side) {
      return SLOTS;
   }

   @Override
   public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
      return slot >= 0 && slot < this.items.size() && side != Direction.DOWN && !this.isPoweringUp() && this.resummonTicks == 0;
   }

   @Override
   public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
      return false;
   }

   @Override
   public boolean canPlaceItem(int slot, ItemStack stack) {
      return slot >= 0 && slot < this.items.size() && !this.isPoweringUp() && this.resummonTicks == 0;
   }

   @Override
   protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
      super.saveAdditional(tag, registries);
      ContainerHelper.saveAllItems(tag, this.items, registries);
      this.saveBeaconData(tag);
      tag.putInt("BeaconResummonTicks", this.resummonTicks);
      if (this.resummoningEntity != null) {
         ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey(this.resummoningEntity);
         if (entityId != null) {
            tag.putString("BeaconResummoningEntity", entityId.toString());
         }
         tag.put("BeaconResummoningData", this.resummoningData.copy());
      }
   }

   @Override
   protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
      super.loadAdditional(tag, registries);
      ContainerHelper.loadAllItems(tag, this.items, registries);
      this.loadBeaconData(tag);
      this.resummonTicks = Math.max(0, tag.getInt("BeaconResummonTicks"));
      ResourceLocation entityId = ResourceLocation.tryParse(tag.getString("BeaconResummoningEntity"));
      this.resummoningEntity = entityId == null ? null
         : BuiltInRegistries.ENTITY_TYPE.getOptional(entityId).orElse(null);
      this.resummoningData = tag.contains("BeaconResummoningData")
         ? tag.getCompound("BeaconResummoningData").copy() : new CompoundTag();
      if (this.resummoningEntity == null) {
         this.resummonTicks = 0;
         this.resummoningData = new CompoundTag();
      }
   }

   private int calculateBeaconLevel() {
      int level = 0;
      BlockPos origin = this.getBlockPos();
      for (int layer = 1; layer <= 4; layer++) {
         int y = origin.getY() - layer;
         if (y < this.level.getMinBuildHeight()) {
            break;
         }

         boolean complete = true;
         for (int x = origin.getX() - layer; x <= origin.getX() + layer && complete; x++) {
            for (int z = origin.getZ() - layer; z <= origin.getZ() + layer; z++) {
               BlockState state = this.level.getBlockState(new BlockPos(x, y, z));
               if (layer == 1 ? !state.is(WitherStormModBlockTags.WITHERED_BEACON_BASE)
                     : !state.is(BlockTags.BEACON_BASE_BLOCKS)) {
                  complete = false;
                  break;
               }
            }
         }
         if (!complete) {
            break;
         }
         level = layer;
      }
      return level;
   }

   private void scanSupportBeacons() {
      this.connected.entrySet().removeIf(entry -> {
         BlockPos pos = entry.getValue();
         if (!(this.level.getBlockEntity(pos) instanceof SuperSupportBeaconBlockEntity support)) {
            return true;
         }
         BlockPos linkedBeacon = support.getConnectedBeacon();
         return support.isRemoved() || support.getColor() == null || support.getColor() != entry.getKey()
            || pos.distSqr(this.getBlockPos()) > 25
            || (linkedBeacon != null && !this.getBlockPos().equals(linkedBeacon));
      });

      BlockPos origin = this.getBlockPos();
      for (int x = origin.getX() - 5; x <= origin.getX() + 5; x++) {
         for (int y = origin.getY() - 5; y <= origin.getY() + 5; y++) {
            for (int z = origin.getZ() - 5; z <= origin.getZ() + 5; z++) {
               BlockPos pos = new BlockPos(x, y, z);
               if (pos.distSqr(origin) > 25) {
                  continue;
               }
               if (this.level.getBlockEntity(pos) instanceof SuperSupportBeaconBlockEntity support
                     && !support.isRemoved() && support.getColor() != null
                     && (support.getConnectedBeacon() == null || origin.equals(support.getConnectedBeacon()))) {
                  // Register the support before it can validate this main beacon.
                  // Its own link check uses isConnected(origin), so requiring the
                  // support to already point back here would create a connection
                  // deadlock on newly placed support beacons.
                  this.connected.putIfAbsent(support.getColor(), pos.immutable());
               }
            }
         }
      }
   }

   public boolean isConnected(BlockPos pos) {
      return this.connected.containsValue(pos);
   }

   public Map<Color, BlockPos> getConnected() {
      return Map.copyOf(this.connected);
   }

   @Override
   protected void applyEffect(ServerLevel level) {
      if (this.effect == null || this.beaconLevel <= 0) {
         return;
      }
      // The original main beacon uses a 128-block horizontal AABB, extending
      // from the world floor to the current build ceiling (not a spherical radius).
      AABB workingArea = new AABB(this.getBlockPos()).inflate(EFFECT_RADIUS)
         .expandTowards(0.0D, (double) level.getMaxBuildHeight(), 0.0D);
      for (Player player : level.getEntitiesOfClass(Player.class, workingArea)) {
         player.addEffect(new MobEffectInstance(this.effect, EFFECT_DURATION, this.beaconLevel - 1, true, true));
      }
   }

   @Override
   public int[] getBeamColor() {
      return new int[]{14, 62, 232};
   }

   @Override
   public float getThickness() {
      return 0.25F;
   }

   @Override
   public float getOuterThickness() {
      return 0.45F;
   }

   public List<Holder<MobEffect>> getValidEffects() {
      return List.of(
         MobEffects.DAMAGE_BOOST,
         MobEffects.DAMAGE_RESISTANCE,
         MobEffects.DIG_SPEED,
         MobEffects.JUMP,
         MobEffects.MOVEMENT_SPEED,
         MobEffects.NIGHT_VISION,
         MobEffects.REGENERATION,
         MobEffects.SATURATION
      );
   }

   public enum Color {
      AQUA(5, 255, 255),
      GREEN(26, 255, 0),
      GRAY(255, 255, 255),
      RED(240, 39, 7);

      private final int red;
      private final int green;
      private final int blue;

      Color(int red, int green, int blue) {
         this.red = red;
         this.green = green;
         this.blue = blue;
      }

      public int red() { return this.red; }
      public int green() { return this.green; }
      public int blue() { return this.blue; }
   }
}
