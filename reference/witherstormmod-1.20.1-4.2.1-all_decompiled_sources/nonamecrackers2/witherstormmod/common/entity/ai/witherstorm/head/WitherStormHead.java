/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head;

import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.HeadManager;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCriteriaTriggers;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.packet.NotifyHeadInjuryMessage;
import nonamecrackers2.witherstormmod.common.packet.OnHeadAttackedMessage;
import nonamecrackers2.witherstormmod.common.util.HeadConfiguration;
import nonamecrackers2.witherstormmod.common.util.WitherStormModNBTUtil;

public abstract class WitherStormHead {
    protected final WitherStormEntity storm;
    protected final int headIndex;
    private final boolean syncHeadRotations;
    protected float lerpXRot;
    protected float lerpYRot;
    protected float lerpXSteps;
    protected float lerpYSteps;
    protected float mouthAnim;
    protected float mouthAnimO;
    protected float jawBrokenAnimation;
    protected float jawBrokenAnimationO;
    protected boolean isHeadShaking;
    protected float headShakeAnim;
    protected float headShakeAnimO;
    @Nullable
    protected Vec3 headPos = Vec3.f_82478_;
    @Nullable
    protected Vec3 headPosO = Vec3.f_82478_;
    @Nullable
    protected Vec3 distractionPos;
    protected int distractedTime;
    @Nullable
    protected AABB box;
    protected int nextClusterPickup;
    protected int idleClusterPickup;
    protected int nextRoarTick;
    protected int roarTick;
    protected int biteTick;
    protected int nextShake;
    protected double tractorBeamCutoffDistance = -1.0;
    public int nextHeadUpdate;
    public int idleHeadUpdates;
    protected int headHits;
    protected int requiredHits;
    protected int headHurtDuration;

    public WitherStormHead(WitherStormEntity storm, int headIndex, boolean syncHeadRotations) {
        if (headIndex >= storm.getTotalHeads()) {
            throw new IllegalArgumentException("Head index too large! Maximum amount of heads allowed is " + storm.getTotalHeads());
        }
        this.storm = storm;
        this.headIndex = headIndex;
        this.syncHeadRotations = syncHeadRotations;
        this.requiredHits = this.getRandomHitCount();
    }

    public void update(int phase) {
        this.requiredHits = this.getRandomHitCount();
    }

    public boolean syncHeadRotations() {
        return this.syncHeadRotations;
    }

    public int getIndex() {
        return this.headIndex;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.m_128379_("IsRoaring", this.isRoaring());
        tag.m_128405_("RoaringTime", this.getRoarTicks());
        if (this.getDistractedPos() != null) {
            tag.m_128365_("DistractedPos", WitherStormModNBTUtil.writeVector3d(this.getDistractedPos()));
        }
        tag.m_128405_("DistractedTime", this.getDistractedTime());
        tag.m_128405_("AttackCooldown", this.getHeadInjureAttemptCooldown());
        tag.m_128405_("InjuryTime", this.getHeadInjuryTicks());
        tag.m_128405_("Hits", this.getHeadHits());
        return tag;
    }

    public void read(CompoundTag tag) {
        if (tag.m_128441_("IsRoaring")) {
            this.setRoar(tag.m_128471_("IsRoaring"));
        }
        if (tag.m_128441_("RoaringTime")) {
            this.setRoarTicks(tag.m_128451_("RoaringTime"));
        }
        if (tag.m_128441_("DistractedPos")) {
            this.setDistractedPos((Vec3)WitherStormModNBTUtil.readVector3d(tag.m_128469_("DistractedPos")));
        }
        if (tag.m_128441_("DistractedTime")) {
            this.distractedTime = tag.m_128451_("DistractedTime");
        }
        if (tag.m_128441_("AttackCooldown")) {
            this.setHeadInjureAttemptCooldown(tag.m_128451_("AttackCooldown"));
        }
        if (tag.m_128441_("InjuryTime")) {
            this.setHeadInjuryTicks(tag.m_128451_("InjuryTime"));
        }
        if (tag.m_128441_("Hits")) {
            this.setHeadHitCount(tag.m_128451_("Hits"));
        }
    }

