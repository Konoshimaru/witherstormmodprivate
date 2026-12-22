package nonamecrackers2.witherstormmod.common.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Tainted wire placeholder. Original redstone connectivity and power propagation remain outstanding. */
public class WireBlock extends Block {
   public WireBlock(BlockBehaviour.Properties properties) {
      super(properties.noOcclusion());
   }
}
