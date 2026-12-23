/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.blockentity;

import com.google.common.collect.ImmutableSet;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.LockCode;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.extensions.IForgeBlockEntity;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.packet.RemoveDistantSuperBeaconMessage;
import nonamecrackers2.witherstormmod.common.packet.UpdateDistantSuperBeaconMessage;

public abstract class AbstractSuperBeaconBlockEntity
extends BlockEntity
implements MenuProvider {
    public static final Set<MobEffect> VALID_EFFECTS;
    public static final int POWER_UP_ANIM_TIME = 80;
    public static final int POWER_UP_CLIMAX = 40;
    public static final int CONTAINER_DATA_SIZE = 4;
    public static final int SCAN_DIST = 5;
    public static final int COOLDOWN = 200;
    protected final Predicate<BlockEntity> isValidSupportBeacon;
    protected final Random random;
    protected int ticks;
    protected int activationTime;
    protected int beamHeight;
    @Nullable
    protected MobEffect effect;
    protected boolean isActive;
    protected float activateAnim;
    protected float activateAnimO;
    protected LockCode lockKey;
    @Nullable
    protected Component name;
    public int beaconLevel;
    protected int randomOffset;
    protected final ContainerData data;
    protected int poweringUpAnimation;
    protected boolean showWorkingArea;
    protected int effectSetCooldown;

    public AbstractSuperBeaconBlockEntity(BlockEntityType<? extends AbstractSuperBeaconBlockEntity> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.isValidSupportBeacon = this::lambda$new$0;
        this.random = new Random();
        this.lockKey = LockCode.f_19102_;
        this.data = new AbstractSuperBeaconBlockEntity.1(this);
        this.randomOffset = this.random.nextInt(100);
    }

    public void tick() {
        this.ticks = this.ticks + 1;
        if (!this.f_58857_.f_46443_) {
            Objects.requireNonNull(this.f_58857_);
            WitherStormModPacketHandlers.MAIN.send(PacketDistributor.DIMENSION.with(this.f_58857_::m_46472_), new UpdateDistantSuperBeaconMessage(this.m_58899_(), this.getBeamColor(), this.isActive(), this.getBeamHeight(), this.getThickness(), this.getOuterThickness()));
        }
        this.tickActivationAnimation();
        this.activateAnimO = this.activateAnim;
        if (this.shouldDoActivatedAnim()) {
            this.activateAnim = this.activateAnim + (1f - this.activateAnim) / 8f;
        } else {
            this.activateAnim = this.activateAnim + (0f - this.activateAnim) / 8f;
        }
        if (this.isActive() && !this.isPoweringUp() && (this.ticks + this.randomOffset) % 80 == 0) {
            this.f_58857_.m_5594_(null, (BlockPos)this.m_58899_(), (SoundEvent)WitherStormModSoundEvents.WITHERED_BEACON_AMBIENT.get(), SoundSource.BLOCKS, 1f, 1f);
        }
        if (this.poweringUpAnimation > 0) {
            this.poweringUpAnimation = this.poweringUpAnimation - 1;
            this.doPoweringUpAnimation();
        }
        if (!this.f_58857_.f_46443_ && this.effect != null && this.isActive()) {
            this.applyEffect((ServerLevel)this.f_58857_);
        }
        if (!this.f_58857_.f_46443_ && this.effectSetCooldown > 0) {
            this.effectSetCooldown = this.effectSetCooldown - 1;
        }
    }

    protected abstract void applyEffect(ServerLevel var1);

    public void doActivationSequence() {
        this.beamHeight = 0;
        this.activationTime = 0;
        this.markUpdated();
    }

    protected void tickActivationAnimation() {
        if (this.hasReachedPowerUpClimax()) {
            this.activationTime = this.activationTime + 1;
            if (this.beamHeight < 1024) {
                this.beamHeight = this.beamHeight + this.activationTime / 2;
            }
        }
    }

    protected void doPoweringUpAnimation() {
    }

    public int getTicks() {
        return this.ticks;
    }

    public AABB getRenderBoundingBox() {
        return IForgeBlockEntity.INFINITE_EXTENT_AABB;
    }

    public int getBeamHeight() {
        return this.beamHeight;
    }

    public boolean isActive() {
        return this.isActive;
    }

    public float getActivateAnimation(float partialTicks) {
        return Mth.m_14179_(partialTicks, this.activateAnimO, this.activateAnim);
    }

    protected void activate() {
        this.playSound((SoundEvent)WitherStormModSoundEvents.WITHERED_BEACON_ACTIVATE.get(), 1f, 1f);
        this.doActivationSequence();
    }

    protected void deactivate() {
        this.playSound((SoundEvent)WitherStormModSoundEvents.WITHERED_BEACON_DEACTIVATE.get(), 1f, 1f);
    }

    protected void playSound(SoundEvent event, float volume, float pitch) {
        this.f_58857_.m_5594_(null, (BlockPos)this.m_58899_(), event, SoundSource.BLOCKS, volume, pitch + (this.random.nextFloat() - 0.5f) * 0.35f);
    }

    public void m_7651_() {
        super.m_7651_();
        if (this.isActive()) {
            this.deactivate();
        }
        if (!this.f_58857_.f_46443_) {
            Objects.requireNonNull(this.f_58857_);
            WitherStormModPacketHandlers.MAIN.send(PacketDistributor.DIMENSION.with(this.f_58857_::m_46472_), new RemoveDistantSuperBeaconMessage(this.m_58899_()));
        }
    }

    public abstract float getThickness();

    public abstract float getOuterThickness();

    public Packet<ClientGamePacketListener> m_58483_() {
        return (Packet<ClientGamePacketListener>)(Packet)ClientboundBlockEntityDataPacket.m_195640_(this);
    }

    public CompoundTag m_5995_() {
        return this.m_187482_();
    }

    public void onLoad() {
        super.onLoad();
        this.f_58857_.getCapability(WitherStormModCapabilities.CHUNK_LOADING_BLOCK_ENTITIES).ifPresent(this::lambda$onLoad$1);
    }

    public void m_142466_(CompoundTag tag) {
        super.m_142466_(tag);
        this.activationTime = tag.m_128451_("ActivationTime");
        this.beamHeight = tag.m_128451_("BeamHeight");
        this.isActive = tag.m_128471_("IsActive");
        if (tag.m_128425_("CustomName", 8)) {
            this.name = Component.Serializer.m_130701_(tag.m_128461_("CustomName"));
        }
        this.poweringUpAnimation = tag.m_128451_("PowerUpTime");
        this.activateAnim = tag.m_128457_("ActivationAnim");
        this.effect = MobEffect.m_19453_(tag.m_128451_("Primary"));
        this.showWorkingArea = tag.m_128471_("ShowWorkingArea");
        this.effectSetCooldown = tag.m_128451_("Cooldown");
        this.lockKey = LockCode.m_19111_(tag);
    }

    protected void m_183515_(CompoundTag tag) {
        super.m_183515_(tag);
        tag.m_128405_("ActivationTime", this.activationTime);
        tag.m_128405_("BeamHeight", this.beamHeight);
        tag.m_128379_("IsActive", this.isActive);
        if (this.name != null) {
            tag.m_128359_("CustomName", (String)Component.Serializer.m_130703_(this.name));
        }
        tag.m_128405_("PowerUpTime", this.poweringUpAnimation);
        tag.m_128350_("ActivationAnim", this.activateAnim);
        tag.m_128405_("Primary", MobEffect.m_19459_(this.effect));
        tag.m_128379_("ShowWorkingArea", this.showWorkingArea);
        tag.m_128405_("Cooldown", this.effectSetCooldown);
        this.lockKey.m_19109_(tag);
    }

    protected void markUpdated() {
        this.m_6596_();
        this.f_58857_.m_7260_((BlockPos)this.m_58899_(), (BlockState)this.m_58900_(), (BlockState)this.m_58900_(), 3);
    }

    public void setCustomName(@Nullable Component component) {
        this.name = component;
    }

    public Component m_5446_() {
        return this.name != null ? this.name : Component.m_237115_("container.witherstormmod.withered_beacon");
    }

    public boolean isPoweringUp() {
        return this.poweringUpAnimation > 0;
    }

    public boolean hasReachedPowerUpClimax() {
        return this.poweringUpAnimation <= 40;
    }

    public abstract Set<MobEffect> getValidEffects();

    public void doPowerUp(ServerPlayer player) {
        this.playSound((SoundEvent)WitherStormModSoundEvents.WITHERED_BEACON_ACTIVATE.get(), 1f, 1f);
    }

    public void setShowWorkingArea(boolean flag) {
        this.showWorkingArea = flag;
        this.markUpdated();
    }

    public boolean showWorkingArea() {
        return this.showWorkingArea;
    }

    public abstract int[] getBeamColor();

    public int getCooldown() {
        return this.effectSetCooldown;
    }

    public void setCooldown(int cooldown) {
        this.effectSetCooldown = cooldown;
    }

    protected boolean shouldDoActivatedAnim() {
        return !(!this.isActive()) && (!(!this.hasReachedPowerUpClimax()));
    }

    protected int getResummonThreshold() {
        return 60 + Color.values().length * 40;
    }

    static {
        MobEffect[] tmp0 = new MobEffect[2];
        tmp0[0] = MobEffects.f_19605_;
        tmp0[1] = MobEffects.f_19618_;
        VALID_EFFECTS = (Set<MobEffect>)(Set)ImmutableSet.of(MobEffects.f_19600_, MobEffects.f_19606_, MobEffects.f_19598_, MobEffects.f_19603_, MobEffects.f_19596_, MobEffects.f_19611_, tmp0);
    }
}