    public abstract float getHeadXRot();

    public abstract float getHeadYRot();

    public abstract float getHeadXRotO();

    public abstract float getHeadYRotO();

    public abstract void setHeadXRot(float var1);

    public abstract void setHeadYRot(float var1);

    public abstract @Nullable LivingEntity getTarget();

    public abstract void setTarget(@Nullable LivingEntity var1);

    public abstract void setLookPos(@Nullable Vec3 var1, int var2);

    public abstract void doHeadLookLogic();

    protected boolean canShootNormalWitherSkulls() {
        return !this.storm.tractorBeamActive(this.headIndex);
    }

    protected boolean canShootFlamingSkull() {
        return this.storm.tractorBeamActive(this.headIndex);
    }

    public float getHeadXRot(float partialTicks) {
        return Mth.m_14179_(partialTicks, this.getHeadXRotO(), this.getHeadXRot());
    }

    public float getHeadYRot(float partialTicks) {
        return Mth.m_14179_(partialTicks, this.getHeadYRotO(), this.getHeadYRot());
    }

    public Vec3 getHeadPos() {
        return this.headPos;
    }

    public Vec3 getHeadPosO() {
        return this.headPosO;
    }

    public void baseTick(HeadConfiguration config) {
        this.headPosO = this.headPos;
        this.headPos = this.calculateHeadPosition(config);
        float size = this.storm.getPhase() > 3 ? 3f : 0.5f;
        this.box = new AABB(this.headPos.f_82479_ - (double)size, this.headPos.f_82480_ - (double)size, this.headPos.f_82481_ - (double)size, this.headPos.f_82479_ + (double)size, this.headPos.f_82480_ + (double)size, this.headPos.f_82481_ + (double)size);
    }

    public void tick() {
        this.handleAnimations();
        if (this.lerpXSteps > 0f) {
            float rot = this.getHeadXRot();
            float rotNew = (float)((double)rot + Mth.m_14175_((double)this.lerpXRot - (double)rot) / (double)this.lerpXSteps);
            this.setHeadXRot(rotNew);
            this.lerpXSteps = this.lerpXSteps - 1f;
        }
        if (this.lerpYSteps > 0f) {
            float rot = this.getHeadYRot();
            float rotNew = (float)((double)rot + Mth.m_14175_((double)this.lerpYRot - (double)rot) / (double)this.lerpYSteps);
            this.setHeadYRot(rotNew);
            this.lerpYSteps = this.lerpYSteps - 1f;
        }
        if (!this.storm.isOnDistantRenderer()) {
            float x = this.getHeadXRot();
            float y = this.getHeadYRot();
            Vec3 end = this.headPos.m_82549_(this.storm.getViewVector(x, y, 250f));
            BlockHitResult hitResult = this.storm.m_9236_().m_45547_(new ClipContext(this.headPos, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, null));
            if (hitResult.m_6662_() == HitResult.Type.BLOCK) {
                this.tractorBeamCutoffDistance = this.headPos.m_82554_((Vec3)hitResult.m_82450_());
            } else {
                this.tractorBeamCutoffDistance = -1.0;
            }
        }
        if (this.headHurtDuration > 0) {
            this.headHurtDuration = this.headHurtDuration - 1;
        }
    }

    public void doAi() {
        this.doHeadLookLogic();
        if (this.getHeadInjuryTicks() > 0) {
            this.decreaseHeadInjuryTicks();
            if (this.getHeadInjuryTicks() == 0) {
                if (!this.storm.isDeadOrPlayingDead()) {
                    this.storm.playSound((SoundEvent)WitherStormModSoundEvents.WITHER_STORM_TRACTOR_BEAM_ACTIVATES.get(), this.headIndex, this.storm.m_6121_() + 2.5f, 1f);
                }
            }
        }
        if (this.getHeadInjureAttemptCooldown() > 0) {
            this.decreaseInjureAttemptCooldown();
        }
        if (this.isHeadInjured()) {
            if (!this.storm.isDeadOrPlayingDead()) {
                if (this.nextShake > 0) {
                    this.nextShake = this.nextShake - 1;
                    if (this.nextShake == 0) {
                        this.isHeadShaking = true;
                    }
                }
            }
        }
    }

