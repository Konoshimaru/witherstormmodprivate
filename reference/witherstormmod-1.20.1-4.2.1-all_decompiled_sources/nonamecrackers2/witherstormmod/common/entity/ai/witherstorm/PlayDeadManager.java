/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm;

import java.util.Iterator;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.entity.FormidibombEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCriteriaTriggers;
import nonamecrackers2.witherstormmod.common.init.WitherStormModFeatures;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.packet.UpdatePlayDeadManagerMessage;
import nonamecrackers2.witherstormmod.common.world.gen.feature.CommandBlockPodiumFeature;

public class PlayDeadManager {
    protected final WitherStormEntity entity;
    protected State state = State.NORMAL_BEHAVIOR;
    protected int ticksSinceInit;
    protected int ticksSinceInitO;
    protected final int updateInterval = 120;
    protected int totalTickCount;
    @Nullable
    protected FormidibombEntity formidibomb;
    @Nullable
    protected BlockPos podiumPos;
    protected boolean podiumPlaced;
    @Nullable
    protected CommandBlockEntity commandBlock;
    protected int revivalTicks;
    protected boolean hasRecentlyBeenRevived;
    protected int revivalPlayerProtection;
    protected int timeSinceCommandBlockMissing;

    public PlayDeadManager(WitherStormEntity entity) {
        this.updateInterval = 120;
        this.revivalPlayerProtection = ((Integer)WitherStormModConfig.SERVER.revivalPlayerProtection.get()).intValue();
        this.entity = entity;
    }

    public void tick() {
        Level world = this.entity.m_9236_();
        this.getState().tick(world, this.entity, this);
        this.totalTickCount = this.totalTickCount + 1;
        Objects.requireNonNull(this);
        if (this.totalTickCount % 120 == 0) {
            this.sendChanges(PacketDistributor.DIMENSION.with(this::lambda$tick$0), true);
        }
        if (this.revivalTicks > this.revivalPlayerProtection * 1200) {
            this.hasRecentlyBeenRevived = false;
        }
    }

    public void setState(State state) {
        if (this.state != state) {
            this.state.finish((Level)this.entity.m_9236_(), this.entity, this, state);
            this.state = state;
            this.state.init((Level)this.entity.m_9236_(), this.entity, this);
            this.updateSegments();
            this.sendChanges(PacketDistributor.DIMENSION.with(this::lambda$setState$1), false);
        }
    }

    public void setStateRaw(State state) {
        if (this.state != state) {
            this.state = state;
            this.sendChanges(PacketDistributor.DIMENSION.with(this::lambda$setStateRaw$2), false);
        }
    }

    public void nextState() {
        State next = null;
        if (this.state.ordinal() + 1 < State.values().length) {
            next = State.values()[this.state.ordinal() + 1];
        }
        if (next != null) {
            this.state.finish((Level)this.entity.m_9236_(), this.entity, this, next);
            this.state = next;
            this.state.init((Level)this.entity.m_9236_(), this.entity, this);
            this.updateSegments();
            this.sendChanges(PacketDistributor.DIMENSION.with(this::lambda$nextState$3), false);
        }
    }

    public void updateSegments() {
        this.entity.getSegmentsManager().ifPresent(this::lambda$updateSegments$4);
    }

    public State getState() {
        return this.state;
    }

    public void explode() {
        this.setState(State.FALLING);
        if (!this.entity.m_9236_().f_46443_) {
            Iterator var1 = this.entity.m_9236_().m_45955_(TargetingConditions.m_148353_(), null, this.entity.getSearchBox().m_82400_(100.0)).iterator();
            while (true) {
                if (!var1.hasNext()) break;
                Player player = (Player)var1.next();
                WitherStormModCriteriaTriggers.PLAY_DEAD_TRIGGER.trigger((ServerPlayer)player, this.entity);
            }
        }
    }

    public void revive() {
        this.setState(State.REVIVING);
        if (!this.entity.m_9236_().f_46443_) {
            Iterator var1 = this.entity.m_9236_().m_45955_(TargetingConditions.m_148353_(), null, this.entity.getSearchBox().m_82400_(100.0)).iterator();
            while (true) {
                if (!var1.hasNext()) break;
                Player player = (Player)var1.next();
                WitherStormModCriteriaTriggers.REVIVAL_TRIGGER.trigger((ServerPlayer)player, this.entity);
            }
        }
    }

    public void sendChanges(PacketDistributor.PacketTarget target, boolean updateTick) {
        if (!this.entity.m_9236_().f_46443_) {
            UpdatePlayDeadManagerMessage message = new UpdatePlayDeadManagerMessage(this.entity.m_19879_(), this, updateTick);
            WitherStormModPacketHandlers.MAIN.send(target, message);
            this.getState().sendAdditionalPackets((Level)this.entity.m_9236_(), this.entity, this);
        }
    }

    public int getTicks() {
        return this.ticksSinceInit;
    }

    public void setTickAmount(int amount) {
        this.ticksSinceInit = amount;
    }

    public void setTickAmountAndO(int amount) {
        this.ticksSinceInit = amount;
        this.ticksSinceInitO = amount;
    }

