/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.blockentity;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.blockentity.AbstractSuperBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.SuperBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.SuperSupportBeaconMenu;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.packet.ShakeScreenMessage;
import nonamecrackers2.witherstormmod.common.util.WorldUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SuperSupportBeaconBlockEntity
extends AbstractSuperBeaconBlockEntity {
    public static final int EFFECT_AREA_ARC = 90;
    private static final int[] FALLBACK_COLOR = new int[]{255, 255, 255};
    private static final Logger LOGGER = LogManager.getLogger();
    @Nullable
    private AbstractSuperBeaconBlockEntity.Color color;
    @Nullable
    private BlockPos connectedBeacon;

    public SuperSupportBeaconBlockEntity(BlockPos pos, BlockState state) {
        super((BlockEntityType)WitherStormModBlockEntityTypes.SUPER_SUPPORT_BEACON.get(), pos, state);
    }

    public void tick() {
        super.tick();
        if (!this.f_58857_.f_46443_) {
            BlockPos searchStart = this.f_58858_.m_7495_();
            int radius = 1;
            List<BlockState> blocks = (List<BlockState>)(List)Lists.newArrayList();
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    blocks.add(this.f_58857_.m_8055_(searchStart.m_7918_(x, 0, z)));
                }
            }
            AbstractSuperBeaconBlockEntity.Color matching = null;
            for (AbstractSuperBeaconBlockEntity.Color color : AbstractSuperBeaconBlockEntity.Color.values()) {
                if (blocks.stream().allMatch(SuperSupportBeaconBlockEntity::lambda$tick$0 /* captured: color */)) {
                    matching = color;
                    break;
                }
            }
            if (matching != this.color) {
                this.color = matching;
                this.markUpdated();
            }
            SuperBeaconBlockEntity beacon = this.getNearbyValidBeacon();
            if (beacon != null) {
                if (this.connectedBeacon != beacon.m_58899_()) {
                    this.markUpdated();
                }
                this.connectedBeacon = beacon.m_58899_();
            }
            boolean flag = !(this.color == null) && (!(beacon == null));
            if ((flag) != (this.isActive)) {
                if (flag) {
                    this.isActive = true;
                    this.activate();
                } else {
                    this.isActive = false;
                    this.deactivate();
                }
                this.markUpdated();
            }
        }
        SuperBeaconBlockEntity beacon = this.getConnectedBeaconEntity();
        if (beacon != null) {
            this.beaconLevel = beacon.beaconLevel;
            this.showWorkingArea = beacon.showWorkingArea();
            if (!this.f_58857_.f_46443_) {
                if (this.color != null) {
                    if (beacon.getResummonTicks() == this.getResummonThreshold()) {
                        this.playSound((SoundEvent)WitherStormModSoundEvents.WITHERED_BEACON_ACTIVATE.get(), 1f, 1f);
                        this.playSound((SoundEvent)WitherStormModSoundEvents.TREMBLE.get(), 10f, 1f);
                        Vec3 pos = Vec3.m_82512_(this.getConnectedBeacon());
                        WitherStormModPacketHandlers.MAIN.send((PacketDistributor.PacketTarget)PacketDistributor.NEAR.with(PacketDistributor.TargetPoint.p(pos.f_82479_, pos.f_82480_, pos.f_82481_, 20.0, this.f_58857_.m_46472_())), new ShakeScreenMessage(80f, 10f));
                    }
                }
            }
        }
    }

    protected void applyEffect(ServerLevel level) {
        if (this.getConnectedBeacon() != null) {
            BlockPos target = this.getConnectedBeacon();
            Vec3 targetVec = Vec3.m_82512_(target);
            float angleWithMainBeacon = SuperSupportBeaconBlockEntity.getAngleBetween((BlockPos)this.m_58899_(), (BlockPos)this.getConnectedBeacon());
            Iterator var5 = level.m_6907_().iterator();
            while (true) {
                if (!var5.hasNext()) break;
                ServerPlayer player = (ServerPlayer)var5.next();
                float angle = (float)(Mth.m_14136_(player.m_20185_() - targetVec.f_82479_, player.m_20189_() - targetVec.f_82481_) * 57.29577951308232);
                float diff = (angleWithMainBeacon - angle + 180f + 360f) % 360f - 180f;
                if (diff > 45f) {
                    continue;
                }
                if (diff < -45f) {
                    continue;
                }
                player.m_7292_(new MobEffectInstance(this.effect, 205, this.beaconLevel - 1, true, true));
            }
        }
    }

    public static float getAngleBetween(BlockPos blockPos, BlockPos blockTarget) {
        Vec3 pos = Vec3.m_82512_(blockPos);
        Vec3 target = Vec3.m_82512_(blockTarget);
        return (float)(Mth.m_14136_(pos.f_82479_ - target.f_82479_, pos.f_82481_ - target.f_82481_) * 57.29577951308232);
    }

    public float getThickness() {
        return 0.15f;
    }

    public float getOuterThickness() {
        return 0.2f;
    }

    public AbstractSuperBeaconBlockEntity.Color getColor() {
        return this.color;
    }

    public int[] getBeamColor() {
        AbstractSuperBeaconBlockEntity.Color color = this.getColor();
        if (color != null) {
            int[] tmp0 = new int[3];
            tmp0[0] = color.getRed();
            tmp0[1] = color.getGreen();
            tmp0[2] = color.getBlue();
            return tmp0;
        }
        return FALLBACK_COLOR;
    }

    private @Nullable SuperBeaconBlockEntity getNearbyValidBeacon() {
        AABB box = new AABB(this.m_58899_()).m_82400_(5.0);
        List<BlockEntity> entities = (List<BlockEntity>)(List)WorldUtil.getBlockEntitiesInAABB(this.f_58857_, box);
        Iterator var3 = entities.iterator();
        while (true) {
            if (!var3.hasNext()) break;
            BlockEntity entity = (BlockEntity)var3.next();
            if (!(entity instanceof SuperBeaconBlockEntity)) {
                continue;
            }
            SuperBeaconBlockEntity beacon = (SuperBeaconBlockEntity)entity;
            if (!beacon.isConnected((BlockPos)this.m_58899_())) {
                continue;
            }
            return beacon;
        }
        return null;
    }

    public @Nullable BlockPos getConnectedBeacon() {
        return this.connectedBeacon;
    }

    public SuperBeaconBlockEntity getConnectedBeaconEntity() {
        if (this.getConnectedBeacon() != null) {
            BlockEntity entity = this.f_58857_.m_7702_(this.getConnectedBeacon());
            if (entity instanceof SuperBeaconBlockEntity) {
                SuperBeaconBlockEntity superBeacon = (SuperBeaconBlockEntity)entity;
                return superBeacon;
            }
        }
        return null;
    }

    public Component m_5446_() {
        return this.name != null ? this.name : Component.m_237115_("container.witherstormmod.withered_support_beacon");
    }

    public void m_142466_(CompoundTag tag) {
        super.m_142466_(tag);
        int colorIndex = tag.m_128451_("Color");
        if (colorIndex >= 0 && colorIndex < AbstractSuperBeaconBlockEntity.Color.values().length) {
            this.color = AbstractSuperBeaconBlockEntity.Color.values()[colorIndex];
        } else {
            if (colorIndex == -1) {
                this.color = null;
            } else {
                LOGGER.warn("Read incorrect color index value {}", Integer.valueOf(colorIndex));
            }
        }
        if (tag.m_128441_("Connected")) {
            this.connectedBeacon = NbtUtils.m_129239_(tag.m_128469_("Connected"));
        } else {
            this.connectedBeacon = null;
        }
    }

    protected void m_183515_(CompoundTag tag) {
        super.m_183515_(tag);
        if (this.color != null) {
            tag.m_128405_("Color", this.color.ordinal());
        } else {
            tag.m_128405_("Color", -1);
        }
        if (this.connectedBeacon != null) {
            tag.m_128365_("Connected", NbtUtils.m_129224_(this.connectedBeacon));
        } else {
            tag.m_128473_("Connected");
        }
    }

    public Set<MobEffect> getValidEffects() {
        if (this.color != null) {
            return (Set<MobEffect>)(Set)this.color.getValidEffects();
        }
        return (Set<MobEffect>)(Set)ImmutableSet.of();
    }

    public void setShowWorkingArea(boolean flag) {
        SuperBeaconBlockEntity entity = this.getConnectedBeaconEntity();
        if (entity != null) {
            entity.setShowWorkingArea(flag);
        }
        super.setShowWorkingArea(flag);
    }

    public AbstractContainerMenu m_7208_(int id, Inventory inventory, Player player) {
        return BaseContainerBlockEntity.m_58629_(player, this.lockKey, (Component)this.m_5446_()) ? new SuperSupportBeaconMenu(id, inventory, this.data, ContainerLevelAccess.m_39289_(this.f_58857_, this.m_58899_()), this::doPowerUp, (Set<MobEffect>)(Set)this.getValidEffects()) : null;
    }

    public @Nullable BlockPos getBeamPos() {
        SuperBeaconBlockEntity connected = this.getConnectedBeaconEntity();
        boolean flag = false;
        if (connected != null && this.color != null && connected.getResummonTicks() > this.getResummonThreshold()) {
            flag = true;
        }
        BlockPos pos = this.getConnectedBeacon();
        if (!(pos == null) && (!(!flag))) {
            return pos.m_6630_(3);
        }
        return pos;
    }

    protected boolean shouldDoActivatedAnim() {
        SuperBeaconBlockEntity connected = this.getConnectedBeaconEntity();
        boolean flag = false;
        if (connected != null && this.color != null && connected.getResummonTicks() > this.getResummonThreshold()) {
            flag = true;
        }
        return (super.shouldDoActivatedAnim()) || (!(!flag));
    }

    protected int getResummonThreshold() {
        return 60 + this.color.ordinal() * 40;
    }
}