    public void doServerAi() {
        if (this.storm.tractorBeamActive(this.headIndex)) {
            if (this.storm.f_19797_ >= this.nextClusterPickup) {
                if (this.storm instanceof WitherStormSegmentEntity) {
                    this.nextClusterPickup = this.storm.f_19797_ + 12;
                } else {
                    if (this.storm.getPhase() <= 2) {
                        this.nextClusterPickup = this.storm.f_19797_ + 24;
                    } else {
                        if (this.storm.getPhase() == 3) {
                            this.nextClusterPickup = this.storm.f_19797_ + 15;
                        } else {
                            if (this.storm.getPhase() == 4) {
                                this.nextClusterPickup = this.storm.f_19797_ + 5 + this.storm.m_217043_().m_188503_(20);
                            } else {
                                if (this.storm.getPhase() == 5) {
                                    this.nextClusterPickup = this.storm.f_19797_ + 5 + this.storm.m_217043_().m_188503_(15);
                                } else {
                                    if (this.storm.getPhase() >= 6) {
                                        this.nextClusterPickup = this.storm.f_19797_ + this.storm.m_217043_().m_188503_(15);
                                    } else {
                                        this.nextClusterPickup = this.storm.f_19797_ + 45;
                                    }
                                }
                            }
                        }
                    }
                }
                this.idleClusterPickup = this.idleClusterPickup + 1;
                float x = this.getHeadXRot();
                float y = this.getHeadYRot();
                if (((Boolean)WitherStormModConfig.SERVER.tractorBeamClusterPickUp.get()).booleanValue()) {
                    if (this.storm instanceof WitherStormSegmentEntity) {
                        this.storm.createClusterFromLook(x, y, (int)Math.max(1.0, Math.min(1.25, 1.0 + 0.125 * this.storm.m_217043_().m_188583_())), this.headIndex);
                    } else {
                        this.storm.createClusterFromLook(x, y, (int)this.storm.getClusterRadius(), this.headIndex);
                    }
                }
                if (((Boolean)WitherStormModConfig.SERVER.tractorBeamsRemoveFluids.get()).booleanValue()) {
                    this.storm.removeFluidFromLook(x, y, this.headIndex);
                }
                this.idleClusterPickup = 0;
            }
        }
        if (this.storm.f_19797_ >= this.nextHeadUpdate) {
            if (this.storm.getPhase() < 4) {
                this.nextHeadUpdate = this.storm.f_19797_ + 10 + this.storm.m_217043_().m_188503_(10);
            } else {
                this.nextHeadUpdate = this.storm.f_19797_ + 1200 + this.storm.m_217043_().m_188503_(120);
            }
            int k3 = this.idleHeadUpdates;
            this.idleHeadUpdates = this.idleHeadUpdates + 1;
            if (k3 > 15) {
                if (this.canShootNormalWitherSkulls()) {
                    Vec3 pos = this.getHeadPos();
                    double d0 = Mth.m_216263_((RandomSource)this.storm.m_217043_(), pos.f_82479_ - 10.0, pos.f_82481_ + 10.0);
                    double d1 = Mth.m_216263_((RandomSource)this.storm.m_217043_(), pos.f_82480_ - 5.0, pos.f_82480_ + 5.0);
                    double d2 = Mth.m_216263_((RandomSource)this.storm.m_217043_(), pos.f_82481_ - 10.0, pos.f_82481_ + 10.0);
                    this.storm.performRangedAttack(this.headIndex, d0, d1, d2, true);
                }
                this.idleHeadUpdates = 0;
            }
            if (this.getTarget() != null) {
                if (this.canShootNormalWitherSkulls()) {
                    this.storm.performRangedAttack(this.headIndex, (LivingEntity)this.getTarget());
                }
                if (this.storm.getPhase() < 4) {
                    this.nextHeadUpdate = this.storm.f_19797_ + 40 + this.storm.m_217043_().m_188503_(20);
                } else {
                    this.nextHeadUpdate = this.storm.f_19797_ + 1800 + this.storm.m_217043_().m_188503_(160);
                }
                this.idleHeadUpdates = 0;
            } else {
                this.nextHeadUpdate = this.storm.f_19797_ + 40 + this.storm.m_217043_().m_188503_(20);
            }
        }
        if (this.nextRoarTick == 0) {
            this.nextRoarTick = this.storm.f_19797_ + 200 + this.storm.m_217043_().m_188503_(200);
        }
        if (this.storm.f_19797_ > this.nextRoarTick) {
            if (this.canShootFlamingSkull() && !this.storm.isAttractingFormidibomb()) {
                Vec3 view = this.storm.getViewVector(this.getHeadXRot(), this.getHeadYRot(), 1f);
                Vec3 headPos = this.getHeadPos();
                this.storm.spawnFlamingWitherSkull(this.headIndex, view.f_82479_ + headPos.f_82479_, view.f_82480_ + headPos.f_82480_, view.f_82481_ + headPos.f_82481_);
            }
            this.doRoar(this.storm.isHeadInjured(this.headIndex));
            int min = ((Integer)WitherStormModConfig.SERVER.minimumRoarInterval.get()).intValue() * 20;
            int max = ((Integer)WitherStormModConfig.SERVER.maximumRoarInterval.get()).intValue() * 20;
            int randomMax = max - min;
            int random = 0;
            if (randomMax > 0) {
                random = this.storm.m_217043_().m_188503_(randomMax);
            }
            this.nextRoarTick = this.storm.f_19797_ + min + random;
        }
        if (this.isRoaring()) {
            this.roarTick = this.roarTick + 1;
            if (this.roarTick > 40) {
                this.setRoar(false);
                this.roarTick = 0;
            }
        }
        if (this.isBiting()) {
            this.biteTick = this.biteTick + 1;
            if (this.biteTick > 10) {
                this.setBiting(false);
                this.biteTick = 0;
                this.storm.playSound((SoundEvent)WitherStormModSoundEvents.WITHER_STORM_BITE.get(), this.headIndex, Math.max(2f, this.storm.m_6121_()), 1f);
            }
        }
        if (this.distractedTime > 0) {
            this.distractedTime = this.distractedTime - 1;
            if (this.distractedTime <= 0) {
                this.setDistractedPos(null);
            }
        }
        if (this.isHeadInjured()) {
            this.storm.getRemovableGoalsManager().removeGoals(WitherStormEntity.REMOVABLE_LOOK_GOALS[this.headIndex], (GoalSelector)this.storm.getGoalSelectorForHead(this.headIndex));
            this.storm.getRemovableGoalsManager().removeGoals(WitherStormEntity.REMOVABLE_TARGET_GOALS[this.headIndex], (GoalSelector)this.storm.getTargetSelectorForHead(this.headIndex));
        } else {
            this.storm.getRemovableGoalsManager().putGoals(WitherStormEntity.REMOVABLE_LOOK_GOALS[this.headIndex], (GoalSelector)this.storm.getGoalSelectorForHead(this.headIndex));
            this.storm.getRemovableGoalsManager().putGoals(WitherStormEntity.REMOVABLE_TARGET_GOALS[this.headIndex], (GoalSelector)this.storm.getTargetSelectorForHead(this.headIndex));
        }
    }

