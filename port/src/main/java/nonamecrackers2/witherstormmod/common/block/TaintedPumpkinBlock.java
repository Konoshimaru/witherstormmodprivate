package nonamecrackers2.witherstormmod.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.neoforge.common.ToolActions;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPumpkinBlocks;

public class TaintedPumpkinBlock extends Block {
    public TaintedPumpkinBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        ItemStack tool = player.getItemInHand(hand);
        if (!tool.canPerformAction(ToolActions.SHEARS_CARVE))
            return InteractionResult.PASS;

        if (!level.isClientSide) {
            Direction hitSide = hit.getDirection();
            Direction facing = hitSide.getAxis() == Direction.Axis.Y
                ? player.getDirection().getOpposite() : hitSide;
            level.playSound(null, pos, SoundEvents.PUMPKIN_CARVE, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.setBlock(pos, WitherStormModPumpkinBlocks.TAINTED_CARVED_PUMPKIN.get()
                .defaultBlockState().setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, facing), 11);
            tool.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            player.awardStat(Stats.ITEM_USED.get(Items.SHEARS));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}