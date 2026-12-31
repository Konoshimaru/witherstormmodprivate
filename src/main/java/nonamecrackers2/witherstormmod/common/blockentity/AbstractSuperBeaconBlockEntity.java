package nonamecrackers2.witherstormmod.common.blockentity;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import java.util.Random;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.MenuProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.SuperBeaconMenu;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.SuperSupportBeaconMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.network.DistantSuperBeaconSnapshotPayload;

public abstract class AbstractSuperBeaconBlockEntity extends BlockEntity implements MenuProvider {
   protected int ticks;
   protected int beaconLevel;
   protected boolean isActive;
   protected boolean showWorkingArea;
   protected Holder<MobEffect> effect;
   protected int poweringUpAnimation;
   protected int effectSetCooldown;
   protected int activationTime;
   protected int beamHeight;
   protected float activateAnim;
   protected float activateAnimO;
   private final int randomOffset;

   protected AbstractSuperBeaconBlockEntity(BlockEntityType<? extends AbstractSuperBeaconBlockEntity> type,
         net.minecraft.core.BlockPos pos, BlockState state) {
      super(type, pos, state);
      this.randomOffset = new Random().nextInt(100);
   }

   public void tick() {
      this.ticks++;
      this.tickActivationAnimation();
      this.activateAnimO = this.activateAnim;
      if (this.shouldDoActivatedAnim()) {
         this.activateAnim += (1.0F - this.activateAnim) / 8.0F;
      } else {
         this.activateAnim += (0.0F - this.activateAnim) / 8.0F;
      }

      if (this.level != null && !this.level.isClientSide && this.isActive && !this.isPoweringUp()
            && (this.ticks + this.randomOffset) % 80 == 0) {
         this.level.playSound(null, this.getBlockPos(), WitherStormModSoundEvents.WITHERED_BEACON_AMBIENT.get(),
            SoundSource.BLOCKS, 1.0F, 1.0F);
      }

      if (this.poweringUpAnimation > 0) {
         this.poweringUpAnimation--;
         if (this.poweringUpAnimation == 40 && this.level instanceof ServerLevel serverLevel) {
            Vec3 center = Vec3.atCenterOf(this.getBlockPos());
            this.level.playSound(null, this.getBlockPos(),
               WitherStormModSoundEvents.TREMBLE.get(), SoundSource.BLOCKS, 5.0F, 1.0F);
            serverLevel.sendParticles(ParticleTypes.DRAGON_BREATH,
               center.x, center.y, center.z, 200, 1.0D, 1.0D, 1.0D, 0.2D);
            this.onPowerUpClimax();
         }
         if (this.poweringUpAnimation == 0) {
            this.markUpdated();
         }
      }
      if (this.level != null && !this.level.isClientSide && this.isActive && this.effect != null
            && this.level instanceof ServerLevel serverLevel) {
         // The original beacon refreshes its 205-tick effect every tick.
         this.applyEffect(serverLevel);
      }
      if (this.level != null && !this.level.isClientSide && this.effectSetCooldown > 0) {
         this.effectSetCooldown--;
      }

      if (this.level instanceof ServerLevel serverLevel && this.ticks % 10 == 0) {
         DistantSuperBeaconSnapshotPayload.sendSnapshot(serverLevel, this);
      }
   }

   protected abstract void applyEffect(ServerLevel level);

   protected void activate() {
      this.activationTime = 0;
      this.beamHeight = 0;
      this.markUpdated();
      this.playSound(WitherStormModSoundEvents.WITHERED_BEACON_ACTIVATE.get(), 1.0F, 1.0F);
   }

   protected void deactivate() {
      this.playSound(WitherStormModSoundEvents.WITHERED_BEACON_DEACTIVATE.get(), 1.0F, 1.0F);
   }

   protected void tickActivationAnimation() {
      if (this.hasReachedPowerUpClimax()) {
         this.activationTime++;
         if (this.beamHeight < 1024) {
            this.beamHeight += this.activationTime / 2;
         }
      }
   }

   protected boolean hasReachedPowerUpClimax() {
      return this.poweringUpAnimation <= 40;
   }

