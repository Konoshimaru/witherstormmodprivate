package nonamecrackers2.witherstormmod.common.entity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;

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
   private static final EntityDataAccessor<Integer> DIAMETER = SynchedEntityData.defineId(BlockClusterEntity.class, EntityDataSerializers.INT);
   private static final int MAX_LIFETIME = 2400;
   private Map<BlockPos, BlockState> blocks = new HashMap<>();
   private BlockPos origin = BlockPos.ZERO;
   private boolean hasOrigin;
   private UUID stormOwner;

   public BlockClusterEntity(EntityType<? extends BlockClusterEntity> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      builder.define(BLOCKS, new CompoundTag());
      builder.define(DIAMETER, 1);
   }

   @Override
   public EntityDimensions getDimensions(Pose pose) {
      int diameter = Math.max(1, entityData.get(DIAMETER));
      return EntityDimensions.scalable((float) diameter, (float) diameter);
   }

   private void setClusterDiameter(int diameter) {
      entityData.set(DIAMETER, Math.max(1, diameter));
      refreshDimensions();
   }

   public Map<BlockPos, BlockState> getBlocks() {
      return blocks;
   }

   public int getBlockCount() {
      return blocks.size();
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
      if (level().isClientSide) return;
      setBlocks(new HashMap<>());
      hasOrigin = false;
      stormOwner = null;
      discard();
   }

   /** Takes every breakable block within the radius out of the world and stores it in the cluster. */
   public void populateWithRadius(BlockPos center, float radius) {
      origin = center.immutable();
      hasOrigin = true;
      int r = Mth.ceil(radius);
      // Match the original cluster's physical dimensions and position: its bounding-box
      // centre stays on the extracted block while its feet are offset by half the size.
      setClusterDiameter(Math.max(1, r * 2 - 1));
      setPos(center.getX() + 0.5, center.getY() - getBbHeight() / 2.0 + 0.5, center.getZ() + 0.5);
      Map<BlockPos, BlockState> taken = new HashMap<>();
      for (int x = -r; x <= r; x++) {
         for (int y = -r; y <= r; y++) {
            for (int z = -r; z <= r; z++) {
               if (x * x + y * y + z * z >= radius * radius) continue;
               BlockPos pos = center.offset(x, y, z);
               if (!level().isLoaded(pos)) continue;
               BlockState state = level().getBlockState(pos);
               // Preserve waterlogged solid blocks as part of the stored BlockState.
               // Standalone water/lava blocks are excluded because this cluster renderer
               // does not render free fluid volumes.
               if (state.isAir() || state.is(WITHER_STORM_BLOCK_BLACKLIST)
                     || (radius <= 2.0F && state.is(WITHER_STORM_SMALL_CLUSTER_BLACKLIST))
                     || state.hasBlockEntity() || state.getBlock() instanceof LiquidBlock
                     || state.getDestroySpeed(level(), pos) < 0.0F) continue;
               taken.put(new BlockPos(x, y, z), state);
            }
         }
      }
      Map<BlockPos, BlockState> removed = new HashMap<>();
      for (Map.Entry<BlockPos, BlockState> entry : taken.entrySet()) {
         BlockPos worldPos = center.offset(entry.getKey());
         if (level().setBlock(worldPos, Blocks.AIR.defaultBlockState(), 3)) {
            removed.put(entry.getKey(), entry.getValue());
         }
      }
      setBlocks(removed);
   }

   private void setBlocks(Map<BlockPos, BlockState> map) {
      blocks = map;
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
      if (BLOCKS.equals(accessor)) {
         blocks = decode(entityData.get(BLOCKS));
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

      if (hasOrigin) {
         for (BlockPos relative : blocks.keySet()) {
            if (!level().isLoaded(origin.offset(relative))) {
               return false;
            }
         }
      }

      for (Map.Entry<BlockPos, BlockState> entry : blocks.entrySet()) {
         BlockPos relative = entry.getKey();
         BlockPos target = hasOrigin ? origin.offset(relative) : blockPosition();
         BlockState state = entry.getValue();
         boolean restored = hasOrigin
            && !state.is(BLOCK_CLUSTERS_CANNOT_PLACE)
            && level().getBlockState(target).isAir()
            && level().setBlock(target, state, 3);

         if (!restored) {
            // Do not overwrite blocks placed after the cluster was created. Preserve the
            // extracted block as a drop instead.
            Block.dropResources(state, level(), target);
         }
      }

      setBlocks(new HashMap<>());
      hasOrigin = false;
      return true;
   }

   @Override
   public void tick() {
      super.tick();
      move(MoverType.SELF, getDeltaMovement());
      if (!level().isClientSide) {
         if (blocks.isEmpty()) {
            discard();
         } else if (tickCount > MAX_LIFETIME && restoreToOrigin()) {
            discard();
         }
      }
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
      stormOwner = tag.hasUUID("StormOwner") ? tag.getUUID("StormOwner") : null;
      if (tag.contains("ClusterDiameter")) {
         setClusterDiameter(tag.getInt("ClusterDiameter"));
      }
      if (tag.contains("Blocks")) {
         setBlocks(decode(tag.getCompound("Blocks")));
      } else {
         setBlocks(new HashMap<>());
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
      if (hasOrigin) {
         tag.putLong("Origin", origin.asLong());
      }
      if (stormOwner != null) {
         tag.putUUID("StormOwner", stormOwner);
      }
   }
}
