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
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;

/** Phase 0-3 block cluster sources, following the original Hunchback, Nature and Small sources. */
final class HunchClusterSources {
   private static final TagKey<Block> NATURE_WHITELIST = tag("wither_storm_nature_cluster_whitelist");
   private static final TagKey<Block> LESS_FAVORABLE = tag("less_favorable_blocks");
   private static final TagKey<Block> LESS_FAVORABLE_HUNCH = tag("less_favorable_blocks_hunch");

   private enum Source { HUNCHBACK, NATURE, SMALL }

   private static TagKey<Block> tag(String name) {
      return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("witherstormmod", name));
   }

   static void tick(WitherStormEntity storm) {
      if (!storm.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
      int phase = storm.getPhase();
      int consumed = storm.getConsumedEntities();
      int radius = Math.min(48, 12 + (int) Math.round(consumed * 0.00445));

      if (storm.tickCount % Math.max(1, 60 - Math.round(consumed * 0.00375F)) == 0) {
         int amount = switch (phase) { case 1 -> 3; case 2 -> 9; case 3 -> 18; default -> 1; };
         for (int i = 0; i < amount; i++) create(storm, Source.HUNCHBACK, radius);
      }
      int natureInterval = switch (phase) { case 0 -> 60; case 1 -> 40; case 2 -> 20; default -> 15; };
      if (storm.tickCount % natureInterval == 0) {
         int amount = 4 + phase * 2;
         for (int i = 0; i < amount; i++) create(storm, Source.NATURE, radius + 12);
      }
      if (storm.tickCount % 64 == 0) {
         // The original sets this radius on phase change, from the previous phase's threshold.
         int base = 12 + Math.round(WitherStormEntity.getConsumptionAmountForPhase(phase - 1) * 0.00445F);
         create(storm, Source.SMALL, base);
      }
   }

   private static void create(WitherStormEntity storm, Source source, int radius) {
      Level level = storm.level();
      RandomSource random = storm.getRandom();
      boolean upwards = false;
      if (source == Source.HUNCHBACK && random.nextInt(2) == 0) {
         BlockPos ceiling = storm.blockPosition();
         while (ceiling.getY() < level.getMaxBuildHeight() && level.getBlockState(ceiling).isAir()) {
            ceiling = ceiling.above();
         }
         upwards = !level.getBlockState(ceiling).isAir();
      }
      int centerY = Math.min(level.getMaxBuildHeight() - 1, Mth.floor(storm.getEyeY() + 1.0));
      int attempts = source == Source.SMALL ? 1024 : 256;

      for (int attempt = 0; attempt < attempts; attempt++) {
         int dx = random.nextInt(radius * 2) - radius;
         int dz = random.nextInt(radius * 2) - radius;
         if (dx * dx + dz * dz >= radius * radius) continue;

         BlockPos pos = new BlockPos(storm.getBlockX() + dx, centerY, storm.getBlockZ() + dz);
         if (!level.isLoaded(pos)) break;
         BlockState state = level.getBlockState(pos);
         while (pos.getY() > level.getMinBuildHeight() && pos.getY() < level.getMaxBuildHeight()
               && (state.is(Blocks.AIR) || state.is(Blocks.WATER))) {
            pos = upwards ? pos.above() : pos.below();
            state = level.getBlockState(pos);
         }
         if (!upwards) {
            // Same range as the original: from the surface down to 10 blocks below it.
            int minY = pos.getY();
            int maxY = Math.max(level.getMinBuildHeight(), minY - 10);
            BlockPos deeper = new BlockPos(pos.getX(), random.nextInt(minY - maxY + 1) + maxY, pos.getZ());
            BlockState deeperState = level.getBlockState(deeper);
            if (!deeperState.isAir() && !deeperState.is(Blocks.WATER)) {
               pos = deeper;
               state = deeperState;
            }
         }
         if (source == Source.NATURE && !state.is(NATURE_WHITELIST)) continue;
         if (source == Source.HUNCHBACK && state.is(LESS_FAVORABLE_HUNCH)
               && !(random.nextDouble() > 0.995) && storm.getPhase() == 3) continue;
         if (source == Source.SMALL && state.is(LESS_FAVORABLE) && !(random.nextDouble() > 0.9)) continue;
         if (!exposed(level, pos)) continue;

         BlockClusterEntity cluster = WitherStormModEntityTypes.BLOCK_CLUSTER.get().create(level);
         if (cluster == null) return;
         cluster.populateWithRadius(pos, 1.0F, source == Source.SMALL);
         if (cluster.getBlockCount() == 0) continue;
         cluster.setStormOwner(storm.getUUID());
         cluster.setShakeTime(shakeTime(storm, source));
         cluster.setCountsAsConsumption(source != Source.NATURE);
         float speed = storm.getConsumedEntities() < 10000 ? 0.125F : 0.75F;
         cluster.setRotationDelta((random.nextInt(20) - 10) * speed, (random.nextInt(20) - 10) * speed);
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
      if (source == Source.SMALL) return 0;
      if (source == Source.NATURE) {
         return switch (storm.getPhase()) {
            case 0 -> 20 + random.nextInt(10);
            case 1 -> 15 + random.nextInt(10);
            case 2 -> 10 + random.nextInt(10);
            default -> 5 + random.nextInt(5);
         };
      }
      if (storm.getConsumedEntities() >= 15000) return 0;
      return random.nextInt(storm.getConsumedEntities() >= 10000 ? 10 : 40);
   }

   private static boolean exposed(Level level, BlockPos pos) {
      BlockState state = level.getBlockState(pos);
      if (state.isAir() || !state.getFluidState().isEmpty()) return false;
      for (Direction direction : Direction.values()) {
         BlockState next = level.getBlockState(pos.relative(direction));
         if (next.isAir() || !next.getFluidState().isEmpty()) return true;
      }
      return false;
   }
}
