package nonamecrackers2.witherstormmod.common.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Decorative, non-colliding tainted remains. */
public class TaintedStatue extends Block {
   public TaintedStatue(BlockBehaviour.Properties properties) {
      super(properties.noOcclusion().noCollission());
   }
}
