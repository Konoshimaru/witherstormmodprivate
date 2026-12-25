package nonamecrackers2.witherstormmod.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.PushReaction;
import nonamecrackers2.witherstormmod.common.entity.FormidibombEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;

/** Ported without the block entity: the carried fuse and the particle type are not ported yet. */
public class FormidibombBlock extends TntBlock implements net.minecraft.world.level.block.EntityBlock {
   public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

   public FormidibombBlock(Properties properties) {
      super(properties);
      registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(UNSTABLE, false));
   }

   @Override
   public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
      if (!level.isClientSide) {
         FormidibombEntity entity = new FormidibombEntity(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, explosion.getIndirectSourceEntity(), level.getBlockState(pos));
         entity.initiateFuse(20);
         level.addFreshEntity(entity);
      }
   }

   @Override
   public void onCaughtFire(BlockState state, Level level, BlockPos pos, Direction face, LivingEntity igniter) {
      if (!level.isClientSide) {
         FormidibombEntity entity = new FormidibombEntity(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, igniter, state);
         if (level.getBlockEntity(pos) instanceof nonamecrackers2.witherstormmod.common.blockentity.FormidibombBlockEntity bomb
               && bomb.getStartFuse() > 0) {
            entity.copyFuse(bomb.getFuseLife(), bomb.getStartFuse());
         }
         int lit = nonamecrackers2.witherstormmod.common.config.WitherStormModConfig.CATCH_FIRE_FUSE_TICKS.get();
         if (entity.getFuse() > lit) entity.initiateFuse(lit);
         level.addFreshEntity(entity);
         level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
      }
   }

   @Override
   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      for (int i = 0; i < 6; i++) {
         double x = pos.getX() + 0.5 + (random.nextFloat() * 2.0 - 1.0) * 3.0;
         double y = pos.getY() + 0.5 + (random.nextFloat() * 2.0 - 1.0) * 3.0;
         double z = pos.getZ() + 0.5 + (random.nextFloat() * 2.0 - 1.0) * 3.0;
         level.addParticle(nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes.COMMAND_BLOCK.get(), x, y, z, (pos.getX() + 0.5 - x) * 0.3, (pos.getY() + 0.5 - y) * 0.3, (pos.getZ() + 0.5 - z) * 0.3);
      }
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
   }

   @Override
   public BlockState rotate(BlockState state, Rotation rotation) {
      return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
   }

   @Override
   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation(state.getValue(FACING)));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(FACING);
   }

   @Override
   public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new nonamecrackers2.witherstormmod.common.blockentity.FormidibombBlockEntity(pos, state);
   }

   @Override
   @SuppressWarnings("unchecked")
   public <T extends net.minecraft.world.level.block.entity.BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(
         Level level, BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
      if (type != nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes.FORMIDIBOMB.get()) return null;
      return (net.minecraft.world.level.block.entity.BlockEntityTicker<T>) (net.minecraft.world.level.block.entity.BlockEntityTicker<nonamecrackers2.witherstormmod.common.blockentity.FormidibombBlockEntity>)
         nonamecrackers2.witherstormmod.common.blockentity.FormidibombBlockEntity::tick;
   }

   /** A mined bomb keeps its fuse. */
   @Override
   protected java.util.List<net.minecraft.world.item.ItemStack> getDrops(BlockState state,
         net.minecraft.world.level.storage.loot.LootParams.Builder params) {
      java.util.List<net.minecraft.world.item.ItemStack> drops = super.getDrops(state, params);
      if (params.getOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY)
            instanceof nonamecrackers2.witherstormmod.common.blockentity.FormidibombBlockEntity bomb && bomb.getStartFuse() > 0) {
         for (net.minecraft.world.item.ItemStack stack : drops) {
            if (stack.getItem() instanceof nonamecrackers2.witherstormmod.common.item.FormidibombItem) {
               nonamecrackers2.witherstormmod.common.item.FormidibombItem.setFuse(stack, bomb.getFuseLife(), bomb.getStartFuse());
            }
         }
      }
      return drops;
   }

   @Override
   public PushReaction getPistonPushReaction(BlockState state) {
      return PushReaction.BLOCK;
   }
}
