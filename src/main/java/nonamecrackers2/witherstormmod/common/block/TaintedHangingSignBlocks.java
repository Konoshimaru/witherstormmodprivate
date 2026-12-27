package nonamecrackers2.witherstormmod.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;
import nonamecrackers2.witherstormmod.common.blockentity.TaintedHangingSignBlockEntity;

/** Tainted ceiling and wall hanging signs which create the mod-owned block entity. */
public final class TaintedHangingSignBlocks {
   private TaintedHangingSignBlocks() {
   }

   public static class Ceiling extends CeilingHangingSignBlock {
      public Ceiling(BlockBehaviour.Properties properties, WoodType woodType) {
         super(woodType, properties);
      }

      @Override
      public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
         return new TaintedHangingSignBlockEntity(pos, state);
      }
   }

   public static class Wall extends WallHangingSignBlock {
      public Wall(BlockBehaviour.Properties properties, WoodType woodType) {
         super(woodType, properties);
      }

      @Override
      public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
         return new TaintedHangingSignBlockEntity(pos, state);
      }
   }
}