    public Vec3 calculateHeadPosition(HeadConfiguration config) {
        float yBodyRot = (this.storm.f_20883_ + 180f) * 0.017453292f;
        float yBodyRot90 = (this.storm.f_20883_ + 270f) * 0.017453292f;
        float xBodyRot = -(this.storm.xBodyRot + 270f) * 0.017453292f;
        Vec3 headOffset = config.getOffsetForHead(this.headIndex);
        double staticX = headOffset.f_82479_;
        double staticY = headOffset.f_82480_;
        double staticZ = headOffset.f_82481_;
        double xOffset = (double)Mth.m_14089_(yBodyRot) * staticX;
        double zOffset = (double)Mth.m_14031_(yBodyRot) * staticX;
        float offset = (float)Mth.m_14136_(staticZ, staticY);
        double rawX = (double)(Mth.m_14089_(xBodyRot + offset) * Mth.m_14089_(yBodyRot90));
        double rawY = (double)Mth.m_14031_(xBodyRot + offset);
        double rawZ = (double)(Mth.m_14089_(xBodyRot + offset) * Mth.m_14031_(yBodyRot90));
        double sqrt = Math.sqrt(staticZ * staticZ + staticY * staticY);
        double x = xOffset + this.storm.m_20185_() + rawX * sqrt;
        double y = this.storm.m_20186_() + rawY * sqrt;
        double z = zOffset + this.storm.m_20189_() + rawZ * sqrt;
        return new Vec3(x, y, z);
    }

