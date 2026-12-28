package nonamecrackers2.witherstormmod.common;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraft.tags.BlockTags;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

/** The Wither shape with a command block in the middle summons the Storm. */
@EventBusSubscriber(modid = "witherstormmod")
public class StormSummoning {
   private static BlockPattern pattern;

   private static BlockPattern pattern() {
      if (pattern == null) {
         pattern = BlockPatternBuilder.start().aisle("^^^", "#$#", "~#~")
            .where('#', block -> block.getState().is(BlockTags.WITHER_SUMMON_BASE_BLOCKS))
            .where('^', block -> block.getState().is(Blocks.WITHER_SKELETON_SKULL)
               || block.getState().is(Blocks.WITHER_SKELETON_WALL_SKULL))
            .where('$', block -> block.getState().is(Blocks.COMMAND_BLOCK))
            .where('~', block -> block.getState().isAir())
            .build();
      }
      return pattern;
   }

   @SubscribeEvent
   public static void onPlace(BlockEvent.EntityPlaceEvent event) {
      if (!(event.getLevel() instanceof Level level) || level.isClientSide || level.getDifficulty() == Difficulty.PEACEFUL) return;
      if (!event.getPlacedBlock().is(Blocks.WITHER_SKELETON_SKULL) && !event.getPlacedBlock().is(Blocks.WITHER_SKELETON_WALL_SKULL)) return;
      BlockPattern.BlockPatternMatch match = pattern().find(level, event.getPos());
      if (match == null) return;
      WitherStormEntity storm = WitherStormModEntityTypes.WITHER_STORM.get().create(level);
      if (storm == null) return;

      for (int x = 0; x < pattern().getWidth(); x++) {
         for (int y = 0; y < pattern().getHeight(); y++) {
            BlockInWorld block = match.getBlock(x, y, 0);
            level.setBlock(block.getPos(), Blocks.AIR.defaultBlockState(), 2);
            level.levelEvent(2001, block.getPos(), Block.getId(block.getState()));
         }
      }
      BlockPos base = match.getBlock(1, 2, 0).getPos();
      float yaw = match.getForwards().toYRot();
      storm.moveTo(base.getX() + 0.5, base.getY() + 0.55, base.getZ() + 0.5, yaw, 0.0F);
      storm.yBodyRot = yaw;
      storm.setInvulnerableTicks(220);
      level.addFreshEntity(storm);
      for (var player : level.getEntitiesOfClass(net.minecraft.server.level.ServerPlayer.class,
            storm.getBoundingBox().inflate(50.0D))) {
         net.minecraft.advancements.CriteriaTriggers.SUMMONED_ENTITY.trigger(player, storm);
      }
      level.playSound(null, base, WitherStormModSoundEvents.COMMAND_BLOCK_ACTIVATES.get(),
         net.minecraft.sounds.SoundSource.HOSTILE, 4.0F, 1.0F);
   }
}
