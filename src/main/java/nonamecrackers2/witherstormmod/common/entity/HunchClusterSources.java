package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;

/** The original Hunchback, Nature, Small and Default cluster sources. */
final class HunchClusterSources {
   private static final TagKey<Block> NATURE_WHITELIST = tag("wither_storm_nature_cluster_whitelist");
   private static final TagKey<Block> LESS_FAVORABLE = tag("less_favorable_blocks");
   private static final TagKey<Block> LESS_FAVORABLE_HUNCH = tag("less_favorable_blocks_hunch");
   private static final TagKey<Block> BLOCK_BLACKLIST = tag("wither_storm_block_blacklist");

   private enum Source { HUNCHBACK, NATURE, SMALL, DEFAULT }

   private HunchClusterSources() {}

   private static TagKey<Block> tag(String name) {
      return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("witherstormmod", name));
   }

   static void tick(WitherStormEntity storm) {
      if (!(storm.level() instanceof net.minecraft.server.level.ServerLevel)
            || !storm.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;

      int phase = storm.getPhase();
      int hunchRadius = storm.getHunchbackConsumptionRadius();
      boolean constantBlackhole = WitherStormModConfig.CONSTANT_BLACKHOLE.get();

      if (phase <= 3) {
         int interval = constantBlackhole ? 1
            : Math.max(1, 60 - Math.round(storm.getConsumedEntities() * 0.00375F));
         if (storm.tickCount % interval == 0) {
            int amount = switch (phase) {
               case 1 -> 3;
               case 2 -> 9;
               case 3 -> 18;
               default -> 1;
            };
            for (int i = 0; i < amount; i++) create(storm, Source.HUNCHBACK, hunchRadius, 1.0F);
         }
      }

      if (!storm.isSegment()) {
         int natureInterval = constantBlackhole ? 1 : switch (phase) {
            case 0 -> 60;
            case 1 -> 40;
            case 2 -> 20;
            case 3 -> 15;
            case 4 -> 30;
            case 5 -> 24;
            case 6 -> 16;
            default -> 12;
         };
         if (storm.tickCount % natureInterval == 0) {
            int amount = switch (phase) {
               case 0 -> 4;
               case 1 -> 6;
               case 2 -> 8;
               default -> 10;
            };
            int radius = phase <= 3 ? hunchRadius + 12
               : storm.getEntityConsumptionRadius() * storm.phaseRadiusMultiplierNature(phase);
            for (int i = 0; i < amount; i++) create(storm, Source.NATURE, radius, 1.0F);
         }

         int smallInterval = constantBlackhole ? 6 : switch (phase) {
            case 0, 1, 2, 3 -> 64;
            case 4 -> 30;
            case 5 -> 25;
            case 6 -> 20;
            default -> 15;
         };
         if (storm.tickCount % smallInterval == 0) {
            int amount = switch (phase) {
               case 4 -> 4;
               case 5 -> 5;
               case 6 -> 6;
               case 7 -> 8;
               default -> 1;
            };
            int radius = storm.getEntityConsumptionRadius() * storm.phaseRadiusMultiplier(phase);
            for (int i = 0; i < amount; i++) create(storm, Source.SMALL, radius, 1.0F);
         }
      }
   }

   static void tickDefault(WitherStormEntity storm) {
      if (storm.getPhase() <= 3
            || !storm.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
      int interval = storm.getPhase() < 6
         ? WitherStormModConfig.CLUSTER_PICKUP_INTERVAL.get()
         : WitherStormModConfig.DEVOURER_CLUSTER_PICKUP_INTERVAL.get();
      if (storm.tickCount % Math.max(1, interval) != 0) return;
      float radius = storm.getClusterRadius() + WitherStormModConfig.CLUSTER_SIZE_MODIFIER.get();
      create(storm, Source.DEFAULT, storm.getEntityConsumptionRadius(), radius);
   }

   private static void create(WitherStormEntity storm, Source source, int searchRadius, float clusterRadius) {
      Level level = storm.level();
      if (searchRadius <= 0) return;

      RandomSource random = storm.getRandom();
      boolean scanUpwards = false;
      if (source == Source.HUNCHBACK && random.nextInt(2) == 0) {
         BlockPos ceiling = storm.blockPosition();
         while (ceiling.getY() < level.getMaxBuildHeight() - 1
               && level.getBlockState(ceiling).isAir()) ceiling = ceiling.above();
         scanUpwards = !level.getBlockState(ceiling).isAir();
      }

      BlockPos searchCenter = new BlockPos(storm.getBlockX(),
         Math.min(level.getMaxBuildHeight() - 1, Mth.floor(storm.getEyeY() + 1.0D)), storm.getBlockZ());
      int attempts = source == Source.SMALL ? 1024 : 256;
      for (int attempt = 0; attempt < attempts; attempt++) {
         int dx = random.nextInt(searchRadius * 2) - searchRadius;
         int dz = random.nextInt(searchRadius * 2) - searchRadius;
         if ((double) dx * dx + (double) dz * dz >= (double) searchRadius * searchRadius) continue;

         BlockPos pos = searchCenter.offset(dx, 0, dz);
         if (!level.isLoaded(pos)) break;
         BlockState state = level.getBlockState(pos);
         while (pos.getY() > level.getMinBuildHeight() && pos.getY() < level.getMaxBuildHeight()
               && (state.is(Blocks.AIR) || state.is(Blocks.WATER))) {
            pos = scanUpwards ? pos.above() : pos.below();
            state = level.getBlockState(pos);
         }

         if (!scanUpwards && clusterRadius <= 1.0F) {
            BlockPos surfacePos = pos;
            BlockState surfaceState = state;
            int minimumY = Math.max(level.getMinBuildHeight(), pos.getY() - 10);
            int randomY = minimumY + random.nextInt(pos.getY() - minimumY + 1);
            BlockPos deeper = new BlockPos(pos.getX(), randomY, pos.getZ());
            BlockState deeperState = level.getBlockState(deeper);
            if (!deeperState.isAir() && !deeperState.is(Blocks.WATER)
                  && !deeperState.is(BLOCK_BLACKLIST)) {
               pos = deeper;
               state = deeperState;
            } else {
               pos = surfacePos;
               state = surfaceState;
            }
         }

         if (state.isAir() || state.is(Blocks.WATER) || state.getDestroySpeed(level, pos) < 0.0F) continue;
         if (source == Source.NATURE && !state.is(NATURE_WHITELIST)) continue;
         if (source == Source.HUNCHBACK && storm.getPhase() == 3 && state.is(LESS_FAVORABLE_HUNCH)
               && random.nextDouble() <= 0.995D) continue;
         if (source == Source.SMALL && state.is(LESS_FAVORABLE) && random.nextDouble() <= 0.9D) continue;
         if (!isExposed(level, pos)) continue;

         if (!level.getEntitiesOfClass(WitheredSymbiontEntity.class, new AABB(pos).inflate(15.0D),
               WitheredSymbiontEntity::isAlive).isEmpty()) continue;

         BlockClusterEntity cluster = WitherStormModEntityTypes.BLOCK_CLUSTER.get().create(level);
         if (cluster == null) return;
         cluster.populateWithRadius(pos, clusterRadius, source == Source.SMALL,
            block -> source != Source.NATURE || block.is(NATURE_WHITELIST));
         if (cluster.getBlockCount() == 0) continue;

         cluster.setStormOwner(storm.getUUID());
         cluster.setTime(50);
         cluster.setNoGravity(true);
         cluster.setPhysics(false);
         cluster.setShakeTime(shakeTime(storm, source));
         cluster.setCountsAsConsumption(source != Source.NATURE);
         if (cluster.getBlockCount() >= 55 && random.nextInt(3) == 0) cluster.setShouldCrumble(true);

         if (source == Source.DEFAULT) {
            cluster.setRotationDelta(random.nextInt(20) * 0.05F, random.nextInt(20) * 0.05F);
         } else {
            float rotationScale = storm.getConsumedEntities()
               < storm.adjustAmountForEvolutionSpeed(10000) ? 0.125F : 0.75F;
            cluster.setRotationDelta((random.nextInt(20) - 10) * rotationScale,
               (random.nextInt(20) - 10) * rotationScale);
         }
         if (random.nextBoolean()) cluster.addTag("RotateClockwise");

         if (!level.addFreshEntity(cluster)) {
            cluster.restoreToOrigin();
            return;
         }
         SoundType sound = state.getSoundType(level, pos, null);
         level.playSound(null, pos, sound.getBreakSound(), SoundSource.BLOCKS,
            (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
         return;
      }
   }

   private static int shakeTime(WitherStormEntity storm, Source source) {
      RandomSource random = storm.getRandom();
      if (source == Source.DEFAULT) return 20 + random.nextInt(10);
      if (source == Source.SMALL) return 0;
      if (source == Source.NATURE) {
         return switch (storm.getPhase()) {
            case 0 -> 20 + random.nextInt(10);
            case 1 -> 15 + random.nextInt(10);
            case 2 -> 10 + random.nextInt(10);
            case 3 -> 5 + random.nextInt(5);
            default -> 0;
         };
      }
      if (storm.getConsumedEntities() >= storm.adjustAmountForEvolutionSpeed(15000)) return 0;
      return random.nextInt(storm.getConsumedEntities()
         >= storm.adjustAmountForEvolutionSpeed(10000) ? 10 : 40);
   }

   static boolean isExposed(Level level, BlockPos pos) {
      BlockState state = level.getBlockState(pos);
      if (state.hasProperty(BlockStateProperties.WATERLOGGED)) return true;
      if (level.isEmptyBlock(pos) || !level.isLoaded(pos)) return false;
      for (Direction direction : Direction.values()) {
         BlockPos neighbour = pos.relative(direction);
         if (level.isEmptyBlock(neighbour) || !level.isLoaded(neighbour)) return true;
      }
      return false;
   }
}
