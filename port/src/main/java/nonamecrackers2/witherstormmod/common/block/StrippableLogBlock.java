package nonamecrackers2.witherstormmod.common.block;

import java.util.function.Supplier;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.neoforge.common.ToolAction;
import net.minecraftforge.neoforge.common.ToolActions;

public class StrippableLogBlock extends RotatedPillarBlock {
    private final Supplier<Block> strippedBlock;

    public StrippableLogBlock(Properties properties, Supplier<Block> strippedBlock) {
        super(properties);
        this.strippedBlock = strippedBlock;
    }

    @Override public BlockState getToolModifiedState(BlockState state, UseOnContext context, ToolAction action, boolean simulate) {
        BlockState transformed = super.getToolModifiedState(state, context, action, simulate);
        if (transformed != null || action != ToolActions.AXE_STRIP)
            return transformed;
        return strippedBlock.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS));
    }
}