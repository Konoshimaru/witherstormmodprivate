package nonamecrackers2.witherstormmod.common;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.network.ShakeScreenPayload;

/**
 * The original's cave rumbles. Forced dripstone collapse is not ported: it needs private
 * Minecraft methods.
 */
@EventBusSubscriber(modid = "witherstormmod")
public final class CaveRumbles {
   private static final String KEY = "witherstormmodNextRumble";
   private static final TagKey<Block> BLACKLIST = TagKey.create(Registries.BLOCK,
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "cave_in_blacklist"));

   private CaveRumbles() {
   }

   @SubscribeEvent
   public static void tick(EntityTickEvent.Post event) {
      if (!(event.getEntity() instanceof WitherStormEntity storm) || storm instanceof WitherStormSegmentEntity
            || !(storm.level() instanceof ServerLevel level) || !storm.isAlive() || storm.isDeadOrPlayingDead()
            || !WitherStormModConfig.CAVE_RUMBLES.get()) return;
      var data = storm.getPersistentData();
      RandomSource random = storm.getRandom();
      if (!data.contains(KEY)) {
         data.putInt(KEY, interval(random));
         return;
      }
      int next = data.getInt(KEY) - 1;
      if (next > 0) {
         data.putInt(KEY, next);
         return;
      }
      if (storm.getPhase() > 3) {
         for (ServerPlayer player : level.players()) {
            if (!player.isSpectator() && storm.distanceToSqr(player) < 250.0 * 250.0
                  && !storm.canSeeOrIsNotInASmallArea(player)) {
               rumble(level, player, WitherStormModConfig.CAVE_RUMBLE_INTENSITY.get(), random);
            }
         }
      }
      data.putInt(KEY, WitherStormModConfig.EXTENDED_CAVE_RUMBLES.get() && random.nextInt(3) != 0
         ? 100 + random.nextInt(60) : interval(random));
   }

   private static int interval(RandomSource random) {
      int min = WitherStormModConfig.CAVE_RUMBLE_INTERVAL_MIN.get() * 20;
      int range = WitherStormModConfig.CAVE_RUMBLE_INTERVAL_MAX.get() * 20 - min;
      return range > 0 ? min + random.nextInt(range) : min;
   }

   private static boolean oneIn(RandomSource random, int chance) {
      return chance < 1 || random.nextInt(chance) == 0;
   }

   private static int ceiling(ServerLevel level, int x, int y, int z) {
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, y, z);
      while (pos.getY() < level.getMaxBuildHeight() && level.getBlockState(pos).isAir()) pos.move(0, 1, 0);
      return pos.getY();
   }

   /** Public so the added test command can trigger a rumble at once. */
   public static void rumble(ServerLevel level, ServerPlayer player, double intensity, RandomSource random) {
      int chance = (int) (10.0 * (1.0 - Math.sqrt(intensity)));
      int berryChance = (int) (4.0 * (1.0 - Math.sqrt(intensity)));
      int caveInChance = (int) (12.0 * (1.0 - Math.sqrt(intensity)));
      PacketDistributor.sendToPlayer(player, new ShakeScreenPayload(180.0F, (float) (12.0 * Math.sqrt(intensity))));
      player.playNotifySound(WitherStormModSoundEvents.EARTH_RUMBLE.get(), SoundSource.AMBIENT, 1.0F, 1.0F);
      BlockPos origin = player.blockPosition();
      if (ceiling(level, origin.getX(), origin.getY(), origin.getZ()) < level.getMaxBuildHeight()) {
         for (int x = -64; x < 64; x++) {
            for (int z = -64; z < 64; z++) {
               int finalX = origin.getX() + x, finalZ = origin.getZ() + z;
               if (!oneIn(random, chance) || !level.hasChunk(finalX >> 4, finalZ >> 4)) continue;
               int y = ceiling(level, finalX, origin.getY() + 4, finalZ);
               if (y >= level.getMaxBuildHeight()) continue;
               BlockPos pos = new BlockPos(finalX, y, finalZ);
               BlockState state = level.getBlockState(pos);
               BlockPos above = pos;
               for (int i = 0; i < 20; i++) {
                  BlockState current = level.getBlockState(above);
                  if (current.getBlock() instanceof CaveVines && CaveVines.hasGlowBerries(current) && oneIn(random, berryChance)) {
                     CaveVines.use(null, current, level, above);
                  }
                  above = above.above();
               }
               boolean canDrop = FallingBlock.isFree(level.getBlockState(pos.below()));
               if (canDrop && state.getBlock() instanceof FallingBlock && !state.is(Blocks.POINTED_DRIPSTONE)) {
                  FallingBlockEntity.fall(level, pos, state);
               } else if (canDrop && !state.is(BLACKLIST) && oneIn(random, caveInChance)) {
                  dropCluster(level, pos, random);
               }
               if (!state.isAir()) {
                  level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, state),
                     finalX + 0.5, y, finalZ + 0.5, 2, 0.5, 0.5, 0.5, 0.0);
                  level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                     finalX + 0.5, y, finalZ + 0.5, 4, 0.5, 0.5, 0.5, 1.0);
               }
            }
         }
      }
      for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-16, -16, -16), origin.offset(15, 15, 15))) {
         if (oneIn(random, chance)) disturb(level, pos.immutable(), player, random);
      }
   }

   private static void dropCluster(ServerLevel level, BlockPos pos, RandomSource random) {
      BlockClusterEntity cluster = WitherStormModEntityTypes.BLOCK_CLUSTER.get().create(level);
      if (cluster == null) return;
      cluster.populateWithRadius(pos, 1.0F);
      if (cluster.getBlockCount() == 0) return;
      float spin = (random.nextInt(257) - 128) * 0.0625F;
      cluster.setTime(50);
      cluster.setShouldCrumble(false);
      cluster.setRotationDelta(spin, spin);
      cluster.setNoGravity(false);
      cluster.setDeltaMovement(0.0, 0.25 * random.nextDouble(), 0.0);
      cluster.setPhysics(true);
      level.addFreshEntity(cluster);
   }

   /** Rattles doors, lamps and redstone components around the player. */
   private static void disturb(ServerLevel level, BlockPos pos, ServerPlayer player, RandomSource random) {
      BlockState state = level.getBlockState(pos);
      Block block = state.getBlock();
      boolean redstone = WitherStormModConfig.CAVE_RUMBLES_MESS_WITH_REDSTONE.get();
      if (block instanceof RedstoneLampBlock) {
         if (redstone && !state.getValue(RedstoneLampBlock.LIT)) {
            level.setBlock(pos, state.setValue(RedstoneLampBlock.LIT, true), 2);
            level.scheduleTick(pos, block, 20 + random.nextInt(10));
         }
      } else if (block instanceof TrapDoorBlock) {
         boolean open = state.getValue(TrapDoorBlock.OPEN);
         boolean bottom = state.getValue(TrapDoorBlock.HALF) == Half.BOTTOM;
         if (open == bottom) level.setBlockAndUpdate(pos, state.setValue(TrapDoorBlock.OPEN, !open));
      } else if (block instanceof RedStoneOreBlock) {
         level.setBlock(pos, state.setValue(RedStoneOreBlock.LIT, true), 2);
         level.scheduleTick(pos, block, 10 + random.nextInt(70));
      } else if (block instanceof BellBlock bell) {
         bell.attemptToRing(level, pos, null);
      } else if (redstone && block instanceof LeverBlock) {
         level.setBlockAndUpdate(pos, state.cycle(LeverBlock.POWERED));
      } else if (redstone && block instanceof ButtonBlock button) {
         button.press(state, level, pos, null);
      } else if (redstone && block instanceof PressurePlateBlock) {
         level.setBlock(pos, state.setValue(PressurePlateBlock.POWERED, true), 2);
         level.scheduleTick(pos, block, random.nextInt(60));
      } else if (redstone && block instanceof NoteBlock) {
         level.setBlockAndUpdate(pos, state.cycle(NoteBlock.NOTE));
      } else if (block instanceof SculkSensorBlock sensor) {
         sensor.stepOn(level, pos, state, player);
      }
   }
}
