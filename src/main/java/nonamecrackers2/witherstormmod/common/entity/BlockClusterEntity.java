package nonamecrackers2.witherstormmod.common.entity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredPhlegmBlockEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.config.FormidibombClientConfig;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;

/**
 * A chunk of terrain torn out of the world and carried towards the storm. Blocks are stored relative to
 * the entity's centre and synced as one compound tag (packed positions plus block state ids).
 */
public class BlockClusterEntity extends Entity {
   private static final TagKey<Block> WITHER_STORM_BLOCK_BLACKLIST = TagKey.create(
      Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm_block_blacklist")
   );
   private static final TagKey<Block> WITHER_STORM_SMALL_CLUSTER_BLACKLIST = TagKey.create(
      Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm_small_cluster_blacklist")
   );
   private static final TagKey<Block> BLOCK_CLUSTERS_CANNOT_PLACE = TagKey.create(
      Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("witherstormmod", "block_clusters_cannot_place")
   );
   private static final EntityDataAccessor<CompoundTag> BLOCKS = SynchedEntityData.defineId(BlockClusterEntity.class, EntityDataSerializers.COMPOUND_TAG);
   private static final EntityDataAccessor<CompoundTag> TILE_DATA = SynchedEntityData.defineId(BlockClusterEntity.class, EntityDataSerializers.COMPOUND_TAG);
   private static final EntityDataAccessor<Integer> DIAMETER = SynchedEntityData.defineId(BlockClusterEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> X_SIZE = SynchedEntityData.defineId(BlockClusterEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> Y_SIZE = SynchedEntityData.defineId(BlockClusterEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> Z_SIZE = SynchedEntityData.defineId(BlockClusterEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Boolean> PHYSICS = SynchedEntityData.defineId(BlockClusterEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> FORCE_RENDER = SynchedEntityData.defineId(BlockClusterEntity.class, EntityDataSerializers.BOOLEAN);
   private static final int MAX_LIFETIME = 2400;
   private Map<BlockPos, BlockState> blocks = new HashMap<>();
   /** Incremented whenever the synchronized block payload is replaced; used by client render caches. */
   private long blocksRevision;
   private Map<BlockPos, CompoundTag> blockEntityData = new HashMap<>();
   private boolean phlegmPayload;
   private int phlegmExperienceDivisor = 1;
   private BlockPos origin = BlockPos.ZERO;
   private boolean hasOrigin;
   private UUID stormOwner;
   private int shakeTime;
   private boolean debris;
   private float xSpin, ySpin, xSpinO, ySpinO;
   private float shakeX, shakeZ, shakeXO, shakeZO;
   private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> SHAKE_TIME =
      net.minecraft.network.syncher.SynchedEntityData.defineId(BlockClusterEntity.class, net.minecraft.network.syncher.EntityDataSerializers.INT);
   private static final EntityDataAccessor<BlockPos> START_POS =
      SynchedEntityData.defineId(BlockClusterEntity.class, EntityDataSerializers.BLOCK_POS);
   private static final net.minecraft.network.syncher.EntityDataAccessor<java.util.Optional<BlockPos>> FADE_POS =
      SynchedEntityData.defineId(BlockClusterEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
   private static final EntityDataAccessor<Float> FADE_STRENGTH =
      SynchedEntityData.defineId(BlockClusterEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> FADE_DISTANCE_OFFSET =
      SynchedEntityData.defineId(BlockClusterEntity.class, EntityDataSerializers.INT);
   private static final net.minecraft.network.syncher.EntityDataAccessor<Float> ROTATION_X =
      net.minecraft.network.syncher.SynchedEntityData.defineId(BlockClusterEntity.class, net.minecraft.network.syncher.EntityDataSerializers.FLOAT);
   private static final net.minecraft.network.syncher.EntityDataAccessor<Float> ROTATION_Y =
      net.minecraft.network.syncher.SynchedEntityData.defineId(BlockClusterEntity.class, net.minecraft.network.syncher.EntityDataSerializers.FLOAT);
   private boolean countsAsConsumption = true;
   private boolean shouldCrumble;
   private boolean createdFromTractorBeam;
   private boolean createdFromFallingBlock;
   private int headCreatedFrom = -1;
   private double tractorBeamDistanceThreshold;
   /** Original BlockClusterEntity.time counter; Beacon resummon clusters start at 200. */
   private int clusterAge;
   private boolean dropItems;
   private float fadeAmount = 1.0F;
   private float fadeAmountO = 1.0F;

   public BlockClusterEntity(EntityType<? extends BlockClusterEntity> type, Level level) {
      super(type, level);
      // The reference enables cluster collision/physics by default. Gravity is applied
      // explicitly in tick(), matching its fixed -0.04 vertical acceleration.
      this.noPhysics = false;
      this.dropItems = WitherStormModConfig.BLOCK_CLUSTERS_DROP_ITEMS.get();
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      builder.define(BLOCKS, new CompoundTag());
      builder.define(TILE_DATA, new CompoundTag());
      builder.define(DIAMETER, 1);
      builder.define(X_SIZE, 1.0F);
      builder.define(Y_SIZE, 1.0F);
      builder.define(Z_SIZE, 1.0F);
      builder.define(PHYSICS, true);
      builder.define(FORCE_RENDER, false);
      builder.define(SHAKE_TIME, 0);
      builder.define(START_POS, BlockPos.ZERO);
      builder.define(FADE_POS, java.util.Optional.empty());
      builder.define(FADE_STRENGTH, 10.0F);
      builder.define(FADE_DISTANCE_OFFSET, 0);
      builder.define(ROTATION_X, 0.0F);
      builder.define(ROTATION_Y, 0.0F);
   }

   @Override
   public EntityDimensions getDimensions(Pose pose) {
      return EntityDimensions.scalable(Math.max(0.1F, Math.max(entityData.get(X_SIZE), entityData.get(Z_SIZE))), Math.max(0.1F, entityData.get(Y_SIZE)));
   }

   @Override
   protected net.minecraft.world.phys.AABB makeBoundingBox() {
      double width = Math.max(0.1F, entityData.get(X_SIZE));
      double height = Math.max(0.1F, entityData.get(Y_SIZE));
      double depth = Math.max(0.1F, entityData.get(Z_SIZE));
      return new net.minecraft.world.phys.AABB(
         getX() - width / 2.0D, getY(), getZ() - depth / 2.0D,
         getX() + width / 2.0D, getY() + height, getZ() + depth / 2.0D);
   }

   private void setClusterSize(float width, float height, float depth) {
      float x = Math.max(0.1F, width);
      float y = Math.max(0.1F, height);
      float z = Math.max(0.1F, depth);
      entityData.set(X_SIZE, x);
      entityData.set(Y_SIZE, y);
      entityData.set(Z_SIZE, z);
      entityData.set(DIAMETER, Math.max(1, Mth.ceil(Math.max(x, Math.max(y, z)))));
      refreshDimensions();
   }

   private void setClusterDiameter(int diameter) {
      int size = Math.max(1, diameter);
      setClusterSize(size, size, size);
   }

   public Map<BlockPos, BlockState> getBlocks() {
      return blocks;
   }

   public long getBlocksRevision() {
      return blocksRevision;
   }

   /** Stores a relative block map, preserving the original cluster extents and centre. */
   public void populate(Map<BlockPos, BlockState> states) {
      if (states.isEmpty()) {
         return;
      }
      int minX = 0, minY = 0, minZ = 0;
      int maxX = 0, maxY = 0, maxZ = 0;
      for (BlockPos pos : states.keySet()) {
         minX = Math.min(minX, pos.getX());
         minY = Math.min(minY, pos.getY());
         minZ = Math.min(minZ, pos.getZ());
         maxX = Math.max(maxX, pos.getX());
         maxY = Math.max(maxY, pos.getY());
         maxZ = Math.max(maxZ, pos.getZ());
      }
      float x = maxX - minX;
      float y = maxY - minY;
      float z = maxZ - minZ;
      setClusterSize(Math.abs(x) + 1.0F, Math.abs(y) + 1.0F, Math.abs(z) + 1.0F);
      setStartPos(BlockPos.containing(
         minX + x / 2.0D, minY + y / 2.0D, minZ + z / 2.0D
      ));
      setBlocks(new HashMap<>(states));
   }

   public boolean createdFromFallingBlock() {
      return this.createdFromFallingBlock;
   }

   public void setCreatedFromFallingBlock(boolean createdFromFallingBlock) {
      this.createdFromFallingBlock = createdFromFallingBlock;
   }

   /** Block-entity payloads keyed by the same cluster-relative positions as the block states. */
   public Map<BlockPos, CompoundTag> getBlockEntityData() {
      return blockEntityData;
   }

   private void syncBlockEntityData() {
      CompoundTag packed = new CompoundTag();
      for (Map.Entry<BlockPos, CompoundTag> entry : blockEntityData.entrySet()) {
         packed.put(Long.toString(entry.getKey().asLong()), entry.getValue().copy());
      }
      entityData.set(TILE_DATA, packed);
   }

   private static Map<BlockPos, CompoundTag> decodeBlockEntityData(CompoundTag packed) {
      Map<BlockPos, CompoundTag> result = new HashMap<>();
      for (String key : packed.getAllKeys()) {
         try {
            result.put(BlockPos.of(Long.parseLong(key)), packed.getCompound(key).copy());
         } catch (NumberFormatException ignored) {
            // Ignore malformed entries from an incompatible or damaged entity payload.
         }
      }
      return result;
   }

   public int getBlockCount() {
      return blocks.size();
   }

   /**
    * Converts this cluster into a falling Phlegm gravestone. Unlike Storm terrain
    * clusters, its block-entity payload is intentionally carried until the cluster
    * lands, then restored into the newly placed Phlegm blocks.
    */
   public void populatePhlegmPayload(Map<BlockPos, BlockState> states, Map<BlockPos, CompoundTag> tileData) {
      this.populatePhlegmPayload(states, tileData, tileData.size());
   }

   public void populatePhlegmPayload(Map<BlockPos, BlockState> states, Map<BlockPos, CompoundTag> tileData,
         int experienceDivisor) {
      this.phlegmExperienceDivisor = Math.max(1, experienceDivisor);
      this.phlegmPayload = true;
      this.setPhysics(true);
      this.hasOrigin = false;
      this.stormOwner = null;
      this.blockEntityData = new HashMap<>();
      for (Map.Entry<BlockPos, CompoundTag> entry : tileData.entrySet()) {
         this.blockEntityData.put(entry.getKey().immutable(), entry.getValue().copy());
      }
      this.syncBlockEntityData();
      this.setClusterDiameter(3);
      this.setBlocks(new HashMap<>(states));
      this.setNoGravity(true);
   }

   /** Adds experience to the Phlegm inventories carried by this gravestone. */
   public void addStoredExperience(int experience) {
      if (!this.phlegmPayload || experience <= 0 || this.blockEntityData.isEmpty()) {
         return;
      }

      // Match the reference: divide before filtering empty inventory partitions,
      // then give every surviving Phlegm block the same quotient without remainder.
      int perBlock = experience / Math.max(1, this.phlegmExperienceDivisor);
      if (perBlock <= 0) {
         return;
      }
      for (CompoundTag data : this.blockEntityData.values()) {
         long total = (long)data.getInt("StoredXp") + perBlock;
         data.putInt("StoredXp", (int)Math.min(Integer.MAX_VALUE, total));
      }
      this.syncBlockEntityData();
   }

   public void setPhysics(boolean enabled) {
      entityData.set(PHYSICS, enabled);
      this.noPhysics = !enabled;
   }

   public boolean physicsEnabled() {
      return entityData.get(PHYSICS);
   }

   /** Original per-cluster override for the client block-cluster rendering option. */
   public boolean forceRender() {
      return entityData.get(FORCE_RENDER);
   }

   public void setForceRender(boolean force) {
      entityData.set(FORCE_RENDER, force);
   }

   public void setTime(int time) { this.clusterAge = Math.max(0, time); }
   public int getTime() { return this.clusterAge; }

   public void setStartPos(BlockPos pos) { entityData.set(START_POS, pos.immutable()); }
   public BlockPos getStartPos() { return entityData.get(START_POS); }

   public void setFadePos(BlockPos pos) {
      entityData.set(FADE_POS, java.util.Optional.ofNullable(pos == null ? null : pos.immutable()));
   }
   @javax.annotation.Nullable
   public BlockPos getFadePos() { return entityData.get(FADE_POS).orElse(null); }
   public void setFadeStrength(float strength) { entityData.set(FADE_STRENGTH, strength); }
   public float getFadeStrength() { return entityData.get(FADE_STRENGTH); }
   public void setFadeDistanceOffset(int offset) { entityData.set(FADE_DISTANCE_OFFSET, offset); }
   public int getFadeDistanceOffset() { return entityData.get(FADE_DISTANCE_OFFSET); }

   /** Mirrors the original client fade interpolation, driven by start-to-destination distance. */
   private void calculateFade() {
      if (!level().isClientSide || !FormidibombClientConfig.BLOCK_CLUSTER_RENDERING.get() || shakeTime > 0) return;
      fadeAmountO = fadeAmount;
      BlockPos point = getFadePos();
      if (point != null) {
         double offset = getFadeDistanceOffset();
         double distanceFromCreationToFade = Math.sqrt(getStartPos().distSqr(point)) - offset;
         double distance = Math.max(0.0D,
            net.minecraft.world.phys.Vec3.atCenterOf(point).distanceTo(position()) - offset);
         double fadeRange = Math.min(distanceFromCreationToFade, getFadeStrength());
         fadeAmount = fadeRange <= 0.0D ? 0.0F : (float)Math.min(1.0D, distance / fadeRange);
      }
   }

   public float getFadeAmount(float partialTick) {
      return Mth.lerp(partialTick, fadeAmountO, fadeAmount);
   }

   public void setShakeTime(int ticks) {
      this.shakeTime = ticks;
      entityData.set(SHAKE_TIME, ticks);
   }

   public void setRotationDelta(float x, float y) {
      entityData.set(ROTATION_X, x);
      entityData.set(ROTATION_Y, y);
   }

   /** The original updates shake before movement and rotation after the base entity tick. */
   private void tickShake() {
      shakeXO = shakeX;
      shakeZO = shakeZ;
      if (shakeTime > 0) {
         shakeX = net.minecraft.util.Mth.cos(shakeTime * 4.5F) * 0.05F + (random.nextFloat() - 0.5F) * 0.05F;
         shakeZ = net.minecraft.util.Mth.sin(shakeTime * 3.5F) * 0.15F + (random.nextFloat() - 0.5F) * 0.2F;
         shakeTime--;
         if (shakeTime == 0) {
            setShakeTime(0);
         }
      } else {
         shakeX = 0.0F;
         shakeZ = 0.0F;
      }
   }

   private void advanceClusterRotation() {
      xSpinO = xSpin;
      ySpinO = ySpin;
      if (shakeTime <= 0) {
         xSpin += entityData.get(ROTATION_X);
         ySpin += entityData.get(ROTATION_Y);
      }
   }

   public void setSink(int sink) {
      this.clusterSink = sink;
   }

   public int getSink() {
      return this.clusterSink;
   }

   public void setAntiStacking(boolean antiStacking) {
      this.antiStacking = antiStacking;
   }

   public boolean antiStacking() {
      return this.antiStacking;
   }

   public void setResetGravityOnLoad(boolean resetGravity) {
      this.resetGravityOnLoad = resetGravity;
   }

   /** Turns a floating cluster back into blocks where it currently is. */
   public void placeNow() {
      if (!level().isClientSide) placeAtCurrentPosition();
   }

   /** Places a landed cluster using the reference's position-relative placement rules. */
   private void placeAtCurrentPosition() {
      Map<BlockPos, BlockState> payload = new HashMap<>(this.blocks);
      Map<BlockPos, CompoundTag> tilePayload = new HashMap<>();
      for (Map.Entry<BlockPos, CompoundTag> entry : this.blockEntityData.entrySet()) {
         tilePayload.put(entry.getKey(), entry.getValue().copy());
      }

      BlockPos base = this.blockPosition();
      if (this.antiStacking) {
         BlockPos scan = base;
         BlockState scanState = level().getBlockState(scan);
         for (int i = 0; i < 50 && scanState.isAir(); i++) {
            scan = scan.below();
            scanState = level().getBlockState(scan);
         }
         base = base.atY(scan.getY());
      }

      // Clear the entity payload before discard so the safety removal hook does not
      // restore it to its original extraction location instead of its landing site.
      setBlocks(new HashMap<>());
      this.blockEntityData.clear();
      syncBlockEntityData();
      this.hasOrigin = false;
      this.stormOwner = null;
      discard();

      int verticalOffset = Mth.floor(this.getBbHeight() / 2.0D - 0.5D);
      for (Map.Entry<BlockPos, BlockState> entry : payload.entrySet()) {
         BlockPos relative = entry.getKey();
         BlockState state = entry.getValue();
         BlockPos placementPos = base.offset(relative.getX(), relative.getY() - this.clusterSink, relative.getZ())
            .above(verticalOffset);

         boolean canPlace = level().getBlockEntity(placementPos) == null
            && !level().getBlockState(placementPos).is(BlockTags.FIRE)
            && !state.is(BLOCK_CLUSTERS_CANNOT_PLACE)
            && level().setBlock(placementPos, state, 3);

         if (canPlace) {
            CompoundTag tileData = tilePayload.get(relative);
            if (state.hasBlockEntity() && tileData != null) {
               BlockEntity blockEntity = level().getBlockEntity(placementPos);
               if (blockEntity != null) {
                  CompoundTag data = tileData.copy();
                  data.putInt("x", placementPos.getX());
                  data.putInt("y", placementPos.getY());
                  data.putInt("z", placementPos.getZ());
                  BlockEntity.addEntityType(data, blockEntity.getType());
                  blockEntity.loadWithComponents(data, level().registryAccess());
                  blockEntity.setChanged();
               }
            }
            level().blockUpdated(placementPos, state.getBlock());
         } else if (this.dropItems && level().getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)) {
            ItemStack stack = new ItemStack(state.getBlock());
            if (!stack.isEmpty()) {
               ItemEntity item = new ItemEntity(level(), placementPos.getX(), placementPos.getY(),
                  placementPos.getZ(), stack);
               item.setDefaultPickUpDelay();
               level().addFreshEntity(item);
            }
         }
      }
   }

   public boolean hasRotationDelta() {
      return entityData.get(ROTATION_X) != 0.0F || entityData.get(ROTATION_Y) != 0.0F;
   }

   public float getSpinX(float pt) { return net.minecraft.util.Mth.lerp(pt, xSpinO, xSpin); }
   public float getSpinY(float pt) { return net.minecraft.util.Mth.lerp(pt, ySpinO, ySpin); }
   public float getShakeX(float pt) { return net.minecraft.util.Mth.lerp(pt, shakeXO, shakeX); }
   public float getShakeZ(float pt) { return net.minecraft.util.Mth.lerp(pt, shakeZO, shakeZ); }

   public boolean isShaking() {
      return this.shakeTime > 0;
   }

   public void setCountsAsConsumption(boolean counts) {
      this.countsAsConsumption = counts;
   }

   public boolean countsAsConsumption() {
      return this.countsAsConsumption;
   }

   public void setShouldCrumble(boolean shouldCrumble) {
      this.shouldCrumble = shouldCrumble;
   }

   public boolean shouldCrumble() {
      return this.shouldCrumble;
   }

   public void setCreatedFromTractorBeam(boolean createdFromTractorBeam) {
      this.createdFromTractorBeam = createdFromTractorBeam;
   }

   public boolean createdFromTractorBeam() {
      return this.createdFromTractorBeam;
   }

   public int getHeadCreatedFrom() {
      return this.headCreatedFrom;
   }

   public void setHeadCreatedFrom(int head) {
      this.headCreatedFrom = head;
   }

   public double getTractorBeamDistanceThreshold() {
      return this.tractorBeamDistanceThreshold;
   }

   public void setTractorBeamDistanceThreshold(double threshold) {
      this.tractorBeamDistanceThreshold = threshold;
   }

   public double getStormPullSpeed(WitherStormEntity storm, double distance) {
      double speed;
      if (storm.getPhase() <= 3) {
         speed = 0.125D;
      } else {
         speed = distance >= 240.0D && !createdFromTractorBeam() ? 0.375D : 0.0625D;
      }
      speed += getTime() * 0.005D;
      double modifier = createdFromTractorBeam()
         ? WitherStormModConfig.TRACTOR_BEAM_CLUSTER_SPEED_MODIFIER.get()
         : WitherStormModConfig.BLOCK_CLUSTER_PULL_SPEED_MODIFIER.get();
      speed *= modifier;
      return speed * Mth.clamp(distance / modifier, 0.1D, 1.0D);
   }

   public Vec3 applyStormPullBehavior(WitherStormEntity storm, Vec3 absorptionPoint, Vec3 defaultVelocity) {
      setFadePos(storm.blockPosition());
      if (storm.getPhase() > 3) {
         setFadeStrength(75.0F);
         setFadeDistanceOffset(20);
      }
      Vec3 delta = absorptionPoint.subtract(position());
      double distance = delta.length();
      if (distance <= storm.getUnmodifiedWidth() * 1.5D || distance < 1.0E-7D) return defaultVelocity;

      double rotationBase = 2.0E-4D + getTime() * 15.0D * 4.0D;
      double clusterSize = Math.pow(Math.max(1, getBlockCount()), -0.25D);
      double rotationSpeed = storm.getPhase() <= 3
         ? Math.min(rotationBase * 10000.0D + getTime() * 15.0D * clusterSize, clusterSize)
         : Math.min(rotationBase + getTime() * 15.0D * clusterSize, clusterSize);
      if (rotationSpeed > 5.0D && storm.getPhase() >= 4) rotationSpeed = 5.0D;
      else if (rotationSpeed > 2.0D && storm.getPhase() <= 3) rotationSpeed = 2.0D;
      if (storm.getPhase() <= 3) rotationSpeed = 0.2D;

      if (createdFromTractorBeam() && position().distanceTo(storm.getEyePosition()) > 25.0D) {
         int head = getHeadCreatedFrom();
         if (head >= 0 && storm.tractorBeamActive(head)) {
            Vec3 beamPoint = storm.closestBeamPoint(head, position(), 0.0D);
            double distanceToBeam = position().distanceTo(beamPoint);
            double distanceFromHead = position().distanceTo(storm.getHeadPos(head));
            double tractDistance = 4.0D * ((distanceFromHead + 20.0D) * 0.015D);
            double threshold = getTractorBeamDistanceThreshold()
               * Mth.clamp((distanceFromHead - 60.0D) * 0.1D, 0.0D, 1.0D);
            double alignSpeed = Mth.clamp(distanceToBeam + threshold - tractDistance, 0.0D, 4.0D);
            Vec3 alignment = distanceToBeam > 1.0E-7D
               ? beamPoint.subtract(position()).scale(alignSpeed / distanceToBeam)
               : Vec3.ZERO;
            Vec3 toHead = storm.getHeadPos(head).subtract(position());
            Vec3 headVelocity = toHead.lengthSqr() > 1.0E-8D
               ? toHead.normalize().scale(defaultVelocity.length())
               : Vec3.ZERO;
            return headVelocity.add(alignment);
         }
      }

      boolean counterClockwise = WitherStormModConfig.CAN_CLUSTERS_SPIRAL_COUNTER_CLOCKWISE.get()
         && getTags().contains("RotateClockwise");
      Vec3 axis = new Vec3(0.0D, counterClockwise ? 1.0D : -1.0D, 0.0D);
      Vec3 rotation = delta.normalize().cross(axis);
      if (rotation.lengthSqr() > 1.0E-8D) {
         return defaultVelocity.add(rotation.normalize().scale(rotationSpeed));
      }
      return defaultVelocity;
   }

   /** Split the negative half-space into a second cluster without losing block-entity data. */
   public BlockClusterEntity splitAt(Direction.Axis axis) {
      Map<BlockPos, BlockState> remaining = new HashMap<>(this.blocks);
      Map<BlockPos, BlockState> separated = new HashMap<>();
      for (Map.Entry<BlockPos, BlockState> entry : this.blocks.entrySet()) {
         BlockPos relative = entry.getKey();
         int coordinate = switch (axis) {
            case X -> relative.getX();
            case Y -> relative.getY();
            case Z -> relative.getZ();
         };
         if (coordinate < 0) separated.put(relative, entry.getValue());
      }
      if (separated.isEmpty() || separated.size() == remaining.size()) return null;

      separated.keySet().forEach(remaining::remove);
      Map<BlockPos, CompoundTag> remainingTiles = new HashMap<>();
      Map<BlockPos, CompoundTag> separatedTiles = new HashMap<>();
      for (Map.Entry<BlockPos, CompoundTag> entry : this.blockEntityData.entrySet()) {
         if (separated.containsKey(entry.getKey())) separatedTiles.put(entry.getKey(), entry.getValue().copy());
         else if (remaining.containsKey(entry.getKey())) remainingTiles.put(entry.getKey(), entry.getValue().copy());
      }

      BlockClusterEntity child = WitherStormModEntityTypes.BLOCK_CLUSTER.get().create(level());
      if (child == null) return null;
      if (getBlockCount() < 10) setShouldCrumble(false);

      setBlocks(remaining);
      this.blockEntityData = remainingTiles;
      syncBlockEntityData();

      child.setClusterSize(entityData.get(X_SIZE), entityData.get(Y_SIZE), entityData.get(Z_SIZE));
      child.setStartPos(getStartPos());
      child.setBlocks(separated);
      child.blockEntityData = separatedTiles;
      child.syncBlockEntityData();
      child.setPos(position());
      child.setNoGravity(isNoGravity());
      child.setPhysics(physicsEnabled());
      child.setRotationDelta(entityData.get(ROTATION_X), entityData.get(ROTATION_Y));
      child.setDeltaMovement(getDeltaMovement().scale(0.8D));
      child.setShouldCrumble(shouldCrumble());
      child.setCreatedFromTractorBeam(createdFromTractorBeam());
      child.setHeadCreatedFrom(getHeadCreatedFrom());
      child.setTractorBeamDistanceThreshold(getTractorBeamDistanceThreshold());
      child.setFadePos(getFadePos());
      child.setFadeDistanceOffset(getFadeDistanceOffset());
      child.setFadeStrength(getFadeStrength());
      child.setStormOwner(stormOwner);
      child.hasOrigin = hasOrigin;
      child.origin = origin;
      child.setCountsAsConsumption(countsAsConsumption);
      child.setDropItems(dropItems);
      return child;
   }

   public void setDropItems(boolean dropItems) {
      this.dropItems = dropItems;
   }

   public boolean shouldDropItems() {
      return this.dropItems;
   }

   public void setStormOwner(UUID owner) {
      stormOwner = owner;
   }

   public boolean isOwnedBy(UUID owner) {
      return stormOwner != null && stormOwner.equals(owner);
   }

   /** Releases this cluster when its owning Storm is removed. */
   public void releaseFromStorm() {
      if (level().isClientSide) return;
      stormOwner = null;
      if (restoreToOrigin()) {
         discard();
      }
      // If the origin is unloaded, the normal lifetime path will retry once it is available.
   }

   /** Removes this cluster because the Storm has successfully absorbed its contents. */
   public void consumeByStorm() {
      discardPayloadFromStorm();
   }

   /** Destroys a Storm-owned cluster during the owner's removal without restoring its blocks. */
   public void destroyFromStormRemoval() {
      discardPayloadFromStorm();
   }

   private void discardPayloadFromStorm() {
      if (level().isClientSide) return;
      setBlocks(new HashMap<>());
      this.blockEntityData.clear();
      this.syncBlockEntityData();
      this.phlegmPayload = false;
      hasOrigin = false;
      stormOwner = null;
      discard();
   }

   /** Takes every breakable block within the radius out of the world and stores it in the cluster. */
   public void populateWithRadius(BlockPos center, float radius) {
      populateWithRadius(center, radius, false, state -> true);
   }

   public void populateWithRadius(BlockPos center, float radius, boolean smallBlacklist) {
      populateWithRadius(center, radius, smallBlacklist, state -> true);
   }

   /** Applies the source's original per-block predicate while extracting the cluster. */
   public void populateWithRadius(BlockPos center, float radius, boolean smallBlacklist, Predicate<BlockState> blockFilter) {
      origin = center.immutable();
      hasOrigin = true;
      setStartPos(origin);
      int r = Mth.ceil(radius);
      // Match the original cluster's physical dimensions and position: its bounding-box
      // centre stays on the extracted block while its feet are offset by half the size.
      setClusterDiameter(Math.max(1, r * 2 - 1));
      setPos(center.getX() + 0.5, center.getY() - getBbHeight() / 2.0 + 0.5, center.getZ() + 0.5);
      Map<BlockPos, BlockState> taken = new HashMap<>();
      Map<BlockPos, CompoundTag> capturedTileData = new HashMap<>();
      for (int x = -r; x <= r; x++) {
         for (int y = -r; y <= r; y++) {
            for (int z = -r; z <= r; z++) {
               if (Mth.sqrt((float)(x * x + y * y + z * z)) >= radius) continue;
               BlockPos pos = center.offset(x, y, z);
               if (!level().isLoaded(pos)) continue;
               BlockState state = level().getBlockState(pos);
               // Match the reference: source-specific validity is expressed by the
               // blacklist tags and source predicate, not by destroy speed or fluid type.
               if (state.isAir() || state.is(WITHER_STORM_BLOCK_BLACKLIST)
                     || (smallBlacklist && state.is(WITHER_STORM_SMALL_CLUSTER_BLACKLIST))
                     || !blockFilter.test(state)) continue;
               taken.put(new BlockPos(x, y, z), state);
            }
         }
      }
      Map<BlockPos, BlockState> removed = new HashMap<>();
      for (Map.Entry<BlockPos, BlockState> entry : taken.entrySet()) {
         BlockPos worldPos = center.offset(entry.getKey());
         BlockEntity blockEntity = level().getBlockEntity(worldPos);
         CompoundTag tileData = blockEntity == null ? null : blockEntity.saveWithFullMetadata(level().registryAccess());
         if (level().setBlock(worldPos, Blocks.AIR.defaultBlockState(), 3)) {
            removed.put(entry.getKey(), entry.getValue());
            if (tileData != null) capturedTileData.put(entry.getKey(), tileData);
         }
      }
      setBlocks(removed);
      this.blockEntityData = capturedTileData;
      syncBlockEntityData();
   }

   /**
    * Extracts the original podium volume into one persistent movable cluster.
    * Positions are stored relative to the centre so the block renderer rotates
    * and translates the complete platform as a single object.
    */
   public void populateBox(BlockPos min, BlockPos max) {
      if (level().isClientSide) return;
      int width = max.getX() - min.getX() + 1;
      int height = max.getY() - min.getY() + 1;
      int depth = max.getZ() - min.getZ() + 1;
      BlockPos center = new BlockPos(
         min.getX() + (width - 1) / 2,
         min.getY() + (height - 1) / 2,
         min.getZ() + (depth - 1) / 2);
      origin = center.immutable();
      hasOrigin = true;
      setStartPos(center);
      setClusterSize(width, height, depth);
      // The entity's X/Z position is the geometric centre of the box; the stored
      // block offsets and fade origin use the reference's integer centre block.
      setPos(min.getX() + width / 2.0D, min.getY(), min.getZ() + depth / 2.0D);
      Map<BlockPos, BlockState> removed = new HashMap<>();
      Map<BlockPos, CompoundTag> capturedTileData = new HashMap<>();
      for (int x = min.getX(); x <= max.getX(); x++) {
         for (int y = min.getY(); y <= max.getY(); y++) {
            for (int z = min.getZ(); z <= max.getZ(); z++) {
               BlockPos worldPos = new BlockPos(x, y, z);
               if (!level().isLoaded(worldPos)) continue;
               BlockState state = level().getBlockState(worldPos);
               if (state.isAir() || state.is(WITHER_STORM_BLOCK_BLACKLIST)
                     || state.getBlock() instanceof LiquidBlock || state.getDestroySpeed(level(), worldPos) < 0.0F) continue;
               BlockPos relative = worldPos.subtract(center);
               BlockEntity blockEntity = level().getBlockEntity(worldPos);
               CompoundTag tileData = blockEntity == null ? null : blockEntity.saveWithFullMetadata(level().registryAccess());
               if (level().setBlock(worldPos, Blocks.AIR.defaultBlockState(), 3)) {
                  removed.put(relative, state);
                  if (tileData != null) capturedTileData.put(relative, tileData);
               }
            }
         }
      }
      setBlocks(removed);
      this.blockEntityData = capturedTileData;
      syncBlockEntityData();
   }

   private void setBlocks(Map<BlockPos, BlockState> map) {
      blocks = map;
      blocksRevision++;
      long[] positions = new long[map.size()];
      int[] states = new int[map.size()];
      int i = 0;
      for (Map.Entry<BlockPos, BlockState> entry : map.entrySet()) {
         positions[i] = entry.getKey().asLong();
         states[i] = Block.BLOCK_STATE_REGISTRY.getId(entry.getValue());
         i++;
      }
      CompoundTag tag = new CompoundTag();
      tag.putLongArray("Pos", positions);
      tag.putIntArray("State", states);
      entityData.set(BLOCKS, tag);
   }

   private static Map<BlockPos, BlockState> decode(CompoundTag tag) {
      Map<BlockPos, BlockState> map = new HashMap<>();
      long[] positions = tag.getLongArray("Pos");
      int[] states = tag.getIntArray("State");
      for (int i = 0; i < Math.min(positions.length, states.length); i++) {
         BlockState state = Block.BLOCK_STATE_REGISTRY.byId(states[i]);
         if (state != null) {
            map.put(BlockPos.of(positions[i]), state);
         }
      }
      return map;
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
      super.onSyncedDataUpdated(accessor);
      if (level().isClientSide && SHAKE_TIME.equals(accessor)) {
         this.shakeTime = entityData.get(SHAKE_TIME);
      }
      if (level().isClientSide && (START_POS.equals(accessor) || FADE_POS.equals(accessor)
            || FADE_STRENGTH.equals(accessor) || FADE_DISTANCE_OFFSET.equals(accessor))) {
         calculateFade();
         fadeAmountO = fadeAmount;
      }
      if (X_SIZE.equals(accessor) || Y_SIZE.equals(accessor) || Z_SIZE.equals(accessor)) {
         refreshDimensions();
      }
      if (PHYSICS.equals(accessor)) {
         this.noPhysics = !entityData.get(PHYSICS);
      }
      if (BLOCKS.equals(accessor)) {
         blocks = decode(entityData.get(BLOCKS));
         blocksRevision++;
      }
      if (TILE_DATA.equals(accessor)) {
         blockEntityData = decodeBlockEntityData(entityData.get(TILE_DATA));
      }
   }

   /**
    * Restores the terrain at its original positions when a cluster expires. If the original
    * positions have since been occupied, the stored blocks are dropped rather than overwriting
    * player/world changes. Returns false while an origin chunk is unloaded so restoration can
    * safely be retried on a later tick.
    */
   public boolean restoreToOrigin() {
      if (level().isClientSide || blocks.isEmpty()) {
         return true;
      }

      BlockPos payloadCenter = this.phlegmPayload
         ? BlockPos.containing(this.getX(), this.getY() + this.getBbHeight() / 2.0D, this.getZ())
         : BlockPos.ZERO;

      if (hasOrigin || this.phlegmPayload) {
         for (BlockPos relative : blocks.keySet()) {
            BlockPos target = this.phlegmPayload ? payloadCenter.offset(relative) : origin.offset(relative);
            if (!level().isLoaded(target)) {
               return false;
            }
         }
      }

      for (Map.Entry<BlockPos, BlockState> entry : blocks.entrySet()) {
         BlockPos relative = entry.getKey();
         BlockPos target = this.phlegmPayload
            ? payloadCenter.offset(relative)
            : hasOrigin ? origin.offset(relative) : blockPosition();
         BlockState state = entry.getValue();
         boolean restored = (hasOrigin || this.phlegmPayload)
            && !state.is(BLOCK_CLUSTERS_CANNOT_PLACE)
            && level().getBlockState(target).isAir()
            && level().setBlock(target, state, 3);

         CompoundTag tileData = this.blockEntityData.get(relative);
         if (restored && tileData != null) {
            BlockEntity blockEntity = level().getBlockEntity(target);
            if (blockEntity == null) {
               level().setBlock(target, Blocks.AIR.defaultBlockState(), 3);
               restored = false;
            } else {
               CompoundTag data = tileData.copy();
               String customName = data.getString("PhlegmClusterName");
               data.putInt("x", target.getX());
               data.putInt("y", target.getY());
               data.putInt("z", target.getZ());
               BlockEntity.addEntityType(data, blockEntity.getType());
               blockEntity.loadWithComponents(data, level().registryAccess());
               if (blockEntity instanceof WitheredPhlegmBlockEntity phlegm && !customName.isBlank()) {
                  phlegm.setClusterName(customName);
               }
               blockEntity.setChanged();
            }
         }

         if (!restored) {
            if (this.phlegmPayload && tileData != null) {
               ItemStack stack = new ItemStack(state.getBlock());
               CompoundTag data = tileData.copy();
               data.putInt("x", target.getX());
               data.putInt("y", target.getY());
               data.putInt("z", target.getZ());
               BlockItem.setBlockEntityData(stack, WitherStormModBlockEntityTypes.WITHERED_PHLEGM.get(), data);
               ItemEntity item = new ItemEntity(level(),
                  target.getX() + 0.5D, target.getY() + 0.5D, target.getZ() + 0.5D, stack);
               item.setDefaultPickUpDelay();
               level().addFreshEntity(item);
            } else if (this.dropItems && level().getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)) {
               // The reference emits one block item, not the block loot table, and
               // only when the optional Block Cluster drop setting is enabled.
               ItemStack stack = new ItemStack(state.getBlock());
               if (!stack.isEmpty()) {
                  ItemEntity item = new ItemEntity(level(), target.getX(), target.getY(), target.getZ(), stack);
                  item.setDefaultPickUpDelay();
                  level().addFreshEntity(item);
               }
            }
         }
      }

      setBlocks(new HashMap<>());
      this.blockEntityData.clear();
      syncBlockEntityData();
      this.phlegmPayload = false;
      hasOrigin = false;
      return true;
   }

   @Override
   public void tick() {
      if (this.phlegmPayload) {
         clusterAge++;
         super.tick();
         if (!level().isClientSide) {
            if (!onGround()) {
               setDeltaMovement(getDeltaMovement().add(0.0D, -0.04D, 0.0D).scale(0.98D));
               move(MoverType.SELF, getDeltaMovement());
            } else if (restoreToOrigin()) {
               discard();
               return;
            }

            if (clusterAge > MAX_LIFETIME && restoreToOrigin()) {
               discard();
            }
         }
         return;
      }

      // Match the reference order: shake and gravity, move, advance the entity's
      // base tick, then rotate/fade and handle server-side landing.
      tickShake();
      // Gravity is independent of PHYSICS and follows Entity.noGravity in the reference.
      if (!isNoGravity()) {
         setDeltaMovement(getDeltaMovement().add(0.0D, -0.04D, 0.0D));
      }

      if (debris && !level().isClientSide
            && (tickCount > 200 || onGround() || getY() < level().getMinBuildHeight())) {
         setBlocks(new HashMap<>());
         this.blockEntityData.clear();
         syncBlockEntityData();
         discard();
         return;
      }

      move(MoverType.SELF, getDeltaMovement());
      clusterAge++;
      this.noPhysics = !physicsEnabled();
      super.tick();
      advanceClusterRotation();
      if (level().isClientSide) {
         calculateFade();
      }

      if (!level().isClientSide) {
         if (blocks.isEmpty()) {
            discard();
            return;
         }

         if (tickCount % 10 == 0 && tickStranded()) {
            return;
         }

         // Original performance option: large ordinary clusters clean up loose, unowned
         // item entities in their bounds. Head tractor-beam clusters are exempt.
         if (WitherStormModConfig.CLUSTERS_REMOVE_ITEMS.get()
               && getBlockCount() != 1 && !createdFromTractorBeam) {
            for (ItemEntity item : level().getEntitiesOfClass(ItemEntity.class, getBoundingBox())) {
               if (item.isAlive() && item.getOwner() == null) {
                  item.discard();
               }
            }
         }

         if (!onGround()) {
            // The reference keeps airborne clusters for 600 ticks while they remain
            // above the dimension's minimum build height, then drops (optionally) and discards them.
            boolean aboveMinimumBuildHeight =
               blockPosition().getY() + getBbHeight() > level().getMinBuildHeight();
            if (aboveMinimumBuildHeight && clusterAge <= 600) {
               return;
            }
            if (this.dropItems && level().getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)) {
               BlockPos base = blockPosition();
               for (Map.Entry<BlockPos, BlockState> entry : blocks.entrySet()) {
                  BlockPos dropPos = base.offset(entry.getKey());
                  ItemStack stack = new ItemStack(entry.getValue().getBlock());
                  if (!stack.isEmpty()) {
                     ItemEntity item = new ItemEntity(level(), dropPos.getX(), dropPos.getY(),
                        dropPos.getZ(), stack);
                     item.setDefaultPickUpDelay();
                     level().addFreshEntity(item);
                  }
               }
            }
            setBlocks(new HashMap<>());
            this.blockEntityData.clear();
            syncBlockEntityData();
            discard();
         } else {
            placeAtCurrentPosition();
         }
      }
   }

   private int strandedTicks;
   private int clusterSink;
   private boolean antiStacking;
   private boolean resetGravityOnLoad = true;

   /** Clusters whose Storm has moved on are drawn back to it, or fall if it is gone or too far. */
   private boolean tickStranded() {
      if (stormOwner == null || isShaking() || !(level() instanceof net.minecraft.server.level.ServerLevel server)) return false;
      Entity owner = server.getEntity(stormOwner);
      double distance = owner == null ? Double.MAX_VALUE : distanceTo(owner);
      boolean stalled = getDeltaMovement().lengthSqr() < 0.0025;
      strandedTicks = stalled || distance > 200.0 || clusterAge > 600 ? strandedTicks + 10 : 0;
      if (strandedTicks < 60) return false;
      if (distance <= 200.0 && clusterAge <= 600) {
         setDeltaMovement(owner.getBoundingBox().getCenter().subtract(position()).normalize().scale(0.6));
         hasImpulse = true;
         return false;
      }
      makeFall(server);
      return true;
   }

   public java.util.UUID getStormOwner() {
      return stormOwner;
   }

   /** Junk shed by a falling Storm; it tumbles down and vanishes. */
   public void makeDebris(net.minecraft.util.RandomSource random) {
      // The original death-cluster JUNK table is weighted toward tainted terrain, not vanilla stone.
      net.minecraft.world.level.block.Block[] junk = {
         WitherStormModBlocks.TAINTED_FLESH_BLOCK.get(), WitherStormModBlocks.TAINTED_FLESH_BLOCK.get(),
         WitherStormModBlocks.TAINTED_FLESH_BLOCK.get(), WitherStormModBlocks.TAINTED_FLESH_BLOCK.get(),
         WitherStormModBlocks.TAINTED_FLESH_BLOCK.get(), WitherStormModBlocks.TAINTED_FLESH_BLOCK.get(),
         WitherStormModBlocks.TAINTED_FLESH_BLOCK.get(), WitherStormModBlocks.TAINTED_FLESH_BLOCK.get(),
         WitherStormModBlocks.TAINTED_SAND.get(), WitherStormModBlocks.TAINTED_SAND.get(),
         WitherStormModBlocks.TAINTED_SAND.get(), WitherStormModBlocks.TAINTED_SAND.get(),
         WitherStormModBlocks.TAINTED_SAND.get(),
         WitherStormModBlocks.TAINTED_SANDSTONE.get(), WitherStormModBlocks.TAINTED_SANDSTONE.get(),
         WitherStormModBlocks.TAINTED_SANDSTONE.get(),
         WitherStormModBlocks.TAINTED_DIRT.get(), WitherStormModBlocks.TAINTED_DIRT.get(),
         WitherStormModBlocks.TAINTED_DIRT.get(), WitherStormModBlocks.TAINTED_DIRT.get(),
         WitherStormModBlocks.TAINTED_COBBLESTONE.get(), WitherStormModBlocks.TAINTED_COBBLESTONE.get(),
         WitherStormModBlocks.TAINTED_COBBLESTONE.get(), WitherStormModBlocks.TAINTED_COBBLESTONE.get(),
         WitherStormModBlocks.TAINTED_COBBLESTONE.get(), WitherStormModBlocks.TAINTED_COBBLESTONE.get(),
         WitherStormModBlocks.TAINTED_STONE.get(), WitherStormModBlocks.TAINTED_STONE.get(),
         WitherStormModBlocks.TAINTED_STONE.get(), WitherStormModBlocks.TAINTED_STONE.get(),
         WitherStormModBlocks.TAINTED_STONE.get(), WitherStormModBlocks.TAINTED_STONE.get(),
         WitherStormModBlocks.TAINTED_DUST_BLOCK.get(), WitherStormModBlocks.TAINTED_DUST_BLOCK.get(),
         WitherStormModBlocks.TAINTED_GLASS.get(), WitherStormModBlocks.TAINTED_GLASS.get(),
         WitherStormModBlocks.TAINTED_PUMPKIN.get(), WitherStormModBlocks.TAINTED_ZOMBIE_LYING.get(),
         WitherStormModBlocks.TAINTED_BONE_PILE.get(),
         WitherStormModBlocks.TAINTED_WOOD.get(), WitherStormModBlocks.TAINTED_WOOD.get(),
         WitherStormModBlocks.TAINTED_WOOD.get(), WitherStormModBlocks.TAINTED_WOOD.get(),
         WitherStormModBlocks.TAINTED_PLANKS.get(), WitherStormModBlocks.TAINTED_PLANKS.get(),
         WitherStormModBlocks.TAINTED_PLANKS.get(), WitherStormModBlocks.TAINTED_PLANKS.get(),
         WitherStormModBlocks.TAINTED_PLANKS.get(), WitherStormModBlocks.TAINTED_PLANKS.get(),
         WitherStormModBlocks.TAINTED_LOG.get(), WitherStormModBlocks.TAINTED_LOG.get(),
         WitherStormModBlocks.TAINTED_LOG.get(), WitherStormModBlocks.TAINTED_LOG.get(),
         WitherStormModBlocks.TAINTED_LOG.get(), WitherStormModBlocks.TAINTED_LOG.get(),
         WitherStormModBlocks.TAINTED_LEAVES.get(), WitherStormModBlocks.TAINTED_LEAVES.get(),
         WitherStormModBlocks.TAINTED_LEAVES.get(), WitherStormModBlocks.TAINTED_LEAVES.get()
      };
      Map<BlockPos, BlockState> states = new HashMap<>();
      for (BlockPos pos : BlockPos.betweenClosed(-1, -1, -1, 0, 0, 0)) {
         states.put(pos.immutable(), junk[random.nextInt(junk.length)].defaultBlockState());
      }
      setClusterDiameter(2);
      setPhysics(true);
      setBlocks(states);
      debris = true;
      setRotationDelta(random.nextInt(90) * 0.15F, random.nextInt(90) * 0.15F);
   }

   public void dropAll() {
      if (level() instanceof net.minecraft.server.level.ServerLevel server) makeFall(server);
   }

   /** Original "make all fall": turn the blocks into falling blocks wherever there is room. */
   private void makeFall(net.minecraft.server.level.ServerLevel server) {
      for (Map.Entry<BlockPos, net.minecraft.world.level.block.state.BlockState> entry : blocks.entrySet()) {
         BlockPos pos = blockPosition().offset(entry.getKey());
         net.minecraft.world.level.block.state.BlockState there = server.getBlockState(pos);
         if (there.isAir() || !there.getFluidState().isEmpty() && there.canBeReplaced()) {
            net.minecraft.world.entity.item.FallingBlockEntity.fall(server, pos, entry.getValue());
         }
      }
      setBlocks(new HashMap<>());
      discard();
   }

   @Override
   public void remove(Entity.RemovalReason reason) {
      // Chunk unloads must preserve the entity and its payload for saving. For every other
      // removal, put the terrain back first. If an origin chunk is unavailable, keep the
      // cluster alive so its payload is not silently lost.
      if (!level().isClientSide && reason != Entity.RemovalReason.UNLOADED_TO_CHUNK && !blocks.isEmpty()) {
         if (!restoreToOrigin()) {
            return;
         }
      }
      super.remove(reason);
   }

   @Override
   public boolean isPickable() {
      return false;
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag tag) {
      hasOrigin = tag.contains("Origin");
      if (hasOrigin) {
         origin = BlockPos.of(tag.getLong("Origin"));
      }
      setStartPos(tag.contains("StartPos") ? BlockPos.of(tag.getLong("StartPos")) : origin);
      stormOwner = tag.hasUUID("StormOwner") ? tag.getUUID("StormOwner") : null;
      clusterAge = tag.contains("Time") ? Math.max(0, tag.getInt("Time")) : 0;
      setFadePos(tag.contains("StaticFadePos") ? BlockPos.of(tag.getLong("StaticFadePos")) : null);
      setFadeStrength(tag.contains("FadeStrength") ? tag.getFloat("FadeStrength") : 10.0F);
      setFadeDistanceOffset(tag.getInt("FadeDistanceOffset"));
      setSink(tag.getInt("GroundSink"));
      setAntiStacking(tag.getBoolean("AntiStacking"));
      if (tag.contains("XSize") || tag.contains("YSize") || tag.contains("ZSize")) {
         int legacyDiameter = tag.contains("ClusterDiameter") ? tag.getInt("ClusterDiameter") : 1;
         setClusterSize(tag.contains("XSize") ? tag.getFloat("XSize") : legacyDiameter,
            tag.contains("YSize") ? tag.getFloat("YSize") : legacyDiameter,
            tag.contains("ZSize") ? tag.getFloat("ZSize") : legacyDiameter);
      } else if (tag.contains("ClusterDiameter")) {
         setClusterDiameter(tag.getInt("ClusterDiameter"));
      }
      if (tag.contains("Blocks")) {
         setBlocks(decode(tag.getCompound("Blocks")));
      } else {
         setBlocks(new HashMap<>());
      }
      this.phlegmPayload = tag.getBoolean("PhlegmPayload");
      this.phlegmExperienceDivisor = Math.max(1, tag.getInt("PhlegmExperienceDivisor"));
      this.dropItems = tag.contains("DropItems")
         ? tag.getBoolean("DropItems") : WitherStormModConfig.BLOCK_CLUSTERS_DROP_ITEMS.get();
      setShakeTime(tag.getInt("ShakeTime"));
      setShouldCrumble(tag.getBoolean("ShouldCrumble"));
      setCreatedFromTractorBeam(tag.getBoolean("CreatedFromBeam"));
      setCreatedFromFallingBlock(tag.getBoolean("CreatedFromFallingBlock"));
      setHeadCreatedFrom(tag.contains("HeadCreatedFrom") ? tag.getInt("HeadCreatedFrom") : -1);
      setTractorBeamDistanceThreshold(tag.getDouble("TractorBeamDistanceThreshold"));
      setRotationDelta(tag.getFloat("RotationX"), tag.getFloat("RotationY"));
      this.countsAsConsumption = !tag.contains("CountsAsConsumption") || tag.getBoolean("CountsAsConsumption");
      this.blockEntityData = new HashMap<>();
      String tileDataKey = tag.contains("BlockEntityData", Tag.TAG_LIST) ? "BlockEntityData" : "PhlegmTileData";
      if (tag.contains(tileDataKey, Tag.TAG_LIST)) {
         ListTag tileList = tag.getList(tileDataKey, Tag.TAG_COMPOUND);
         for (int i = 0; i < tileList.size(); i++) {
            CompoundTag entry = tileList.getCompound(i);
            this.blockEntityData.put(BlockPos.of(entry.getLong("Pos")), entry.getCompound("Data").copy());
         }
      }
      syncBlockEntityData();
      this.resetGravityOnLoad = tag.getBoolean("ResetGravity");
      if (this.resetGravityOnLoad) {
         this.setNoGravity(false);
      }
      setPhysics(!tag.contains("HasPhysics") || tag.getBoolean("HasPhysics"));
      setForceRender(tag.getBoolean("ForceRender"));
      if (this.phlegmPayload) {
         this.setNoGravity(true);
      }
      // Backward compatibility for clusters saved before their bounds were persisted.
      if (!tag.contains("ClusterDiameter") && !blocks.isEmpty()) {
         int extent = 0;
         for (BlockPos relative : blocks.keySet()) {
            extent = Math.max(extent, Math.max(Math.abs(relative.getX()), Math.max(Math.abs(relative.getY()), Math.abs(relative.getZ()))));
         }
         setClusterDiameter(Math.max(1, extent * 2 + 1));
      }
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag tag) {
      tag.put("Blocks", entityData.get(BLOCKS));
      tag.putInt("ClusterDiameter", entityData.get(DIAMETER));
      tag.putFloat("XSize", entityData.get(X_SIZE));
      tag.putFloat("YSize", entityData.get(Y_SIZE));
      tag.putFloat("ZSize", entityData.get(Z_SIZE));
      tag.putBoolean("PhlegmPayload", this.phlegmPayload);
      tag.putInt("PhlegmExperienceDivisor", this.phlegmExperienceDivisor);
      tag.putBoolean("DropItems", this.dropItems);
      tag.putBoolean("HasPhysics", physicsEnabled());
      tag.putBoolean("ForceRender", forceRender());
      tag.putInt("Time", this.clusterAge);
      tag.putInt("ShakeTime", this.shakeTime);
      tag.putBoolean("ShouldCrumble", this.shouldCrumble);
      tag.putBoolean("CreatedFromBeam", this.createdFromTractorBeam);
      tag.putBoolean("CreatedFromFallingBlock", this.createdFromFallingBlock);
      tag.putInt("HeadCreatedFrom", this.headCreatedFrom);
      tag.putDouble("TractorBeamDistanceThreshold", this.tractorBeamDistanceThreshold);
      tag.putFloat("FadeStrength", getFadeStrength());
      tag.putInt("FadeDistanceOffset", getFadeDistanceOffset());
      tag.putInt("GroundSink", getSink());
      tag.putBoolean("AntiStacking", antiStacking());
      tag.putBoolean("ResetGravity", this.resetGravityOnLoad);
      if (getFadePos() != null) tag.putLong("StaticFadePos", getFadePos().asLong());
      tag.putFloat("RotationX", entityData.get(ROTATION_X));
      tag.putFloat("RotationY", entityData.get(ROTATION_Y));
      tag.putBoolean("CountsAsConsumption", this.countsAsConsumption);
      if (!this.blockEntityData.isEmpty()) {
         ListTag tileList = new ListTag();
         for (Map.Entry<BlockPos, CompoundTag> entry : this.blockEntityData.entrySet()) {
            CompoundTag tile = new CompoundTag();
            tile.putLong("Pos", entry.getKey().asLong());
            tile.put("Data", entry.getValue().copy());
            tileList.add(tile);
         }
         tag.put("BlockEntityData", tileList);
      }
      tag.putLong("StartPos", getStartPos().asLong());
      if (hasOrigin) {
         tag.putLong("Origin", origin.asLong());
      }
      if (stormOwner != null) {
         tag.putUUID("StormOwner", stormOwner);
      }
   }
}
