package nonamecrackers2.witherstormmod.common.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

// Golem summoning comes back when the sickened golems are ported.
public class TaintedCarvedPumpkinBlock extends HorizontalDirectionalBlock implements Equipable {
   public static final MapCodec<TaintedCarvedPumpkinBlock> CODEC = simpleCodec(TaintedCarvedPumpkinBlock::new);

   public TaintedCarvedPumpkinBlock(Properties properties) {
      super(properties);
   }

   @Override
   protected MapCodec<TaintedCarvedPumpkinBlock> codec() {
      return CODEC;
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(FACING);
   }

   @Override
   public EquipmentSlot getEquipmentSlot() {
      return EquipmentSlot.HEAD;
   }
}
