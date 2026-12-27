package nonamecrackers2.witherstormmod.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;
import nonamecrackers2.witherstormmod.common.blockentity.TaintedSignBlockEntity;

/** Tainted standing and wall signs which create the mod-owned sign block entity. */
public final class TaintedSignBlocks {
   private TaintedSignBlocks() {
   }

   public static class Standing extends StandingSignBlock {
      public Standing(BlockBehaviour.Properties properties, WoodType woodType) {
         super(woodType, properties);
      }

      @Override
      public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
         return new TaintedSignBlockEntity(pos, state);
      }
   }

   public static class Wall extends WallSignBlock {
      public Wall(BlockBehaviour.Properties properties, WoodType woodType) {
         super(woodType, properties);
      }

      @Override
      public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
         return new TaintedSignBlockEntity(pos, state);
      }
   }
}
