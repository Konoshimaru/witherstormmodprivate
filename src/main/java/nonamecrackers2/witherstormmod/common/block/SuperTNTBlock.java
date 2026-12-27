package nonamecrackers2.witherstormmod.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import nonamecrackers2.witherstormmod.common.entity.SuperTNTEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

public class SuperTNTBlock extends TntBlock {
   public SuperTNTBlock(Properties properties) {
      super(properties);
   }

   @Override
   public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
      if (!level.isClientSide) {
         SuperTNTEntity entity = new SuperTNTEntity(WitherStormModEntityTypes.SUPER_TNT.get(), level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
         int fuse = level.random.nextInt(entity.getFuse() / 4) + entity.getFuse() / 8;
         entity.setFuse(fuse);
         entity.setStartFuse(fuse);
         level.addFreshEntity(entity);
      }
   }

   @Override
   public void onCaughtFire(BlockState state, Level level, BlockPos pos, Direction face, LivingEntity igniter) {
      if (!level.isClientSide) {
         SuperTNTEntity entity = new SuperTNTEntity(WitherStormModEntityTypes.SUPER_TNT.get(), level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
         level.addFreshEntity(entity);
         level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), WitherStormModSoundEvents.SUPER_TNT_PRIMED.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
      }
   }

   @Override
   public PushReaction getPistonPushReaction(BlockState state) {
      return PushReaction.BLOCK;
   }
}
