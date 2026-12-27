package nonamecrackers2.witherstormmod.common.blockentity;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.FormidibombEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;
import nonamecrackers2.witherstormmod.common.util.IFormidibomb;

public class FormidibombBlockEntity extends BlockEntity implements IFormidibomb {
   private int fuse;
   private int startFuse;
   @Nullable
   private LivingEntity owner;

   public FormidibombBlockEntity(BlockPos pos, BlockState state) {
      super(WitherStormModBlockEntityTypes.FORMIDIBOMB.get(), pos, state);
   }

   public void setFuse(int fuse, int startFuse, @Nullable LivingEntity owner) {
      this.fuse = fuse;
      this.startFuse = startFuse;
      this.owner = owner;
      setChanged();
      if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
   }

   @Override
   public int getFuseLife() {
      return fuse;
   }

   @Override
   public int getStartFuse() {
      return startFuse;
   }

   public static void tick(Level level, BlockPos pos, BlockState state, FormidibombBlockEntity bomb) {
      if (bomb.startFuse <= 0) return;
      if (level.isClientSide) {
         // The client counts along for the pulsing sound only.
         if (bomb.fuse > 0) bomb.fuse--;
         nonamecrackers2.witherstormmod.client.FormidibombFuseSounds.play(bomb);
         return;
      }
      if (WitherStormModConfig.FORMIDIBOMB_FUSE_ENABLED.get()) {
         bomb.fuse--;
         bomb.setChanged();
      }
      if (bomb.fuse <= 0) {
         level.removeBlock(pos, false);
      } else if (bomb.fuse <= bomb.startFuse / 4) {
         FormidibombEntity entity = new FormidibombEntity(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, bomb.owner, state);
         entity.copyFuse(bomb.fuse, bomb.startFuse);
         if (level.addFreshEntity(entity)) {
            level.removeBlock(pos, false);
            level.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
         }
      }
   }

   @Override
   public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket() {
      return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
   }

   @Override
   public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
      return saveWithoutMetadata(provider);
   }

   @Override
   protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
      super.saveAdditional(tag, provider);
      tag.putInt("Fuse", fuse);
      tag.putInt("StartFuse", startFuse);
   }

   @Override
   protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
      super.loadAdditional(tag, provider);
      fuse = tag.getInt("Fuse");
      startFuse = tag.getInt("StartFuse");
   }
}