    public void setFormidibomb(@Nullable FormidibombEntity entity) {
        this.formidibomb = entity;
    }

    public @Nullable FormidibombEntity getFormidibomb() {
        return this.formidibomb;
    }

    public @Nullable BlockPos getPodiumPos() {
        return this.podiumPos;
    }

    public void setPodiumPos(@Nullable BlockPos pos) {
        this.podiumPos = pos;
    }

    public boolean isPodiumPlaced() {
        return this.podiumPlaced;
    }

    public void setPodiumPlaced(boolean placed) {
        this.podiumPlaced = placed;
    }

    public boolean isPodiumAreaLoaded(BlockPos pos) {
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                ChunkPos chunkPos = new ChunkPos(pos);
                ChunkAccess chunk = this.entity.m_9236_().m_6522_(chunkPos.f_45578_ + x, chunkPos.f_45579_ + z, ChunkStatus.f_62326_, false);
                if (!(chunk instanceof LevelChunk)) {
                    return false;
                }
                FullChunkStatus type = ((LevelChunk)chunk).m_287138_();
                if (type.m_287205_(FullChunkStatus.BLOCK_TICKING)) continue;
                return false;
            }
        }
        return true;
    }

    public void placePodium() {
        if (!this.entity.m_9236_().f_46443_) {
            float yBodyRot = (this.entity.f_20883_ - 90f) * 0.017453292f;
            float x = Mth.m_14089_(yBodyRot) * 5f;
            float z = Mth.m_14031_(yBodyRot) * 5f;
            BlockPos pos = this.entity.m_20183_().m_7918_((int)x, -4, (int)z);
            if (!this.isPodiumPlaced()) {
                if (this.isPodiumAreaLoaded(pos)) {
                    ServerLevel world = (ServerLevel)this.entity.m_9236_();
                    if (((ConfiguredFeature)WitherStormModFeatures.getConfiguredFeature(world, WitherStormModFeatures.COMMAND_BLOCK_PODIUM_FEATURE.getId()).m_203334_()).m_224953_(world, (ChunkGenerator)world.m_7726_().m_8481_(), (RandomSource)this.entity.m_217043_(), pos)) {
                        this.setPodiumPos(pos);
                        this.setPodiumPlaced(true);
                        if (this.getCommandBlock() == null || !this.getCommandBlock().m_6084_()) {
                            CommandBlockEntity entity = new CommandBlockEntity(world, this.entity, (double)pos.m_123341_() + 0.5, (double)pos.m_123342_() + 11.0, (double)pos.m_123343_() + 0.5);
                            this.setCommandBlock(entity);
                            world.m_7967_(entity);
                        }
                    }
                }
            }
        }
    }

    public void removePodium() {
        if (!this.entity.m_9236_().f_46443_) {
            BlockPos pos = this.getPodiumPos();
            if (pos != null) {
                if (this.isPodiumPlaced()) {
                    if (this.isPodiumAreaLoaded(pos)) {
                        ServerLevel world = (ServerLevel)this.entity.m_9236_();
                        ConfiguredFeature<NoneFeatureConfiguration, CommandBlockPodiumFeature> feature = (ConfiguredFeature<NoneFeatureConfiguration, CommandBlockPodiumFeature>)(ConfiguredFeature)(ConfiguredFeature)WitherStormModFeatures.getConfiguredFeature(world, WitherStormModFeatures.COMMAND_BLOCK_PODIUM_FEATURE.getId()).m_203334_();
                        if (((CommandBlockPodiumFeature)feature.f_65377_()).remove(world, (ChunkGenerator)world.m_7726_().m_8481_(), (RandomSource)this.entity.m_217043_(), pos, (NoneFeatureConfiguration)feature.f_65378_())) {
                            this.setPodiumPos(null);
                            this.setPodiumPlaced(false);
                        }
                        if (this.getCommandBlock() != null) {
                            CommandBlockEntity entity = this.getCommandBlock();
                            entity.m_146870_();
                            this.setCommandBlock(null);
                        }
                    }
                }
            }
        }
    }

    public @Nullable CommandBlockEntity getCommandBlock() {
        return this.commandBlock;
    }

    public void setCommandBlock(@Nullable CommandBlockEntity entity) {
        this.commandBlock = entity;
    }

    public int getTicksSinceRevival() {
        return this.revivalTicks;
    }

    public void setTicksSinceRevival(int ticks) {
        this.revivalTicks = ticks;
    }

    public void setRecentlyRevived(boolean flag) {
        this.hasRecentlyBeenRevived = flag;
    }

    public boolean hasRecentlyBeenRevived() {
        return this.hasRecentlyBeenRevived;
    }

    public int getRevivalPlayerProtectionTime() {
        return this.revivalPlayerProtection;
    }

    public void setRevivalPlayerProtectionTime(int time) {
        this.revivalPlayerProtection = time;
    }

    public int getTicksSinceCommandBlockMissing() {
        return this.timeSinceCommandBlockMissing;
    }

    public void setTicksSinceCommandBlockMissing(int time) {
        this.timeSinceCommandBlockMissing = time;
    }
}
