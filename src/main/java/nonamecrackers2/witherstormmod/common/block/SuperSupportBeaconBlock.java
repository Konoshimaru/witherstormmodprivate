package nonamecrackers2.witherstormmod.common.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import nonamecrackers2.witherstormmod.common.blockentity.SuperSupportBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;

public class SuperSupportBeaconBlock extends AbstractSuperBeaconBlock {
   private static final MapCodec<SuperSupportBeaconBlock> CODEC = simpleCodec(SuperSupportBeaconBlock::new);

   @Override
   protected MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   private static final VoxelShape SHAPE = Shapes.join(
      Block.box(3.0, 4.0, 3.0, 13.0, 14.0, 13.0),
      Shapes.join(Block.box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0),
         Block.box(2.0, 3.0, 2.0, 14.0, 4.0, 14.0), BooleanOp.OR),
      BooleanOp.OR);

   public SuperSupportBeaconBlock(Properties properties) {
      super(properties);
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new SuperSupportBeaconBlockEntity(pos, state);
   }

   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return createBeaconTicker(level, type, WitherStormModBlockEntityTypes.SUPER_SUPPORT_BEACON.get());
   }

   @Override
   protected VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   @Override
   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
         Player player, BlockHitResult hit) {
      if (!level.isClientSide && level.getBlockEntity(pos) instanceof SuperSupportBeaconBlockEntity beacon && beacon.isActive()) {
         beacon.cycleEffect();
      }
      return InteractionResult.sidedSuccess(level.isClientSide);
   }
}
