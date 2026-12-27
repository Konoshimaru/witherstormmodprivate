package nonamecrackers2.witherstormmod.common.block;

import com.mojang.serialization.MapCodec;
import java.util.function.Predicate;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.pattern.BlockPattern.BlockPatternMatch;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import nonamecrackers2.witherstormmod.common.entity.SickenedIronGolem;
import nonamecrackers2.witherstormmod.common.entity.SickenedSnowGolem;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;

public class TaintedCarvedPumpkinBlock extends HorizontalDirectionalBlock implements Equipable {
   private static final MapCodec<TaintedCarvedPumpkinBlock> CODEC =
      simpleCodec(TaintedCarvedPumpkinBlock::new);
   public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

   private static final Predicate<BlockState> PUMPKINS_PREDICATE = state -> state != null
      && (state.is(WitherStormModBlocks.TAINTED_CARVED_PUMPKIN.get())
         || state.is(WitherStormModBlocks.TAINTED_JACK_O_LANTERN.get()));

   private BlockPattern taintedSnowGolemBase;
   private BlockPattern taintedSnowGolemFull;
   private BlockPattern taintedIronGolemBase;
   private BlockPattern taintedIronGolemFull;

   public TaintedCarvedPumpkinBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
   }

   @Override
   protected MapCodec<? extends TaintedCarvedPumpkinBlock> codec() {
      return CODEC;
   }

   public boolean canSpawnGolem(LevelReader level, BlockPos pos) {
      return this.getOrCreateTaintedIronGolemBase().find(level, pos) != null
         || this.getOrCreateTaintedSnowGolemBase().find(level, pos) != null;
   }

   private void trySpawnGolem(Level level, BlockPos pos) {
      BlockPatternMatch snowMatch = this.getOrCreateTaintedSnowGolemFull().find(level, pos);
      if (snowMatch != null) {
         SickenedSnowGolem golem = WitherStormModEntityTypes.SICKENED_SNOW_GOLEM.get().create(level);
         if (golem != null) {
            BlockPos spawnPos = snowMatch.getBlock(0, 2, 0).getPos();
            CarvedPumpkinBlock.clearPatternBlocks(level, snowMatch);
            golem.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY() + 0.05D,
               spawnPos.getZ() + 0.5D, 0.0F, 0.0F);
            level.addFreshEntity(golem);
            CarvedPumpkinBlock.updatePatternBlocks(level, snowMatch);
         }
         return;
      }

      BlockPatternMatch ironMatch = this.getOrCreateTaintedIronGolemFull().find(level, pos);
      if (ironMatch != null) {
         SickenedIronGolem golem = WitherStormModEntityTypes.SICKENED_IRON_GOLEM.get().create(level);
         if (golem != null) {
            BlockPos spawnPos = ironMatch.getBlock(1, 2, 0).getPos();
            CarvedPumpkinBlock.clearPatternBlocks(level, ironMatch);
            golem.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY() + 0.05D,
               spawnPos.getZ() + 0.5D, 0.0F, 0.0F);
            level.addFreshEntity(golem);

            for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class,
                  golem.getBoundingBox().inflate(5.0D))) {
               CriteriaTriggers.SUMMONED_ENTITY.trigger(player, golem);
            }
            CarvedPumpkinBlock.updatePatternBlocks(level, ironMatch);
         }
      }
   }

   @Override
   public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
      if (!state.is(oldState.getBlock()) && !level.isClientSide) {
         this.trySpawnGolem(level, pos);
      }
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(FACING);
   }

   private BlockPattern getOrCreateTaintedSnowGolemBase() {
      if (this.taintedSnowGolemBase == null) {
         this.taintedSnowGolemBase = BlockPatternBuilder.start()
            .aisle(" ", "#", "#")
            .where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.SNOW_BLOCK)))
            .build();
      }
      return this.taintedSnowGolemBase;
   }

   private BlockPattern getOrCreateTaintedSnowGolemFull() {
      if (this.taintedSnowGolemFull == null) {
         this.taintedSnowGolemFull = BlockPatternBuilder.start()
            .aisle("^", "#", "#")
            .where('^', BlockInWorld.hasState(PUMPKINS_PREDICATE))
            .where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.SNOW_BLOCK)))
            .build();
      }
      return this.taintedSnowGolemFull;
   }

   private BlockPattern getOrCreateTaintedIronGolemBase() {
      if (this.taintedIronGolemBase == null) {
         this.taintedIronGolemBase = BlockPatternBuilder.start()
            .aisle("~ ~", "###", "~#~")
            .where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.IRON_BLOCK)))
            .where('~', BlockInWorld.hasState(BlockState::isAir))
            .build();
      }
      return this.taintedIronGolemBase;
   }

   private BlockPattern getOrCreateTaintedIronGolemFull() {
      if (this.taintedIronGolemFull == null) {
         this.taintedIronGolemFull = BlockPatternBuilder.start()
            .aisle("~^~", "###", "~#~")
            .where('^', BlockInWorld.hasState(PUMPKINS_PREDICATE))
            .where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.IRON_BLOCK)))
            .where('~', BlockInWorld.hasState(BlockState::isAir))
            .build();
      }
      return this.taintedIronGolemFull;
   }

   @Override
   public EquipmentSlot getEquipmentSlot() {
      return EquipmentSlot.HEAD;
   }
}
