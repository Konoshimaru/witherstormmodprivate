package nonamecrackers2.witherstormmod.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.ItemAbilities;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;

public class TaintedPumpkinBlock extends Block {
   public TaintedPumpkinBlock(Properties properties) {
      super(properties);
   }

   @Override
   protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      if (!stack.canPerformAction(ItemAbilities.SHEARS_CARVE)) {
         return super.useItemOn(stack, state, level, pos, player, hand, hit);
      }
      if (!level.isClientSide) {
         Direction side = hit.getDirection();
         Direction facing = side.getAxis() == Direction.Axis.Y ? player.getDirection().getOpposite() : side;
         level.playSound(null, pos, SoundEvents.PUMPKIN_CARVE, SoundSource.BLOCKS, 1.0F, 1.0F);
         level.setBlock(pos, WitherStormModBlocks.TAINTED_CARVED_PUMPKIN.get().defaultBlockState().setValue(TaintedCarvedPumpkinBlock.FACING, facing), 11);
         stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
      }
      return ItemInteractionResult.sidedSuccess(level.isClientSide);
   }
}
