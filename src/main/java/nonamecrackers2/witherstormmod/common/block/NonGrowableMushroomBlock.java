package nonamecrackers2.witherstormmod.common.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.util.TriState;

public class NonGrowableMushroomBlock extends BushBlock {
   public static final MapCodec<NonGrowableMushroomBlock> CODEC = simpleCodec(NonGrowableMushroomBlock::new);
   private static final VoxelShape SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 6.0, 11.0);

   public NonGrowableMushroomBlock(Properties properties) {
      super(properties);
   }

   @Override
   protected MapCodec<NonGrowableMushroomBlock> codec() {
      return CODEC;
   }

   @Override
   protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
      return state.isSolidRender(level, pos);
   }

   @Override
   protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      BlockPos below = pos.below();
      BlockState ground = level.getBlockState(below);
      if (ground.is(BlockTags.MUSHROOM_GROW_BLOCK)) return true;
      TriState soil = ground.canSustainPlant(level, below, Direction.UP, state);
      if (!soil.isDefault()) return soil.isTrue();
      return level.getRawBrightness(pos, 0) < 13 && mayPlaceOn(ground, level, below);
   }

   @Override
   protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }
}
