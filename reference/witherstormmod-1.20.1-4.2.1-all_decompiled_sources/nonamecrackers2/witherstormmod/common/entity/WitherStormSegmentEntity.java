/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.client.init.WitherStormModClientCapabilities;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.BowelsInstanceManager;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.PlayDeadManager;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.SegmentsManager;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.SymbiontSummoningManager;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.HeadManager;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.WitherStormHead;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.ultimatetarget.UltimateTargetManager;
import nonamecrackers2.witherstormmod.common.init.WitherStormModAttributes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.util.ClusterBuilderHelper;
import nonamecrackers2.witherstormmod.common.util.StormHeadOffsets;
import nonamecrackers2.witherstormmod.common.util.TractorBeamHelper;
import org.jetbrains.annotations.NotNull;

public class WitherStormSegmentEntity
extends WitherStormEntity {
    private static final EntityDataAccessor<Optional<UUID>> PARENT_UUID;
    private static final EntityDimensions STARTING_SIZE;
    private static final EntityDimensions EVOLVED_SIZE;
    @Nullable
    private WitherStormEntity parent;
    private final int tillFreeFall;
    private int dropTime;
    private int nextDropTime;
    private int timeWithParent;
    @Nullable
    private Vec3 wantedSegmentPos;
    @Nullable
    private Vec3 randomStrollPos;
    private int tillNextRandomStroll;
    private float randomBodyRotAngleOffset;
    static final /* synthetic */ boolean $assertionsDisabled;

    public WitherStormSegmentEntity(EntityType<? extends WitherStormEntity> entityTypeIn, Level worldIn) {
        super(entityTypeIn, worldIn);
        this.nextDropTime = 120 + this.f_19796_.m_188503_(160);
        this.f_21364_ = 0;
        this.partsEnabled = false;
        this.shouldFollowUltimateTarget = false;
        this.chunkloads = false;
        this.shouldPlaySoundLoop = false;
        this.shouldPlayGlobalSounds = false;
        this.shouldIgnoreFormidibomb = true;
        this.tillFreeFall = Math.max(220, this.f_19796_.m_188503_(260));
    }

    @NotNull
    protected @NotNull BodyRotationControl m_7560_() {
        return new WitherStormSegmentEntity.BodyController();
    }

    protected HeadManager makeHeadManager() {
        return new HeadManager(this, StormHeadOffsets.SEGMENT);
    }

    protected Optional<SegmentsManager> makeSegmentsManager() {
        return (Optional<SegmentsManager>)(Optional)Optional.empty();
    }

    protected Optional<SymbiontSummoningManager> makeSummoningManager() {
        return (Optional<SymbiontSummoningManager>)(Optional)Optional.empty();
    }

    protected Optional<BowelsInstanceManager> makeBowelsInstanceManager() {
        return (Optional<BowelsInstanceManager>)(Optional)Optional.empty();
    }

    protected Optional<UltimateTargetManager> makeUltimateTargetManager() {
        return (Optional<UltimateTargetManager>)(Optional)Optional.empty();
    }

    protected Optional<ServerBossEvent> makeBossEvent() {
        return (Optional<ServerBossEvent>)(Optional)Optional.empty();
    }

    public WitherStormSegmentEntity(WitherStormEntity parent) {
        this((EntityType<? extends WitherStormEntity>)(EntityType)(EntityType)WitherStormModEntityTypes.WITHER_STORM_SEGMENT.get(), parent.m_9236_());
        this.setParent(parent);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.m_33035_().m_22268_((Attribute)WitherStormModAttributes.TARGET_STATIONARY_FLYING_SPEED.get(), 0.4).m_22268_((Attribute)WitherStormModAttributes.SLOW_FLYING_SPEED.get(), 0.05).m_22268_((Attribute)WitherStormModAttributes.EVOLUTION_SPEED.get(), 1.0).m_22268_(Attributes.f_22280_, 0.0).m_22268_(Attributes.f_22276_, 4000.0).m_22268_(Attributes.f_22279_, 0.6).m_22268_(Attributes.f_22277_, 160.0).m_22268_((Attribute)WitherStormModAttributes.HUNCHBACK_FOLLOW_RANGE.get(), 40.0).m_22268_(Attributes.f_22284_, 6.0);
    }

    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(PARENT_UUID, Optional.empty());
    }

    public void m_7380_(@NotNull CompoundTag compound) {
        super.m_7380_(compound);
        if (this.getParentUUID() != null) {
            compound.m_128362_("Parent", (UUID)this.getParentUUID());
        }
        compound.m_128405_("TimeWithParent", this.timeWithParent);
    }

    public void m_7378_(CompoundTag compound) {
        super.m_7378_(compound);
        if (compound.m_128441_("Parent")) {
            this.setParentUUID((UUID)compound.m_128342_("Parent"));
        }
        this.timeWithParent = compound.m_128451_("TimeWithParent");
    }

    public void m_8119_() {
        super.m_8119_();
        WitherStormEntity parent = this.getParent();
        if (parent == null) {
            if (this.getParentUUID() != null) {
                List<? extends Entity> entities = (List<? extends Entity>)(List)this.m_9236_().m_45976_(WitherStormEntity.class, this.m_20191_().m_82400_(1000.0));
                if (!this.m_9236_().f_46443_) {
                    entities = (List<? extends Entity>)(List)Lists.newArrayList(((ServerLevel)this.m_9236_()).m_8583_());
                }
                Iterator var3 = entities.iterator();
                while (true) {
                    if (!var3.hasNext()) break;
                    Entity entity = (Entity)var3.next();
                    if (!this.getParentUUID().equals(entity.m_20148_())) {
                        continue;
                    }
                    WitherStormEntity storm = (WitherStormEntity)entity;
                    this.setParent(storm);
                }
                if (this.isOnDistantRenderer()) {
                    this.m_9236_().getCapability(WitherStormModClientCapabilities.DISTANT_RENDERER).ifPresent(this::lambda$tick$0);
                }
            }
        }
        if (parent != null) {
            this.timeWithParent = this.timeWithParent + 1;
        }
    }

    protected void m_8024_() {
        super.m_8024_();
        WitherStormEntity parent = this.getParent();
        if (parent != null) {
            this.calculateDesiredPos();
            Vec3 desiredPos = this.getDesiredPos();
            Vec3 parentPos = new Vec3(parent.m_20185_() - this.m_20185_(), parent.m_20186_() - this.m_20186_(), parent.m_20189_() - this.m_20189_());
            if (parentPos.m_165924_() > 200.0) {
                if (!($assertionsDisabled) && (!(desiredPos != null))) {
                    throw new AssertionError();
                }
                this.m_20219_(desiredPos);
            }
            if (parent.f_267362_.m_267731_() < 0.3f && this.m_20182_().m_82554_((Vec3)Objects.requireNonNull(desiredPos)) < 50.0) {
                if (this.tillNextRandomStroll == 0) {
                    double x = this.f_19796_.m_188500_() * 20.0 - 10.0 + desiredPos.f_82479_;
                    double y = this.f_19796_.m_188500_() * 40.0 - 20.0 + desiredPos.f_82480_;
                    double z = this.f_19796_.m_188500_() * 20.0 - 10.0 + desiredPos.f_82481_;
                    this.randomStrollPos = new Vec3(x, y, z);
                    this.tillNextRandomStroll = 200 + this.f_19796_.m_188503_(100);
                    this.randomBodyRotAngleOffset = (this.f_19796_.m_188501_() * 20f + 20f) * (this.isMirrored() ? -1f : 1f);
                }
                if (this.tillNextRandomStroll > 0) {
                    this.tillNextRandomStroll = this.tillNextRandomStroll - 1;
                }
                if (this.randomStrollPos != null) {
                    if (this.m_20182_().m_82554_(this.randomStrollPos) < 5.0) {
                        this.tillNextRandomStroll = 0;
                    }
                }
            } else {
                this.tillNextRandomStroll = 0;
                this.randomStrollPos = null;
                this.randomBodyRotAngleOffset = 0f;
            }
        }
        CommandBlockEntity commandBlock = this.getBowelsCommandBlock();
        if (commandBlock != null) {
            if (commandBlock.m_21223_() < commandBlock.m_21233_()) {
                this.nextDropTime = this.nextDropTime - 1;
                if (this.nextDropTime == 0) {
                    this.dropTime = 10 + this.f_19796_.m_188503_(5);
                    this.nextDropTime = (int)((double)(360 + this.f_19796_.m_188503_(160)) * Math.max(0.2, (double)(commandBlock.m_21223_() / commandBlock.m_21233_())));
                }
            }
        }
        if (this.dropTime > 0) {
            this.dropTime = this.dropTime - 1;
        }
    }

    public double getHeightToAscendTo(Vec3 vector3d, double height, double ascendSpeed) {
        return this.getParent() != null ? this.getParent().getDesiredSegmentY(this.getSegmentIndex()) : super.getHeightToAscendTo(vector3d, height, ascendSpeed);
    }

    public double getFlyingSpeed(Vec3 ultimateTarget) {
        WitherStormEntity parent = this.getParent();
        if (parent != null) {
            if (this.randomStrollPos == null) {
                double speed = parent.m_21133_(Attributes.f_22280_);
                if (parent.shouldSpeedUp()) {
                    speed = speed + (parent.getDefaultChasingSpeed() + 0.05);
                } else {
                    speed = speed + (parent.getDefaultNormalSpeed() + 0.08);
                }
                return speed;
            }
            return 0.01;
        }
        return super.getFlyingSpeed(ultimateTarget);
    }

    protected Vec3 doFlying(Vec3 vector3d) {
        if (this.getParent() != null) {
            block262: {
                double d0;
                Vec3 wanted;
                block127: {
                    if (this.isDeadOrPlayingDead()) break block262;
                    double ascendSpeed = this.randomStrollPos != null ? 0.01 : 0.02;
                    if (this.randomStrollPos != null) {
                        wanted = this.randomStrollPos;
                    } else {
                        wanted = this.getDesiredPos();
                    }
                    if (!($assertionsDisabled) && (!(wanted != null))) {
                        throw new AssertionError();
                    }
                    double height = wanted.f_82480_;
                    d0 = vector3d.f_82480_;
                    if (this.m_20186_() >= height) {
                        if (this.m_7090_()) break block127;
                        if (this.m_20186_() >= height + 5.0) break block127;
                    }
                    d0 = (height - this.m_20186_()) * ascendSpeed;
                }
                vector3d = new Vec3(vector3d.f_82479_, d0, vector3d.f_82481_);
                Vec3 vector3d1 = new Vec3(wanted.f_82479_ - this.m_20185_(), 0.0, wanted.f_82481_ - this.m_20189_());
                double speed = this.getFlyingSpeed(vector3d1);
                speed = Math.min(speed, Math.sqrt(this.m_20238_(wanted)) * 0.01);
                if (vector3d1.m_165924_() > 1.0) {
                    Vec3 vector3d2 = vector3d1.m_82541_();
                    vector3d = vector3d.m_82520_(vector3d2.f_82479_ * speed - vector3d.f_82479_ * 0.6, 0.0, vector3d2.f_82481_ * speed - vector3d.f_82481_ * 0.6);
                }
                return vector3d;
            }
        }
        return super.doFlying(vector3d);
    }

    protected void m_6153_() {
        super.m_6153_();
        if (this.m_9236_().f_46443_ && !this.m_20096_()) {
            float xOffset = (this.f_19796_.m_188501_() - 0.5f) * ((float)this.m_20191_().m_82362_() + 5f);
            float yOffset = (this.f_19796_.m_188501_() - 0.5f) * ((float)this.m_20191_().m_82376_() + 5f);
            float zOffset = (this.f_19796_.m_188501_() - 0.5f) * ((float)this.m_20191_().m_82385_() + 5f);
            this.m_9236_().m_7106_(ParticleTypes.f_123813_, this.m_20185_() + (double)xOffset, this.m_20188_() + (double)yOffset, this.m_20189_() + (double)zOffset, -5.0, 0.0, 0.0);
        }
        if (this.m_20096_()) {
            Iterator var1 = this.headManager.getHeads().iterator();
            while (true) {
                if (!var1.hasNext()) break;
                WitherStormHead head = (WitherStormHead)var1.next();
                head.lerpHeadXTo(90f, 10f);
            }
        }
    }

    @NotNull
    public @NotNull EntityDimensions m_6972_(@NotNull Pose pose) {
        EntityDimensions size = this.getUnmodifiedDimensions(pose);
        if (((Boolean)WitherStormModConfig.SERVER.squashHitbox.get()).booleanValue() && this.getPhase() > 3) {
            size = EntityDimensions.m_20395_(size.f_20377_, 1f);
        }
        return size;
    }

    public EntityDimensions getUnmodifiedDimensions(Pose pose) {
        EntityDimensions size = STARTING_SIZE;
        if (this.getPhase() == 7) {
            size = EVOLVED_SIZE;
        }
        return size;
    }

    protected float m_6431_(@NotNull Pose pose, @NotNull EntityDimensions size) {
        return 10f;
    }

    public boolean setPhase(int phase, int consumedEntities) {
        boolean result = false;
        if (this.getParent() != null) {
            result = false;
            this.f_19804_.m_135381_(PHASE, Integer.valueOf(this.getParent().getPhase()));
        } else {
            if (phase <= 7) {
                this.f_19804_.m_135381_(PHASE, Integer.valueOf(Math.max(phase, 6)));
                result = phase >= 6;
            } else {
                result = false;
            }
        }
        this.clusterRadius = (float)(int)Math.max(1.0, (double)((float)this.getPhase() * 0.75f));
        this.entityConsumptionRadius = this.getPhase() > 3 ? 64 : 16;
        this.setConsumedEntities(consumedEntities);
        this.m_20090_();
        this.m_6210_();
        return result;
    }

    public void setParent(WitherStormEntity parent) {
        this.parent = parent;
        if (parent != null) {
            this.f_19804_.m_135381_(PARENT_UUID, Optional.of(parent.m_20148_()));
            if (!($assertionsDisabled) && (!(this.getParent() != null))) {
                throw new AssertionError();
            }
            this.getPlayDeadManager().setStateRaw((PlayDeadManager.State)this.getParent().getPlayDeadManager().getState());
            this.getPlayDeadManager().setTickAmount(this.getParent().getPlayDeadManager().getTicks());
        } else {
            this.f_19804_.m_135381_(PARENT_UUID, Optional.empty());
        }
    }

    protected void setParentUUID(UUID uuid) {
        this.f_19804_.m_135381_(PARENT_UUID, Optional.of(uuid));
    }

    public @Nullable UUID getParentUUID() {
        return (UUID)((Optional)this.f_19804_.m_135370_(PARENT_UUID)).orElse(null);
    }

    public @Nullable WitherStormEntity getParent() {
        return this.parent;
    }

    public LivingEntity getUltimateTarget() {
        return this.getParent() != null ? this.getParent().getUltimateTarget() : null;
    }

    public int getConsumedEntities() {
        return this.getParent() != null ? this.getParent().getConsumedEntities() : 0;
    }

    public void setConsumedEntities(int newAmount) {
    }

    public void addToConsumedEntities(int amount) {
    }

    public int getInvulnerableTicks() {
        return this.getParent() != null ? this.getParent().getInvulnerableTicks() : 0;
    }

    public void setInvulnerableTicks(int ticks) {
    }

    public boolean targetInUseBySegment(Entity entity) {
        WitherStormEntity parent = this.getParent();
        if (parent != null) {
            if (parent.alreadyATarget(entity, true)) {
                return true;
            }
            Optional<SegmentsManager> manager = (Optional<SegmentsManager>)(Optional)this.getParent().getSegmentsManager();
            if (manager.isPresent()) {
                WitherStormSegmentEntity[] segments = ((SegmentsManager)manager.get()).getSegments();
                for (WitherStormSegmentEntity segment : segments) {
                    if (!(!(segment == null) && (!(this.equals(segment)) && (!(!segment.alreadyATarget(entity, true)))))) continue;
                    return true;
                }
            }
        }
        return false;
    }

    public void createDebrisRings(boolean hidden) {
    }

    public void createDebrisClusters(boolean hidden) {
    }

    public int getTimeTillFreeFall() {
        return this.tillFreeFall;
    }

    public void onBigFall() {
        super.onBigFall();
        for (int i = 0; i < 6; i++) {
            this.m_9236_().m_255391_(this, this.m_20185_(), this.m_20188_() - (double)i, this.m_20189_(), 16f, false, Level.ExplosionInteraction.MOB);
        }
    }

    public void regatherCapabilities() {
        this.gatherCapabilities();
    }

    public boolean shouldDoCustomMovement() {
        PlayDeadManager.State state = this.getPlayDeadManager().getState();
        return !(this.dropTime > 0) && (!(this.getDeathTime() >= this.getTimeTillFreeFall()) && ((state != PlayDeadManager.State.FALLING) ? (!(!this.shouldDoCustomMovement)) : (!(this.getPlayDeadManager().getTicks() > 200) && (!(!this.shouldDoCustomMovement)))));
    }

    public boolean canFallOnBack() {
        return false;
    }

    public Vec3 getUltimateTargetPos() {
        return this.getParent() != null ? this.getParent().getUltimateTargetPos() : super.getUltimateTargetPos();
    }

    public CommandBlockEntity getBowelsCommandBlock() {
        return this.getParent() != null ? this.getParent().getBowelsCommandBlock() : super.getBowelsCommandBlock();
    }

    public void dropDropsAt(Entity player) {
    }

    protected boolean canTrackEntity(Entity entity) {
        if (!super.canTrackEntity(entity)) {
            return false;
        }
        return (this.getParent() == null) || (!(this.getParent().getTrackedEntities().contains(entity)));
    }

    public boolean isBeingTornApart() {
        return this.getParent() != null ? this.getParent().isBeingTornApart() : super.isBeingTornApart();
    }

    public int getTimeWithParent() {
        return this.timeWithParent;
    }

    protected boolean isInsideOtherTractorBeam(LivingEntity entity, int head) {
        if (this.getParent() != null) {
            WitherStormEntity[] tmp0 = new WitherStormEntity[1];
            tmp0[0] = this.getParent();
            List<WitherStormEntity> storms = (List<WitherStormEntity>)(List)Lists.newArrayList(tmp0);
            this.getParent().getSegmentsManager().ifPresent(WitherStormSegmentEntity::lambda$isInsideOtherTractorBeam$1 /* captured: storms */);
            Iterator var4 = storms.iterator();
            while (true) {
                if (!var4.hasNext()) break;
                WitherStormEntity storm = (WitherStormEntity)var4.next();
                Pair<Boolean, Integer> flag = (Pair<Boolean, Integer>)(Pair)TractorBeamHelper.isInsideTractorBeam(entity, storm, 5.0);
                if (!((Boolean)flag.getFirst()).booleanValue()) {
                    continue;
                }
                if (((Integer)flag.getSecond()).intValue() == head) {
                    continue;
                }
                return true;
            }
            return false;
        }
        return super.isInsideOtherTractorBeam(entity, head);
    }

    public void dropMassCluster(int radius) {
    }

    public boolean shouldShine() {
        return false;
    }

    private void calculateDesiredPos() {
        WitherStormEntity parent = this.getParent();
        int index = this.getSegmentIndex();
        if (!($assertionsDisabled) && (!(parent != null))) {
            throw new AssertionError();
        }
        this.wantedSegmentPos = new Vec3(parent.getDesiredSegmentX(index), parent.getDesiredSegmentY(index), parent.getDesiredSegmentZ(index));
    }

    private @Nullable Vec3 getDesiredPos() {
        if (this.wantedSegmentPos == null && this.getParent() != null) {
            this.calculateDesiredPos();
        }
        return this.wantedSegmentPos;
    }

    private int getSegmentIndex() {
        return this.isMirrored() ? 1 : 2;
    }

    public boolean m_6469_(DamageSource source, float floatIn) {
        if (source.m_269533_(DamageTypeTags.f_268738_)) {
            return super.m_6469_(source, floatIn);
        }
        if (this.isCompletelyInvulnerable()) {
            return false;
        }
        return super.m_6469_(source, 0f);
    }

    protected void splitCluster(BlockClusterEntity cluster, List<Entity> toAdd) {
        BlockClusterEntity split = cluster.splitAt(Direction.Axis.m_235688_(this.f_19796_));
        if (split != null) {
            this.m_9236_().m_7967_(split);
            if (this.f_19796_.m_188499_() && this.getParent() != null) {
                this.getParent().getTrackedEntities().trackEntityToConsume(split);
            } else {
                toAdd.add(split);
            }
        }
    }

    public int loadRadius() {
        return 6;
    }

    public void dropSmallMassCluster(int radius) {
        BlockClusterEntity cluster = ClusterBuilderHelper.buildSmallRandomDeathCluster(this.m_9236_(), this.f_19796_, radius);
        cluster.setSink(-1);
        cluster.m_146884_((Vec3)this.m_20182_().m_82520_(this.f_19796_.m_188583_() * 5.0, (double)this.getUnmodifiedHeight() / 2.0 + this.f_19796_.m_188583_() * 5.0, this.f_19796_.m_188583_() * 5.0));
        cluster.m_20334_(this.f_19796_.m_188583_() * 0.4, this.f_19796_.m_188583_() * 0.3, this.f_19796_.m_188583_() * 0.4);
        cluster.setRotationDelta(new Vec2((float)this.f_19796_.m_188503_(90) * 0.3f / 2f, (float)this.f_19796_.m_188503_(90) * 0.3f / 2f));
        this.m_9236_().m_7967_(cluster);
    }

    protected void dropDeathClusters() {
        if (this.getDeathTime() > 10 && this.getDeathTime() % 10 == 0) {
            this.dropSmallMassCluster(1);
        }
    }

    protected void searchForPlayingJukeboxes() {
        WitherStormEntity parent = this.getParent();
        this.getPlayingJukeboxes().clear();
        if (parent != null) {
            Iterator var2 = parent.getPlayingJukeboxes().iterator();
            while (true) {
                if (!var2.hasNext()) break;
                BlockPos pos = (BlockPos)var2.next();
                this.getPlayingJukeboxes().add(pos);
            }
        }
    }

    public void storePet(Entity entity) {
        WitherStormEntity parent = this.getParent();
        if (parent != null) {
            parent.storePet(entity);
        } else {
            super.storePet(entity);
        }
    }

    static {
        $assertionsDisabled = !WitherStormSegmentEntity.class.desiredAssertionStatus();
        PARENT_UUID = (EntityDataAccessor<Optional<UUID>>)(EntityDataAccessor)SynchedEntityData.m_135353_(WitherStormSegmentEntity.class, EntityDataSerializers.f_135041_);
        STARTING_SIZE = EntityDimensions.m_20395_(15f, 17.5f);
        EVOLVED_SIZE = EntityDimensions.m_20395_(15f, 17.5f);
    }
}