    protected void handleAnimations() {
        this.mouthAnimO = this.mouthAnim;
        if (!this.isBiting() && this.isRoaring()) {
            this.mouthAnim = this.mouthAnim + ((1f - this.mouthAnim) * 0.15f + 0.04f);
            if (this.mouthAnim > 2f) {
                this.mouthAnim = 2f;
            }
        } else {
            if (this.isBiting()) {
                this.mouthAnim = this.mouthAnim + ((1f - this.mouthAnim) * 0.16f + 0.1f);
                if (this.mouthAnim > 1.4f) {
                    this.mouthAnim = 1.4f;
                }
            } else {
                this.mouthAnim = this.mouthAnim + (-this.mouthAnim * 0.16f - 0.02f);
                if (this.mouthAnim < 0f) {
                    this.mouthAnim = 0f;
                }
            }
        }
        this.jawBrokenAnimationO = this.jawBrokenAnimation;
        if (this.storm.m_20096_() && this.storm.isDeadOrPlayingDead()) {
            this.jawBrokenAnimation = this.jawBrokenAnimation + ((1f - this.jawBrokenAnimation) * 0.2f + 0.05f);
            if (this.jawBrokenAnimation > 1.5f) {
                this.jawBrokenAnimation = 1.5f;
            }
        } else {
            this.jawBrokenAnimation = this.jawBrokenAnimation + (-this.jawBrokenAnimation * 0.2f - 0.05f);
            if (this.jawBrokenAnimation < 0f) {
                this.jawBrokenAnimation = 0f;
            }
        }
        this.headShakeAnimO = this.headShakeAnim;
        if (this.isHeadShaking) {
            this.headShakeAnim = this.headShakeAnim + (0.02f + this.storm.m_217043_().m_188501_() * 0.05f);
            if (this.headShakeAnimO >= 2f) {
                this.headShakeAnimO = 0f;
                this.headShakeAnim = 0f;
                this.isHeadShaking = false;
                this.nextShake = 20 + this.storm.m_217043_().m_188503_(20);
            }
        }
    }

    public boolean isRoaring() {
        return ((Boolean)this.storm.m_20088_().m_135370_((EntityDataAccessor)HeadManager.HEAD_ROARS.get(this.headIndex))).booleanValue();
    }

    public void setRoarTicks(int ticks) {
        this.roarTick = ticks;
    }

    public int getRoarTicks() {
        return this.roarTick;
    }

    public boolean isBiting() {
        return ((Boolean)this.storm.m_20088_().m_135370_((EntityDataAccessor)HeadManager.HEADS_BITING.get(this.headIndex))).booleanValue();
    }

    public void setRoar(boolean flag) {
        this.storm.m_20088_().m_135381_((EntityDataAccessor)HeadManager.HEAD_ROARS.get(this.headIndex), Boolean.valueOf(flag));
    }

    public void setBiting(boolean flag) {
        this.storm.m_20088_().m_135381_((EntityDataAccessor)HeadManager.HEADS_BITING.get(this.headIndex), Boolean.valueOf(flag));
    }

