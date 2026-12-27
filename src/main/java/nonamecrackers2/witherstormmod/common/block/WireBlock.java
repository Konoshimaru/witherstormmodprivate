package nonamecrackers2.witherstormmod.common.block;

import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Tainted dust wire.
 *
 * It reuses Minecraft's redstone-wire state, connection, neighbour-update and power
 * propagation implementation. Any Wither-Storm-specific taint interactions can be
 * layered on this base separately.
 */
public class WireBlock extends RedStoneWireBlock {
   public WireBlock(BlockBehaviour.Properties properties) {
      super(properties);
   }
}
