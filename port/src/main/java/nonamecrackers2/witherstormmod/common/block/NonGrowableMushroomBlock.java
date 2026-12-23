package nonamecrackers2.witherstormmod.common.block;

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

/**
 * Decorative tainted mushroom. It uses vanilla mushroom light/soil rules,
 * but deliberately does not implement bonemeal growth into a huge mushroom.
 */
public class NonGrowableMushroomBlock extends BushBlock {
    private static final VoxelShape SHAPE = Block.box(5.0D, 0.0D, 5.0D, 11.0D, 6.0D, 11.0D);

    public NonGrowableMushroomBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BlockTags.MUSHROOM_GROW_BLOCK)
                || state.canSustainPlant(level, pos, Direction.UP, this);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos soilPos = pos.below();
        BlockState soil = level.getBlockState(soilPos);
        // Mycelium/podzol-style mushroom blocks accept mushrooms at any
        // brightness; other plant-supporting soil must be sufficiently dark.
        return soil.is(BlockTags.MUSHROOM_GROW_BLOCK)
                || (level.getMaxLocalRawBrightness(pos) < 13
                    && soil.canSustainPlant(level, soilPos, Direction.UP, this));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