    public void doRoar(boolean screaming) {
        block152: {
            SoundEvent event;
            block101: {
                this.setRoar(true);
                event = (SoundEvent)WitherStormModSoundEvents.WITHER_STORM_ROAR.get();
                if (screaming) {
                    event = (SoundEvent)WitherStormModSoundEvents.WITHER_STORM_HURT.get();
                }
                if (!this.storm.areOtherHeadsDisabled()) {
                    if (this.storm.getPhase() >= 4) break block101;
                    if (this.storm.getPhase() <= 1) break block101;
                }
                if (this.headIndex != 0) break block152;
                this.storm.playSound(event, this.headIndex, Math.max(6f, this.storm.m_6121_() + 2.5f), 1f);
                break block152;
            }
            if (this.storm.getPhase() > 3) {
                if (!this.storm.areOtherHeadsDisabled()) {
                    this.storm.playSound(event, this.headIndex, Math.max(6f, this.storm.m_6121_() + 2.5f), 1f);
                }
            }
        }
    }

    public void startBiting() {
        this.biteTick = 0;
        this.storm.m_20088_().m_135381_((EntityDataAccessor)HeadManager.HEADS_BITING.get(this.headIndex), Boolean.valueOf(true));
    }

    public @Nullable Vec3 getDistractedPos() {
        return this.distractionPos;
    }

    public void setDistractedPos(@Nullable Vec3 pos) {
        this.distractionPos = pos;
    }

    public void makeDistracted(Vec3 pos, int time) {
        this.distractedTime = time;
        this.setDistractedPos(pos);
    }

    public void lerpHeadTo(float lerpToX, float lerpToY, float steps) {
        this.lerpXRot = lerpToX;
        this.lerpYRot = lerpToY;
        this.lerpXSteps = steps;
        this.lerpYSteps = steps;
    }

    public void lerpHeadXTo(float lerpToX, float steps) {
        this.lerpXRot = lerpToX;
        this.lerpXSteps = steps;
    }

    public void lerpHeadYTo(float lerpToY, float steps) {
        this.lerpYRot = lerpToY;
        this.lerpYSteps = steps;
    }

    public int getDistractedTime() {
        return this.distractedTime;
    }

    public int getNextRoarTick() {
        return this.nextRoarTick;
    }

    public void setNextRoarTick(int ticks) {
        this.nextRoarTick = ticks;
    }

    public float getMouthAnimation(float partialTicks) {
        return Mth.m_14179_(partialTicks, this.mouthAnimO, this.mouthAnim);
    }

    public float getBrokenJawAnimation(float partialTicks) {
        return Mth.m_14179_(partialTicks, this.jawBrokenAnimationO, this.jawBrokenAnimation);
    }

    public float getRollAngle(float partialTicks) {
        float lerp = Mth.m_14036_(Mth.m_14179_(partialTicks, this.headShakeAnimO, this.headShakeAnim), 0f, 1f);
        return Mth.m_14031_(lerp * 3.1415927f) * Mth.m_14031_(lerp * 3.1415927f * 12f) * 0.05f * 3.1415927f;
    }

    public double getTractorBeamCutoff() {
        return this.tractorBeamCutoffDistance;
    }

    public boolean canSee(Entity entity) {
        Vec3 pos = this.getHeadPos();
        Vec3 entityPos = entity.m_20299_(1f);
        if (entity.m_9236_() != this.storm.m_9236_()) {
            return false;
        }
        return this.storm.m_9236_().m_45547_(new ClipContext(pos, entityPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this.storm)).m_6662_() == HitResult.Type.MISS;
    }

    protected int getRandomHitCount() {
        if (this.storm.getPhase() > 3) {
            return 3 + this.storm.m_217043_().m_188503_(3);
        }
        return 1 + this.storm.m_217043_().m_188503_(2);
    }

