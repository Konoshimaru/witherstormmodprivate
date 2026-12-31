package nonamecrackers2.witherstormmod.api.common.ai.witherstorm.clustersource;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.event.EventHooks;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.entity.HunchClusterSources;

/**
 * Extension point for adding block-cluster extraction behaviour to a Wither Storm.
 * The default tick/search lifecycle follows the original BlockClusterSource contract.
 */
public abstract class BlockClusterSource {
   private static final TagKey<Block> BLOCK_BLACKLIST = TagKey.create(Registries.BLOCK,
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm_block_blacklist"));
   protected final int maximumCreationAttempts;

   public BlockClusterSource(int maximumCreationAttempts) {
      // Preserve the reference API's constructor semantics: zero or negative attempt
      // counts simply result in no search-loop iterations rather than rejecting the source.
      this.maximumCreationAttempts = maximumCreationAttempts;
   }

   public void tick(WitherStormEntity storm) {
      if (!(storm.level() instanceof ServerLevel)
            || !EventHooks.canEntityGrief(storm.level(), storm)
            || !canUse(storm)) {
         return;
      }

      int interval = getPickupInterval(storm);
      // Preserve the reference modulo cadence for negative intervals, but avoid division by zero.
      if (interval != 0 && storm.tickCount % interval == 0) {
         createCluster(storm);
      }
   }

   protected void createCluster(WitherStormEntity storm) {
      createClusterNearby(storm, searchCenter(storm), getClusterSizeRadius(storm),
         getClusterSearchRadius(storm), calculateShakeTime(storm, storm.getRandom()),
         maximumCreationAttempts, calculateRotationDelta(storm, storm.getRandom()),
         shouldScanUpwards(storm), shouldntCountToConsumedEntities(storm));
   }

   protected BlockPos searchCenter(WitherStormEntity storm) {
      return new BlockPos(storm.getBlockX(),
         Math.min(storm.level().getMaxBuildHeight() - 1, Mth.floor(storm.getEyeY() + 1.0D)),
         storm.getBlockZ());
   }

   protected abstract float getClusterSizeRadius(WitherStormEntity storm);

   protected int getClusterSearchRadius(WitherStormEntity storm) {
      return storm.getEntityConsumptionRadius();
   }

   protected abstract int calculateShakeTime(WitherStormEntity storm, RandomSource random);

   protected Vec2 calculateRotationDelta(WitherStormEntity storm, RandomSource random) {
      float scale = storm.getConsumedEntities() < storm.adjustAmountForEvolutionSpeed(10000)
         ? 0.125F : 0.75F;
      return new Vec2((random.nextInt(20) - 10) * scale,
         (random.nextInt(20) - 10) * scale);
   }

   protected boolean isInvalidInitialStartBlock(WitherStormEntity storm, BlockState state) {
      return false;
   }

   protected boolean isValidClusterBlock(WitherStormEntity storm, BlockState state) {
      return !state.is(BLOCK_BLACKLIST);
   }

   protected abstract int getPickupInterval(WitherStormEntity storm);

   protected abstract boolean canUse(WitherStormEntity storm);

   protected boolean shouldScanUpwards(WitherStormEntity storm) {
      return false;
   }

   protected boolean shouldntCountToConsumedEntities(WitherStormEntity storm) {
      return false;
   }

   protected boolean shouldPullBlocksWithRandomYOffset(WitherStormEntity storm, float clusterSizeRadius) {
      return clusterSizeRadius <= 1.0F;
   }

   protected void onClusterAddedToWorld(WitherStormEntity storm, BlockClusterEntity cluster,
         BlockPos startPos, BlockState startState) {
   }

   protected void createClusterNearby(WitherStormEntity storm, BlockPos searchCenter,
         float clusterSizeRadius, int radius, int shakeTime, int maxAttempts,
         Vec2 rotationDelta, boolean scanUpwards, boolean shouldntCountToConsumedEntities) {
      if (radius <= 0) {
         return;
      }

      ServerLevel level = (ServerLevel)storm.level();
      RandomSource random = storm.getRandom();
      for (int attempt = 0; attempt < maxAttempts; attempt++) {
         int randomX = random.nextInt(radius * 2) - radius;
         int randomZ = random.nextInt(radius * 2) - radius;
         if (Math.sqrt((double)randomX * randomX + (double)randomZ * randomZ) >= radius) {
            continue;
         }

         BlockPos start = searchCenter.offset(randomX, 0, randomZ);
         if (!level.isPositionEntityTicking(start)) {
            break;
         }
         BlockState state = level.getBlockState(start);
         while (start.getY() > level.getMinBuildHeight()) {
            if (start.getY() >= level.getMaxBuildHeight()) {
               break;
            }
            if (!state.isAir() && !state.is(Blocks.WATER)) {
               break;
            }
            start = scanUpwards ? start.above() : start.below();
            state = level.getBlockState(start);
         }

         if (!scanUpwards && shouldPullBlocksWithRandomYOffset(storm, clusterSizeRadius)) {
            BlockPos originalPos = start;
            BlockState originalState = state;
            int minimumY = Math.max(level.getMinBuildHeight(), start.getY() - 10);
            int randomY = random.nextInt(start.getY() - minimumY + 1) + minimumY;
            BlockPos candidate = new BlockPos(start.getX(), randomY, start.getZ());
            BlockState candidateState = level.getBlockState(candidate);
            if (!candidateState.isAir() && !candidateState.is(Blocks.WATER)
                  && !candidateState.is(BLOCK_BLACKLIST)) {
               start = candidate;
               state = candidateState;
            } else {
               start = originalPos;
               state = originalState;
            }
         }

         if (isInvalidInitialStartBlock(storm, state)
               || !HunchClusterSources.isExposed(level, start)
               || !level.getEntitiesOfClass(WitheredSymbiontEntity.class,
                  new AABB(start).inflate(15.0D), LivingEntity::isAlive).isEmpty()) {
            continue;
         }

         BlockClusterEntity cluster = WitherStormModEntityTypes.BLOCK_CLUSTER.get().create(level);
         if (cluster == null) {
            return;
         }
         cluster.populateWithRadius(start, clusterSizeRadius, false,
            block -> isValidClusterBlock(storm, block));
         if (cluster.getBlockCount() <= 0) {
            cluster.discard();
            continue;
         }

         if (cluster.getBlockCount() >= 55 && random.nextInt(3) == 0) {
            cluster.setShouldCrumble(true);
         }
         cluster.setStormOwner(storm.getUUID());
         cluster.setTime(50);
         cluster.setShakeTime(shakeTime);
         if (cluster.getBlockCount() >= 2) {
            float pitch = (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F;
            level.playSound(null, cluster.getX(), cluster.getY(), cluster.getZ(),
               WitherStormModSoundEvents.BLOCK_CLUSTER_SHAKE.get(), SoundSource.NEUTRAL, 2.0F, pitch);
         }
         cluster.setRotationDelta(rotationDelta.x, rotationDelta.y);
         if (random.nextBoolean()) {
            cluster.addTag("RotateClockwise");
         }
         cluster.setNoGravity(true);
         cluster.setPhysics(false);
         cluster.setCountsAsConsumption(!shouldntCountToConsumedEntities);
         storm.trackCluster(cluster);
         onClusterAddedToWorld(storm, cluster, start, state);
         if (level.addFreshEntity(cluster)) {
            return;
         }
         // The source is tracked before insertion to preserve the reference callback order.
         // If NeoForge rejects insertion, remove the never-added entity from the Storm tracker.
         storm.getTrackedEntities().stopTrackingEntity(cluster);
         cluster.restoreToOrigin();
      }
   }
}
