/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class NonGrowableMushroomBlock
extends BushBlock {
    protected static final VoxelShape SHAPE = Block.m_49796_(5.0, 0.0, 5.0, 11.0, 6.0, 11.0);

    public NonGrowableMushroomBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    protected boolean m_6266_(BlockState state, BlockGetter reader, BlockPos pos) {
        return state.m_60804_(reader, pos);
    }

    public boolean m_7898_(BlockState state, LevelReader reader, BlockPos pos) {
        BlockPos blockpos = pos.m_7495_();
        BlockState blockstate = reader.m_8055_(blockpos);
        if (blockstate.m_204336_(BlockTags.f_13057_)) {
            return true;
        }
        return !(reader.m_45524_(pos, 0) >= 13) && (!(!blockstate.canSustainPlant(reader, blockpos, Direction.UP, this)));
    }

    public VoxelShape m_5940_(BlockState state, BlockGetter reader, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