    public int getHeadInjureAttemptCooldown() {
        return ((Integer)this.storm.m_20088_().m_135370_((EntityDataAccessor)HeadManager.INJURE_ATTEMPT_COOLDOWN.get(this.headIndex))).intValue();
    }

    public void setHeadInjureAttemptCooldown(int amount) {
        this.storm.m_20088_().m_135381_((EntityDataAccessor)HeadManager.INJURE_ATTEMPT_COOLDOWN.get(this.headIndex), Integer.valueOf(amount));
    }

    public int getHeadInjuryTicks() {
        return ((Integer)this.storm.m_20088_().m_135370_((EntityDataAccessor)HeadManager.HURT_HEAD_TIME.get(this.headIndex))).intValue();
    }

    public void setHeadInjuryTicks(int amount) {
        this.storm.m_20088_().m_135381_((EntityDataAccessor)HeadManager.HURT_HEAD_TIME.get(this.headIndex), Integer.valueOf(amount));
    }

    public int getHeadHits() {
        return this.headHits;
    }

    public void setHeadHitCount(int amount) {
        this.headHits = amount;
    }

    public void decreaseHeadInjuryTicks() {
        this.setHeadInjuryTicks(this.getHeadInjuryTicks() - 1);
    }

    public void decreaseInjureAttemptCooldown() {
        this.setHeadInjureAttemptCooldown(this.getHeadInjureAttemptCooldown() - 1);
    }

    public boolean isHeadInjured() {
        return this.getHeadInjuryTicks() > 0;
    }

    public int getHeadHurtDuration() {
        return this.headHurtDuration;
    }

    public void hurt(@Nullable Entity entity, int injuryTime) {
        this.setHeadInjuryTicks(injuryTime);
        this.doRoar(true);
        Vec3 view = this.storm.getViewVector(this.getHeadXRot(), this.getHeadYRot(), 1f);
        Vec3 headPos = this.getHeadPos();
        this.storm.spawnBlueFlamingWitherSkull(this.headIndex, view.f_82479_ + headPos.f_82479_, view.f_82480_ + headPos.f_82480_, view.f_82481_ + headPos.f_82481_);
        this.setRoarTicks(20);
        this.setHeadInjureAttemptCooldown(40);
        if (!this.storm.m_9236_().m_5776_()) {
            this.requiredHits = this.getRandomHitCount();
            this.headHits = 0;
            NotifyHeadInjuryMessage message = new NotifyHeadInjuryMessage(this.storm, this.headIndex);
            ResourceKey<Level> dimension = (ResourceKey<Level>)(ResourceKey)this.storm.m_9236_().m_46472_();
            WitherStormModPacketHandlers.MAIN.send(PacketDistributor.DIMENSION.with(WitherStormHead::lambda$hurt$0 /* captured: dimension */), message);
            if (entity instanceof ServerPlayer) {
                ServerPlayer player = (ServerPlayer)entity;
                if (this.storm.alreadyATarget(entity, true)) {
                    entity.getCapability(WitherStormModCapabilities.PLAYER_WITHER_STORM_DATA).ifPresent(WitherStormHead::lambda$hurt$1 /* captured: player */);
                    WitherStormModCriteriaTriggers.ESCAPE_STORM.trigger(player, this.storm);
                }
            }
        }
    }

    public boolean checkAndCountAttack() {
        if (((Boolean)WitherStormModConfig.SERVER.canAttackHeads.get()).booleanValue()) {
            WitherStormModPacketHandlers.MAIN.send(PacketDistributor.TRACKING_ENTITY.with(this::lambda$checkAndCountAttack$2), new OnHeadAttackedMessage(this.storm.m_19879_(), this.headIndex));
            this.headHits = this.headHits + 1;
            if (this.headHits >= this.requiredHits) {
                return true;
            }
            this.doRoar(true);
            this.setRoarTicks(20);
            return false;
        }
        return false;
    }

    public void handleHeadAttackedOnClient() {
        this.headHurtDuration = 10;
        this.isHeadShaking = true;
    }

    public @Nullable AABB getBoundingBox() {
        return this.box;
    }
}
