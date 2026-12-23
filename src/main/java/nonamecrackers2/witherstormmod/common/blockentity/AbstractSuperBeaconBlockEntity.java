package nonamecrackers2.witherstormmod.common.blockentity;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.MenuProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.SuperBeaconMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

public abstract class AbstractSuperBeaconBlockEntity extends BlockEntity implements MenuProvider {
   protected int ticks;
   protected int beaconLevel;
   protected boolean isActive;
   protected boolean showWorkingArea;
   protected Holder<MobEffect> effect;

   protected AbstractSuperBeaconBlockEntity(BlockEntityType<? extends AbstractSuperBeaconBlockEntity> type,
         net.minecraft.core.BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   public void tick() {
      this.ticks++;
      if (this.level != null && !this.level.isClientSide && this.isActive && this.effect != null
            && this.ticks % 80 == 0 && this.level instanceof ServerLevel serverLevel) {
         this.applyEffect(serverLevel);
      }
   }

   protected abstract void applyEffect(ServerLevel level);

   public abstract List<Holder<MobEffect>> getValidEffects();

   public void cycleEffect() {
      List<Holder<MobEffect>> valid = this.getValidEffects();
      if (valid.isEmpty()) {
         this.effect = null;
      } else {
         int current = this.effect == null ? -1 : valid.indexOf(this.effect);
         this.effect = valid.get((current + 1) % valid.size());
      }
      this.markUpdated();
   }

   public void setEffect(Holder<MobEffect> effect) {
      if (effect == null || this.getValidEffects().contains(effect)) {
         this.effect = effect;
         this.markUpdated();
      }
   }

   public Holder<MobEffect> getEffect() {
      return this.effect;
   }

   public int getBeaconLevel() {
      return this.beaconLevel;
   }

   public boolean isActive() {
      return this.isActive;
   }

   public void setShowWorkingArea(boolean showWorkingArea) {
      this.showWorkingArea = showWorkingArea;
      this.markUpdated();
   }

   public boolean showWorkingArea() {
      return this.showWorkingArea;
   }

   protected void markUpdated() {
      this.setChanged();
      if (this.level != null) {
         this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
      }
   }

   @Override
   public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) {
      CompoundTag tag = new CompoundTag();
      this.saveAdditional(tag, registries);
      return tag;
   }

   @Override
   public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket() {
      return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
   }

   @Override
   public Component getDisplayName() {
      return Component.translatable("container.witherstormmod.super_beacon");
   }

   @Override
   public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
      return new SuperBeaconMenu(id, inventory, this);
   }

   protected void saveBeaconData(CompoundTag tag) {
      tag.putInt("BeaconTicks", this.ticks);
      tag.putInt("BeaconLevel", this.beaconLevel);
      tag.putBoolean("BeaconActive", this.isActive);
      tag.putBoolean("ShowWorkingArea", this.showWorkingArea);
      if (this.effect != null) {
         ResourceLocation key = BuiltInRegistries.MOB_EFFECT.getKey(this.effect.value());
         if (key != null) {
            tag.putString("SelectedEffect", key.toString());
         }
      } else {
         tag.remove("SelectedEffect");
      }
   }

   protected void loadBeaconData(CompoundTag tag) {
      this.ticks = tag.getInt("BeaconTicks");
      this.beaconLevel = tag.getInt("BeaconLevel");
      this.isActive = tag.getBoolean("BeaconActive");
      this.showWorkingArea = tag.getBoolean("ShowWorkingArea");
      this.effect = null;
      ResourceLocation key = ResourceLocation.tryParse(tag.getString("SelectedEffect"));
      if (key != null) {
         this.effect = BuiltInRegistries.MOB_EFFECT.getHolder(key).orElse(null);
      }
   }
}
