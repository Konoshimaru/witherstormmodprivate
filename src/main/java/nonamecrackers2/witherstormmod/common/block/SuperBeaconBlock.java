package nonamecrackers2.witherstormmod.common.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import nonamecrackers2.witherstormmod.common.blockentity.SuperBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;

public class SuperBeaconBlock extends AbstractSuperBeaconBlock {
   private static final MapCodec<SuperBeaconBlock> CODEC = simpleCodec(SuperBeaconBlock::new);

   @Override
   protected MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   public SuperBeaconBlock(Properties properties) {
      super(properties);
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new SuperBeaconBlockEntity(pos, state);
   }

   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return createBeaconTicker(level, type, WitherStormModBlockEntityTypes.SUPER_BEACON.get());
   }

   @Override
   protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
         Player player, InteractionHand hand, BlockHitResult hit) {
      if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof SuperBeaconBlockEntity beacon)) {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }

      // Each recipe ingredient occupies its own beacon inventory slot, matching
      // the original 16-slot recipe matcher. One right-click inserts one item.
      if (level.isClientSide) {
         return ItemInteractionResult.sidedSuccess(true);
      }

      for (int slot = 0; slot < beacon.getContainerSize(); slot++) {
         if (beacon.getItem(slot).isEmpty() && beacon.canPlaceItem(slot, stack)) {
            ItemStack ingredient = stack.copy();
            ingredient.setCount(1);
            beacon.setItem(slot, ingredient);
            if (!player.getAbilities().instabuild) {
               stack.shrink(1);
            }
            return ItemInteractionResult.sidedSuccess(false);
         }
      }

      return ItemInteractionResult.FAIL;
   }

   @Override
   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
         Player player, BlockHitResult hit) {
      if (!level.isClientSide && level.getBlockEntity(pos) instanceof SuperBeaconBlockEntity beacon) {
         player.openMenu(beacon);
      }
      return InteractionResult.sidedSuccess(level.isClientSide);
   }
}
