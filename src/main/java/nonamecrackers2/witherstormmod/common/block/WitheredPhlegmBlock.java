package nonamecrackers2.witherstormmod.common.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Withered phlegm block shell; the original storage/container block entity remains outstanding. */
public class WitheredPhlegmBlock extends Block {
   public WitheredPhlegmBlock(BlockBehaviour.Properties properties) {
      super(properties.noOcclusion());
   }
}
