package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.event.EventHooks;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

public final class HunchClusterSources {
   private static final TagKey<Block> NATURE_WHITELIST = tag("wither_storm_nature_cluster_whitelist");
   private static final TagKey<Block> LESS_FAVORABLE = tag("less_favorable_blocks");
   private static final TagKey<Block> LESS_FAVORABLE_HUNCH = tag("less_favorable_blocks_hunch");
   private static final TagKey<Block> BLOCK_BLACKLIST = tag("wither_storm_block_blacklist");

   private enum Source { HUNCHBACK, NATURE, SMALL, DEFAULT }

   private HunchClusterSources() {
   }

   private static TagKey<Block> tag(String name) {
      return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("witherstormmod", name));
   }

   public static void tick(WitherStormEntity storm) {
      tickHunchback(storm);
      tickSmall(storm);
      tickNature(storm);
   }

   public static void tickHunchback(WitherStormEntity storm) {
      if (!(storm.level() instanceof net.minecraft.server.level.ServerLevel)
            || !EventHooks.canEntityGrief(storm.level(), storm)) {
         return;
      }
      int phase = storm.getPhase();
      if (phase > 3) {
         return;
      }
      int interval = WitherStormModConfig.CONSTANT_BLACKHOLE.get()
         ? 1 : Math.max(1, 60 - Math.round(storm.getConsumedEntities() * 0.00375F));
      if (storm.tickCount % interval == 0) {
         int amount = switch (phase) {
            case 1 -> 3;
            case 2 -> 9;
            case 3 -> 18;
            default -> 1;
         };
         for (int i = 0; i < amount; i++) {
            create(storm, Source.HUNCHBACK, storm.getHunchbackConsumptionRadius(), 1.0F);
         }
      }
   }

   public static void tickSmall(WitherStormEntity storm) {
      if (!(storm.level() instanceof net.minecraft.server.level.ServerLevel)
            || !EventHooks.canEntityGrief(storm.level(), storm) || storm.isSegment()) {
         return;
      }
      int phase = storm.getPhase();
      int interval = WitherStormModConfig.CONSTANT_BLACKHOLE.get() ? 6 : switch (phase) {
         case 0, 1, 2, 3 -> 64;
         case 4 -> 30;
         case 5 -> 25;
         case 6 -> 20;
         case 7 -> 15;
         default -> 100;
      };
      if (storm.tickCount % interval != 0) {
         return;
      }
      int amount = switch (phase) {
         case 4 -> 4;
         case 5 -> 5;
         case 6 -> 6;
         case 7 -> 8;
         default -> 1;
      };
      int radius = storm.getEntityConsumptionRadius() * storm.phaseRadiusMultiplier(phase);
      for (int i = 0; i < amount; i++) {
         create(storm, Source.SMALL, radius, 1.0F);
      }
   }

   public static void tickNature(WitherStormEntity storm) {
      if (!(storm.level() instanceof net.minecraft.server.level.ServerLevel)
            || !EventHooks.canEntityGrief(storm.level(), storm) || storm.isSegment()) {
         return;
      }
      int phase = storm.getPhase();
      int interval = WitherStormModConfig.CONSTANT_BLACKHOLE.get() ? 1 : switch (phase) {
         case 0 -> 60;
         case 1 -> 40;
         case 2 -> 20;
         case 3 -> 15;
         case 4 -> 30;
         case 5 -> 24;
         case 6 -> 16;
         case 7 -> 12;
         default -> 100;
      };
      if (storm.tickCount % interval != 0) {
         return;
      }
      int amount = switch (phase) {
         case 0 -> 4;
         case 1 -> 6;
         case 2 -> 8;
         default -> 10;
      };
      int radius = phase <= 3
         ? storm.getHunchbackConsumptionRadius() + 12
         : storm.getEntityConsumptionRadius() * storm.phaseRadiusMultiplierNature(phase);
      for (int i = 0; i < amount; i++) {
         create(storm, Source.NATURE, radius, 1.0F);
      }
   }

   public static void tickDefault(WitherStormEntity storm) {
      if (storm.getPhase() <= 3
            || !EventHooks.canEntityGrief(storm.level(), storm)) {
         return;
      }
      int interval;
      if (storm.shouldSpeedUp()) {
         interval = WitherStormModConfig.DEVOURER_CLUSTER_PICKUP_INTERVAL.get() * 4;
      } else if (storm.getPhase() < 6) {
         interval = WitherStormModConfig.CLUSTER_PICKUP_INTERVAL.get();
      } else {
         interval = WitherStormModConfig.DEVOURER_CLUSTER_PICKUP_INTERVAL.get();
      }
      if (storm.tickCount % Math.max(1, interval) != 0) {
         return;
      }
      float radius = storm.getClusterRadius() + WitherStormModConfig.CLUSTER_SIZE_MODIFIER.get();
      create(storm, Source.DEFAULT, storm.getEntityConsumptionRadius(), radius);
   }

   private static void create(WitherStormEntity storm, Source source, int searchRadius, float clusterRadius) {
      if (searchRadius <= 0) {
         return;
      }
      Level level = storm.level();
      RandomSource random = storm.getRandom();
      BlockPos searchCenter = new BlockPos(
         storm.getBlockX(),
         Math.min(level.getMaxBuildHeight() - 1, Mth.floor(storm.getEyeY() + 1.0D)),
         storm.getBlockZ()
      );

      // The original evaluates source arguments before entering the search loop.
      int shakeTime = calculateShakeTime(storm, source, random);
      float rotationX;
      float rotationY;
      if (source == Source.DEFAULT) {
         // DefaultClusterSource uses two independent [0, 0.95] draws.
         rotationX = random.nextInt(20) * 0.05F;
         rotationY = random.nextInt(20) * 0.05F;
      } else {
         float scale = storm.getConsumedEntities() < storm.adjustAmountForEvolutionSpeed(10000)
            ? 0.125F : 0.75F;
         rotationX = (random.nextInt(20) - 10) * scale;
         rotationY = (random.nextInt(20) - 10) * scale;
      }
      boolean scanUpwards = source == Source.HUNCHBACK && shouldScanUpwards(storm, random);
      boolean shouldNotCount = source == Source.NATURE;
      int maximumAttempts = source == Source.SMALL ? 1024 : 256;

      for (int attempt = 0; attempt < maximumAttempts; attempt++) {
         int randomX = random.nextInt(searchRadius * 2) - searchRadius;
         int randomZ = random.nextInt(searchRadius * 2) - searchRadius;
         double distance = Math.sqrt((double) randomX * randomX + (double) randomZ * randomZ);
         if (distance >= searchRadius) {
            continue;
         }

         BlockPos pos = searchCenter.offset(randomX, 0, randomZ);
         if (!(level instanceof net.minecraft.server.level.ServerLevel serverLevel)
               || !serverLevel.isPositionEntityTicking(pos)) {
            break;
         }
         BlockState state = level.getBlockState(pos);
         while (pos.getY() > level.getMinBuildHeight()) {
            if (pos.getY() >= level.getMaxBuildHeight()) {
               break;
            }
            if (!state.isAir() && !state.is(Blocks.WATER)) {
               break;
            }
            pos = scanUpwards ? pos.above() : pos.below();
            state = level.getBlockState(pos);
         }

         if (!scanUpwards && clusterRadius <= 1.0F) {
            BlockPos originalPos = pos;
            BlockState originalState = state;
            int minimumY = Math.max(level.getMinBuildHeight(), pos.getY() - 10);
            int randomY = random.nextInt(pos.getY() - minimumY + 1) + minimumY;
            BlockPos deeper = new BlockPos(pos.getX(), randomY, pos.getZ());
            BlockState deeperState = level.getBlockState(deeper);
            if (!deeperState.isAir() && !deeperState.is(Blocks.WATER)
                  && !deeperState.is(BLOCK_BLACKLIST)) {
               pos = deeper;
               state = deeperState;
            } else {
               pos = originalPos;
               state = originalState;
            }
         }

         if (source == Source.HUNCHBACK && storm.getPhase() == 3
               && state.is(LESS_FAVORABLE_HUNCH) && !(random.nextDouble() > 0.995D)) {
            continue;
         }
         if (source == Source.SMALL && state.is(LESS_FAVORABLE)) {
            if (!(random.nextDouble() > 0.9D)) {
               continue;
            }
         }

         if (!isExposed(level, pos)) {
            continue;
         }
         if (!level.getEntitiesOfClass(WitheredSymbiontEntity.class, new AABB(pos).inflate(15.0D),
               WitheredSymbiontEntity::isAlive).isEmpty()) {
            continue;
         }

         BlockClusterEntity cluster = WitherStormModEntityTypes.BLOCK_CLUSTER.get().create(level);
         if (cluster == null) {
            return;
         }
         cluster.populateWithRadius(pos, clusterRadius, source == Source.SMALL,
            block -> source != Source.NATURE || block.is(NATURE_WHITELIST));
         if (cluster.getBlockCount() <= 0) {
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
         cluster.setRotationDelta(rotationX, rotationY);
         if (random.nextBoolean()) {
            cluster.addTag("RotateClockwise");
         }
         cluster.setNoGravity(true);
         cluster.setPhysics(false);
         cluster.setCountsAsConsumption(!shouldNotCount);

         if (source != Source.DEFAULT) {
            SoundType sound = state.getSoundType(level, pos, null);
            level.playSound(null, pos, sound.getBreakSound(), SoundSource.BLOCKS,
               (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
         }

         if (level.addFreshEntity(cluster)) {
            storm.trackCluster(cluster);
         } else {
            cluster.restoreToOrigin();
         }
         return;
      }
   }

   private static int calculateShakeTime(WitherStormEntity storm, Source source, RandomSource random) {
      if (source == Source.DEFAULT) {
         return random.nextInt(10) + 20;
      }
      if (source == Source.SMALL) {
         return 0;
      }
      if (source == Source.NATURE) {
         return switch (storm.getPhase()) {
            case 0 -> 20 + random.nextInt(10);
            case 1 -> 15 + random.nextInt(10);
            case 2 -> 10 + random.nextInt(10);
            case 3 -> 5 + random.nextInt(5);
            default -> 0;
         };
      }
      if (storm.getConsumedEntities() >= storm.adjustAmountForEvolutionSpeed(15000)) {
         return 0;
      }
      return random.nextInt(storm.getConsumedEntities()
         >= storm.adjustAmountForEvolutionSpeed(10000) ? 10 : 40);
   }

   private static boolean shouldScanUpwards(WitherStormEntity storm, RandomSource random) {
      if (random.nextInt(2) != 0) {
         return false;
      }
      BlockPos ceiling = new BlockPos(storm.getBlockX(), storm.getBlockY(), storm.getBlockZ());
      while (ceiling.getY() < storm.level().getMaxBuildHeight()
            && storm.level().getBlockState(ceiling).isAir()) {
         ceiling = ceiling.above();
      }
      return !storm.level().getBlockState(ceiling).isAir();
   }

   public static boolean isExposed(Level level, BlockPos pos) {
      BlockState state = level.getBlockState(pos);
      if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
         return true;
      }
      if (level.isEmptyBlock(pos) || !level.isLoaded(pos)) {
         return false;
      }
      for (Direction direction : Direction.values()) {
         BlockPos neighbour = pos.relative(direction);
         if (level.isEmptyBlock(neighbour) || !level.isLoaded(neighbour)) {
            return true;
         }
      }
      return false;
   }
}
