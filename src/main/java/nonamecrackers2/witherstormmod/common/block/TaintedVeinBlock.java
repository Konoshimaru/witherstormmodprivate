package nonamecrackers2.witherstormmod.common.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Tainted flesh vein block. Connected-vein placement/render rules are still simplified. */
public class TaintedVeinBlock extends Block {
   public TaintedVeinBlock(BlockBehaviour.Properties properties) {
      super(properties.noOcclusion().noCollission());
   }
}
