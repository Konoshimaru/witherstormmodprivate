package nonamecrackers2.witherstormmod.common.block;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import nonamecrackers2.witherstormmod.common.blockentity.AbstractSuperBeaconBlockEntity;

public abstract class AbstractSuperBeaconBlock extends BaseEntityBlock {
   protected AbstractSuperBeaconBlock(Properties properties) {
      super(properties.noOcclusion());
   }

   @Override
   protected RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   protected static <T extends BlockEntity> BlockEntityTicker<T> createBeaconTicker(
         Level level, BlockEntityType<T> type,
         BlockEntityType<? extends AbstractSuperBeaconBlockEntity> expectedType) {
      return createTickerHelper(type, expectedType, (world, state, pos, entity) -> entity.tick());
   }
}
