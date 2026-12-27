package nonamecrackers2.witherstormmod.common.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.HangingSignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;

/** Hanging-sign entity whose type accepts the tainted ceiling and wall hanging signs. */
public class TaintedHangingSignBlockEntity extends HangingSignBlockEntity {
   public TaintedHangingSignBlockEntity(BlockPos pos, BlockState state) {
      super(pos, state);
   }

   @Override
   public BlockEntityType<TaintedHangingSignBlockEntity> getType() {
      return WitherStormModBlockEntityTypes.TAINTED_HANGING_SIGN.get();
   }
}
