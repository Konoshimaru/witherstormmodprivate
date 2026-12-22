package nonamecrackers2.witherstormmod.common.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;

/** Sign entity whose type accepts the tainted standing and wall sign blocks. */
public class TaintedSignBlockEntity extends SignBlockEntity {
   public TaintedSignBlockEntity(BlockPos pos, BlockState state) {
      super(pos, state);
   }

   @Override
   public BlockEntityType<TaintedSignBlockEntity> getType() {
      return WitherStormModBlockEntityTypes.TAINTED_SIGN.get();
   }
}
