/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.ultimatetarget;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import nonamecrackers2.witherstormmod.api.common.event.WitherStormFindUltimateTargetEvent;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;
import nonamecrackers2.witherstormmod.common.tags.WitherStormModItemTags;
import nonamecrackers2.witherstormmod.common.tags.WitherStormModStructureTags;
import nonamecrackers2.witherstormmod.common.util.WitherStormModNBTUtil;
import nonamecrackers2.witherstormmod.common.util.WorldUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class UltimateTargetManager {
    private static final Logger LOGGER;
    private final WitherStormEntity entity;
    @Nullable
    protected LivingEntity ultimateTarget;
    @Nullable
    protected Vec3 ultimateTargetO;
    @Nullable
    protected UUID targetOverride;
    @Nullable
    protected BlockPos blockTargetOverride;
    @Nullable
    protected BlockPos alternativeUltimateTarget;
    @Nullable
    protected BlockPos distractedPos;
    @Nullable
    protected BlockPos randomStrollPos;
    @Nullable
    protected ChunkPos center;
    protected boolean ultimateTargetStationary;
    protected int ticksSinceStationary;
    protected int runawayDiminishTicks;
    protected final int chunkBoundaryRadius;
    protected int runawayAttempts;
    protected boolean canCountRunawayAttempt;
    protected boolean canBeDistracted;
    protected boolean isDistracted;
    protected int ticksSinceDistracted;
    protected int canBeDistractedFor;
    protected int distractionWait;
    protected int tillShowHole;
    protected int tillRandomStroll;
    protected int cannotSeeTargetFor;
    @Nullable
    protected DistractionReason distractionReason;
    protected int tiredOfChasingTicks;
    @Nullable
    protected UUID ignoredTarget;
    protected int ignoringTargetFor;
    protected int cannotReachTargetFor;
    protected int timeTillIgnoreTarget;
    @Nullable
    private UUID farthestPlayer;
    @Nullable
    private UUID randomPlayer;
    private long farthestLastSwitchTime;
    private long randomPlayerLastSwitchTime;
    @Nullable
    private TargetingType randomizedType;
    private long randomizedLastSwitchTime;
    static final /* synthetic */ boolean $assertionsDisabled;

    public UltimateTargetManager(WitherStormEntity entity) {
        this.entity = entity;
        this.chunkBoundaryRadius = ((Integer)WitherStormModConfig.SERVER.targetStationaryChunkRadius.get()).intValue();
    }

    public void tick() {
        List<ServerPlayer> players;
        LivingEntity ultimateTarget;
        block249: {
            players = (List)((ServerLevel)this.entity.m_9236_()).m_6907_().stream().filter(this::lambda$tick$0).collect(Collectors.toList());
            ultimateTarget = this.findUltimateTarget(players);
            if (ultimateTarget != this.ultimateTarget) {
                this.cannotReachTargetFor = 0;
                this.timeTillIgnoreTarget = 1200 + this.entity.m_217043_().m_188503_(600);
            }
            this.setUltimateTarget(ultimateTarget);
            if (ultimateTarget != null) {
                this.setAlternativeUltimateTarget((BlockPos)ultimateTarget.m_20183_());
                if (((Boolean)WitherStormModConfig.SERVER.ignoreUltimateTargetIfHidden.get()).booleanValue() && !this.isDistracted() && players.size() > 1 && this.ignoredTarget == null && !WorldUtil.canSeeOrIsNotInASmallArea(this.entity, ultimateTarget) && this.entity.m_20182_().m_82546_(ultimateTarget.m_20182_()).m_165924_() < 150.0) {
                    this.cannotReachTargetFor = this.cannotReachTargetFor + 1;
                    if (this.cannotReachTargetFor <= this.timeTillIgnoreTarget) break block249;
                    this.ignoredTarget = ultimateTarget.m_20148_();
                    this.ignoringTargetFor = 12000 + this.entity.m_217043_().m_188503_(6000);
                } else {
                    if (this.cannotReachTargetFor > 0) {
                        this.cannotReachTargetFor = this.cannotReachTargetFor - 1;
                    }
                }
            }
        }
        if (this.ignoringTargetFor > 0) {
            this.ignoringTargetFor = this.ignoringTargetFor - 1;
            if (this.ignoringTargetFor == 0) {
                this.ignoredTarget = null;
            }
        }
        TargetingType targetingType = (TargetingType)WitherStormModConfig.SERVER.ultimateTargetingType.get();
        ServerPlayer randomStrollPlayer = TargetingType.NEAREST.getPlayer(this, this.entity, players, Predicate.not(Entity::m_5833_));
        boolean randomStrollNearPlayer = !(targetingType != TargetingType.RANDOM_STROLL_NEAR_PLAYER || randomStrollPlayer == null);
        if (targetingType == TargetingType.RANDOM_STROLL || randomStrollNearPlayer) {
            int maxRadius = ((Integer)WitherStormModConfig.SERVER.maxRandomStrollTargetingTypeRadius.get()).intValue();
            BlockPos alt = this.getAlternativeUltimateTarget();
            if (alt == null || this.entity.m_20182_().m_82546_(Vec3.m_82512_(alt)).m_165924_() < 100.0) {
                BlockPos newPos = null;
                int i = 0;
                while (true) {
                    if (i >= 10) break;
                    int x = this.entity.m_217043_().m_188503_(maxRadius * 2) - maxRadius;
                    int z = this.entity.m_217043_().m_188503_(maxRadius * 2) - maxRadius;
                    BlockPos entityPos = this.entity.m_20183_();
                    if (randomStrollNearPlayer) {
                        entityPos = randomStrollPlayer.m_20183_();
                    }
                    BlockPos current = entityPos.m_7918_(x, 0, z);
                    if (alt != null) {
                        if (Math.sqrt(alt.m_123331_(current)) > (double)maxRadius / 2.0) {
                            if (this.entity.m_20182_().m_82546_(Vec3.m_82512_(current)).m_165924_() > (double)maxRadius / 2.0) {
                                if (this.entity.m_9236_().m_46739_(current)) {
                                    if (this.entity.m_9236_().m_6857_().m_61937_(current)) {
                                        newPos = current;
                                        break;
                                    }
                                }
                            }
                        }
                    }
                    if (this.entity.m_9236_().m_46739_(current) && this.entity.m_9236_().m_6857_().m_61937_(current)) {
                        newPos = current;
                        break;
                    }
                    i++;
                    continue;
                }
                if (newPos != null) {
                    this.setAlternativeUltimateTarget(newPos);
                }
            }
        }
        Iterator var6 = players.iterator();
        while (true) {
            if (!var6.hasNext()) break;
            ServerPlayer player = (ServerPlayer)var6.next();
            Iterator var8 = player.m_150109_().f_35974_.iterator();
            while (true) {
                if (!var8.hasNext()) break;
                ItemStack stack = (ItemStack)var8.next();
                if (!stack.m_204117_(WitherStormModItemTags.COMMAND_BLOCK_TOOLS)) {
                    continue;
                }
                if (this.tillShowHole() > 0) {
                    continue;
                }
                if (this.entity.isBeingTornApart()) {
                    continue;
                }
                if (this.entity.getPhase() <= 6) {
                    continue;
                }
                this.tillShowHole = ((Integer)WitherStormModConfig.SERVER.tillShouldShowHole.get()).intValue() * 1200 + this.entity.m_217043_().m_188503_(4800);
                continue;
            }
        }
        Vec3 ultimateTargetPos = this.getUltimateTargetPos();
        if (ultimateTargetPos != null) {
            block1990: {
                BlockPos blockPos = BlockPos.m_274446_(ultimateTargetPos);
                if (this.getCenter() == null) {
                    this.setCenter(new ChunkPos(blockPos));
                }
                int distance = (int)(this.entity.m_20182_().m_82554_(ultimateTargetPos) * ((Double)WitherStormModConfig.SERVER.distanceMultiplier.get()).doubleValue());
                if (((Boolean)WitherStormModConfig.SERVER.usePhaseAsDistanceMultiplier.get()).booleanValue()) {
                    distance = (int)((double)distance * ((double)this.entity.getPhase() * 0.2 + 1.0));
                }
                int stationaryTicks = ((Integer)WitherStormModConfig.SERVER.targetStationaryMinutes.get()).intValue() * 1200;
                int runawayTicks = stationaryTicks - ((Integer)WitherStormModConfig.SERVER.targetRunawayMinutes.get()).intValue() * 1200;
                int runawayAttemptsDiminish = ((Integer)WitherStormModConfig.SERVER.minutesTillRunawayAttemptDiminish.get()).intValue() * 1200;
                if (!this.isDistracted()) {
                    block1539: {
                        block1091: {
                            if (this.ultimateTarget == null || !WorldUtil.hasLineOfSight(this.entity, this.ultimateTarget)) {
                                this.cannotSeeTargetFor = this.cannotSeeTargetFor + 1;
                            } else {
                                this.cannotSeeTargetFor = 0;
                            }
                            Vec3 pos = this.getUltimateTargetPos();
                            if (((Boolean)WitherStormModConfig.SERVER.randomStrollingWhenTargetHidden.get()).booleanValue() && pos != null && pos.m_82554_((Vec3)this.entity.m_20182_()) < 300.0) {
                                if (this.cannotSeeTarget()) {
                                    if (this.tillRandomStroll != 0) break block1091;
                                    this.tillRandomStroll = this.randomStrollPos != null ? 1200 + this.entity.m_217043_().m_188503_(600) : 600;
                                    break block1091;
                                } else {
                                    this.randomStrollPos = null;
                                    this.tillRandomStroll = 0;
                                }
                            } else {
                                this.randomStrollPos = null;
                                this.tillRandomStroll = 0;
                            }
                        }
                        if (this.isPosInChunkRadius(blockPos)) {
                            if (this.ticksSinceStationary > Math.max(2400, stationaryTicks - distance)) {
                                this.ultimateTargetStationary = true;
                            }
                            if (this.ticksSinceStationary <= Math.max(2400, stationaryTicks)) {
                                this.ticksSinceStationary = this.ticksSinceStationary + 1;
                                if (this.ticksSinceStationary > ((Integer)WitherStormModConfig.SERVER.targetRunawayAttemptMinutes.get()).intValue() * 1200) {
                                    if (((Boolean)WitherStormModConfig.SERVER.targetRunawayAttempts.get()).booleanValue()) {
                                        this.canCountRunawayAttempt = true;
                                    }
                                }
                            }
                            if (this.runawayDiminishTicks > runawayAttemptsDiminish) {
                                this.reduceRunawayAttempts();
                                this.runawayDiminishTicks = 0;
                                break block1539;
                            } else {
                                this.runawayDiminishTicks = this.runawayDiminishTicks + 1;
                            }
                        } else {
                            if (this.ticksSinceStationary <= Math.max(2400, runawayTicks - distance)) {
                                if (this.ultimateTargetStationary) {
                                    boolean flag1 = true;
                                    CommandBlockEntity commandBlock = this.entity.getBowelsCommandBlock();
                                    if (commandBlock != null && commandBlock.m_21223_() < commandBlock.m_21233_()) {
                                        flag1 = false;
                                    }
                                    if (this.entity.getPhase() > 3) {
                                        if (flag1) {
                                            boolean flag = ((Boolean)WitherStormModConfig.SERVER.randomDistractionChances.get()).booleanValue();
                                            boolean shouldNotBeDistracted = !(!flag || this.entity.m_217043_().m_188503_(30) != 1);
                                            boolean shouldActuallyBeDistracted = !(!flag || this.entity.m_217043_().m_188503_(10) != 1);
                                            if (this.canBeDistracted() || shouldActuallyBeDistracted) {
                                                if (!shouldNotBeDistracted) {
                                                    int minimumDistance = ((Integer)WitherStormModConfig.SERVER.minimumDistractionDistance.get()).intValue();
                                                    if (this.entity.m_20182_().m_82554_(ultimateTargetPos) < this.entity.m_21133_(Attributes.f_22277_) + (double)minimumDistance && minimumDistance != 0) {
                                                        this.setDistractionWait(((Integer)WitherStormModConfig.SERVER.distractionWaitTime.get()).intValue() * 1200 + this.entity.m_217043_().m_188503_(1200));
                                                    }
                                                    this.makeDistracted(DistractionReason.FINISHED_CHASING);
                                                }
                                            }
                                        }
                                    }
                                }
                                this.ultimateTargetStationary = false;
                                this.setCenter(new ChunkPos(blockPos));
                                this.ticksSinceStationary = 0;
                            } else {
                                this.ticksSinceStationary = this.ticksSinceStationary - 1;
                                this.ultimateTargetStationary = true;
                            }
                        }
                    }
                    if (this.isTargetStationary() && !this.canBeDistracted && this.entity.m_20182_().m_82554_(ultimateTargetPos) < this.entity.m_21133_(Attributes.f_22277_) + (double)((Integer)WitherStormModConfig.SERVER.maximumDistractionDistance.get()).intValue()) {
                        this.canBeDistracted = true;
                    }
                    if (this.getDistractionWait() > 0) {
                        this.distractionWait = this.distractionWait - 1;
                        if (this.distractionWait <= 0) {
                            if (this.canBeDistracted()) {
                                if (this.entity.m_20182_().m_82554_(ultimateTargetPos) >= this.entity.m_21133_(Attributes.f_22277_) + 50.0) {
                                    if (!this.ultimateTargetStationary) {
                                        this.makeDistracted(DistractionReason.FINISHED_CHASING_DELAYED);
                                    }
                                }
                            }
                        }
                    }
                    if (((Boolean)WitherStormModConfig.SERVER.boatingForTooLongDistractions.get()).booleanValue()) {
                        if (this.isTargetStationary()) {
                            if (this.canBeDistracted()) {
                                if (ultimateTarget != null) {
                                    if (this.ultimateTargetO != null) {
                                        double speed = this.ultimateTargetO.m_82546_(ultimateTarget.m_20182_()).m_165924_();
                                        if (speed >= 0.39) {
                                            this.tiredOfChasingTicks = this.tiredOfChasingTicks + 1;
                                        } else {
                                            if (this.tiredOfChasingTicks > 0) {
                                                this.tiredOfChasingTicks = this.tiredOfChasingTicks - 1;
                                            }
                                        }
                                        if (this.tiredOfChasingTicks > ((Integer)WitherStormModConfig.SERVER.boatingForTooLongSeconds.get()).intValue() * 20) {
                                            this.makeDistracted(DistractionReason.TIRED_OF_CHASING);
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    this.ticksSinceDistracted = this.ticksSinceDistracted + 1;
                    if (this.getTicksSinceDistracted() > this.canBeDistractedFor) {
                        this.makeFocused();
                    }
                    if (this.distractionReason != DistractionReason.TIRED_OF_CHASING && this.entity.m_20182_().m_82554_(ultimateTargetPos) < this.entity.m_21133_(Attributes.f_22277_) * 2.5) {
                        this.makeFocused();
                    }
                    if (this.distractionReason == DistractionReason.TIRED_OF_CHASING) {
                        if (ultimateTarget != null) {
                            if (this.ultimateTargetO != null) {
                                double speed = this.ultimateTargetO.m_82546_(ultimateTarget.m_20182_()).m_165924_();
                                if (speed >= 0.39) {
                                    if (this.tiredOfChasingTicks >= ((Integer)WitherStormModConfig.SERVER.boatingForTooLongSeconds.get()).intValue() * 20) break block1990;
                                    this.tiredOfChasingTicks = this.tiredOfChasingTicks + 1;
                                } else {
                                    if (this.tiredOfChasingTicks > 0) {
                                        this.tiredOfChasingTicks = this.tiredOfChasingTicks - 1;
                                        if (this.tiredOfChasingTicks == 0) {
                                            this.makeFocused();
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (this.runawayAttempts >= ((Integer)WitherStormModConfig.SERVER.targetRunawayAttemptsRequired.get()).intValue()) {
                if (((Boolean)WitherStormModConfig.SERVER.targetRunawayAttempts.get()).booleanValue()) {
                    if (!this.isDistracted()) {
                        this.accelerate();
                        this.canCountRunawayAttempt = false;
                        this.setRunawayAttempts(0);
                    }
                }
            }
        }
        if (this.tillRandomStroll > 0) {
            this.tillRandomStroll = this.tillRandomStroll - 1;
            if (this.tillRandomStroll == 0) {
                this.findAndSetRandomNearbyStrollPos();
            }
        }
        if (this.tillShowHole > 0) {
            this.tillShowHole = this.tillShowHole - 1;
            if (this.tillShowHole == 0) {
                if (this.entity.getPhase() > 6) {
                    this.entity.setShouldShowHole(true);
                }
            }
        }
        if (ultimateTarget != null) {
            if (!($assertionsDisabled) && (!(this.ultimateTarget != null))) {
                throw new AssertionError();
            }
            this.ultimateTargetO = this.ultimateTarget.m_20182_();
        }
    }

    public @Nullable LivingEntity findUltimateTarget(List<ServerPlayer> players) {
        LivingEntity override = null;
        Predicate<Entity> predicate = UltimateTargetManager::lambda$findUltimateTarget$1;
        if (((Boolean)WitherStormModConfig.SERVER.amuletOverride.get()).booleanValue()) {
            double d0 = -1.0;
            Iterator var6 = players.iterator();
            while (true) {
                if (!var6.hasNext()) break;
                ServerPlayer player = (ServerPlayer)var6.next();
                if (!predicate.test(player)) {
                    continue;
                }
                for (ItemStack stack : player.m_150109_().f_35974_) {
                    if (!stack.m_150930_((Item)WitherStormModItems.AMULET.get())) {
                        continue;
                    }
                    double d1 = player.m_20280_(this.entity);
                    if (d1 < d0 || d0 == -1.0) {
                        d0 = player.m_20280_(this.entity);
                        override = player;
                    }
                }
            }
        }
        ServerLevel level = (ServerLevel)this.entity.m_9236_();
        if (this.getTargetOverride() != null) {
            Entity found = level.m_8791_(this.getTargetOverride());
            if (found instanceof LivingEntity) {
                LivingEntity living = (LivingEntity)found;
                if (!found.equals(this.entity)) {
                    if (!(found instanceof WitherStormSegmentEntity)) {
                        override = living;
                    }
                }
            }
        }
        if (((Boolean)WitherStormModConfig.SERVER.witherStormsFollowBiggerStorms.get()).booleanValue()) {
            double distance = -1.0;
            WitherStormEntity closest = null;
            Iterator var8 = level.m_8583_().iterator();
            while (true) {
                if (!var8.hasNext()) break;
                Entity entity = (Entity)var8.next();
                if (!(entity instanceof WitherStormEntity)) {
                    continue;
                }
                WitherStormEntity storm = entity;
                if (storm == this.entity) {
                    continue;
                }
                if ((double)storm.m_20270_(this.entity) >= 1000.0) {
                    continue;
                }
                if (storm.isDeadOrPlayingDead()) {
                    continue;
                }
                if (storm.getConsumedEntities() <= this.entity.getConsumedEntities()) {
                    continue;
                }
                double dist = (double)storm.m_20270_(this.entity);
                if (distance == -1.0 || dist < distance) {
                    distance = dist;
                    closest = storm;
                }
            }
            if (closest != null) {
                override = closest;
            }
        }
        LivingEntity finalTarget = override != null ? override : ((TargetingType)WitherStormModConfig.SERVER.ultimateTargetingType.get()).getPlayer(this, this.entity, players, predicate);
        WitherStormFindUltimateTargetEvent event = new WitherStormFindUltimateTargetEvent(this.entity, finalTarget);
        MinecraftForge.EVENT_BUS.post(event);
        return event.getOriginalUltimateTarget();
    }

    public void accelerate() {
        if (this.isDistracted()) {
            this.makeFocused();
        }
        this.ticksSinceStationary = ((Integer)WitherStormModConfig.SERVER.targetStationaryMinutes.get()).intValue() * 1200;
        this.ultimateTargetStationary = true;
    }

    public void deaccelerate() {
        this.ticksSinceStationary = 0;
        this.ultimateTargetStationary = false;
    }

    public void setUltimateTarget(@Nullable LivingEntity player) {
        this.ultimateTarget = player;
    }

    public void setAlternativeUltimateTarget(@Nullable BlockPos pos) {
        this.alternativeUltimateTarget = pos;
    }

    public @Nullable LivingEntity getUltimateTarget() {
        return this.ultimateTarget;
    }

    public @Nullable BlockPos getAlternativeUltimateTarget() {
        return this.alternativeUltimateTarget;
    }

    public @Nullable Vec3 getUltimateTargetPos() {
        if (this.blockTargetOverride != null) {
            return Vec3.m_82512_(this.blockTargetOverride);
        }
        if (this.ultimateTarget != null) {
            return this.ultimateTarget.m_20182_();
        }
        return this.alternativeUltimateTarget != null ? Vec3.m_82512_(this.alternativeUltimateTarget) : null;
    }

    public @Nullable ChunkPos getCenter() {
        return this.center;
    }

    public void setCenter(ChunkPos pos) {
        this.center = pos;
        if (this.canCountRunawayAttempt) {
            this.countRunawayAttempt();
            this.canCountRunawayAttempt = false;
        }
    }

    public boolean isPosInChunkRadius(BlockPos pos) {
        if (pos != null) {
            if (this.center != null) {
                for (int x = -this.chunkBoundaryRadius; x <= this.chunkBoundaryRadius; x++) {
                    for (int z = -this.chunkBoundaryRadius; z <= this.chunkBoundaryRadius; z++) {
                        ChunkPos chunk = new ChunkPos(this.center.f_45578_ + x, this.center.f_45579_ + z);
                        if (!(chunk.equals(new ChunkPos(pos)))) continue;
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean isTargetStationary() {
        return this.ultimateTargetStationary;
    }

    public int targetStationaryTicks() {
        return this.ticksSinceStationary;
    }

    public void setTargetStationaryTicks(int amount) {
        this.ticksSinceStationary = amount;
    }

    public int getRunawayAttempts() {
        return this.runawayAttempts;
    }

    public void setRunawayAttempts(int attempts) {
        this.runawayAttempts = attempts;
    }

    public void countRunawayAttempt() {
        this.runawayAttempts = this.runawayAttempts + 1;
    }

    public void reduceRunawayAttempts() {
        double amount = (double)(this.runawayAttempts - 1);
        if (amount >= 0.0) {
            this.runawayAttempts = this.runawayAttempts - 1;
        }
    }

    public int getRunawayDiminishTicks() {
        return this.runawayDiminishTicks;
    }

    public @Nullable BlockPos findDistractPos() {
        ServerLevel level = (ServerLevel)this.entity.m_9236_();
        BlockPos pos = level.m_215011_(WitherStormModStructureTags.WITHER_STORM_DISTRACTABLE, this.entity.m_20183_(), 100, false);
        if (pos == null) {
            int times = 10;
            int i = 0;
            while (i < times) {
                if (pos != null) break;
                int multiplier = ((Integer)WitherStormModConfig.SERVER.searchRangeMultiplier.get()).intValue();
                double range = this.entity.m_21133_(Attributes.f_22277_) * 2.0 * (double)multiplier;
                BlockPos current = BlockPos.m_274561_(this.entity.m_20208_(range), this.entity.m_20186_(), this.entity.m_20262_(range));
                if (!this.entity.m_9236_().m_8055_(current).m_60713_(Blocks.f_50016_)) {
                    i++;
                    continue;
                }
                if (this.entity.distanceTo(current) <= 2000.0 * (double)multiplier) {
                    i++;
                    continue;
                }
                if (Math.sqrt(current.m_203193_((Position)Objects.requireNonNull(this.getUltimateTargetPos()))) <= 500.0) {
                    i++;
                    continue;
                }
                pos = current;
                i++;
            }
        }
        return pos;
    }

    public boolean canBeDistracted() {
        return !(!this.canBeDistracted) && (!(!((Boolean)WitherStormModConfig.SERVER.targettingDistractionsEnabled.get()).booleanValue()));
    }

    public void setCanBeDistracted(boolean distractable) {
        this.canBeDistracted = distractable;
    }

    public boolean isDistracted() {
        return this.isDistracted;
    }

    public void markDistracted(boolean distracted) {
        this.isDistracted = distracted;
    }

    public int getTicksSinceDistracted() {
        return this.ticksSinceDistracted;
    }

    public void setTicksSinceDistracted(int ticks) {
        this.ticksSinceDistracted = ticks;
    }

    public void makeDistracted(DistractionReason reason) {
        if (((Boolean)WitherStormModConfig.SERVER.targettingDistractionsEnabled.get()).booleanValue()) {
            if (this.distractionWait <= 0) {
                this.distractedPos = this.findDistractPos();
                if (this.distractedPos != null) {
                    this.isDistracted = true;
                    this.canBeDistractedFor = Math.max(4800, ((Integer)WitherStormModConfig.SERVER.distractionTimeMinutes.get()).intValue() * 1200 + this.entity.m_217043_().m_188503_(12000) - (int)this.entity.distanceTo(this.distractedPos) * 2);
                    this.canBeDistracted = false;
                    this.distractionReason = reason;
                }
            }
        }
    }

    public void makeFocused() {
        this.isDistracted = false;
        this.ticksSinceDistracted = 0;
        this.canBeDistracted = false;
        this.distractedPos = null;
        this.canBeDistractedFor = 0;
        this.distractionWait = 0;
        this.distractionReason = null;
    }

    public @Nullable BlockPos getDistractedPos() {
        return this.distractedPos;
    }

    public void setDistractedPos(@Nullable BlockPos pos) {
        this.distractedPos = pos;
    }

    public int getDistractedTickTime() {
        return this.canBeDistractedFor;
    }

    public void setDistractedTickTime(int ticks) {
        this.canBeDistractedFor = ticks;
    }

    public int getDistractionWait() {
        return this.distractionWait;
    }

    public void setDistractionWait(int ticks) {
        this.distractionWait = ticks;
    }

    public int tillShowHole() {
        return this.tillShowHole;
    }

    public void setTillShowHole(int ticks) {
        this.tillShowHole = ticks;
    }

    public void setTargetOverride(@Nullable UUID uuid) {
        this.targetOverride = uuid;
    }

    public @Nullable UUID getTargetOverride() {
        return this.targetOverride;
    }

    public void setBlockTargetOverride(@Nullable BlockPos pos) {
        this.blockTargetOverride = pos;
    }

    public @Nullable BlockPos getBlockTargetOverride() {
        return this.blockTargetOverride;
    }

    public void findAndSetRandomNearbyStrollPos() {
        Vec3 pos = this.getUltimateTargetPos();
        if (pos != null) {
            BlockPos newPos = null;
            for (int i = 0; i < 10; i++) {
                float angle = this.entity.m_217043_().m_188501_() * 6.2831855f;
                int x = (int)(Mth.m_14089_(angle) * ((float)this.entity.m_217043_().m_188503_(50) + 150f));
                int z = (int)(Mth.m_14031_(angle) * ((float)this.entity.m_217043_().m_188503_(50) + 150f));
                BlockPos current = new BlockPos(x + Mth.m_14107_(pos.f_82479_), Mth.m_14107_(pos.f_82480_), z + Mth.m_14107_(pos.f_82481_));
                if (this.randomStrollPos != null) {
                    if (Math.sqrt(this.randomStrollPos.m_123331_(current)) > 100.0) {
                        if (this.entity.m_20182_().m_82546_(Vec3.m_82512_(current)).m_165924_() > 100.0) {
                            newPos = current;
                            break;
                        }
                    }
                }
                newPos = current;
                break;
            }
            this.randomStrollPos = newPos;
        } else {
            this.randomStrollPos = null;
        }
    }

    public @Nullable BlockPos getRandomStrollPos() {
        return this.randomStrollPos;
    }

    public boolean isRandomStrolling() {
        return this.randomStrollPos != null;
    }

    public boolean cannotSeeTarget() {
        return this.cannotSeeTargetFor > 600;
    }

    public void save(CompoundTag compound) {
        if (this.getAlternativeUltimateTarget() != null) {
            compound.m_128365_("AlternativeUltimateTarget", NbtUtils.m_129224_(this.getAlternativeUltimateTarget()));
        }
        if (this.getCenter() != null) {
            compound.m_128365_("UltimateTargetChunkPos", WitherStormModNBTUtil.writeChunkPos(this.getCenter()));
        }
        compound.m_128405_("TargetStationaryTicks", this.targetStationaryTicks());
        compound.m_128405_("TargetRunawayAttempts", this.getRunawayAttempts());
        if (this.getTargetOverride() != null) {
            compound.m_128362_("TargetOverride", (UUID)this.getTargetOverride());
        }
        if (this.getBlockTargetOverride() != null) {
            compound.m_128365_("BlockTargetOverride", NbtUtils.m_129224_(this.getBlockTargetOverride()));
        }
        CompoundTag ultimateTargetDistractions = new CompoundTag();
        if (this.getDistractedPos() != null) {
            ultimateTargetDistractions.m_128365_("DistractedPos", NbtUtils.m_129224_(this.getDistractedPos()));
        }
        ultimateTargetDistractions.m_128379_("CanBeDistracted", this.canBeDistracted());
        ultimateTargetDistractions.m_128379_("IsDistracted", this.isDistracted());
        ultimateTargetDistractions.m_128405_("TicksSinceDistracted", this.getTicksSinceDistracted());
        ultimateTargetDistractions.m_128405_("CanBeDistractedFor", this.getDistractedTickTime());
        ultimateTargetDistractions.m_128405_("DistractionWait", this.getDistractionWait());
        if (this.distractionReason != null) {
            ultimateTargetDistractions.m_128405_("DistractionReason", this.distractionReason.ordinal());
        }
        ultimateTargetDistractions.m_128405_("TiredOfChasingTicks", this.tiredOfChasingTicks);
        compound.m_128365_("UltimateTargetDistraction", ultimateTargetDistractions);
        if (this.randomStrollPos != null) {
            compound.m_128365_("RandomStrollPos", NbtUtils.m_129224_(this.randomStrollPos));
        }
        compound.m_128405_("RandomStrollTimer", this.tillRandomStroll);
        if (this.ignoredTarget != null) {
            compound.m_128362_("IgnoredTarget", this.ignoredTarget);
        }
        compound.m_128405_("IgnoringTargetFor", this.ignoringTargetFor);
        compound.m_128405_("CannotReachTargetFor", this.cannotReachTargetFor);
        compound.m_128405_("TimeTillIgnoreTarget", this.timeTillIgnoreTarget);
        compound.m_128405_("CannotSeeTargetFor", this.cannotSeeTargetFor);
    }

    public void read(CompoundTag compound) {
        if (compound.m_128441_("AlternativeUltimateTarget")) {
            this.setAlternativeUltimateTarget((BlockPos)NbtUtils.m_129239_(compound.m_128469_("AlternativeUltimateTarget")));
        }
        if (compound.m_128441_("UltimateTargetChunkPos")) {
            this.center = WitherStormModNBTUtil.readChunkPos(compound.m_128469_("UltimateTargetChunkPos"));
        }
        this.setTargetStationaryTicks(compound.m_128451_("TargetStationaryTicks"));
        this.setRunawayAttempts(compound.m_128451_("TargetRunawayAttempts"));
        if (compound.m_128441_("TargetOverride")) {
            this.setTargetOverride((UUID)compound.m_128342_("TargetOverride"));
        }
        if (compound.m_128441_("BlockTargetOverride")) {
            this.setBlockTargetOverride((BlockPos)NbtUtils.m_129239_(compound.m_128469_("BlockTargetOverride")));
        }
        CompoundTag ultimateTargetDistractions = compound.m_128469_("UltimateTargetDistraction");
        if (ultimateTargetDistractions.m_128441_("DistractedPos")) {
            this.setDistractedPos((BlockPos)NbtUtils.m_129239_(ultimateTargetDistractions.m_128469_("DistractedPos")));
        }
        this.setCanBeDistracted(ultimateTargetDistractions.m_128471_("CanBeDistracted"));
        this.markDistracted(ultimateTargetDistractions.m_128471_("IsDistracted"));
        this.setTicksSinceDistracted(ultimateTargetDistractions.m_128451_("TicksSinceDistracted"));
        this.setDistractedTickTime(ultimateTargetDistractions.m_128451_("CanBeDistractedFor"));
        this.setDistractionWait(ultimateTargetDistractions.m_128451_("DistractionWait"));
        if (ultimateTargetDistractions.m_128425_("DistractionReason", 3)) {
            int ordinal = ultimateTargetDistractions.m_128451_("DistractionReason");
            if (ordinal >= 0) {
                if (ordinal < DistractionReason.values().length) {
                    this.distractionReason = DistractionReason.values()[ordinal];
                }
            }
        }
        this.tiredOfChasingTicks = ultimateTargetDistractions.m_128451_("TiredOfChasingTicks");
        if (compound.m_128441_("RandomStrollPos")) {
            this.randomStrollPos = NbtUtils.m_129239_(compound.m_128469_("RandomStrollPos"));
        }
        this.tillRandomStroll = compound.m_128451_("RandomStrollTimer");
        if (compound.m_128403_("IgnoredTarget")) {
            this.ignoredTarget = compound.m_128342_("IgnoredTarget");
        }
        this.ignoringTargetFor = compound.m_128451_("IgnoringTargetFor");
        this.cannotReachTargetFor = compound.m_128451_("CannotReachTargetFor");
        this.timeTillIgnoreTarget = compound.m_128451_("TimeTillIgnoreTarget");
        this.cannotSeeTargetFor = compound.m_128451_("CannotSeeTargetFor");
    }

    static {
        $assertionsDisabled = !UltimateTargetManager.class.desiredAssertionStatus();
        LOGGER = LogManager.getLogger("witherstormmod/UltimateTargetManager");
    }
}