   protected boolean shouldDoActivatedAnim() {
      return this.isActive && this.hasReachedPowerUpClimax();
   }

   public float getActivateAnimation(float partialTick) {
      return Mth.lerp(partialTick, this.activateAnimO, this.activateAnim);
   }

   public int getTicks() {
      return this.ticks;
   }

   public int getBeamHeight() {
      return this.beamHeight;
   }

   public abstract int[] getBeamColor();

   public abstract float getThickness();

   public abstract float getOuterThickness();

   protected void playSound(SoundEvent sound, float volume, float pitch) {
      if (this.level != null && !this.level.isClientSide) {
         float variedPitch = pitch + (this.level.getRandom().nextFloat() - 0.5F) * 0.35F;
         this.level.playSound(null, this.getBlockPos(), sound, SoundSource.BLOCKS, volume, variedPitch);
      }
   }

   /** Called once on the server when the original 80-tick power-up reaches its climax. */
   protected void onPowerUpClimax() {
   }

   /** Starts the original 80-tick beacon power-up visual sequence. */
   public boolean startPowerUpSequence() {
      if (this.level == null || this.level.isClientSide || !this.isActive || this.poweringUpAnimation > 0) {
         return false;
      }
      this.poweringUpAnimation = 80;
      this.level.playSound(null, this.getBlockPos(), WitherStormModSoundEvents.WITHERED_BEACON_POWER_UP.get(),
         SoundSource.BLOCKS, 1.0F, 1.0F);
      this.markUpdated();
      return true;
   }

   public int getPoweringUpTicks() {
      return this.poweringUpAnimation;
   }

   public boolean isPoweringUp() {
      return this.poweringUpAnimation > 0;
   }

   /** Reference menu callback invoked after a player selects or clears the primary effect. */
   public void doPowerUp(ServerPlayer player) {
      this.playSound(WitherStormModSoundEvents.WITHERED_BEACON_ACTIVATE.get(), 1.0F, 1.0F);
   }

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

   public int getEffectSetCooldown() {
      return this.effectSetCooldown;
   }

   public void setEffectSetCooldown(int ticks) {
      this.effectSetCooldown = Math.max(0, ticks);
      this.markUpdated();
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
   public void setRemoved() {
      if (!this.isRemoved() && this.level instanceof ServerLevel serverLevel) {
         if (this.isActive) {
            this.deactivate();
         }
         DistantSuperBeaconSnapshotPayload.sendRemoval(serverLevel, this);
      }
      super.setRemoved();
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
      return this instanceof SuperSupportBeaconBlockEntity support
         ? new SuperSupportBeaconMenu(id, inventory, support)
         : new SuperBeaconMenu(id, inventory, this);
   }

   protected void saveBeaconData(CompoundTag tag) {
      tag.putInt("BeaconTicks", this.ticks);
      tag.putInt("BeaconLevel", this.beaconLevel);
      tag.putBoolean("BeaconActive", this.isActive);
      tag.putBoolean("ShowWorkingArea", this.showWorkingArea);
      tag.putInt("PoweringUpTicks", this.poweringUpAnimation);
      tag.putInt("EffectSetCooldown", this.effectSetCooldown);
      tag.putInt("ActivationTime", this.activationTime);
      tag.putInt("BeamHeight", this.beamHeight);
      tag.putFloat("ActivationAnim", this.activateAnim);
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
      this.poweringUpAnimation = tag.getInt("PoweringUpTicks");
      this.effectSetCooldown = Math.max(0, tag.getInt("EffectSetCooldown"));
      this.activationTime = tag.getInt("ActivationTime");
      this.beamHeight = tag.getInt("BeamHeight");
      this.activateAnim = tag.getFloat("ActivationAnim");
      this.activateAnimO = this.activateAnim;
      this.effect = null;
      ResourceLocation key = ResourceLocation.tryParse(tag.getString("SelectedEffect"));
      if (key != null) {
         this.effect = BuiltInRegistries.MOB_EFFECT.getHolder(key).orElse(null);
      }
   }
}
