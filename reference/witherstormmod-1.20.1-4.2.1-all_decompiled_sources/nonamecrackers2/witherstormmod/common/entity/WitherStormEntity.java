/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.StructureTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.PowerableMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.AbstractSchoolingFish;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.WitherStormWorldInteractions;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.clustersource.BlockClusterSource;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.pullbehavior.WitherStormPullBehavior;
import nonamecrackers2.witherstormmod.api.common.entity.WitherStormBase;
import nonamecrackers2.witherstormmod.api.common.event.CanWitherStormTargetMobEvent;
import nonamecrackers2.witherstormmod.api.common.event.WitherStormChangePhaseEvent;
import nonamecrackers2.witherstormmod.api.common.event.WitherStormConsumeEvent;
import nonamecrackers2.witherstormmod.api.common.event.WitherStormEvolveEvent;
import nonamecrackers2.witherstormmod.api.common.event.WitherStormModifyEvolutionSpeedEvent;
import nonamecrackers2.witherstormmod.api.common.event.WitherStormModifyFlyingSpeedEvent;
import nonamecrackers2.witherstormmod.client.capability.WitherStormLoopingSoundManager;
import nonamecrackers2.witherstormmod.common.capability.PlayerWitherStormData;
import nonamecrackers2.witherstormmod.common.capability.WitherSicknessTracker;
import nonamecrackers2.witherstormmod.common.capability.WitherStormBowelsManager;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;
import nonamecrackers2.witherstormmod.common.entity.BlueFlamingWitherSkullEntity;
import nonamecrackers2.witherstormmod.common.entity.BossThemeEntity;
import nonamecrackers2.witherstormmod.common.entity.ChunkLoader;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.entity.FlamingWitherSkullEntity;
import nonamecrackers2.witherstormmod.common.entity.FormidibombEntity;
import nonamecrackers2.witherstormmod.common.entity.TentacleEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherSickened;
import nonamecrackers2.witherstormmod.common.entity.WitherStormHeadEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.BowelsInstanceManager;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.IgnoredTargetsManager;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.PersistentTrackedEntities;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.PlayDeadManager;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.SegmentsManager;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.SymbiontSummoningManager;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.WitherStormSyncHelper;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.controller.WitherStormBodyController;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.controller.WitherStormLookController;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.AdditionalHead;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.HeadManager;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.MainHead;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.WitherStormHead;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.ultimatetarget.UltimateTargetManager;
import nonamecrackers2.witherstormmod.common.entity.goal.DoNothingGoal;
import nonamecrackers2.witherstormmod.common.entity.goal.FindNearestFormidibombGoal;
import nonamecrackers2.witherstormmod.common.entity.goal.LookAtDistractionGoal;
import nonamecrackers2.witherstormmod.common.entity.goal.LookAtFormidibombGoal;
import nonamecrackers2.witherstormmod.common.entity.goal.LookAtTargetGoal;
import nonamecrackers2.witherstormmod.common.entity.goal.NearestBlockDistractionGoal;
import nonamecrackers2.witherstormmod.common.entity.goal.RemovableGoals;
import nonamecrackers2.witherstormmod.common.entity.goal.RemovableGoalsManager;
import nonamecrackers2.witherstormmod.common.entity.goal.WitherStormHurtByTargetGoal;
import nonamecrackers2.witherstormmod.common.entity.goal.WitherStormLookRandomlyGoal;
import nonamecrackers2.witherstormmod.common.entity.goal.WitherStormNearestDistractionGoal;
import nonamecrackers2.witherstormmod.common.entity.goal.WitherStormPriorityTargetingGoal;
import nonamecrackers2.witherstormmod.common.entity.goal.WitherStormTargetingGoal;
import nonamecrackers2.witherstormmod.common.entity.section.CollisionActionSection;
import nonamecrackers2.witherstormmod.common.entity.section.FallingSection;
import nonamecrackers2.witherstormmod.common.entity.section.Section;
import nonamecrackers2.witherstormmod.common.init.WitherStormModAttributes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities;
import nonamecrackers2.witherstormmod.common.init.WitherStormModDamageTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMobTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.packet.CreateLoopingSoundMessage;
import nonamecrackers2.witherstormmod.common.packet.GlobalSoundMessage;
import nonamecrackers2.witherstormmod.common.packet.PlayerMotionMessage;
import nonamecrackers2.witherstormmod.common.packet.RemoveSoundLoopMessage;
import nonamecrackers2.witherstormmod.common.packet.ShakeScreenMessage;
import nonamecrackers2.witherstormmod.common.packet.StormSoundPositionMessage;
import nonamecrackers2.witherstormmod.common.particle.TractorBeamParticleOptions;
import nonamecrackers2.witherstormmod.common.predicate.EntityPredicateBuilder;
import nonamecrackers2.witherstormmod.common.tags.WitherStormModBlockTags;
import nonamecrackers2.witherstormmod.common.tags.WitherStormModEntityTags;
import nonamecrackers2.witherstormmod.common.tags.WitherStormModItemTags;
import nonamecrackers2.witherstormmod.common.util.ClusterBuilderHelper;
import nonamecrackers2.witherstormmod.common.util.DebrisCluster;
import nonamecrackers2.witherstormmod.common.util.DebrisRingSettings;
import nonamecrackers2.witherstormmod.common.util.EntitySyncableData;
import nonamecrackers2.witherstormmod.common.util.EvolutionProfiler;
import nonamecrackers2.witherstormmod.common.util.StormHeadOffsets;
import nonamecrackers2.witherstormmod.common.util.TractorBeamHelper;
import nonamecrackers2.witherstormmod.common.util.WorldUtil;
import org.jetbrains.annotations.NotNull;

public class WitherStormEntity
extends Monster
implements PowerableMob,
EntitySyncableData,
BossThemeEntity,
WitherStormBase,
ChunkLoader {
    private static final List<DataAccessorHolder<?>> DATA_ACCESSORS;
    protected static final EntityDataAccessor<Integer> INVULNERABLE;
    protected static final EntityDataAccessor<Integer> STARTING_INVULNERABLE;
    protected static final EntityDataAccessor<Integer> PHASE;
    private static final EntityDataAccessor<Integer> CONSUMED_ENTITIES;
    private static final EntityDataAccessor<Boolean> MIRRORED;
    private static final EntityDataAccessor<Boolean> SHOULD_SHOW_HOLE;
    private static final UUID HEALTH_MODIFIER_UUID;
    private static final UUID ARMOR_MODIFIER_UUID;
    public static final Predicate<LivingEntity> DESTROYER_LIVING_ENTITY_SELECTOR;
    public static final Predicate<LivingEntity> HUNCHBACK_LIVING_ENTITY_SELECTOR;
    public static final Predicate<Entity> DISTRACTION_SELECTOR;
    public static final Predicate<Entity> TRACTOR_BEAM_PULLABLE;
    public static final Predicate<Entity> ABSORBABLE;
    public static final Predicate<Entity> CAN_TRAVEL_TO_BOWELS;
    public static final Predicate<Entity> PICKABLE;
    private static final EntityDimensions STARTING_SIZE;
    private static final EntityDimensions DESTROYER_SIZE;
    private static final EntityDimensions EVOLVED_DESTROYER_SIZE;
    private static final EntityDimensions DEVOURER_SIZE;
    private static final EntityDimensions EVOLVED_DEVOURER_SIZE;
    private static final double[] SEGMENT_DESIRED_X;
    private static final double[] SEGMENT_DESIRED_Z;
    public static final String[] REMOVABLE_LOOK_GOALS;
    public static final String[] REMOVABLE_TARGET_GOALS;
    public static final int MAX_PHASE = 7;
    protected final HeadManager headManager;
    protected final PlayDeadManager playDeadManager;
    protected final Optional<UltimateTargetManager> targetManager;
    protected final Optional<SegmentsManager> segments;
    protected final Optional<SymbiontSummoningManager> summoningManager;
    protected final Optional<BowelsInstanceManager> bowelsInstance;
    protected RemovableGoalsManager removableGoals;
    protected final Optional<ServerBossEvent> bossEvent;
    private int lastConsumedEntities;
    private int tentacleTickCount;
    private int tentacleTickCountO;
    private int destroyBlocksTick;
    protected int entityConsumptionRadius = 16;
    protected float clusterRadius = 1f;
    public int idleTargetTicks;
    public boolean chunkloads = true;
    protected Section[] sections = new Section[3];
    private FallingSection fallingSection;
    public boolean partsEnabled = true;
    public boolean shouldFollowUltimateTarget = true;
    public boolean shouldPlaySoundLoop = true;
    public boolean shouldPlayGlobalSounds = true;
    public int witherStormDeathTime;
    public boolean shouldDoCustomMovement = true;
    protected List<DebrisCluster> debrisClusters = (List<DebrisCluster>)(List)ImmutableList.of();
    protected List<DebrisCluster> hunchbackDebrisClusters = (List<DebrisCluster>)(List)ImmutableList.of();
    protected List<DebrisRingSettings> debrisRings = (List<DebrisRingSettings>)(List)ImmutableList.of();
    private boolean isOnDistantRenderer;
    protected float onGroundAnimation;
    protected float onGroundAnimationO;
    public float xBodyRot;
    public float xBodyRotO;
    public boolean shouldIgnoreFormidibomb;
    private List<GoalSelector> headGoalSelectors;
    private List<GoalSelector> headTargetSelectors;
    private int flickerTime;
    private int nextFlicker = 40;
    private boolean shouldFlicker;
    private final List<ServerPlayer> playersTracking = (List<ServerPlayer>)(List)Lists.newArrayList();
    private float shineAlpha;
    private float shineAlphaO;
    private boolean resummoned;
    private final EvolutionProfiler evolutionProfiler = new EvolutionProfiler();
    private final Map<UUID, CompoundTag> consumedPets = (Map<UUID, CompoundTag>)(Map)Maps.newHashMap();
    private final PersistentTrackedEntities trackedEntities = new PersistentTrackedEntities();
    private final IgnoredTargetsManager ignoredTargets;
    private final List<BlockPos> playingJukeboxes = (List<BlockPos>)(List)Lists.newArrayList();
    private int nextUndergroundRumble = 1200 + this.f_19796_.m_188503_(1200);
    private float shineScale;
    private float phaseProgress;
    private boolean isLocked;
    private int lastFlyingSwitchTime;
    private double currentFlyingHeight = 10.0;
    private float lerpBodyXRot;
    private float lerpBodyYRot;
    private int bodyLerpSteps;
    private Predicate<LivingEntity> entitySelector;
    static final /* synthetic */ boolean $assertionsDisabled;

    public WitherStormEntity(EntityType<? extends WitherStormEntity> entityTypeIn, Level worldIn) {
        super(entityTypeIn, worldIn);
        this.m_21153_(this.m_21233_());
        this.m_21573_().m_7008_(true);
        this.f_21364_ = 10000;
        this.f_19811_ = true;
        this.f_21365_ = new WitherStormLookController(this);
        this.buildSections();
        this.segments = (Optional<SegmentsManager>)(Optional)this.makeSegmentsManager();
        this.bowelsInstance = (Optional<BowelsInstanceManager>)(Optional)this.makeBowelsInstanceManager();
        this.headManager = this.makeHeadManager();
        this.targetManager = (Optional<UltimateTargetManager>)(Optional)this.makeUltimateTargetManager();
        this.summoningManager = (Optional<SymbiontSummoningManager>)(Optional)this.makeSummoningManager();
        this.playDeadManager = new PlayDeadManager(this);
        this.bossEvent = (Optional<ServerBossEvent>)(Optional)this.makeBossEvent();
        this.ignoredTargets = new IgnoredTargetsManager(this);
    }

    protected HeadManager makeHeadManager() {
        return new HeadManager(this, StormHeadOffsets.MAIN);
    }

    protected Optional<SegmentsManager> makeSegmentsManager() {
        return (Optional<SegmentsManager>)(Optional)Optional.of(new SegmentsManager(this));
    }

    protected Optional<SymbiontSummoningManager> makeSummoningManager() {
        return (Optional<SymbiontSummoningManager>)(Optional)Optional.of(new SymbiontSummoningManager(this));
    }

    protected Optional<BowelsInstanceManager> makeBowelsInstanceManager() {
        return (Optional<BowelsInstanceManager>)(Optional)Optional.of(new BowelsInstanceManager(this));
    }

    protected Optional<UltimateTargetManager> makeUltimateTargetManager() {
        return (Optional<UltimateTargetManager>)(Optional)Optional.of(new UltimateTargetManager(this));
    }

    protected Optional<ServerBossEvent> makeBossEvent() {
        return (Optional<ServerBossEvent>)(Optional)Optional.of((ServerBossEvent)new ServerBossEvent(this.m_5446_(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS).m_7003_(true));
    }

    protected void buildSections() {
        this.sections[0] = new Section(this, 30f, 15f, 13.0, 28.0, 0.0, 4);
        this.sections[1] = new Section(this, 30f, 15f, -13.0, 28.0, 0.0, 4);
        this.fallingSection = new FallingSection(this, 50f, 70f, 0.0, 60.0, 30.0, 4);
        this.sections[2] = new CollisionActionSection(this, 16f, 16f, -3.0, 34.0, -24.0, WitherStormEntity::lambda$buildSections$1, this::lambda$buildSections$2).setColor(0f, 1f, 1f);
    }

    @NotNull
    protected @NotNull BodyRotationControl m_7560_() {
        return new WitherStormBodyController(this);
    }

    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(INVULNERABLE, Integer.valueOf(0));
        this.f_19804_.m_135372_(STARTING_INVULNERABLE, Integer.valueOf(((Integer)WitherStormModConfig.SERVER.invulnerabilityTime.get()).intValue() * 20));
        this.f_19804_.m_135372_(PHASE, Integer.valueOf(0));
        this.f_19804_.m_135372_(CONSUMED_ENTITIES, Integer.valueOf(0));
        this.f_19804_.m_135372_(MIRRORED, Boolean.valueOf(false));
        this.f_19804_.m_135372_(SHOULD_SHOW_HOLE, Boolean.valueOf(false));
        Iterator var1 = DATA_ACCESSORS.iterator();
        while (true) {
            if (!var1.hasNext()) break;
            DataAccessorHolder<?> holder = (DataAccessorHolder<?>)(DataAccessorHolder)(DataAccessorHolder)var1.next();
            ((DataAccessorHolder)holder).defineTo(this.f_19804_);
        }
    }

    protected void m_8099_() {
        this.entitySelector = this::lambda$registerGoals$3;
        this.headGoalSelectors = (List<GoalSelector>)(List)ImmutableList.builder().add(new GoalSelector(this.m_9236_().m_46658_())).add(new GoalSelector(this.m_9236_().m_46658_())).build();
        this.headTargetSelectors = (List<GoalSelector>)(List)ImmutableList.builder().add(new GoalSelector(this.m_9236_().m_46658_())).add(new GoalSelector(this.m_9236_().m_46658_())).build();
        this.removableGoals = new RemovableGoalsManager();
        this.f_21345_.m_25352_(0, new DoNothingGoal(this, 0));
        this.removableGoals.put(REMOVABLE_LOOK_GOALS[0], (RemovableGoals)RemovableGoals.Builder.builder().put(1, new LookAtFormidibombGoal(this)).put(2, new LookAtDistractionGoal(this, 0, WitherStormEntity::lambda$registerGoals$4)).put(4, new LookAtTargetGoal(this, 0, WitherStormEntity::lambda$registerGoals$5)).build(this.f_21345_));
        this.f_21345_.m_25352_(7, new WitherStormLookRandomlyGoal(this, 0, 120));
        this.removableGoals.put(REMOVABLE_TARGET_GOALS[0], (RemovableGoals)RemovableGoals.Builder.builder().put(0, new FindNearestFormidibombGoal(this, 0)).put(1, new WitherStormHurtByTargetGoal(this, this.entitySelector)).put(2, new WitherStormNearestDistractionGoal(this, 0, DISTRACTION_SELECTOR, 2)).put(3, new WitherStormPriorityTargetingGoal(this, this.entitySelector, 0)).put(4, new NearestBlockDistractionGoal(this, 0)).put(5, new WitherStormTargetingGoal(this, this.entitySelector, 0)).build(this.f_21346_));
        this.addHeadGoals(this::lambda$registerGoals$8);
        this.addHeadTargetGoals(this::lambda$registerGoals$9);
    }

    public Predicate<LivingEntity> getEntitySelector() {
        return (Predicate<LivingEntity>)(Predicate)this.entitySelector;
    }

    public void m_262441_(Predicate<Goal> predicate) {
        super.m_262441_(predicate);
        this.headGoalSelectors.forEach(WitherStormEntity::lambda$removeAllGoals$10 /* captured: predicate */);
    }

    protected void addHeadGoals(BiConsumer<GoalSelector, Integer> goals) {
        int i = 0;
        while (true) {
            if (i >= this.headGoalSelectors.size()) break;
            goals.accept((GoalSelector)this.headGoalSelectors.get(i), Integer.valueOf(i + 1));
            i++;
        }
    }

    protected void addHeadTargetGoals(BiConsumer<GoalSelector, Integer> goals) {
        int i = 0;
        while (true) {
            if (i >= this.headTargetSelectors.size()) break;
            goals.accept((GoalSelector)this.headTargetSelectors.get(i), Integer.valueOf(i + 1));
            i++;
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.m_33035_().m_22266_((Attribute)WitherStormModAttributes.TARGET_STATIONARY_FLYING_SPEED.get()).m_22266_((Attribute)WitherStormModAttributes.SLOW_FLYING_SPEED.get()).m_22268_((Attribute)WitherStormModAttributes.EVOLUTION_SPEED.get(), 1.0).m_22268_(Attributes.f_22280_, 0.0).m_22268_(Attributes.f_22276_, 400.0).m_22268_(Attributes.f_22279_, 0.6).m_22268_(Attributes.f_22277_, 120.0).m_22268_((Attribute)WitherStormModAttributes.HUNCHBACK_FOLLOW_RANGE.get(), 40.0).m_22268_(Attributes.f_22284_, 8.0).m_22268_(Attributes.f_22281_, 3.5);
    }

    public boolean shouldSpeedUp() {
        UltimateTargetManager manager = (UltimateTargetManager)this.targetManager.orElse(null);
        if (manager != null) {
            Vec3 pos = manager.getUltimateTargetPos();
            if (this.getPhase() >= 4) {
                if (((Boolean)WitherStormModConfig.SERVER.shouldChaseWhenTargetStopped.get()).booleanValue()) {
                    if (pos != null) {
                        return !(!manager.isTargetStationary()) && (!(this.m_20182_().m_82554_(pos) <= 122.0) && (!(manager.isDistracted())));
                    }
                }
            }
            return false;
        }
        return false;
    }

    public double getFlyingSpeed(Vec3 ultimateTargetDist) {
        if (this.getPhase() > 3) {
            double flyingSpeed = this.m_21133_(Attributes.f_22280_);
            if (this.shouldSpeedUp()) {
                flyingSpeed = flyingSpeed + Math.min(this.getDefaultChasingSpeed(), this.m_20182_().m_82554_((Vec3)Objects.requireNonNull(this.getUltimateTargetPos())) * 0.001);
            } else {
                if (ultimateTargetDist.m_165924_() > 205.0) {
                    flyingSpeed = flyingSpeed + (this.getDefaultNormalSpeed() + 0.03);
                } else {
                    flyingSpeed = flyingSpeed + this.getDefaultNormalSpeed();
                }
            }
            return flyingSpeed;
        }
        return this.m_21133_((Attribute)WitherStormModAttributes.SLOW_FLYING_SPEED.get());
    }

    protected double getDefaultChasingSpeed() {
        return this.attributeOrConfigValue((Attribute)WitherStormModAttributes.TARGET_STATIONARY_FLYING_SPEED.get(), (ForgeConfigSpec.ConfigValue<Double>)(ForgeConfigSpec.ConfigValue)WitherStormModConfig.SERVER.chasingFlyingSpeed);
    }

    protected double getDefaultNormalSpeed() {
        return this.attributeOrConfigValue((Attribute)WitherStormModAttributes.SLOW_FLYING_SPEED.get(), (ForgeConfigSpec.ConfigValue<Double>)(ForgeConfigSpec.ConfigValue)WitherStormModConfig.SERVER.normalFlyingSpeed);
    }

    public void m_8107_() {
        if (this.bodyLerpSteps > 0) {
            this.xBodyRot = this.xBodyRot + (this.lerpBodyXRot - this.xBodyRot) / (float)this.bodyLerpSteps;
            this.f_20883_ = this.f_20883_ + Mth.m_14177_(this.lerpBodyYRot - this.f_20883_) / (float)this.bodyLerpSteps;
            this.bodyLerpSteps = this.bodyLerpSteps - 1;
        }
        Vec3 vector3d = this.m_20184_().m_82542_(1.0, 0.6, 1.0);
        if (!this.m_9236_().f_46443_) {
            if (!this.shouldDoNothing()) {
                this.targetManager.ifPresent(UltimateTargetManager::tick);
                this.summoningManager.ifPresent(SymbiontSummoningManager::tick);
                if (!this.isDeadOrPlayingDead()) {
                    vector3d = this.doFlying(vector3d);
                }
            }
        }
        if (this.shouldDoCustomMovement()) {
            this.m_20256_(vector3d);
        }
        if (vector3d.m_165925_() > 0.05) {
            this.m_146922_((float)Mth.m_14136_(vector3d.f_82481_, vector3d.f_82479_) * 57.295776f - 90f);
        }
        super.m_8107_();
        if (!this.isDeadOrPlayingDead() && !this.shouldDoNothing()) {
            this.headManager.aiStep();
        }
        boolean flag = this.m_7090_();
        if (this.getPhase() < 4) {
            Iterator var3 = this.headManager.getHeads().iterator();
            while (true) {
                if (!var3.hasNext()) break;
                WitherStormHead head = (WitherStormHead)var3.next();
                Vec3 pos = head.getHeadPos();
                double d8 = pos.f_82479_;
                double d10 = pos.f_82480_;
                double d2 = pos.f_82481_;
                if (head instanceof MainHead) {
                    d8 = this.m_20185_();
                    d10 = this.m_20188_();
                    d2 = this.m_20189_();
                }
                this.m_9236_().m_7106_(ParticleTypes.f_123762_, d8 + this.f_19796_.m_188583_() * 0.30000001192092896, d10 + this.f_19796_.m_188583_() * 0.30000001192092896, d2 + this.f_19796_.m_188583_() * 0.30000001192092896, 0.0, 0.0, 0.0);
                if (!flag) {
                    continue;
                }
                if (this.m_9236_().f_46441_.m_188503_(4) != 0) {
                    continue;
                }
                this.m_9236_().m_7106_(ParticleTypes.f_123811_, d8 + this.f_19796_.m_188583_() * 0.30000001192092896, d10 + this.f_19796_.m_188583_() * 0.30000001192092896, d2 + this.f_19796_.m_188583_() * 0.30000001192092896, 0.699999988079071, 0.699999988079071, 0.5);
            }
        }
        if (this.getPhase() < 3) {
            for (int i = 0; i < 5; i++) {
                float angle = (this.f_20883_ + 90f) * 0.017453292f;
                double x = (double)Mth.m_14089_(angle) * 0.3 + this.m_20185_();
                double z = (double)Mth.m_14031_(angle) * 0.3 + this.m_20189_();
                double y = this.m_20186_() + 1.4;
                double startX = x + this.f_19796_.m_188583_();
                double startY = y + this.f_19796_.m_188583_();
                double startZ = z + this.f_19796_.m_188583_();
                Vec3 delta = new Vec3(x, y, z).m_82492_(startX, startY, startZ).m_82541_().m_82490_(0.1);
                this.m_9236_().m_7106_((ParticleOptions)WitherStormModParticleTypes.COMMAND_BLOCK.get(), startX, startY, startZ, delta.f_82479_, delta.f_82480_, delta.f_82481_);
            }
        }
        if (this.getInvulnerableTicks() > 0) {
            if (this.getPhase() < 4) {
                for (int i1 = 0; i1 < 3; i1++) {
                    this.m_9236_().m_7106_(ParticleTypes.f_123811_, this.m_20185_() + this.f_19796_.m_188583_(), this.m_20186_() + (double)(this.f_19796_.m_188501_() * 3.3f), this.m_20189_() + this.f_19796_.m_188583_(), 0.699999988079071, 0.699999988079071, 0.8999999761581421);
                }
            }
        }
        if (!this.m_21224_() && this.m_6084_()) {
            this.getPlayDeadManager().tick();
        }
    }

    protected Vec3 doFlying(Vec3 vector3d) {
        double ascendSpeed = 0.02;
        if (this.getPhase() > 3) {
            if (!((Boolean)WitherStormModConfig.SERVER.dynamicFlyingHeight.get()).booleanValue()) {
                this.currentFlyingHeight = (double)((Integer)WitherStormModConfig.SERVER.flyingHeight.get()).intValue();
                ascendSpeed = 0.005;
            } else {
                int timeDiff = this.f_19797_ - this.lastFlyingSwitchTime;
                if (timeDiff >= ((Integer)WitherStormModConfig.SERVER.dynamicFlyingHeightTime.get()).intValue() * 20) {
                    this.lastFlyingSwitchTime = this.f_19797_;
                    this.currentFlyingHeight = (double)(40 + this.m_217043_().m_188503_(41));
                }
            }
        }
        double finalHeight = this.getHeightToAscendTo(vector3d, this.currentFlyingHeight, ascendSpeed);
        vector3d = new Vec3(vector3d.f_82479_, finalHeight, vector3d.f_82481_);
        if (this.m_5448_() != null && this.getPhase() < 4) {
            LivingEntity entity = this.m_5448_();
            Vec3 vector3d1 = new Vec3(entity.m_20185_() - this.m_20185_(), 0.0, entity.m_20189_() - this.m_20189_());
            if (vector3d1.m_165924_() > 20.0) {
                Vec3 vector3d2 = vector3d1.m_82541_();
                vector3d = vector3d.m_82520_(vector3d2.f_82479_ * 0.3 - vector3d.f_82479_ * 0.6, 0.0, vector3d2.f_82481_ * 0.3 - vector3d.f_82481_ * 0.6);
            }
        } else {
            if (!this.isNearbyTickingFormidibomb()) {
                if (this.shouldTrackUltimateTarget()) {
                    if (this.m_5448_() == null || this.getPhase() > 3) {
                        double minDistance = 12000.0;
                        if (this.getPhase() > 3) {
                            minDistance = 6000.0;
                        }
                        Vec3 pos = this.getUltimateTargetPos();
                        if (pos != null) {
                            Vec3 vector3d1 = new Vec3(pos.m_7096_() - this.m_20185_(), 0.0, pos.m_7094_() - this.m_20189_());
                            double speed = this.getFlyingSpeed(vector3d1);
                            WitherStormModifyFlyingSpeedEvent event = new WitherStormModifyFlyingSpeedEvent(this, speed);
                            MinecraftForge.EVENT_BUS.post(event);
                            speed = event.getOriginalSpeed();
                            if (vector3d1.m_165925_() > minDistance) {
                                Vec3 vector3d2 = vector3d1.m_82541_();
                                vector3d = vector3d.m_82520_(vector3d2.f_82479_ * speed - vector3d.f_82479_ * 0.6, 0.0, vector3d2.f_82481_ * speed - vector3d.f_82481_ * 0.6);
                            }
                        }
                    }
                }
            }
        }
        return vector3d;
    }

    public double getHeightToAscendTo(Vec3 vector3d, double height, double ascendSpeed) {
        double finalHeight = vector3d.f_82480_;
        double yToStart = Math.min((double)(this.m_9236_().m_151558_() - 1), this.m_20191_().m_82399_().m_7098_());
        int radius = (int)(this.m_6972_(this.m_20089_()).f_20377_ * 1.5f);
        double highest = -1.0;
        int x = -radius;
        while (true) {
            if (x >= radius) break;
            int z = -radius;
            while (true) {
                if (z >= radius) break;
                Heightmap.Types type = Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
                if (this.getPhase() < 4) {
                    type = Heightmap.Types.WORLD_SURFACE;
                }
                int currentHeight;
                if (this.getPhase() > 3) {
                    currentHeight = this.m_9236_().m_6924_(type, x + Mth.m_14107_(this.m_20185_()), z + Mth.m_14107_(this.m_20189_()));
                } else {
                    currentHeight = WorldUtil.getHeightStartingAt((Level)this.m_9236_(), Mth.m_14107_(yToStart), x + this.m_146903_(), z + this.m_146907_());
                }
                if (currentHeight > (int)yToStart) {
                    currentHeight = (int)yToStart;
                }
                if (highest == -1.0 || (double)currentHeight > highest) {
                    highest = (double)currentHeight;
                }
                z++;
                continue;
            }
            x++;
            continue;
        }
        block263: {
            double heightToAscendTo = highest + height;
            if (this.m_20186_() >= heightToAscendTo) {
                if (this.m_7090_()) break block263;
                if (this.m_20186_() >= heightToAscendTo + 5.0) break block263;
            }
            finalHeight = (heightToAscendTo - this.m_20186_()) * ascendSpeed;
        }
        return finalHeight;
    }

    public double distanceTo(BlockPos pos) {
        float x = (float)(this.m_20185_() - (double)pos.m_123341_());
        float y = (float)(this.m_20186_() - (double)pos.m_123342_());
        float z = (float)(this.m_20189_() - (double)pos.m_123343_());
        return (double)Mth.m_14116_(x * x + y * y + z * z);
    }

    public boolean targetInUseBySegment(Entity entity) {
        if (((Optional<SegmentsManager>)(Optional)this.getSegmentsManager()).isPresent()) {
            WitherStormSegmentEntity[] segments = ((SegmentsManager)((Optional<SegmentsManager>)(Optional)this.getSegmentsManager()).get()).getSegments();
            for (WitherStormSegmentEntity segment : segments) {
                if (!(!(segment == null) && (!(!segment.alreadyATarget(entity, true))))) continue;
                return true;
            }
        }
        return false;
    }

    protected SoundEvent m_7515_() {
        if (!this.isDeadOrPlayingDead()) {
            if (this.getPhase() < 4) {
                return SoundEvents.f_12554_;
            }
            return (SoundEvent)WitherStormModSoundEvents.WITHER_STORM_GROWL.get();
        }
        return null;
    }

    protected SoundEvent m_7975_(@NotNull DamageSource source) {
        if (this.getPhase() < 4) {
            return SoundEvents.f_12557_;
        }
        return (SoundEvent)WitherStormModSoundEvents.WITHER_STORM_HURT.get();
    }

    protected SoundEvent m_5592_() {
        if (this.getPhase() < 4) {
            return SoundEvents.f_12556_;
        }
        return null;
    }

    public int m_8100_() {
        if (this.getPhase() > 3) {
            return Math.max(80, this.f_19796_.m_188503_(120));
        }
        return super.m_8100_();
    }

    public float m_6121_() {
        if (this.getPhase() > 3) {
            return 25f;
        }
        return super.m_6121_();
    }

    public static float m_21376_(float p_82204_1_, float p_82204_2_, float p_82204_3_) {
        float f = Mth.m_14177_(p_82204_2_ - p_82204_1_);
        if (f > p_82204_3_) {
            f = p_82204_3_;
        }
        if (f < -p_82204_3_) {
            f = -p_82204_3_;
        }
        return p_82204_1_ + f;
    }

    public float getHeadYRot(int head) {
        return this.headManager.getHead(head).getHeadYRot();
    }

    public float getHeadXRot(int head) {
        return this.headManager.getHead(head).getHeadXRot();
    }

    public float getHeadYRotO(int head) {
        return this.headManager.getHead(head).getHeadYRotO();
    }

    public float getHeadXRotO(int head) {
        return this.headManager.getHead(head).getHeadXRotO();
    }

    private void tickExtraHeadGoals() {
        int i = this.m_9236_().m_7654_().m_129921_() + this.m_19879_();
        if (i % 2 != 0 && this.f_19797_ > 1) {
            this.m_9236_().m_46473_().m_6180_("targetSelectorHeads");
            this.headTargetSelectors.forEach(WitherStormEntity::lambda$tickExtraHeadGoals$11);
            this.m_9236_().m_46473_().m_7238_();
            this.m_9236_().m_46473_().m_6180_("goalSelectorHeads");
            this.headGoalSelectors.forEach(WitherStormEntity::lambda$tickExtraHeadGoals$12);
            this.m_9236_().m_46473_().m_7238_();
        } else {
            this.m_9236_().m_46473_().m_6180_("targetSelectorHeads");
            this.headTargetSelectors.forEach(GoalSelector::m_25373_);
            this.m_9236_().m_46473_().m_7238_();
            this.m_9236_().m_46473_().m_6180_("goalSelectorHeads");
            this.headGoalSelectors.forEach(GoalSelector::m_25373_);
            this.m_9236_().m_46473_().m_7238_();
        }
    }

    protected void searchForPlayingJukeboxes() {
        Iterator var1 = WorldUtil.getBlockEntitiesInAABB(this.m_9236_(), this.getSearchBox()).iterator();
        while (true) {
            if (!var1.hasNext()) break;
            BlockEntity entity = (BlockEntity)var1.next();
            if (!(entity instanceof JukeboxBlockEntity)) {
                continue;
            }
            JukeboxBlockEntity jukebox = (JukeboxBlockEntity)entity;
            if (!jukebox.m_272025_()) {
                continue;
            }
            if (this.playingJukeboxes.contains(jukebox.m_58899_())) {
                continue;
            }
            this.playingJukeboxes.add(jukebox.m_58899_());
        }
    }

    protected void m_8024_() {
        block2997: {
            block2612: {
                this.tickExtraHeadGoals();
                if (this.getInvulnerableTicks() > 0) {
                    int ticks = this.getInvulnerableTicks() - 1;
                    if (ticks <= 0) {
                        this.m_9236_().m_255391_(this, this.m_20185_(), this.m_20188_(), this.m_20189_(), 7f, false, Level.ExplosionInteraction.MOB);
                        if (!this.m_20067_()) {
                            this.m_9236_().m_6798_(1023, (BlockPos)this.m_20183_(), 0);
                        }
                    }
                    this.setInvulnerableTicks(ticks);
                    float healthPerTick = (this.m_21233_() - 1f) / (float)this.getStartingInvulnerableTicks() * 10f;
                    if (this.f_19797_ % 10 == 0) {
                        this.m_5634_(healthPerTick);
                    }
                    this.bossEvent.ifPresent(this::lambda$customServerAiStep$13);
                    break block2997;
                } else {
                    super.m_8024_();
                    if (this.isDeadOrPlayingDead()) break block2997;
                    this.headManager.customServerAiStep();
                    if (this.destroyBlocksTick > 0) {
                        this.destroyBlocksTick = this.destroyBlocksTick - 1;
                        if (this.destroyBlocksTick == 0) {
                            if (ForgeEventFactory.getMobGriefingEvent((Level)this.m_9236_(), this)) {
                                int i1 = Mth.m_14107_(this.m_20186_());
                                int l1 = Mth.m_14107_(this.m_20185_());
                                int i2 = Mth.m_14107_(this.m_20189_());
                                boolean flag = false;
                                int k2 = -1;
                                while (true) {
                                    if (k2 > 1) break;
                                    int l2 = -1;
                                    while (true) {
                                        if (l2 > 1) break;
                                        int j = 0;
                                        while (true) {
                                            if (j > 3) break;
                                            int i3 = l1 + k2;
                                            int k = i1 + j;
                                            int l = i2 + l2;
                                            BlockPos blockpos = new BlockPos(i3, k, l);
                                            BlockState blockstate = this.m_9236_().m_8055_(blockpos);
                                            if (!blockstate.canEntityDestroy((BlockGetter)this.m_9236_(), blockpos, this)) {
                                                j++;
                                                continue;
                                            }
                                            if (blockstate.m_204336_(WitherStormModBlockTags.WITHER_STORM_BLOCK_BLACKLIST)) {
                                                j++;
                                                continue;
                                            }
                                            if (!ForgeEventFactory.onEntityDestroyBlock(this, blockpos, blockstate)) {
                                                j++;
                                                continue;
                                            }
                                            flag = !(!this.m_9236_().m_46953_(blockpos, true, this) && !flag);
                                            j++;
                                            continue;
                                        }
                                        l2++;
                                        continue;
                                    }
                                    k2++;
                                    continue;
                                }
                                if (flag) {
                                    this.m_9236_().m_5898_(null, 1022, (BlockPos)this.m_20183_(), 0);
                                }
                            }
                        }
                    }
                    for (BlockClusterSource source : WitherStormWorldInteractions.getInstance().getClusterSources()) {
                        source.tick(this);
                    }
                    if (((Boolean)WitherStormModConfig.SERVER.convertFallingBlocks.get()).booleanValue()) {
                        List<FallingBlockEntity> fallingBlocks = (List<FallingBlockEntity>)(List)this.m_9236_().m_45976_(FallingBlockEntity.class, this.getSearchBox());
                        Iterator var2 = fallingBlocks.iterator();
                        while (true) {
                            if (!var2.hasNext()) break;
                            FallingBlockEntity fallingBlock = (FallingBlockEntity)var2.next();
                            if (!WorldUtil.isLoaded((ServerLevel)this.m_9236_(), (BlockPos)fallingBlock.m_20183_())) {
                                continue;
                            }
                            if (!WorldUtil.canSeeOrIsNotInASmallArea(this, fallingBlock)) {
                                continue;
                            }
                            BlockClusterEntity cluster = (BlockClusterEntity)((EntityType)WitherStormModEntityTypes.BLOCK_CLUSTER.get()).m_20615_(this.m_9236_());
                            Map<BlockPos, BlockState> map = (Map<BlockPos, BlockState>)(Map)Maps.newHashMap();
                            map.put(BlockPos.f_121853_, fallingBlock.m_31980_());
                            cluster.populate(map);
                            cluster.m_20219_((Vec3)fallingBlock.m_20182_());
                            cluster.setRotationDelta(new Vec2((float)this.f_19796_.m_188503_(20) * 0.1f / 2f, (float)this.f_19796_.m_188503_(20) * 0.1f / 2f));
                            cluster.m_20242_(true);
                            cluster.setPhysics(false);
                            cluster.setCreatedFromFallingBlock(true);
                            fallingBlock.m_146870_();
                            this.m_9236_().m_7967_(cluster);
                            this.trackedEntities.trackEntityToConsume(cluster);
                            continue;
                        }
                    }
                    if (ForgeEventFactory.getMobGriefingEvent((Level)this.m_9236_(), this)) {
                        double addRad;
                        double consumptionRadius;
                        if (this.getPhase() >= 6) {
                            addRad = (double)this.entityConsumptionRadius + 50.0 + 100.0;
                            consumptionRadius = (double)this.entityConsumptionRadius;
                        } else {
                            if (this.getPhase() <= 3) {
                                addRad = (double)this.entityConsumptionRadiusHunch() + 50.0 + 0.0;
                                consumptionRadius = (double)this.entityConsumptionRadiusHunch();
                            } else {
                                addRad = (double)this.entityConsumptionRadius + 50.0 + 0.0;
                                consumptionRadius = (double)this.entityConsumptionRadius;
                            }
                        }
                        AABB searchBB = this.m_20191_().m_82400_(addRad);
                        List<AABB> playerBoundingBoxes = this.m_9236_().m_45976_(ServerPlayer.class, searchBB).stream().map(WitherStormEntity::lambda$customServerAiStep$14).toList();
                        List<Entity> entities = (List<Entity>)(List)this.m_9236_().m_6443_(Entity.class, searchBB, PICKABLE);
                        Iterator var8 = entities.iterator();
                        while (true) {
                            block1123: {
                                Entity entity;
                                block1079: {
                                    block1076: {
                                        ItemStack item;
                                        block1007: {
                                            block948: {
                                                if (!var8.hasNext()) break;
                                                entity = (Entity)var8.next();
                                                if (this.trackedEntities.contains(entity)) {
                                                    continue;
                                                }
                                                if (this.f_19796_.m_188501_() < 0.9f) {
                                                    continue;
                                                }
                                                if (!(entity instanceof ItemEntity)) break block1079;
                                                ItemEntity itemEntity = (ItemEntity)entity;
                                                item = itemEntity.m_32055_();
                                                if (this.getPhase() <= 3) break block948;
                                                if (!item.m_204117_(WitherStormModItemTags.JUNK)) break block948;
                                                if (!((Boolean)WitherStormModConfig.SERVER.removeNearbyJunk.get()).booleanValue()) break block948;
                                                if (!playerBoundingBoxes.stream().allMatch(WitherStormEntity::lambda$customServerAiStep$15 /* captured: entity */)) break block1076;
                                                entity.m_146870_();
                                                break block1076;
                                            }
                                            if ((double)entity.m_20270_(this) > consumptionRadius) break block1076;
                                            if (item.m_204117_(WitherStormModItemTags.UNAPPETIZING)) {
                                                if (entity.m_20270_(this) < (float)(this.getPhase() <= 3 ? 2 : 35)) break block1007;
                                            }
                                            if (item.m_204117_(WitherStormModItemTags.UNAPPETIZING)) break block1076;
                                        }
                                        if (!item.m_150930_((Item)WitherStormModItems.COMMAND_BLOCK_BOOK.get())) {
                                            if (!item.m_204117_(WitherStormModItemTags.COMMAND_BLOCK_TOOLS)) {
                                                if (!item.m_150930_((Item)WitherStormModItems.WITHERED_NETHER_STAR.get())) {
                                                    if (this.canTrackEntity(entity)) {
                                                        this.trackedEntities.trackEntityToConsume(entity);
                                                        entity.m_20242_(true);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    break block1123;
                                }
                                if (!(entity instanceof Slime)) {
                                    continue;
                                }
                                if ((double)entity.m_20270_(this) > consumptionRadius) {
                                    continue;
                                }
                                if (!this.canTrackEntity(entity)) {
                                    continue;
                                }
                                this.trackedEntities.trackEntityToConsume(entity);
                                entity.m_20242_(true);
                            }
                            continue;
                        }
                    }
                    double defaultSpeed = ((Double)WitherStormModConfig.SERVER.tractorPullSpeedModifier.get()).doubleValue();
                    if (this.getPhase() < 4) {
                        Iterator var3 = this.headManager.getHeads().iterator();
                        while (true) {
                            if (!var3.hasNext()) break;
                            WitherStormHead head = (WitherStormHead)var3.next();
                            this.pullInTarget((Entity)head.getTarget(), defaultSpeed, head);
                            continue;
                        }
                    }
                    for (Entity entity : this.m_9236_().m_45976_(Entity.class, this.getSearchBox())) {
                        if (this.getIgnoredTargets().shouldIgnoreEntity(entity)) {
                            continue;
                        }
                        Iterator var5 = this.headManager.getHeads().iterator();
                        while (true) {
                            if (!var5.hasNext()) break;
                            WitherStormHead head = (WitherStormHead)var5.next();
                            if (!TractorBeamHelper.isInsideTractorBeam(entity, this, 4.0, head.getIndex())) {
                                continue;
                            }
                            if (this.getPhase() > 3 && head.getTarget() == entity) {
                                this.pullInTarget(entity, defaultSpeed, head);
                            } else {
                                if (!((Boolean)WitherStormModConfig.SERVER.canPickupMobClusters.get()).booleanValue()) {
                                    continue;
                                }
                                if (this.isDistracted(head.getIndex())) {
                                    continue;
                                }
                                if (entity instanceof LivingEntity) {
                                    LivingEntity living = (LivingEntity)entity;
                                    if (!this.entitySelector.test(living)) {
                                        continue;
                                    }
                                } else {
                                    if (!TRACTOR_BEAM_PULLABLE.test(entity)) {
                                        continue;
                                    }
                                }
                                if (!EntitySelector.f_20406_.test(entity)) {
                                    continue;
                                }
                                if (this.alreadyATarget(entity, true)) {
                                    continue;
                                }
                                if (this.targetInUseBySegment(entity)) {
                                    continue;
                                }
                                if (!head.canSee(entity)) {
                                    continue;
                                }
                                if (this.trackedEntities.contains(entity)) {
                                    continue;
                                }
                                double speed;
                                if (TRACTOR_BEAM_PULLABLE.test(entity)) {
                                    speed = 0.4;
                                } else {
                                    if (!(entity instanceof Player)) {
                                        speed = defaultSpeed - 0.05 + new Random((long)entity.m_19879_()).nextDouble() * 0.1;
                                    } else {
                                        speed = defaultSpeed;
                                    }
                                }
                                this.pullInTarget(entity, speed, head);
                                if (!ABSORBABLE.test(entity)) {
                                    continue;
                                }
                                if (entity.m_20182_().m_82554_((Vec3)head.getHeadPos()) >= 20.0) {
                                    continue;
                                }
                                this.trackedEntities.trackEntityToConsume(entity);
                            }
                            continue;
                        }
                    }
                    if (this.isAddedToWorld() && this.f_19797_ % 20 == 0 && this.isCompletelyInvulnerable()) {
                        this.m_5634_(10f);
                    }
                    this.bossEvent.ifPresent(this::lambda$customServerAiStep$16);
                    if (this.m_5448_() != null) {
                        this.idleTargetTicks = this.idleTargetTicks + 1;
                    }
                    if (this.idleTargetTicks > 1800 || this.m_5448_() == null) {
                        this.m_6710_(null);
                        this.idleTargetTicks = 0;
                    }
                    if (this.getPhase() > 3) {
                        var3 = this.headManager.getHeads().iterator();
                        while (true) {
                            if (!var3.hasNext()) break;
                            WitherStormHead head = (WitherStormHead)var3.next();
                            if (!this.tractorBeamActive(head.getIndex())) {
                                continue;
                            }
                            AABB headBox = head.getBoundingBox();
                            List<Projectile> headBoxEntities = (List<Projectile>)(List)this.m_9236_().m_45976_(Projectile.class, headBox);
                            Iterator var7 = headBoxEntities.iterator();
                            while (true) {
                                if (!var7.hasNext()) break;
                                Projectile projectile = (Projectile)var7.next();
                                if (projectile.m_19749_() == this) {
                                    continue;
                                }
                                if (head.getHeadInjureAttemptCooldown() <= 0) {
                                    if (head.getHeadInjuryTicks() <= 0) {
                                        head.setHeadInjureAttemptCooldown(40);
                                        if (!this.isDeadOrPlayingDead()) {
                                            if (head.checkAndCountAttack()) {
                                                head.hurt((Entity)projectile.m_19749_(), this.headManager.getHeadInjuryTime());
                                                Entity var10 = projectile.m_19749_();
                                                if (var10 instanceof Player) {
                                                    Player owner = (Player)var10;
                                                    owner.m_6330_(SoundEvents.f_11686_, SoundSource.PLAYERS, 1f, 1f);
                                                }
                                            }
                                        }
                                    }
                                }
                                if (projectile instanceof ThrownTrident) {
                                    continue;
                                }
                                projectile.m_146870_();
                                continue;
                            }
                            continue;
                        }
                    }
                    CommandBlockEntity commandBlock = this.getBowelsCommandBlock();
                    if (commandBlock != null) {
                        if (commandBlock.m_21223_() < commandBlock.m_21233_()) {
                            if (this.nextFlicker > 0) {
                                this.nextFlicker = this.nextFlicker - 1;
                                if (this.nextFlicker == 0) {
                                    this.doFlicker();
                                    this.nextFlicker = (int)((double)this.f_19796_.m_188503_(40) + 60.0 * Math.max(0.2, (double)(commandBlock.m_21223_() / commandBlock.m_21233_())));
                                }
                            }
                        }
                    }
                    if (!this.f_19862_) {
                        if (!this.f_19863_) break block2612;
                    }
                    if (ForgeEventFactory.getMobGriefingEvent((Level)this.m_9236_(), this)) {
                        if (this.getPhase() <= 3) break block2612;
                        int i = 0;
                        loop2016: while (true) {
                            if (i >= 10) break loop2016;
                            Direction direction = Direction.m_235672_(this.f_19796_);
                            AABB box = this.m_20191_();
                            int scale = 2;
                            BlockPos pos;
                            switch (WitherStormEntity.1.$SwitchMap$net$minecraft$core$Direction$Axis[direction.m_122434_().ordinal()]) {
                                case 1:
                                    int x = Mth.m_14107_(box.f_82288_ + (box.f_82291_ - box.f_82288_) * this.f_19796_.m_188500_());
                                    int y = Mth.m_14107_(direction != Direction.DOWN ? box.f_82292_ + (double)scale : box.f_82289_ - (double)scale);
                                    int z = Mth.m_14107_(box.f_82290_ + (box.f_82293_ - box.f_82290_) * this.f_19796_.m_188500_());
                                    pos = new BlockPos(x, y, z);
                                    break;
                                case 2:
                                    int x = Mth.m_14107_(direction != Direction.WEST ? box.f_82291_ + (double)scale : box.f_82288_ - (double)scale);
                                    int y = Mth.m_14107_(box.f_82289_ + (box.f_82292_ - box.f_82289_) * this.f_19796_.m_188500_());
                                    int z = Mth.m_14107_(box.f_82290_ + (box.f_82293_ - box.f_82290_) * this.f_19796_.m_188500_());
                                    pos = new BlockPos(x, y, z);
                                    break;
                                case 3:
                                    int x = Mth.m_14107_(box.f_82288_ + (box.f_82291_ - box.f_82288_) * this.f_19796_.m_188500_());
                                    int y = Mth.m_14107_(box.f_82289_ + (box.f_82292_ - box.f_82289_) * this.f_19796_.m_188500_());
                                    int z = Mth.m_14107_(direction != Direction.NORTH ? box.f_82293_ + (double)scale : box.f_82290_ - (double)scale);
                                    pos = new BlockPos(x, y, z);
                                    break;
                                default:
                                    throw new IllegalArgumentException("Unexpected value: " + direction.m_122434_());
                            }
                            BlockClusterEntity cluster = (BlockClusterEntity)((EntityType)WitherStormModEntityTypes.BLOCK_CLUSTER.get()).m_20615_(this.m_9236_());
                            if (!($assertionsDisabled) && (!(cluster != null))) {
                                throw new AssertionError();
                            }
                            cluster.populateWithRadius(pos, 3f + this.f_19796_.m_188501_() * 2f, WitherStormEntity::lambda$customServerAiStep$17);
                            if (cluster.getSize() <= 0) {
                                i++;
                                continue;
                            }
                            this.trackedEntities.trackEntityToConsume(cluster);
                            cluster.setRotationDelta(new Vec2((float)this.f_19796_.m_188503_(20) * 0.1f / 2f, (float)this.f_19796_.m_188503_(20) * 0.1f / 2f));
                            cluster.m_20242_(true);
                            cluster.setPhysics(false);
                            cluster.setShakeTime(5);
                            this.m_9236_().m_7967_(cluster);
                            i++;
                            continue loop2016;
                        }
                    }
                }
            }
            if (((Boolean)WitherStormModConfig.SERVER.caveRumbles.get()).booleanValue()) {
                if (this.nextUndergroundRumble > 0) {
                    this.nextUndergroundRumble = this.nextUndergroundRumble - 1;
                    if (this.nextUndergroundRumble == 0) {
                        if (this.getPhase() > 3) {
                            Iterator var4 = this.m_9236_().m_45976_(ServerPlayer.class, this.getSearchBox().m_82400_(50.0)).iterator();
                            while (true) {
                                if (!var4.hasNext()) break;
                                ServerPlayer tracking = (ServerPlayer)var4.next();
                                if (WorldUtil.canSeeOrIsNotInASmallArea(this, tracking)) {
                                    continue;
                                }
                                WorldUtil.doCaveRumble((ServerLevel)this.m_9236_(), tracking, ((Double)WitherStormModConfig.SERVER.caveRumbleIntensity.get()).doubleValue(), this.f_19796_);
                                continue;
                            }
                        }
                        if (((Boolean)WitherStormModConfig.SERVER.chanceForExtendedRumbles.get()).booleanValue() && this.f_19796_.m_188503_(3) != 0) {
                            this.nextUndergroundRumble = 100 + this.f_19796_.m_188503_(60);
                        } else {
                            int min = ((Integer)WitherStormModConfig.SERVER.caveRumbleIntervalMin.get()).intValue() * 20;
                            int diff = ((Integer)WitherStormModConfig.SERVER.caveRumbleIntervalMax.get()).intValue() * 20 - min;
                            if (diff > 0) {
                                this.nextUndergroundRumble = min + this.f_19796_.m_188503_(diff);
                            } else {
                                this.nextUndergroundRumble = min;
                            }
                        }
                    }
                }
            }
            this.searchForPlayingJukeboxes();
            Iterator<BlockPos> iterator = (Iterator<BlockPos>)(Iterator)this.playingJukeboxes.iterator();
            while (true) {
                if (!iterator.hasNext()) break;
                BlockPos pos = (BlockPos)iterator.next();
                if (!this.getSearchBox().m_82390_((Vec3)Vec3.m_82512_(pos))) {
                    iterator.remove();
                    continue;
                }
                BlockEntity entity = this.m_9236_().m_7702_(pos);
                if (entity instanceof JukeboxBlockEntity) {
                    JukeboxBlockEntity jukebox = (JukeboxBlockEntity)entity;
                    if (jukebox.m_272025_()) {
                        continue;
                    }
                    iterator.remove();
                    continue;
                }
                iterator.remove();
            }
        }
    }

    protected boolean canTrackEntity(Entity entity) {
        SegmentsManager manager = (SegmentsManager)((Optional<SegmentsManager>)(Optional)this.getSegmentsManager()).orElse(null);
        if (manager != null) {
            for (WitherStormSegmentEntity segment : manager.getSegments()) {
                if (!(!(segment == null) && (!(!segment.m_6084_()) && (!(!segment.getTrackedEntities().contains(entity)))))) continue;
                return false;
            }
        }
        return WorldUtil.canSeeOrIsNotInASmallArea(this, entity);
    }

    protected void m_6153_() {
        if (this.getPhase() > 3) {
            this.witherStormDeathTime = this.witherStormDeathTime + 1;
        } else {
            this.f_20919_ = this.f_20919_ + 1;
        }
        if (!this.m_20096_()) {
            Iterator var1 = this.headManager.getHeads().iterator();
            while (true) {
                if (!var1.hasNext()) break;
                WitherStormHead head = (WitherStormHead)var1.next();
                head.lerpHeadXTo(-50f, 64f);
            }
        }
        if (!this.m_9236_().f_46443_) {
            if (this.getPhase() > 5 && this.getDeathTime() < 240 && ForgeEventFactory.getMobGriefingEvent((Level)this.m_9236_(), this)) {
                this.dropDeathClusters();
            }
            if (this.getPhase() > 3 && this.getDeathTime() == 360) {
                this.m_142687_(Entity.RemovalReason.KILLED);
                Player nearest = this.m_9236_().m_45924_(this.m_20185_(), this.m_20186_(), this.m_20189_(), this.m_21133_(Attributes.f_22277_) + 50.0, false);
                if (nearest != null) {
                    this.dropDropsAt(nearest);
                }
            } else {
                if (this.getPhase() < 4) {
                    if (this.f_20919_ == 20) {
                        this.m_142687_(Entity.RemovalReason.KILLED);
                    }
                }
            }
            this.bossEvent.ifPresent(this::lambda$tickDeath$18);
        } else {
            if (this.f_19797_ % 20 == 0) {
                int size = Math.max(10, this.f_19796_.m_188503_(15));
                int i = 0;
                while (i < size) {
                    Iterator var3 = ((List<DebrisCluster>)(List)this.getDebrisClusters()).iterator();
                    while (true) {
                        if (!var3.hasNext()) break;
                        DebrisCluster cluster = (DebrisCluster)var3.next();
                        if (cluster.isDisabled()) {
                            continue;
                        }
                        cluster.setDisabled(this.f_19796_.m_188503_(((List<DebrisCluster>)(List)this.getDebrisClusters()).size()) == 0);
                    }
                    i++;
                }
            }
            float percentage = Math.max(0f, (360f - (float)this.getDeathTime()) / 360f);
            Iterator var2 = ((List<DebrisRingSettings>)(List)this.getDebrisRings()).iterator();
            while (true) {
                if (!var2.hasNext()) break;
                DebrisRingSettings settings = (DebrisRingSettings)var2.next();
                settings.setAlpha(percentage);
            }
            this.setShineAlpha(percentage);
        }
    }

    protected void dropDeathClusters() {
        int interval = 240 / this.getPhase();
        if (this.getDeathTime() % interval == 0) {
            this.dropMassCluster(this.getPhase() - 2);
        }
        if (this.getDeathTime() % 5 == 0) {
            this.dropMassCluster(2);
        }
        if (this.getDeathTime() > 5) {
            for (int i = 0; i < 3; i++) {
                this.dropSmallMassCluster(1);
            }
        }
    }

    public boolean alreadyATarget(Entity entity, boolean countMain) {
        Iterator var3 = this.headManager.getHeads().iterator();
        while (true) {
            if (!var3.hasNext()) break;
            WitherStormHead head = (WitherStormHead)var3.next();
            if (!((countMain) ? (!(!entity.equals(head.getTarget()))) : (!(head instanceof MainHead) && (!(!entity.equals(head.getTarget())))))) continue;
            return true;
        }
        return false;
    }

    public void removeFluidFromLook(float x, float y, int head) {
        Vec3 vecPos = this.getHeadPos(head);
        Vec3 end = vecPos.m_82549_(this.getViewVector(x, y, 200f));
        if (ForgeEventFactory.getMobGriefingEvent((Level)this.m_9236_(), this)) {
            if (this.getPhase() > 3) {
                BlockHitResult result = this.m_9236_().m_45547_(new ClipContext(vecPos, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, null));
                BlockPos hitPos = result.m_82425_();
                if (WorldUtil.isLoaded((ServerLevel)this.m_9236_(), hitPos)) {
                    if (hitPos.m_123342_() > ((Integer)WitherStormModConfig.SERVER.tractorBeamFluidRemovalHeight.get()).intValue()) {
                        int hitX = -6;
                        while (hitX <= 6) {
                            int hitY = -6;
                            while (hitY <= 6) {
                                int hitZ = -6;
                                while (hitZ <= 6) {
                                    BlockPos pos = hitPos.m_7918_(hitX, hitY, hitZ);
                                    BlockState state = this.m_9236_().m_8055_(pos);
                                    if (state.m_60819_().m_192917_(Fluids.f_76193_)) {
                                        this.m_9236_().m_7731_(pos, (BlockState)Fluids.f_76192_.m_76145_().m_76188_(), 3);
                                    }
                                    if (!state.m_60819_().m_192917_(Fluids.f_76195_)) {
                                        hitZ++;
                                        continue;
                                    }
                                    this.m_9236_().m_7731_(pos, (BlockState)Fluids.f_76194_.m_76145_().m_76188_(), 3);
                                    hitZ++;
                                }
                                hitY++;
                            }
                            hitX++;
                        }
                    }
                }
            }
        }
    }

    public void createClusterFromLook(float x, float y, int time, int head) {
        Vec3 vecPos = this.getHeadPos(head);
        Vec3 end = vecPos.m_82549_(this.getViewVector(x, y, 200f));
        if (ForgeEventFactory.getMobGriefingEvent((Level)this.m_9236_(), this)) {
            BlockHitResult result = this.m_9236_().m_45547_(new ClipContext(vecPos, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, null));
            BlockPos hitPos = result.m_82425_();
            if (WorldUtil.isLoaded((ServerLevel)this.m_9236_(), hitPos)) {
                int i = 0;
                while (i < 512) {
                    int offsetX;
                    int offsetY;
                    int offsetZ;
                    if (this.getPhase() <= 3) {
                        offsetX = (int)Math.round(this.f_19796_.m_188583_() * 1.0);
                        offsetY = (int)Math.round(this.f_19796_.m_188583_() * 1.0);
                        offsetZ = (int)Math.round(this.f_19796_.m_188583_() * 1.0);
                    } else {
                        offsetX = (int)Math.round(this.f_19796_.m_188583_() * 2.25);
                        offsetY = (int)Math.round(this.f_19796_.m_188583_() * 2.25);
                        offsetZ = (int)Math.round(this.f_19796_.m_188583_() * 2.25);
                    }
                    BlockPos pos = hitPos.m_7918_(offsetX, offsetY, offsetZ);
                    if (WorldUtil.isBlockExposed((Level)this.m_9236_(), pos)) {
                        BlockState state = this.m_9236_().m_8055_(pos);
                        if (!state.m_204336_(WitherStormModBlockTags.WITHER_STORM_BLOCK_BLACKLIST)) {
                            if (this.f_19796_.m_188500_() > 0.999) {
                                if (!state.m_204336_(Tags.Blocks.STONE)) {
                                    if (!state.m_204336_(BlockTags.f_144274_)) {
                                        if (state.m_204336_(BlockTags.f_13029_)) {
                                            i++;
                                            continue;
                                        }
                                        if (!(((Boolean)WitherStormModConfig.SERVER.onlyTryPickingUpTractorTagged.get()).booleanValue() && !state.m_204336_(WitherStormModBlockTags.TRACTOR_BEAM_DISTRACTION_BLOCKS))) {
                                            double radius = 1.0;
                                            if (this.getPhase() == 4) {
                                                radius = Math.max(1.0, Math.min(1.5, 1.0 + 0.125 * this.f_19796_.m_188583_()));
                                            } else {
                                                if (this.getPhase() == 5) {
                                                    radius = Math.max(1.0, Math.min(3.0, 1.0 + 0.5 * this.f_19796_.m_188583_()));
                                                } else {
                                                    if (this.getPhase() == 6) {
                                                        radius = Math.max(1.0, Math.min(4.5, 1.0 + 0.75 * this.f_19796_.m_188583_()));
                                                    } else {
                                                        if (this.getPhase() == 7) {
                                                            radius = Math.max(1.0, Math.min(8.0, 1.5 + 1.25 * this.f_19796_.m_188583_()));
                                                        }
                                                    }
                                                }
                                            }
                                            BlockClusterEntity cluster = (BlockClusterEntity)((EntityType)WitherStormModEntityTypes.BLOCK_CLUSTER.get()).m_20615_(this.m_9236_());
                                            if (!($assertionsDisabled) && (!(cluster != null))) {
                                                throw new AssertionError();
                                            }
                                            cluster.populateWithRadius(pos, (float)radius, WitherStormEntity::lambda$createClusterFromLook$19);
                                            cluster.setTime(time);
                                            if (this.f_19796_.m_188503_(3) == 0) {
                                                cluster.m_5496_((SoundEvent)WitherStormModSoundEvents.BLOCK_CLUSTER_SHAKE.get(), 2f, (this.f_19796_.m_188501_() - this.f_19796_.m_188501_()) * 0.2f + 1f);
                                            }
                                            cluster.setCreatedFromTractorBeam(true);
                                            cluster.setHeadCreatedFrom(head);
                                            cluster.setTractorBeamDistanceThreshold(this.f_19796_.m_188500_() * 5.0);
                                            this.trackedEntities.trackEntityToConsume(cluster);
                                            cluster.setRotationDelta(new Vec2((float)(this.f_19796_.m_188503_(120) - 60) * 0.05f / ((float)radius * 3f), (float)(this.f_19796_.m_188503_(120) - 60) * 0.05f / ((float)radius * 3f)));
                                            cluster.m_20242_(true);
                                            cluster.setPhysics(false);
                                            this.m_9236_().m_7967_(cluster);
                                            break;
                                        }
                                    }
                                }
                            }
                            if (!(((Boolean)WitherStormModConfig.SERVER.onlyTryPickingUpTractorTagged.get()).booleanValue() && !state.m_204336_(WitherStormModBlockTags.TRACTOR_BEAM_DISTRACTION_BLOCKS))) {
                                double radius = 1.0;
                                if (this.getPhase() == 4) {
                                    radius = Math.max(1.0, Math.min(1.5, 1.0 + 0.125 * this.f_19796_.m_188583_()));
                                } else {
                                    if (this.getPhase() == 5) {
                                        radius = Math.max(1.0, Math.min(3.0, 1.0 + 0.5 * this.f_19796_.m_188583_()));
                                    } else {
                                        if (this.getPhase() == 6) {
                                            radius = Math.max(1.0, Math.min(4.5, 1.0 + 0.75 * this.f_19796_.m_188583_()));
                                        } else {
                                            if (this.getPhase() == 7) {
                                                radius = Math.max(1.0, Math.min(8.0, 1.5 + 1.25 * this.f_19796_.m_188583_()));
                                            }
                                        }
                                    }
                                }
                                BlockClusterEntity cluster = (BlockClusterEntity)((EntityType)WitherStormModEntityTypes.BLOCK_CLUSTER.get()).m_20615_(this.m_9236_());
                                if (!($assertionsDisabled) && (!(cluster != null))) {
                                    throw new AssertionError();
                                }
                                cluster.populateWithRadius(pos, (float)radius, WitherStormEntity::lambda$createClusterFromLook$19);
                                cluster.setTime(time);
                                if (this.f_19796_.m_188503_(3) == 0) {
                                    cluster.m_5496_((SoundEvent)WitherStormModSoundEvents.BLOCK_CLUSTER_SHAKE.get(), 2f, (this.f_19796_.m_188501_() - this.f_19796_.m_188501_()) * 0.2f + 1f);
                                }
                                cluster.setCreatedFromTractorBeam(true);
                                cluster.setHeadCreatedFrom(head);
                                cluster.setTractorBeamDistanceThreshold(this.f_19796_.m_188500_() * 5.0);
                                this.trackedEntities.trackEntityToConsume(cluster);
                                cluster.setRotationDelta(new Vec2((float)(this.f_19796_.m_188503_(120) - 60) * 0.05f / ((float)radius * 3f), (float)(this.f_19796_.m_188503_(120) - 60) * 0.05f / ((float)radius * 3f)));
                                cluster.m_20242_(true);
                                cluster.setPhysics(false);
                                this.m_9236_().m_7967_(cluster);
                                break;
                            }
                        }
                    }
                    i++;
                }
            }
        }
    }

    private void setPlayerDeltaMovement(ServerPlayer player, Vec3 motion) {
        PlayerMotionMessage message = new PlayerMotionMessage(motion);
        WitherStormModPacketHandlers.MAIN.send(PacketDistributor.PLAYER.with(WitherStormEntity::lambda$setPlayerDeltaMovement$20 /* captured: player */), message);
    }

    @NotNull
    public @NotNull AABB m_6921_() {
        return this.m_20191_().m_82400_(50.0);
    }

    @NotNull
    public @NotNull EntityDimensions m_6972_(@NotNull Pose pose) {
        EntityDimensions size = this.getUnmodifiedDimensions(pose);
        if (((Boolean)WitherStormModConfig.SERVER.squashHitbox.get()).booleanValue() && this.getPhase() > 3) {
            size = EntityDimensions.m_20395_(size.f_20377_, 1f);
        }
        if (this.getPlayDeadManager().getState() == PlayDeadManager.State.PLAYING_DEAD) {
            size = EntityDimensions.m_20395_(size.f_20377_, 0.1f);
        }
        return size;
    }

    public EntityDimensions getUnmodifiedDimensions(Pose pos) {
        EntityDimensions size = STARTING_SIZE;
        if (this.getPhase() == 4) {
            size = DESTROYER_SIZE;
        } else {
            if (this.getPhase() == 5) {
                size = EVOLVED_DESTROYER_SIZE;
            } else {
                if (this.getPhase() == 6) {
                    size = DEVOURER_SIZE;
                } else {
                    if (this.getPhase() == 7) {
                        size = EVOLVED_DEVOURER_SIZE;
                    }
                }
            }
        }
        return size;
    }

    public float getUnmodifiedHeight() {
        return this.getUnmodifiedDimensions(this.m_20089_()).f_20378_;
    }

    public float getUnmodifiedWidth() {
        return this.getUnmodifiedDimensions(this.m_20089_()).f_20377_;
    }

    public float getUnmodifiedSize() {
        float width = this.getUnmodifiedWidth();
        float height = this.getUnmodifiedHeight();
        return (width + height + width) / 3f;
    }

    protected float m_6431_(@NotNull Pose pose, @NotNull EntityDimensions size) {
        if (this.getPhase() > 3) {
            return 17.5f;
        }
        return super.m_6431_(pose, size);
    }

    public void m_6075_() {
        this.headManager.baseTick();
        super.m_6075_();
        this.xBodyRotO = this.xBodyRot;
        this.shineAlphaO = this.shineAlpha;
    }

    public void m_8119_() {
        super.m_8119_();
        if (!this.m_9236_().f_46443_ && this.evolutionProfiler.isProfiling()) {
            this.evolutionProfiler.tick(this);
        }
        this.tentacleTickCountO = this.tentacleTickCount;
        if (!this.isDeadOrPlayingDead()) {
            this.tentacleTickCount = this.tentacleTickCount + (int)(1f + this.f_267362_.m_267731_());
        }
        this.lastConsumedEntities = this.getConsumedEntities();
        if (!this.m_9236_().f_46443_) {
            this.trackedEntities.tick((ServerLevel)this.m_9236_());
            this.ignoredTargets.tick();
            this.bowelsInstance.ifPresent(BowelsInstanceManager::tick);
            Vec3 absorptionPoint = this.m_20191_().m_82399_();
            List<Entity> currentTracked = (List<Entity>)(List)this.trackedEntities.getCurrentTrackedEntities();
            List<Entity> toAdd = (List<Entity>)(List)Lists.newArrayList();
            AABB absorptionBox = this.m_20191_();
            if (this.getPhase() > 3) {
                absorptionBox = this.m_20191_().m_82406_((double)this.getUnmodifiedWidth() / 1.5);
            }
            Iterator var5 = currentTracked.iterator();
            while (true) {
                if (!var5.hasNext()) break;
                Entity entity = (Entity)var5.next();
                if (entity.m_6084_()) {
                    this.doEntityPulling(entity, absorptionPoint, absorptionBox);
                    if (entity instanceof BlockClusterEntity) {
                        BlockClusterEntity cluster = (BlockClusterEntity)entity;
                        if (WorldUtil.isLoaded((ServerLevel)this.m_9236_(), (BlockPos)cluster.m_20183_())) {
                            if (cluster.getShakeTime() <= 0) {
                                if (cluster.shouldCrumble()) {
                                    if (this.f_19797_ % 20 == 0) {
                                        if (this.f_19796_.m_188503_(3) == 0) {
                                            this.splitCluster(cluster, toAdd);
                                        }
                                    }
                                }
                            }
                        }
                    }
                    continue;
                }
                this.trackedEntities.stopTrackingEntity(entity);
            }
            var5 = toAdd.iterator();
            while (true) {
                if (!var5.hasNext()) break;
                Entity entity = (Entity)var5.next();
                this.trackedEntities.trackEntityToConsume(entity);
            }
            if (this.getPhase() > 5) {
                this.findSegments();
                this.createSegments();
                this.addSegments();
            }
            if (this.getPhase() < 6) {
                this.removeSegments();
            } else {
                this.readdSegments();
            }
            this.bossEvent.ifPresent(this::lambda$tick$21);
        }
        int phase = this.getPhase();
        float prevConsumption = (float)this.getConsumptionAmountForPhase(phase - 1);
        float consumptionForPhase = (float)this.getConsumptionAmountForPhase(phase);
        float consumption = (float)this.getConsumedEntities();
        this.phaseProgress = Mth.m_14036_((consumption - prevConsumption) / (consumptionForPhase - prevConsumption), 0f, 1f);
        if (this.m_9236_().m_5776_()) {
            Iterator var5 = ((List<DebrisCluster>)(List)this.getDebrisClusters()).iterator();
            while (true) {
                if (!var5.hasNext()) break;
                DebrisCluster cluster = (DebrisCluster)var5.next();
                if (cluster.isDisabled()) {
                    continue;
                }
                cluster.tick();
            }
            if (this.shouldShine()) {
                if (phase > 0) {
                    float factor = (float)phase - this.phaseProgress;
                    this.shineScale = this.getUnmodifiedHeight() * (10f / factor);
                } else {
                    this.shineScale = this.getUnmodifiedHeight();
                }
            }
        }
        this.checkConsumptionAmount();
        if (this.partsEnabled) {
            Section[] sections = this.getSections();
            Section[] var6 = sections;
            int var7 = var6.length;
            int var8 = 0;
            while (var8 < var7) {
                Section section = var6[var8];
                if (!section.isActive()) {
                    var8++;
                    continue;
                }
                section.tick();
                var8++;
            }
        }
        if (!this.m_9236_().f_46443_ && this.shouldPlaySoundLoops()) {
            StormSoundPositionMessage message = new StormSoundPositionMessage(this.m_19879_(), this.m_20185_(), this.m_20188_(), this.m_20189_(), (byte)this.getPhase());
            WitherStormModPacketHandlers.MAIN.send(PacketDistributor.DIMENSION.with(this::lambda$tick$22), message);
        }
        this.headManager.tick();
        this.onGroundAnimationO = this.onGroundAnimation;
        if (this.m_20096_() && this.isDeadOrPlayingDead()) {
            this.onGroundAnimation = this.onGroundAnimation + (1f + this.f_19796_.m_188501_() * 2f);
            if (this.onGroundAnimation > 300f) {
                this.onGroundAnimation = 300f;
            }
        } else {
            this.onGroundAnimation = this.onGroundAnimation - (1f + this.f_19796_.m_188501_() * 2f);
            if (this.onGroundAnimation < 0f) {
                this.onGroundAnimation = 0f;
            }
        }
        if (this.flickerTime > 0) {
            this.flickerTime = this.flickerTime - 1;
            this.shouldFlicker = Mth.m_14089_((float)(this.flickerTime + this.f_19796_.m_188503_(20))) * Mth.m_14031_((float)(this.flickerTime + 30 + this.f_19796_.m_188503_(20))) < -0.5f;
            if (this.flickerTime == 0) {
                this.shouldFlicker = false;
            }
        }
        if (this.m_9236_().f_46443_) {
            if (((Boolean)WitherStormModConfig.CLIENT.tractorBeamParticles.get()).booleanValue()) {
                if (!this.isOnDistantRenderer()) {
                    int i = 0;
                    while (true) {
                        if (i >= this.getTotalHeads()) break;
                        if (!this.tractorBeamActive(i)) {
                            i++;
                            continue;
                        }
                        if (this.isDeadOrPlayingDead()) {
                            i++;
                            continue;
                        }
                        if (this.getXBodyRot() != 0f) {
                            i++;
                            continue;
                        }
                        Vec3 headPos = this.getHeadPos(i);
                        float x = this.getHeadXRot(i);
                        float y = this.getHeadYRot(i);
                        int amount = 0;
                        while (amount < 5) {
                            Vec3 lookVec = this.getViewVector(x, y, this.f_19796_.m_188501_() * 200f);
                            Vec3 pos = headPos.m_82549_(lookVec).m_82520_(0.0, 5.5, 0.0);
                            double distanceFromHead = Math.sqrt(pos.m_82557_(headPos));
                            double distanceAllowed = distanceFromHead * 2.0 * 0.02;
                            double randX = this.f_19796_.m_188583_() * distanceAllowed;
                            double randY = this.f_19796_.m_188583_() * distanceAllowed;
                            double randZ = this.f_19796_.m_188583_() * distanceAllowed;
                            pos = pos.m_82520_(randX, randY, randZ);
                            Pair<Boolean, Integer> result = (Pair<Boolean, Integer>)(Pair)TractorBeamHelper.isInsideTractorBeam(pos, this, 4.0);
                            if (!((Boolean)result.getFirst()).booleanValue()) {
                                amount++;
                                continue;
                            }
                            Vec3 delta = pos.m_82546_(headPos).m_82541_().m_82490_(-0.8);
                            if (WitherStormMod.isAprilFools() && ((Boolean)WitherStormModConfig.CLIENT.aprilFools.get()).booleanValue()) {
                                this.m_9236_().m_6493_(ParticleTypes.f_123750_, true, pos.f_82479_, pos.f_82480_, pos.f_82481_, delta.f_82479_, delta.f_82480_, delta.f_82481_);
                            } else {
                                this.m_9236_().m_6493_(new TractorBeamParticleOptions(this.m_19879_(), ((Integer)result.getSecond()).intValue()), true, pos.f_82479_, pos.f_82480_, pos.f_82481_, delta.f_82479_, delta.f_82480_, delta.f_82481_);
                            }
                            amount++;
                        }
                        if (this.getPhase() < 4) {
                            i++;
                            continue;
                        }
                        float spread = 8f;
                        int p = 0;
                        while (p < 10) {
                            double cutoff = this.getTractorBeamCutoffDistance(i);
                            Vec3 end = headPos.m_82549_(this.getViewVector(x + this.f_19796_.m_188501_() * spread - spread / 2f, y + this.f_19796_.m_188501_() * spread - spread / 2f, (float)(cutoff == -1.0 ? 200.0 : cutoff + 30.0))).m_82520_(0.0, 5.5, 0.0);
                            BlockHitResult blockHitResult = this.m_9236_().m_45547_(new ClipContext(headPos, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, null));
                            BlockPos hitPos = blockHitResult.m_82425_();
                            if (!WorldUtil.isBlockExposed((Level)this.m_9236_(), hitPos)) {
                                p++;
                                continue;
                            }
                            BlockState hitState = this.m_9236_().m_8055_(hitPos);
                            Vec3 delta = Vec3.m_82512_(hitPos).m_82546_(headPos).m_82541_();
                            this.m_9236_().m_6493_((ParticleOptions)new BlockParticleOption(ParticleTypes.f_123794_, hitState).setPos(hitPos), true, (double)hitPos.m_123341_() + 0.5, (double)hitPos.m_123342_() + 1.0, (double)hitPos.m_123343_(), -delta.f_82479_, -delta.f_82480_, -delta.f_82481_);
                            p++;
                        }
                        i++;
                    }
                }
            }
        }
    }

    protected <T extends Entity> void doEntityPulling(T entity, Vec3 absorptionPoint, AABB absorptionBox) {
        WitherStormPullBehavior<T> behavior = null;
        if (WitherStormWorldInteractions.getInstance().hasPullBehavior((EntityType)entity.m_6095_())) {
            behavior = (WitherStormPullBehavior<T>)(WitherStormPullBehavior)WitherStormWorldInteractions.getInstance().getPullBehavior(entity.m_6095_());
        }
        if (behavior == null || behavior.canPullIn(entity, this)) {
            block252: {
                double speed = 0.5;
                if (behavior != null) {
                    speed = behavior.getSpeed(entity, this, absorptionPoint);
                }
                Vec3 delta = absorptionPoint.m_82546_(entity.m_20182_());
                double distanceToStorm = delta.m_82553_();
                Vec3 defaultVelocity = delta.m_82541_().m_82542_(speed, speed, speed);
                if (distanceToStorm >= 320.0 || !WorldUtil.isLoaded((ServerLevel)this.m_9236_(), (BlockPos)entity.m_20183_())) {
                    entity.m_6021_(absorptionPoint.f_82479_, absorptionPoint.f_82480_, absorptionPoint.f_82481_);
                }
                if (behavior != null) {
                    entity.m_20256_((Vec3)behavior.pullEntity(entity, this, absorptionPoint, defaultVelocity, speed));
                } else {
                    entity.m_20256_(defaultVelocity);
                }
                if (!(entity instanceof ItemEntity)) {
                    if (behavior == null) break block252;
                    if (!behavior.doClientsideVelocityUpdates(entity, this)) break block252;
                }
                ServerLevel world = (ServerLevel)this.m_9236_();
                Iterator var12 = world.m_6907_().iterator();
                while (true) {
                    if (!var12.hasNext()) break;
                    ServerPlayer player = (ServerPlayer)var12.next();
                    player.f_8906_.m_9829_(new ClientboundSetEntityMotionPacket(entity));
                    continue;
                }
            }
            if (absorptionBox.m_82390_((Vec3)entity.m_20182_())) {
                this.trackedEntities.stopTrackingEntity(entity);
                if (entity instanceof BlockClusterEntity) {
                    BlockClusterEntity cluster = (BlockClusterEntity)entity;
                    if (!cluster.shouldntCountToConsumedEntities()) {
                        this.consumeEntity(cluster, cluster.getSize());
                    }
                }
                if (entity instanceof ItemEntity) {
                    ItemEntity itemEntity = (ItemEntity)entity;
                    this.consumeEntity(itemEntity, itemEntity.m_32055_().m_41613_());
                }
                if (!(entity instanceof BlockClusterEntity) && !(entity instanceof ItemEntity)) {
                    this.consumeEntity(entity, 1);
                }
                if (entity instanceof LivingEntity) {
                    LivingEntity living = (LivingEntity)entity;
                    if (living instanceof TamableAnimal) {
                        TamableAnimal tamable = (TamableAnimal)living;
                        if (tamable.m_21805_() != null) {
                            this.storePet(tamable);
                        }
                    }
                    living.m_6469_((DamageSource)WitherStormModDamageTypes.witherStormAttackMob(this), 3.4028235e38f);
                } else {
                    entity.m_146870_();
                }
            }
        }
    }

    public Optional<UltimateTargetManager> getUltimateTargetManager() {
        return (Optional<UltimateTargetManager>)(Optional)this.targetManager;
    }

    public void checkConsumptionAmount() {
        if (!this.isDeadOrPlayingDead() && this.getConsumedEntities() > this.getConsumptionAmountForPhase(this.getPhase()) && this.getConsumedEntities() != this.lastConsumedEntities) {
            this.evolve(false);
        }
    }

    public boolean evolve(boolean force) {
        int nextPhase = this.getPhase() + 1;
        if (!(!this.canEvolve(force)) && (!(MinecraftForge.EVENT_BUS.post(new WitherStormEvolveEvent(this, nextPhase))))) {
            this.evolveToPhase(nextPhase);
            return true;
        }
        return false;
    }

    public void evolveToPhase(int phase) {
        this.setPhase(phase);
        if (this.evolutionProfiler.isProfiling()) {
            this.evolutionProfiler.onEvolve(this);
        }
        this.targetManager.ifPresent(this::lambda$evolveToPhase$23);
        if (this.shouldPlayGlobalSounds && this.getPhase() == 4) {
            this.playSoundToEveryone((SoundEvent)WitherStormModSoundEvents.WITHER_STORM_EVOLVES.get(), 1f, 1f);
        }
    }

    public void m_6210_() {
        double x = this.m_20185_();
        double y = this.m_20186_();
        double z = this.m_20189_();
        super.m_6210_();
        this.m_6034_(x, y, z);
    }

    public void playSoundToEveryone(SoundEvent event, float volume, float pitch) {
        GlobalSoundMessage message = new GlobalSoundMessage(event, volume, pitch);
        if (((Boolean)WitherStormModConfig.SERVER.shouldPlayGlobalSoundsCrossDimensionally.get()).booleanValue()) {
            WitherStormModPacketHandlers.MAIN.send((PacketDistributor.PacketTarget)PacketDistributor.ALL.noArg(), message);
        } else {
            WitherStormModPacketHandlers.MAIN.send(PacketDistributor.DIMENSION.with(this::lambda$playSoundToEveryone$24), message);
        }
    }

    public void onRemovedFromWorld() {
        super.onRemovedFromWorld();
        if (!this.m_9236_().f_46443_) {
            WitherStormSyncHelper.removeWitherStorm(this);
        }
        if (!this.m_6084_()) {
            this.getPlayDeadManager().removePodium();
            this.trackedEntities.destroyAllClusters();
            this.trackedEntities.clearAndMakeAllFall();
        }
    }

    public void m_6667_(@NotNull DamageSource source) {
        super.m_6667_(source);
        if (!this.m_9236_().f_46443_) {
            this.spawnConsumedPets((Vec3)Vec3.m_82539_(this.m_9236_().m_5452_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.m_20183_())));
            if (this.getPhase() > 3) {
                if (this.shouldPlaySoundLoop) {
                    this.m_9236_().m_6263_(null, this.m_20185_(), this.m_20186_(), this.m_20189_(), (SoundEvent)WitherStormModSoundEvents.WITHER_STORM_DEATH.get(), SoundSource.HOSTILE, 20f, 1f);
                    RemoveSoundLoopMessage message = new RemoveSoundLoopMessage(this);
                    WitherStormModPacketHandlers.MAIN.send(PacketDistributor.DIMENSION.with(this::lambda$die$25), message);
                }
                Iterator var2 = this.headManager.getHeads().iterator();
                while (true) {
                    if (!var2.hasNext()) break;
                    WitherStormHead head = (WitherStormHead)var2.next();
                    head.doRoar(false);
                }
                this.trackedEntities.clearAndMakeAllFall();
            }
            List<LivingEntity> entities = (List<LivingEntity>)(List)this.m_9236_().m_45976_(LivingEntity.class, this.getSearchBox());
            Iterator var3 = entities.iterator();
            while (true) {
                if (!var3.hasNext()) break;
                LivingEntity living = (LivingEntity)var3.next();
                living.getCapability(WitherStormModCapabilities.WITHER_SICKNESS_TRACKER).ifPresent(WitherSicknessTracker::cure);
                if (!(living instanceof WitherSickened)) {
                    continue;
                }
                WitherSickened sickened = (WitherSickened)living;
                sickened.cure((ServerLevel)this.m_9236_());
            }
            ((Optional<SegmentsManager>)(Optional)this.getSegmentsManager()).ifPresent(SegmentsManager::killSegments);
        }
    }

    public void performRangedAttack(int head, LivingEntity entity) {
        this.performRangedAttack(head, entity.m_20185_(), entity.m_20186_() + (double)entity.m_20192_() * 0.5, entity.m_20189_(), head == 0 && this.f_19796_.m_188501_() < 0.001f);
    }

    public void performRangedAttack(int head, double x, double y, double z, boolean dangerous) {
        if (!this.m_20067_()) {
            this.m_9236_().m_5898_(null, 1024, (BlockPos)this.m_20183_(), 0);
        }
        Vec3 pos = this.getHeadPos(head);
        double d3 = x - pos.f_82479_;
        double d4 = y - pos.f_82480_;
        double d5 = z - pos.f_82481_;
        WitherSkull witherskullentity = new WitherSkull(this.m_9236_(), this, d3, d4, d5);
        witherskullentity.m_5602_(this);
        if (dangerous) {
            witherskullentity.m_37629_(true);
        }
        witherskullentity.m_20343_(pos.f_82479_, pos.f_82480_, pos.f_82481_);
        this.m_9236_().m_7967_(witherskullentity);
    }

    public void spawnFlamingWitherSkull(int head, double x, double y, double z) {
        this.playSound((SoundEvent)WitherStormModSoundEvents.WITHER_STORM_SHOOT.get(), head, Math.max(5f, this.m_6121_() - 5f), 1f);
        Vec3 pos = this.getHeadPos(head);
        double speed = ((Double)WitherStormModConfig.SERVER.flamingSkullSpeedModifier.get()).doubleValue();
        double d3 = (x - pos.f_82479_) * speed;
        double d4 = (y - pos.f_82480_) * speed;
        double d5 = (z - pos.f_82481_) * speed;
        FlamingWitherSkullEntity skull = new FlamingWitherSkullEntity(this.m_9236_(), this, d3, d4, d5);
        skull.m_5602_(this);
        skull.m_20343_(pos.f_82479_, pos.f_82480_, pos.f_82481_);
        this.m_9236_().m_7967_(skull);
    }

    public void spawnBlueFlamingWitherSkull(int head, double x, double y, double z) {
        this.playSound((SoundEvent)WitherStormModSoundEvents.WITHER_STORM_SHOOT.get(), head, Math.max(5f, this.m_6121_() - 5f), 1f);
        Vec3 pos = this.getHeadPos(head);
        double speed = ((Double)WitherStormModConfig.SERVER.flamingSkullSpeedModifier.get()).doubleValue();
        double d3 = (x - pos.f_82479_) * speed;
        double d4 = (y - pos.f_82480_) * speed;
        double d5 = (z - pos.f_82481_) * speed;
        BlueFlamingWitherSkullEntity skull = new BlueFlamingWitherSkullEntity(this.m_9236_(), this, d3, d4, d5);
        skull.m_5602_(this);
        skull.m_20343_(pos.f_82479_, pos.f_82480_, pos.f_82481_);
        this.m_9236_().m_7967_(skull);
    }

    public double getDesiredSegmentX(int segment) {
        if (segment <= 0) {
            return this.m_20185_();
        }
        double staticX = SEGMENT_DESIRED_X[segment - 1];
        double staticZ = SEGMENT_DESIRED_Z[segment - 1];
        if (this.isPlayingDead()) {
            staticX = 45.0;
            staticZ = 0.0;
        }
        float f = (this.f_20883_ + (float)(180 * (segment - 1))) * 0.017453292f;
        float offset = (float)Mth.m_14136_(staticZ, staticX);
        float f1 = Mth.m_14089_(f + offset);
        return this.m_20185_() + (double)f1 * Math.sqrt(staticX * staticX + staticZ * staticZ);
    }

    public double getDesiredSegmentY(int ignoredSegment) {
        double pos = this.m_20188_();
        if (this.isPlayingDead()) {
            pos = this.m_20191_().m_82399_().m_7098_() + 10.0;
        }
        return pos;
    }

    public double getDesiredSegmentZ(int segment) {
        if (segment <= 0) {
            return this.m_20189_();
        }
        double staticX = SEGMENT_DESIRED_X[segment - 1];
        double staticZ = SEGMENT_DESIRED_Z[segment - 1];
        if (this.isPlayingDead()) {
            staticX = 45.0;
            staticZ = 0.0;
        }
        float f = (this.f_20883_ + (float)(180 * (segment - 1))) * 0.017453292f;
        float offset = (float)Mth.m_14136_(staticZ, staticX);
        float f1 = Mth.m_14031_(f + offset);
        return this.m_20189_() + (double)f1 * Math.sqrt(staticX * staticX + staticZ * staticZ);
    }

    public void m_5997_(double deltaX, double deltaY, double deltaZ) {
    }

    public void m_147240_(double strength, double x, double z) {
    }

    public Vec3 getHeadPos(int head) {
        return this.headManager.getHead(head).getHeadPos();
    }

    public void m_7380_(@NotNull CompoundTag compound) {
        CompoundTag headsTag = new CompoundTag();
        Iterator var3 = this.headManager.getHeads().iterator();
        while (true) {
            if (!var3.hasNext()) break;
            WitherStormHead head = (WitherStormHead)var3.next();
            headsTag.m_128365_(String.valueOf(head.getIndex()), head.save());
        }
        compound.m_128365_("Heads", headsTag);
        CompoundTag playDeadManagerNBT = new CompoundTag();
        PlayDeadManager playDeadManager = this.getPlayDeadManager();
        playDeadManagerNBT.m_128379_("PodiumPlaced", playDeadManager.isPodiumPlaced());
        if (playDeadManager.getPodiumPos() != null) {
            playDeadManagerNBT.m_128365_("PodiumPos", NbtUtils.m_129224_(playDeadManager.getPodiumPos()));
        }
        playDeadManagerNBT.m_128405_("StateTicks", playDeadManager.getTicks());
        playDeadManagerNBT.m_128405_("State", playDeadManager.getState().ordinal());
        playDeadManagerNBT.m_128405_("RevivalTime", playDeadManager.getTicksSinceRevival());
        playDeadManagerNBT.m_128379_("RecentlyRevived", playDeadManager.hasRecentlyBeenRevived());
        playDeadManagerNBT.m_128405_("CommandBlockMissingTicks", playDeadManager.getTicksSinceCommandBlockMissing());
        compound.m_128365_("PlayDeadManager", playDeadManagerNBT);
        compound.m_128405_("Phase", this.getPhase());
        super.m_7380_(compound);
        compound.m_128405_("Invul", this.getInvulnerableTicks());
        compound.m_128405_("StartingInvul", this.getStartingInvulnerableTicks());
        compound.m_128405_("ConsumedEntities", this.getConsumedEntities());
        compound.m_128379_("OtherHeadsDisabled", this.areOtherHeadsDisabled());
        this.targetManager.ifPresent(WitherStormEntity::lambda$addAdditionalSaveData$26 /* captured: compound */);
        compound.m_128350_("YBodyRot", this.f_20883_);
        compound.m_128350_("XBodyRot", this.xBodyRot);
        compound.m_128379_("Mirrored", this.isMirrored());
        this.summoningManager.ifPresent(WitherStormEntity::lambda$addAdditionalSaveData$27 /* captured: compound */);
        compound.m_128379_("ShouldShowHole", ((Boolean)this.f_19804_.m_135370_(SHOULD_SHOW_HOLE)).booleanValue());
        compound.m_128379_("Resummoned", this.resummoned);
        CompoundTag tag = new CompoundTag();
        this.evolutionProfiler.save(tag);
        compound.m_128365_("EvolutionProfiler", tag);
        ListTag consumedPets = new ListTag();
        Iterator var7 = this.consumedPets.entrySet().iterator();
        while (true) {
            if (!var7.hasNext()) break;
            Map.Entry<UUID, CompoundTag> entry = (Map.Entry<UUID, CompoundTag>)(Map.Entry)(Map.Entry)var7.next();
            UUID id = (UUID)entry.getKey();
            CompoundTag entity = (CompoundTag)entry.getValue();
            CompoundTag entityTag = new CompoundTag();
            entityTag.m_128362_("id", id);
            entityTag.m_128365_("Entity", entity);
            consumedPets.add(entityTag);
        }
        compound.m_128365_("ConsumedPets", consumedPets);
        compound.m_128365_("TrackedEntities", this.getTrackedEntities().save());
        compound.m_128365_("IgnoredTargets", this.getIgnoredTargets().save());
        ListTag playingJukeboxes = new ListTag();
        Iterator var8 = this.playingJukeboxes.iterator();
        while (true) {
            if (!var8.hasNext()) break;
            BlockPos pos = (BlockPos)var8.next();
            CompoundTag entry = new CompoundTag();
            entry.m_128365_("Pos", NbtUtils.m_129224_(pos));
            playingJukeboxes.add(entry);
        }
        compound.m_128365_("PlayingJukeboxes", playingJukeboxes);
        compound.m_128379_("IsConsumptionLocked", this.isLocked);
    }

    public void m_7378_(CompoundTag compound) {
        CompoundTag headsTag = compound.m_128469_("Heads");
        Iterator var3 = this.headManager.getHeads().iterator();
        while (true) {
            if (!var3.hasNext()) break;
            WitherStormHead head = (WitherStormHead)var3.next();
            head.read((CompoundTag)headsTag.m_128469_(String.valueOf(head.getIndex())));
        }
        CompoundTag playDeadManagerNBT = compound.m_128469_("PlayDeadManager");
        PlayDeadManager playDeadManager = this.getPlayDeadManager();
        playDeadManager.setPodiumPlaced(playDeadManagerNBT.m_128471_("PodiumPlaced"));
        if (playDeadManagerNBT.m_128441_("PodiumPos")) {
            playDeadManager.setPodiumPos((BlockPos)NbtUtils.m_129239_(playDeadManagerNBT.m_128469_("PodiumPos")));
        }
        playDeadManager.setTickAmountAndO(playDeadManagerNBT.m_128451_("StateTicks"));
        int state = playDeadManagerNBT.m_128451_("State");
        if (state >= 0 && state < PlayDeadManager.State.values().length) {
            playDeadManager.setState(PlayDeadManager.State.values()[state]);
        }
        playDeadManager.setTicksSinceRevival(playDeadManagerNBT.m_128451_("RevivalTime"));
        playDeadManager.setRecentlyRevived(playDeadManagerNBT.m_128471_("RecentlyRevived"));
        playDeadManager.setTicksSinceCommandBlockMissing(playDeadManagerNBT.m_128451_("CommandBlockMissingTicks"));
        if (compound.m_128441_("ConsumedEntities")) {
            this.setPhase(compound.m_128451_("Phase"), compound.m_128451_("ConsumedEntities"));
        } else {
            this.setPhase(compound.m_128451_("Phase"));
        }
        super.m_7378_(compound);
        this.setInvulnerableTicks(compound.m_128451_("Invul"));
        this.setStartingInvulnerableTicks(compound.m_128451_("StartingInvul"));
        if (this.m_8077_()) {
            this.bossEvent.ifPresent(this::lambda$readAdditionalSaveData$28);
        }
        this.setOtherHeadsDisabled(compound.m_128471_("OtherHeadsDisabled"));
        this.targetManager.ifPresent(WitherStormEntity::lambda$readAdditionalSaveData$29 /* captured: compound */);
        this.m_5618_(compound.m_128457_("YBodyRot"));
        this.setXBodyRot(compound.m_128457_("XBodyRot"));
        this.setMirrored(compound.m_128471_("Mirrored"));
        ((Optional<ServerBossEvent>)(Optional)this.getBossInfo()).ifPresent(this::lambda$readAdditionalSaveData$30);
        this.summoningManager.ifPresent(WitherStormEntity::lambda$readAdditionalSaveData$31 /* captured: compound */);
        this.f_19804_.m_135381_(SHOULD_SHOW_HOLE, Boolean.valueOf(compound.m_128471_("ShouldShowHole")));
        this.resummoned = compound.m_128471_("Resummoned");
        CompoundTag tag = compound.m_128469_("EvolutionProfiler");
        this.evolutionProfiler.read(tag);
        this.consumedPets.clear();
        ListTag consumedPets = compound.m_128437_("ConsumedPets", 10);
        int i = 0;
        while (true) {
            if (i >= consumedPets.size()) break;
            CompoundTag entityTag = consumedPets.m_128728_(i);
            this.consumedPets.put(entityTag.m_128342_("id"), entityTag.m_128469_("Entity"));
            i++;
        }
        this.getTrackedEntities().read((CompoundTag)compound.m_128469_("TrackedEntities"));
        this.getIgnoredTargets().read((CompoundTag)compound.m_128469_("IgnoredEntities"));
        this.playingJukeboxes.clear();
        ListTag playingJukeboxes = compound.m_128437_("PlayingJukeboxes", 10);
        int i = 0;
        while (true) {
            if (i >= playingJukeboxes.size()) break;
            CompoundTag entry = playingJukeboxes.m_128728_(i);
            this.playingJukeboxes.add(NbtUtils.m_129239_(entry.m_128469_("Pos")));
            i++;
        }
        this.isLocked = compound.m_128471_("IsConsumptionLocked");
    }

    public void m_6593_(Component component) {
        super.m_6593_(component);
        this.bossEvent.ifPresent(this::lambda$setCustomName$32);
    }

    public void setInvulnerableTicks(int ticks) {
        this.f_19804_.m_135381_(INVULNERABLE, Integer.valueOf(ticks));
    }

    public int phaseRadiusMultiplier(int phase) {
        switch (phase) {
            case 0:
                double multiplier = 1.0;
                break;
            case 1:
            case 2:
                multiplier = 1.25;
                break;
            case 3:
                multiplier = 1.5;
                break;
            case 4:
                multiplier = 1.75;
                break;
            case 5:
                multiplier = 2.0;
                break;
            case 6:
                multiplier = 2.25;
                break;
            case 7:
                multiplier = 2.5;
                break;
            default:
                throw new IllegalStateException("Unexpected Wither Storm Phase value: " + phase);
        }
        return (int)multiplier;
    }

    public int phaseRadiusMultiplierNature(int phase) {
        switch (phase) {
            case 0:
                double multiplier = 1.0;
                break;
            case 1:
            case 2:
                multiplier = 1.125;
                break;
            case 3:
                multiplier = 1.25;
                break;
            case 4:
                multiplier = 1.5;
                break;
            case 5:
            case 6:
                multiplier = 1.75;
                break;
            case 7:
                multiplier = 2.25;
                break;
            default:
                throw new IllegalStateException("Erm... Unexpected Wither Storm Phase value: " + phase);
        }
        return (int)multiplier;
    }

    public int getInvulnerableTicks() {
        return ((Integer)this.f_19804_.m_135370_(INVULNERABLE)).intValue();
    }

    public void setStartingInvulnerableTicks(int ticks) {
        this.f_19804_.m_135381_(STARTING_INVULNERABLE, Integer.valueOf(ticks));
    }

    public int getStartingInvulnerableTicks() {
        return ((Integer)this.f_19804_.m_135370_(STARTING_INVULNERABLE)).intValue();
    }

    public int getPhase() {
        return ((Integer)this.f_19804_.m_135370_(PHASE)).intValue();
    }

    public int getConsumptionAmountForPhase(int phase) {
        switch (phase) {
            case 0:
                int consumptionAmount = 100;
                break;
            case 1:
                consumptionAmount = 400;
                break;
            case 2:
                consumptionAmount = 1200;
                break;
            case 3:
                consumptionAmount = 18800;
                break;
            case 4:
                consumptionAmount = 195000;
                break;
            case 5:
                consumptionAmount = 351400;
                break;
            case 6:
                consumptionAmount = 580800;
                break;
            case 7:
                consumptionAmount = 2125000;
                break;
            default:
                consumptionAmount = 0;
                break;
        }
        return this.adjustAmountForEvolutionSpeed(consumptionAmount);
    }

    public int adjustAmountForEvolutionSpeed(int consumptionAmount) {
        return (int)((double)consumptionAmount * this.getEvolutionSpeedModifier());
    }

    public double getEvolutionSpeedModifier() {
        double modifier = this.attributeOrConfigValue((Attribute)WitherStormModAttributes.EVOLUTION_SPEED.get(), (ForgeConfigSpec.ConfigValue<Double>)(ForgeConfigSpec.ConfigValue)WitherStormModConfig.SERVER.evolutionAttributeModifier);
        WitherStormModifyEvolutionSpeedEvent event = new WitherStormModifyEvolutionSpeedEvent(this, modifier);
        MinecraftForge.EVENT_BUS.post(event);
        return event.getOriginalEvolutionSpeedModifier();
    }

    public boolean setPhase(int phase) {
        return this.setPhase(phase, this.getConsumptionAmountForPhase(phase - 1));
    }

    public boolean setPhase(int phase, int consumedEntities) {
        if (phase >= 0) {
            if (phase <= 7) {
                MinecraftForge.EVENT_BUS.post(new WitherStormChangePhaseEvent(this, phase));
                this.f_19804_.m_135381_(PHASE, Integer.valueOf(phase));
                this.clusterRadius = (float)(int)Math.max(1f, (float)this.getPhase() * 0.75f);
                this.entityConsumptionRadius = this.getPhase() > 3 ? 80 : 12 + Math.round((float)this.getConsumedEntities() * 0.00445f);
                this.setConsumedEntities(consumedEntities);
                this.m_20090_();
                this.m_6210_();
                if (this.isAddedToWorld()) {
                    if (phase < 6) {
                        this.removeSegments();
                    } else {
                        this.readdSegments();
                    }
                }
                if (phase == 6) {
                    if (this.getConsumedEntities() < this.getSubPhaseRequirement(phase)) {
                        this.setOtherHeadsDisabled(true);
                    }
                } else {
                    this.setOtherHeadsDisabled(false);
                }
                this.updateSections();
                if (!this.m_9236_().f_46443_) {
                    if (this.shouldPlaySoundLoops()) {
                        CreateLoopingSoundMessage message = new CreateLoopingSoundMessage(this);
                        WitherStormModPacketHandlers.MAIN.send(PacketDistributor.DIMENSION.with(this::lambda$setPhase$33), message);
                    } else {
                        RemoveSoundLoopMessage message = new RemoveSoundLoopMessage(this);
                        WitherStormModPacketHandlers.MAIN.send(PacketDistributor.DIMENSION.with(this::lambda$setPhase$34), message);
                    }
                }
                this.headManager.update(phase);
                AttributeInstance health = this.m_21051_(Attributes.f_22276_);
                AttributeInstance armor = this.m_21051_(Attributes.f_22284_);
                if (!this.m_9236_().f_46443_) {
                    if (phase < 4) {
                        health.m_22127_(HEALTH_MODIFIER_UUID);
                        armor.m_22127_(ARMOR_MODIFIER_UUID);
                        this.currentFlyingHeight = 10.0;
                    } else {
                        AttributeModifier healthModifier = new AttributeModifier(HEALTH_MODIFIER_UUID, "Phase health modifier", 624.0, AttributeModifier.Operation.ADDITION);
                        if (!($assertionsDisabled) && (!(health != null))) {
                            throw new AssertionError();
                        }
                        if (!health.m_22109_(healthModifier)) {
                            health.m_22125_(healthModifier);
                        }
                        AttributeModifier armorModifier = new AttributeModifier(ARMOR_MODIFIER_UUID, "Phase armor modifier", (double)((phase + 1) * 2), AttributeModifier.Operation.ADDITION);
                        if (!($assertionsDisabled) && (!(armor != null))) {
                            throw new AssertionError();
                        }
                        if (!armor.m_22109_(armorModifier)) {
                            armor.m_22125_(armorModifier);
                        }
                        this.currentFlyingHeight = (double)((Integer)WitherStormModConfig.SERVER.flyingHeight.get()).intValue();
                    }
                }
                this.segments.ifPresent(this::lambda$setPhase$35);
                return true;
            }
        }
        return false;
    }

    protected void updateSections() {
        if (this.getPhase() == 5) {
            if (this.getConsumptionAmountForPhase(this.getPhase()) <= this.getConsumedEntities()) {
                this.sections[0].setSize(60f, 35f);
                this.sections[1].setSize(60f, 35f);
                this.sections[0].setOffset(24.0, 28.0, 0.0);
                this.sections[1].setOffset(-24.0, 28.0, 0.0);
                this.fallingSection.setSize(50f, 70f);
                this.fallingSection.setOffset(0.0, 60.0, 30.0);
            } else {
                this.sections[0].setSize(30f, 15f);
                this.sections[1].setSize(30f, 15f);
                this.sections[0].setOffset(13.0, 28.0, 0.0);
                this.sections[1].setOffset(-13.0, 28.0, 0.0);
                this.fallingSection.setSize(30f, 35f);
                this.fallingSection.setOffset(0.0, 35.0, 15.0);
            }
        } else {
            if (this.getPhase() == 6) {
                this.sections[0].setSize(60f, 35f);
                this.sections[1].setSize(60f, 35f);
                this.sections[0].setOffset(24.0, 28.0, 0.0);
                this.sections[1].setOffset(-24.0, 28.0, 0.0);
                this.fallingSection.setSize(50f, 70f);
                this.fallingSection.setOffset(0.0, 60.0, 30.0);
            } else {
                if (this.getPhase() == 7) {
                    this.sections[0].setSize(95f, 45f);
                    this.sections[1].setSize(95f, 45f);
                    this.sections[0].setOffset(28.0, 28.0, 0.0);
                    this.sections[1].setOffset(-28.0, 28.0, 0.0);
                    this.fallingSection.setSize(60f, 85f);
                    this.fallingSection.setOffset(0.0, 80.0, 30.0);
                }
            }
        }
    }

    public void m_7350_(@NotNull EntityDataAccessor<?> parameter) {
        super.m_7350_((EntityDataAccessor)parameter);
        if (((EntityDataAccessor)parameter).equals(PHASE)) {
            this.updateSections();
            this.m_6210_();
            this.headManager.update(this.getPhase());
        } else {
            if (((EntityDataAccessor)parameter).equals(CONSUMED_ENTITIES)) {
                this.updateSections();
            }
        }
    }

    public void makeInvulnerable() {
        this.setInvulnerableTicks(((Integer)WitherStormModConfig.SERVER.invulnerabilityTime.get()).intValue() * 20);
        this.bossEvent.ifPresent(WitherStormEntity::lambda$makeInvulnerable$36);
        this.m_21153_(1f);
    }

    public void m_7601_(@NotNull BlockState blockState, @NotNull Vec3 vector3d) {
    }

    public void m_6457_(@NotNull ServerPlayer player) {
        super.m_6457_(player);
        this.playersTracking.add(player);
        CommandBlockEntity commandBlock = this.getBowelsCommandBlock();
        if (commandBlock != null) {
            commandBlock.getOutsideBossBarViewers().add(player);
        }
    }

    public SoundEvent getBossTheme() {
        if (this.hasRecentlyBeenRevived()) {
            return (SoundEvent)WitherStormModSoundEvents.WITHER_STORM_REVIVAL_THEME.get();
        }
        if (!(this.getPhase() != 5) && (!(this.getConsumptionAmountForPhase(5) >= this.getConsumedEntities()))) {
            return (SoundEvent)WitherStormModSoundEvents.WITHER_STORM_FORMIDIBOMB_THEME.get();
        }
        if (this.isBeingTornApart()) {
            return (SoundEvent)WitherStormModSoundEvents.WITHER_STORM_BOWELS_EXPOSED_THEME.get();
        }
        return (SoundEvent)WitherStormModSoundEvents.WITHER_STORM_BOSS_THEME.get();
    }

    public int priority() {
        return 1;
    }

    public boolean shouldPlayBossTheme() {
        boolean commandBlockOverride = false;
        CommandBlockEntity commandBlock = this.getPlayDeadManager().getCommandBlock();
        if (commandBlock != null && commandBlock.m_6084_()) {
            commandBlockOverride = commandBlock.getState().shouldShowOwnerBossBar();
        }
        return !(!BossThemeEntity.super.shouldPlayBossTheme()) && (!(!this.shouldPlaySoundLoop) && (!(this.m_21525_()) && (!(this.m_20067_()) && ((!this.isDeadOrPlayingDead()) || (!(!commandBlockOverride))))));
    }

    public boolean checkConfig() {
        return ((Boolean)WitherStormModConfig.CLIENT.playWitherStormTheme.get()).booleanValue();
    }

    public boolean smartBossMusic() {
        return ((Boolean)WitherStormModConfig.SERVER.smartBossbar.get()).booleanValue();
    }

    public boolean isStillAlive() {
        return this.m_6084_();
    }

    public Vec3 getPosition() {
        return this.m_20182_();
    }

    public void m_6452_(@NotNull ServerPlayer player) {
        super.m_6452_(player);
        this.playersTracking.remove(player);
        this.bossEvent.ifPresent(WitherStormEntity::lambda$stopSeenByPlayer$37 /* captured: player */);
        CommandBlockEntity commandBlock = this.getBowelsCommandBlock();
        if (commandBlock != null) {
            commandBlock.removeOutsideBossBarViewer(player);
        }
    }

    public void m_6043_() {
        this.f_20891_ = 0;
    }

    public boolean m_142535_(float p_225503_1_, float p_225503_2_, @NotNull DamageSource source) {
        int damage = this.m_5639_(p_225503_1_, p_225503_2_);
        if (damage > 15) {
            this.onBigFall();
        }
        return false;
    }

    public void onBigFall() {
        if (this.getPhase() > 3) {
            this.m_5496_((SoundEvent)WitherStormModSoundEvents.WITHER_STORM_THUMP.get(), this.m_6121_() + 3f, 1f);
            this.shake(30f, 12f);
        }
    }

    public boolean m_147207_(@NotNull MobEffectInstance effect, @Nullable Entity entity) {
        return false;
    }

    @NotNull
    public @NotNull MobType m_6336_() {
        return WitherStormModMobTypes.SICKENED;
    }

    protected boolean m_7341_(@NotNull Entity entity) {
        return false;
    }

    public boolean m_6072_() {
        return false;
    }

    public boolean m_7301_(@NotNull MobEffectInstance effect) {
        return false;
    }

    public boolean m_7090_() {
        return !(this.getInvulnerableTicks() <= 900) && (!(this.getPhase() >= 4));
    }

    public boolean m_5789_() {
        return !(!this.shouldDoNothing()) && (!(this.getPhase() >= 4));
    }

    public boolean m_6469_(DamageSource source, float floatIn) {
        if (source.m_269533_(DamageTypeTags.f_268738_)) {
            return super.m_6469_(source, floatIn);
        }
        if (this.m_6673_(source)) {
            return false;
        }
        if (!source.m_276093_(DamageTypes.f_268722_)) {
            if (!(source.m_7639_() instanceof WitherStormEntity)) {
                if (!(!this.shouldDoNothing()) && (!(source.m_276093_(DamageTypes.f_268724_)))) {
                    return false;
                }
                if (!(this.getPhase() <= 3) && (!(!this.isCompletelyInvulnerable()))) {
                    return false;
                }
                if (this.m_7090_()) {
                    Entity entity = source.m_7640_();
                    if (entity instanceof AbstractArrow) {
                        return false;
                    }
                }
                Entity entity1 = source.m_7639_();
                if (!(entity1 instanceof Player) && (!(!(entity1 instanceof LivingEntity)) && (!(((LivingEntity)entity1).m_6336_() != this.m_6336_())))) {
                    return false;
                }
                if (this.destroyBlocksTick <= 0) {
                    this.destroyBlocksTick = 20;
                }
                Iterator var4 = this.headManager.getOtherHeads().iterator();
                while (true) {
                    if (!var4.hasNext()) break;
                    AdditionalHead head = (AdditionalHead)var4.next();
                    head.idleHeadUpdates = head.idleHeadUpdates + 3;
                }
                return super.m_6469_(source, floatIn);
            }
        }
        return false;
    }

    public int getConsumedEntities() {
        return ((Integer)this.f_19804_.m_135370_(CONSUMED_ENTITIES)).intValue();
    }

    public void setConsumedEntities(int newAmount) {
        this.f_19804_.m_135381_(CONSUMED_ENTITIES, Integer.valueOf(newAmount));
        this.updateSections();
        if (this.getPhase() == 6) {
            int amount = this.getSubPhaseRequirement(this.getPhase());
            if (newAmount > amount) {
                if (this.areOtherHeadsDisabled()) {
                    this.setOtherHeadsDisabled(false);
                    Iterator var3 = this.headManager.getOtherHeads().iterator();
                    while (true) {
                        if (!var3.hasNext()) break;
                        AdditionalHead head = (AdditionalHead)var3.next();
                        head.setNextRoarTick(this.f_19797_ + this.f_19796_.m_188503_(30));
                    }
                    ((Optional<SegmentsManager>)(Optional)this.getSegmentsManager()).ifPresent(WitherStormEntity::lambda$setConsumedEntities$38);
                }
            }
        }
    }

    public void consumeEntity(@Nullable Entity entity, int amount) {
        WitherStormConsumeEvent event = new WitherStormConsumeEvent(this, entity, amount);
        if (!MinecraftForge.EVENT_BUS.post(event)) {
            amount = event.getConsumedAmount();
            this.addToConsumedEntities(amount);
        }
    }

    public void addToConsumedEntities(int amount) {
        if (!this.isConsumptionLocked()) {
            this.setConsumedEntities(this.getConsumedEntities() + amount);
        }
    }

    public int m_8132_() {
        return this.getPhase() > 3 ? 180 : super.m_8132_();
    }

    public @Nullable LivingEntity getUltimateTarget() {
        return (LivingEntity)this.targetManager.map(UltimateTargetManager::getUltimateTarget).orElse(null);
    }

    public @Nullable Vec3 getUltimateTargetPos() {
        return (Vec3)this.targetManager.map(WitherStormEntity::lambda$getUltimateTargetPos$39).orElse(null);
    }

    public Section[] getSections() {
        if (this.xBodyRot != 0f) {
            Section[] tmp0 = new Section[2];
            tmp0[0] = this.fallingSection;
            tmp0[1] = this.sections[2];
            return tmp0;
        }
        return this.sections;
    }

    public void onAddedToWorld() {
        super.onAddedToWorld();
        if (!this.m_9236_().f_46443_) {
            WitherStormSyncHelper.sendWitherStormToClient(this);
            this.bowelsInstance.ifPresent(BowelsInstanceManager::loadInstance);
        }
    }

    public void findSegments() {
        if (!this.m_9236_().f_46443_) {
            ((Optional<SegmentsManager>)(Optional)this.getSegmentsManager()).ifPresent(this::lambda$findSegments$40);
        }
    }

    public void createSegments() {
        ((Optional<SegmentsManager>)(Optional)this.getSegmentsManager()).ifPresent(SegmentsManager::createSegments);
    }

    public void removeSegments() {
        ((Optional<SegmentsManager>)(Optional)this.getSegmentsManager()).ifPresent(SegmentsManager::removeSegments);
    }

    public void readdSegments() {
        ((Optional<SegmentsManager>)(Optional)this.getSegmentsManager()).ifPresent(SegmentsManager::readdSegments);
    }

    public Optional<SegmentsManager> getSegmentsManager() {
        return (Optional<SegmentsManager>)(Optional)this.segments;
    }

    public void addSegments() {
        ((Optional<SegmentsManager>)(Optional)this.getSegmentsManager()).ifPresent(SegmentsManager::addSegments);
    }

    public boolean areOtherHeadsDisabled() {
        return this.headManager.areOtherHeadsDisabled();
    }

    public void setOtherHeadsDisabled(boolean value) {
        this.headManager.setOtherHeadsDisabled(value);
    }

    public void setMirrored(boolean mirrored) {
        this.f_19804_.m_135381_(MIRRORED, Boolean.valueOf(mirrored));
    }

    public boolean isMirrored() {
        return ((Boolean)this.f_19804_.m_135370_(MIRRORED)).booleanValue();
    }

    public void createDebrisClusters(boolean hidden) {
        ImmutableList.Builder<DebrisCluster> builder = (ImmutableList.Builder<DebrisCluster>)(ImmutableList.Builder)ImmutableList.builder();
        for (int i = 0; i < 100; i++) {
            DebrisCluster cluster = new DebrisCluster(this.f_19796_.m_188501_() * 360f, this.f_19796_.m_188501_() * 100f, 40f + this.f_19796_.m_188501_() * 160f, this.f_19796_.m_188501_() * 2f - 1f, 1f);
            cluster.randomize(this.f_19796_, 15, 18f);
            cluster.setDisabled(hidden);
            cluster.determineRenderPhase();
            builder.add(cluster);
        }
        ImmutableList.Builder<DebrisCluster> hunchbackClustersBuilder = (ImmutableList.Builder<DebrisCluster>)(ImmutableList.Builder)ImmutableList.builder();
        for (int i = 0; i < 30; i++) {
            DebrisCluster cluster = new DebrisCluster(this.f_19796_.m_188501_() * 360f, this.f_19796_.m_188501_() * 3f, this.f_19796_.m_188501_() * 0.75f + 1.25f, this.f_19796_.m_188501_() * 8f - 4f, 0.125f);
            cluster.randomize(this.f_19796_, 1, 0.1f);
            cluster.setDisabled(hidden);
            cluster.setGlowing(false);
            cluster.setRenderPhase(1);
            hunchbackClustersBuilder.add(cluster);
        }
        for (int i = 0; i < 20; i++) {
            DebrisCluster cluster = new DebrisCluster(this.f_19796_.m_188501_() * 360f, this.f_19796_.m_188501_() * 4f, this.f_19796_.m_188501_() * 5f + 2f, this.f_19796_.m_188501_() * 12f - 6f, 0.25f);
            cluster.randomize(this.f_19796_, 1, 0.5f);
            cluster.setDisabled(hidden);
            cluster.setGlowing(false);
            cluster.setRenderPhase(2);
            hunchbackClustersBuilder.add(cluster);
        }
        for (int i = 0; i < 5; i++) {
            DebrisCluster cluster = new DebrisCluster(this.f_19796_.m_188501_() * 360f, this.f_19796_.m_188501_() * 4f, this.f_19796_.m_188501_() * 1.25f + 3.75f, this.f_19796_.m_188501_() * 6f - 3f, 0.125f);
            cluster.randomize(this.f_19796_, 3, 0.5f);
            cluster.setGlowing(true);
            cluster.setDisabled(hidden);
            cluster.setRenderPhase(2);
            hunchbackClustersBuilder.add(cluster);
        }
        for (int i = 0; i < 25; i++) {
            DebrisCluster cluster = new DebrisCluster(this.f_19796_.m_188501_() * 360f, this.f_19796_.m_188501_() * 20f - 10f, this.f_19796_.m_188501_() * 20f + 5f, this.f_19796_.m_188501_() * 6f - 3f, 0.25f);
            cluster.randomize(this.f_19796_, 4, 2.5f);
            cluster.setGlowing(false);
            cluster.setDisabled(hidden);
            cluster.setRenderPhase(3);
            hunchbackClustersBuilder.add(cluster);
        }
        for (int i = 0; i < 5; i++) {
            DebrisCluster cluster = new DebrisCluster(this.f_19796_.m_188501_() * 360f, this.f_19796_.m_188501_() * 15f - 5f, this.f_19796_.m_188501_() * 7.5f + 20f, this.f_19796_.m_188501_() * 2f - 1f, 0.125f);
            cluster.randomize(this.f_19796_, 8, 1f);
            cluster.setGlowing(true);
            cluster.setDisabled(hidden);
            cluster.setRenderPhase(3);
            hunchbackClustersBuilder.add(cluster);
        }
        for (int i = 0; i < 15; i++) {
            DebrisCluster cluster = new DebrisCluster(this.f_19796_.m_188501_() * 360f, this.f_19796_.m_188501_() * 10f - 5f, this.f_19796_.m_188501_() * 24f + 6f, this.f_19796_.m_188501_() * 5f - 2.5f, 1f);
            cluster.randomize(this.f_19796_, 1, 0.5f);
            cluster.setDisabled(hidden);
            cluster.setGlowing(false);
            cluster.setRenderPhase(3);
            hunchbackClustersBuilder.add(cluster);
        }
        this.hunchbackDebrisClusters = (List<DebrisCluster>)(List)hunchbackClustersBuilder.build();
        this.debrisClusters = (List<DebrisCluster>)(List)builder.build();
    }

    public void createDebrisRings(boolean hidden) {
        this.debrisRings = (List<DebrisRingSettings>)(List)ImmutableList.of(new DebrisRingSettings(16, 100f, 60f, 30f, 25f, 0.02f, true, 4, hidden), new DebrisRingSettings(24, 160f, 120f, 10f, 50f, 0.005f, false, 4, hidden), new DebrisRingSettings(24, 180f, 100f, 30f, 60f, 0.001f, true, 4, hidden), new DebrisRingSettings(24, 130f, 50f, 80f, 10f, 0.008f, false, 4, hidden), new DebrisRingSettings(36, 240f, 200f, 0f, 40f, 0.002f, true, 6, hidden), new DebrisRingSettings(36, 250f, 210f, -30f, 10f, 0.001f, true, 6, hidden));
    }

    public List<DebrisRingSettings> getDebrisRings() {
        return (List<DebrisRingSettings>)(List)this.debrisRings;
    }

    public List<DebrisCluster> getDebrisClusters() {
        return (List<DebrisCluster>)(List)(this.getPhase() > 3 ? this.debrisClusters : this.hunchbackDebrisClusters);
    }

    public int getDeathTime() {
        return this.witherStormDeathTime;
    }

    public void m_5802_(@NotNull BlockPos pos) {
    }

    public boolean m_6573_(@NotNull Player player) {
        return false;
    }

    public final boolean isOnDistantRenderer() {
        return this.isOnDistantRenderer;
    }

    public final void setOnDistantRenderer() {
        this.isOnDistantRenderer = true;
    }

    public boolean isEntityNearby(Entity entity) {
        return this.getSearchBox().m_82390_((Vec3)entity.m_20182_());
    }

    public AABB getSearchBox() {
        double range = this.getPhase() > 3 ? this.m_21133_(Attributes.f_22277_) : this.m_21133_((Attribute)WitherStormModAttributes.HUNCHBACK_FOLLOW_RANGE.get());
        return this.getPhase() > 3 ? this.m_20191_().m_82377_(range, range + 255.0, range) : this.m_20191_().m_82377_(range, range * 2.0, range);
    }

    public void playSound(SoundEvent event, int head, float volume, float pitch) {
        Vec3 pos = this.getHeadPos(head);
        if (!this.m_20067_()) {
            this.m_9236_().m_6263_(null, pos.f_82479_, pos.f_82480_, pos.f_82481_, event, (SoundSource)this.m_5720_(), volume, pitch);
        }
    }

    public float getTentacleAnimation(float partialTicks) {
        return Mth.m_14179_(partialTicks, (float)this.tentacleTickCountO, (float)this.tentacleTickCount);
    }

    public float getFadeAnimation(float partialTicks) {
        return Mth.m_14179_(partialTicks, this.onGroundAnimationO, this.onGroundAnimation);
    }

    public float getMouthAnimation(int head, float partialTicks) {
        return this.headManager.getHead(head).getMouthAnimation(partialTicks);
    }

    public float getBrokenJawAnimation(int head, float partialTicks) {
        return this.headManager.getHead(head).getBrokenJawAnimation(partialTicks);
    }

    public float getFadeAnimation() {
        return this.onGroundAnimation;
    }

    public boolean isBeingTornApart() {
        if (((Boolean)WitherStormModConfig.SERVER.shouldShowHole.get()).booleanValue()) {
            if (this.getPhase() >= 7) {
                if (this.getConsumedEntities() >= this.getConsumptionAmountForPhase(7)) {
                    return true;
                }
                return ((Boolean)this.f_19804_.m_135370_(SHOULD_SHOW_HOLE)).booleanValue();
            }
        }
        return false;
    }

    public void setShouldShowHole(boolean flag) {
        this.f_19804_.m_135381_(SHOULD_SHOW_HOLE, Boolean.valueOf(flag));
    }

    public PlayDeadManager getPlayDeadManager() {
        return this.playDeadManager;
    }

    public boolean shouldDoNothing() {
        if (this.getInvulnerableTicks() > 0) {
            return true;
        }
        return this.getPlayDeadManager().getState().disablesAi();
    }

    public boolean isDeadOrPlayingDead() {
        if (this.m_21224_()) {
            return true;
        }
        return this.getPlayDeadManager().getState().disablesAi();
    }

    public boolean isPlayingDead() {
        return this.getPlayDeadManager().getState().disablesAi();
    }

    public boolean canEvolve(boolean force) {
        if (!force) {
            return (this.evolutionProfiler.isProfiling()) || ((this.getPhase() < 5) || (!(this.getPhase() <= 5) && (!(this.getPhase() >= 7))));
        }
        return this.getPhase() < 7;
    }

    public int getSubPhaseRequirement(int phase) {
        int amount = this.getConsumptionAmountForPhase(phase - 1);
        return amount + (this.getConsumptionAmountForPhase(phase) - amount) / 2;
    }

    public boolean shouldDoCustomMovement() {
        PlayDeadManager.State state = this.getPlayDeadManager().getState();
        if (!(state != PlayDeadManager.State.FALLING) && (!(this.getPlayDeadManager().getTicks() <= 300))) {
            return false;
        }
        return this.shouldDoCustomMovement;
    }

    public PersistentTrackedEntities getTrackedEntities() {
        return this.trackedEntities;
    }

    public Optional<ServerBossEvent> getBossInfo() {
        return (Optional<ServerBossEvent>)(Optional)this.bossEvent;
    }

    public boolean canFallOnBack() {
        return true;
    }

    public void writeData(FriendlyByteBuf buffer) {
        this.headManager.packHeadRotations().toPacket(buffer);
        buffer.writeBoolean(this.m_20096_());
        buffer.writeByte((byte)Mth.m_14143_(this.f_20883_ * 256f / 360f));
        buffer.writeByte((byte)Mth.m_14143_(this.xBodyRot * 256f / 360f));
    }

    public void readData(FriendlyByteBuf buffer) {
        this.headManager.updateHeadsFromPacked((HeadManager.PackedHeadRots)HeadManager.PackedHeadRots.fromPacket(buffer));
        this.m_6853_(buffer.readBoolean());
        this.f_20883_ = (float)(buffer.readByte() * 360) / 256f;
        this.f_20884_ = this.f_20883_;
        this.xBodyRot = (float)(buffer.readByte() * 360) / 256f;
        this.xBodyRotO = this.xBodyRot;
    }

    public boolean m_6094_() {
        return false;
    }

    public boolean m_6063_() {
        return false;
    }

    public void setXBodyRot(float rot) {
        this.xBodyRot = rot;
    }

    protected void m_6138_() {
        if (!(!this.canFallOnBack()) && (!(this.getPlayDeadManager().getState() != PlayDeadManager.State.PLAYING_DEAD))) {
            return;
        }
        super.m_6138_();
    }

    public void onFallOnBack() {
        this.m_5496_((SoundEvent)WitherStormModSoundEvents.WITHER_STORM_THUMP.get(), this.m_6121_() + 3f, 1f);
        this.shake(30f, 12f);
    }

    public boolean isOnBack() {
        return this.xBodyRot >= 90f;
    }

    public void shake(float duration, float power) {
        if (!this.m_9236_().f_46443_) {
            ShakeScreenMessage message = new ShakeScreenMessage(duration, power);
            WitherStormModPacketHandlers.MAIN.send(PacketDistributor.TRACKING_ENTITY.with(this::lambda$shake$41), message);
        }
    }

    public void setFormidibomb(FormidibombEntity entity) {
        this.getPlayDeadManager().setFormidibomb(entity);
    }

    public @Nullable FormidibombEntity getFormidibomb() {
        return this.getPlayDeadManager().getFormidibomb();
    }

    public boolean canBeFormidibombed(boolean isExplosion) {
        if (this.shouldIgnoreFormidibomb) {
            return false;
        }
        if (this.getPhase() < 5) {
            return false;
        }
        if (!(this.getPhase() <= 6) && (!(!this.isBeingTornApart()))) {
            return false;
        }
        if (this.getFormidibomb() == null) {
            return false;
        }
        if (!(!((Boolean)WitherStormModConfig.SERVER.endOfPhaseFiveBombableExclusively.get()).booleanValue()) && (!(this.getPhaseProgress() >= 1f))) {
            return false;
        }
        FormidibombEntity formidibomb = this.getFormidibomb();
        if (!(isExplosion) && (!(formidibomb.m_6084_()))) {
            return false;
        }
        return (float)formidibomb.getFuseLife() <= 600f + this.m_20270_(formidibomb);
    }

    public void explode() {
        if (this.getPhase() > 3 && !this.isDeadOrPlayingDead()) {
            this.getPlayDeadManager().explode();
        }
    }

    public void reviveFromPlayingDead() {
        if (this.isPlayingDead()) {
            this.getPlayDeadManager().revive();
        }
    }

    public boolean isReviving() {
        return this.getPlayDeadManager().getState() == PlayDeadManager.State.REVIVING;
    }

    public boolean m_6128_() {
        return true;
    }

    public boolean isAttractingFormidibomb() {
        boolean flag = false;
        Stream<WrappedGoal> goals = (Stream<WrappedGoal>)(Stream)this.f_21345_.m_25386_();
        WrappedGoal[] var3 = (WrappedGoal[])goals.toArray(WitherStormEntity::lambda$isAttractingFormidibomb$42);
        int var4 = var3.length;
        int var5 = 0;
        while (var5 < var4) {
            WrappedGoal prioritizedGoal = var3[var5];
            Goal var8 = prioritizedGoal.m_26015_();
            if (!(var8 instanceof LookAtFormidibombGoal)) {
                var5++;
                continue;
            }
            LookAtFormidibombGoal goal = (LookAtFormidibombGoal)var8;
            if (!goal.hasTarget()) {
                var5++;
                continue;
            }
            flag = true;
            var5++;
        }
        return flag;
    }

    public boolean isNearbyTickingFormidibomb() {
        FormidibombEntity formidibomb = this.getFormidibomb();
        return !(formidibomb == null) && (!(!formidibomb.m_6084_()) && (!(formidibomb.getStartFuse() <= 0) && (!(formidibomb.getFuseLife() > 800))));
    }

    public boolean targetApplicable(LivingEntity entity, int head, TargetingConditions conditions) {
        if (entity != this) {
            if (!conditions.m_26885_(this, entity)) {
                return false;
            }
            if (!this.headManager.getHead(head).canSee(entity)) {
                return false;
            }
            if (this.ignoredTargets.shouldIgnoreEntity(entity)) {
                return false;
            }
            if (this.trackedEntities.contains(entity)) {
                return false;
            }
            if (entity instanceof Player) {
                Player player = (Player)entity;
                if (player.m_21205_().m_41720_() instanceof ShieldItem) {
                    if (player.m_6117_()) {
                        return false;
                    }
                }
                if (!(!(player.m_21206_().m_41720_() instanceof ShieldItem)) && (!(!player.m_6117_()))) {
                    return false;
                }
                if (this.hasRecentlyBeenRevived()) {
                    return false;
                }
            }
            if (!(this.getPhase() <= 3) && (!(!entity.m_20145_()))) {
                return false;
            }
            if (!(this.getPhase() <= 3) && ((this.targetInUseBySegment(entity)) || ((head == 0) ? (!(!this.alreadyATarget(entity, false))) : (!(!this.alreadyATarget(entity, true)))))) {
                return false;
            }
            if (this.isInsideOtherTractorBeam(entity, head)) {
                return false;
            }
            List<? extends LivingEntity> entities = (List<? extends LivingEntity>)(List)this.m_9236_().m_45976_(LivingEntity.class, this.m_20191_().m_82377_(10.0, 255.0, 10.0));
            Iterator var5 = entities.iterator();
            while (true) {
                if (!var5.hasNext()) break;
                LivingEntity entityBelow = (LivingEntity)var5.next();
                if (!entityBelow.m_7306_(entity)) {
                    continue;
                }
                return false;
            }
            if (!(this.getPhase() <= 3) && (!(!this.isEntityBehindBack(entity)))) {
                return false;
            }
            LazyOptional<PlayerWitherStormData> optional = (LazyOptional<PlayerWitherStormData>)(LazyOptional)entity.getCapability(WitherStormModCapabilities.PLAYER_WITHER_STORM_DATA);
            if (optional.isPresent()) {
                PlayerWitherStormData data = (PlayerWitherStormData)optional.resolve().get();
                if (data.hasKilledSymbiontRecently()) {
                    return false;
                }
            }
            if (MinecraftForge.EVENT_BUS.post(new CanWitherStormTargetMobEvent(this, entity))) {
                return false;
            }
            return !MinecraftForge.EVENT_BUS.post(new CanWitherStormTargetMobEvent(this, entity));
        }
        return false;
    }

    protected boolean isInsideOtherTractorBeam(LivingEntity entity, int head) {
        WitherStormEntity[] tmp0 = new WitherStormEntity[1];
        tmp0[0] = this;
        List<WitherStormEntity> storms = (List<WitherStormEntity>)(List)Lists.newArrayList(tmp0);
        ((Optional<SegmentsManager>)(Optional)this.getSegmentsManager()).ifPresent(WitherStormEntity::lambda$isInsideOtherTractorBeam$43 /* captured: storms */);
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

    public boolean m_6783_(double sqrDistance) {
        double d0 = this.m_20191_().m_82309_();
        if (Double.isNaN(d0)) {
            d0 = 1.0;
        }
        d0 = d0 * 248.0 * Entity.m_20150_();
        return sqrDistance < d0 * d0;
    }

    public boolean hasRecentlyBeenRevived() {
        return this.getPlayDeadManager().hasRecentlyBeenRevived();
    }

    public @Nullable Vec3 getDistractedPos(int head) {
        return this.headManager.getHead(head).getDistractedPos();
    }

    public void setDistractedPos(int head, @Nullable Vec3 pos) {
        this.headManager.getHead(head).setDistractedPos(pos);
    }

    public void makeDistracted(Vec3 pos, int time, int head) {
        this.headManager.getHead(head).makeDistracted(pos, time);
    }

    public boolean isPosBehindBack(Vec3 pos) {
        float angle = (float)(Mth.m_14136_(pos.m_7096_() - this.m_20185_(), pos.m_7094_() - this.m_20189_()) * 57.29577951308232);
        float angleDiff = (Mth.m_14177_(-this.f_20883_) - angle + 180f + 360f) % 360f - 180f;
        return (angleDiff > 80f) || (!(angleDiff >= -80f));
    }

    public boolean canBeDistracted(int head, WitherStormBase.DistractionType type) {
        return !(!WitherStormBase.super.canBeDistracted(head, type)) && (!(this.getPhase() <= 3));
    }

    public void sendToBowels(Entity entity) {
        if (entity instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer)entity;
            WitherStormBowelsManager.queueEnter(player, this);
        } else {
            WitherStormBowelsManager.enter((ServerLevel)entity.m_9236_(), this, entity);
        }
    }

    public float getXBodyRot() {
        return this.xBodyRot;
    }

    public float getXBodyRotO() {
        return this.xBodyRotO;
    }

    public void doFlicker() {
        this.flickerTime = 60;
        this.m_9236_().m_7605_(this, (byte)11);
    }

    public void m_7822_(byte event) {
        if (event == 11) {
            this.doFlicker();
        } else {
            super.m_7822_(event);
        }
    }

    public boolean shouldFlicker() {
        return this.shouldFlicker;
    }

    public @Nullable CommandBlockEntity getBowelsCommandBlock() {
        BowelsInstanceManager manager = (BowelsInstanceManager)this.bowelsInstance.orElse(null);
        if (manager != null) {
            return manager.getCommandBlock();
        }
        return null;
    }

    public @Nullable WitherStormBowelsManager.BowelsInstance getBowelsInstance() {
        BowelsInstanceManager manager = (BowelsInstanceManager)this.bowelsInstance.orElse(null);
        if (manager != null) {
            return manager.getBowelsInstance();
        }
        return null;
    }

    public void dropDropsAt(Entity player) {
        ItemStack stack = new ItemStack((ItemLike)WitherStormModItems.WITHERED_NETHER_STAR.get());
        ItemEntity item = new ItemEntity(this.m_9236_(), player.m_20185_(), player.m_20188_() + 2.0, player.m_20189_(), stack);
        item.m_20334_(0.0, -0.08, 0.0);
        item.m_20242_(true);
        this.m_9236_().m_7967_(item);
        ServerLevel level = (ServerLevel)this.m_9236_();
        ExperienceOrb.m_147082_(level, (Vec3)player.m_20182_().m_82520_(0.0, 10.0, 0.0), ForgeEventFactory.getExperienceDrop(this, this.f_20888_, this.m_213860_()));
        Iterator var5 = this.m_9236_().m_45976_(Player.class, player.m_20191_().m_82400_(15.0)).iterator();
        while (true) {
            if (!var5.hasNext()) break;
            Player nearby = (Player)var5.next();
            BlockPos nearestVillage = level.m_215011_(StructureTags.f_215889_, player.m_20183_(), 50, false);
            if (nearestVillage == null) {
                continue;
            }
            if (Math.sqrt(nearestVillage.m_123331_((Vec3i)player.m_20183_())) >= 200.0) {
                continue;
            }
            nearby.m_7292_(new MobEffectInstance(MobEffects.f_19595_, 48000, 4, false, false, true));
        }
    }

    public boolean shouldPlaySoundLoops() {
        return !(!this.shouldPlaySoundLoop) && (!(this.m_20067_()) && (!(this.isDeadOrPlayingDead())));
    }

    public static SoundEvent getSoundForLoop(int phase, float fade) {
        SoundEvent event = (SoundEvent)WitherStormModSoundEvents.WITHER_STORM_LOOP.get();
        if (phase > 3) {
            event = WitherStormLoopingSoundManager.getSoundBasedOnDistance(fade);
        } else {
            if (phase < 3) {
                event = (SoundEvent)WitherStormModSoundEvents.COMMAND_BLOCK_PULSE_LOOP.get();
            }
        }
        return event;
    }

    public boolean shouldTrackUltimateTarget() {
        CommandBlockEntity entity = this.getBowelsCommandBlock();
        if (!(entity == null) && (!(entity.m_21223_() >= entity.m_21233_()))) {
            return false;
        }
        return this.shouldFollowUltimateTarget;
    }

    public boolean shouldRotateTowardsUltimateTarget() {
        CommandBlockEntity entity = this.getBowelsCommandBlock();
        return (entity == null) || (!(entity.m_21223_() / entity.m_21233_() <= 0.25f));
    }

    public boolean isHeadInjured(int head) {
        return this.headManager.getHead(head).isHeadInjured();
    }

    public GoalSelector getGoalSelectorForHead(int head) {
        if (head > 0) {
            return (GoalSelector)this.headGoalSelectors.get(head - 1);
        }
        return this.f_21345_;
    }

    public GoalSelector getTargetSelectorForHead(int head) {
        if (head > 0) {
            return (GoalSelector)this.headTargetSelectors.get(head - 1);
        }
        return this.f_21346_;
    }

    public float getHeadShakeAnim(int head, float partialTicks) {
        return this.headManager.getHead(head).getRollAngle(partialTicks);
    }

    public boolean tractorBeamActive(int head) {
        boolean flag = false;
        if (this.getPhase() < 4) {
            flag = !(head != 0) && (!(this.getPhase() <= 1));
        } else {
            if (this.getPhase() > 1) {
                flag = true;
            }
        }
        return !(!WitherStormBase.super.tractorBeamActive(head)) && (!(!flag) && (!(this.isDeadOrPlayingDead())));
    }

    public void pullInTarget(Entity target, double speed, WitherStormHead head) {
        if (target != null) {
            if (!(target instanceof WitherStormEntity)) {
                if (this.tractorBeamActive(head.getIndex())) {
                    Entity vehicle = target.m_20202_();
                    Vec3 targetPullPos = null;
                    Vec3 headPos = head.getHeadPos();
                    if (target instanceof Player || target.m_20182_().m_82554_(headPos) < 25.0) {
                        targetPullPos = headPos;
                    } else {
                        targetPullPos = TractorBeamHelper.calculateClosestPoint(target.m_20182_(), this, head.getIndex(), -5.0);
                    }
                    speed = speed * Mth.m_14008_(target.m_20182_().m_82554_(targetPullPos), 0.1, 1.0);
                    Vec3 delta = targetPullPos.m_82546_(target.m_20182_()).m_82541_().m_82490_(speed);
                    LivingEntity living = (LivingEntity)vehicle;
                    boolean flag = !(vehicle instanceof LivingEntity) || this.entitySelector.test(living);
                    if (target.m_20159_() && ((Boolean)WitherStormModConfig.COMMON.shouldPickUpVehicles.get()).booleanValue() && flag) {
                        vehicle.m_20256_(delta);
                    } else {
                        target.m_20256_(delta);
                    }
                    AABB headBB = new AABB(headPos.f_82479_ - 2.0, headPos.f_82480_ - 4.0, headPos.f_82481_ - 2.0, headPos.f_82479_ + 2.0, headPos.f_82480_ + 2.0, headPos.f_82481_ + 2.0);
                    if (target instanceof ServerPlayer) {
                        ServerPlayer player = (ServerPlayer)target;
                        this.setPlayerDeltaMovement(player, delta);
                    }
                    if (headBB.m_82381_((AABB)target.m_20191_())) {
                        if (target instanceof LivingEntity) {
                            LivingEntity living = (LivingEntity)target;
                            if (!living.m_21224_()) {
                                if (target instanceof Player) {
                                    Player player = (Player)target;
                                    if (!player.m_21224_()) {
                                        float damage = (float)this.m_21133_(Attributes.f_22281_);
                                        if (((Boolean)WitherStormModConfig.SERVER.instantChomp.get()).booleanValue()) {
                                            damage = 3.4028235e38f;
                                        }
                                        player.m_6469_((DamageSource)WitherStormModDamageTypes.witherStormAttack(this), damage);
                                        if (player.m_21224_()) {
                                            this.consumeEntity(player, 1);
                                        }
                                    }
                                    head.startBiting();
                                } else {
                                    this.consumeEntity(living, 1);
                                    if (((Boolean)WitherStormModConfig.SERVER.healFromChomp.get()).booleanValue()) {
                                        this.m_5634_(living.m_21233_() / 2f);
                                    }
                                    if (living instanceof TamableAnimal) {
                                        TamableAnimal tamable = (TamableAnimal)living;
                                        if (tamable.m_21805_() != null) {
                                            this.storePet(tamable);
                                        }
                                    }
                                    target.m_6469_((DamageSource)WitherStormModDamageTypes.witherStormAttackMob(this), 3.4028235e38f);
                                    head.startBiting();
                                    if (head instanceof AdditionalHead) {
                                        AdditionalHead additionalHead = (AdditionalHead)head;
                                        additionalHead.nextHeadUpdate = this.f_19797_ + this.f_19796_.m_188503_(20) + this.f_19796_.m_188503_(60);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    protected void m_21226_() {
    }

    public void dropMassCluster(int radius) {
        BlockClusterEntity cluster = ClusterBuilderHelper.buildRandomDeathCluster(this.m_9236_(), this.f_19796_, radius);
        cluster.setSink(radius / 2 + 1);
        cluster.m_146884_((Vec3)this.m_20182_().m_82520_(0.0, (double)this.getUnmodifiedHeight() / 2.0, 0.0));
        cluster.m_20334_(this.f_19796_.m_188583_() * 0.3, 0.0, this.f_19796_.m_188583_() * 0.3);
        cluster.setRotationDelta(new Vec2((float)this.f_19796_.m_188503_(20) * 0.3f / 2f, (float)this.f_19796_.m_188503_(20) * 0.3f / 2f));
        cluster.setAntiStacking(true);
        this.m_9236_().m_7967_(cluster);
    }

    public void dropSmallMassCluster(int radius) {
        BlockClusterEntity cluster = ClusterBuilderHelper.buildSmallRandomDeathCluster(this.m_9236_(), this.f_19796_, radius);
        cluster.setSink(-1);
        cluster.m_20334_(this.f_19796_.m_188583_() * 0.6, this.f_19796_.m_188583_() * 0.3, this.f_19796_.m_188583_() * 0.6);
        cluster.m_146884_((Vec3)this.m_20182_().m_82520_(this.f_19796_.m_188583_() * 20.0, (double)this.getUnmodifiedHeight() / 2.0 + this.f_19796_.m_188583_() * 40.0, this.f_19796_.m_188583_() * 20.0));
        cluster.setRotationDelta(new Vec2((float)this.f_19796_.m_188503_(90) * 0.3f / 2f, (float)this.f_19796_.m_188503_(90) * 0.3f / 2f));
        this.m_9236_().m_7967_(cluster);
    }

    public boolean isCompletelyInvulnerable() {
        return ((Boolean)WitherStormModConfig.SERVER.witherStormInvulnerability.get()).booleanValue();
    }

    public boolean shouldShine() {
        return this.getPhase() > 3;
    }

    public float getShineAlpha(float partialTicks) {
        return Mth.m_14179_(partialTicks, this.shineAlphaO, this.shineAlpha);
    }

    public void setShineAlpha(float alpha) {
        this.shineAlpha = alpha;
    }

    public void setResummoned(boolean flag) {
        this.resummoned = flag;
    }

    public boolean m_142079_() {
        return false;
    }

    public float getClusterRadius() {
        return this.clusterRadius;
    }

    public HeadManager getHeadManager() {
        return this.headManager;
    }

    public RemovableGoalsManager getRemovableGoalsManager() {
        return this.removableGoals;
    }

    public int m_21529_() {
        if (!(this.getPhase() <= 3) && (!(this.isHeadInjured(0)) && (!(this.isDistracted(0))))) {
            return 1;
        }
        if (this.isDistracted(0)) {
            return 2;
        }
        return super.m_21529_();
    }

    public void m_6074_() {
        this.m_142687_(Entity.RemovalReason.KILLED);
        this.m_146850_(GameEvent.f_223707_);
        ((Optional<SegmentsManager>)(Optional)this.getSegmentsManager()).ifPresent(WitherStormEntity::lambda$kill$44);
    }

    public double getTractorBeamCutoffDistance(int head) {
        return this.headManager.getHead(head).getTractorBeamCutoff();
    }

    public EvolutionProfiler getEvolutionProfiler() {
        return this.evolutionProfiler;
    }

    public void spawnConsumedPets(Vec3 pos) {
        Iterator var2 = this.consumedPets.entrySet().iterator();
        while (true) {
            if (!var2.hasNext()) break;
            Map.Entry<UUID, CompoundTag> entry = (Map.Entry<UUID, CompoundTag>)(Map.Entry)(Map.Entry)var2.next();
            CompoundTag tag = (CompoundTag)entry.getValue();
            if (tag.m_128456_()) {
                continue;
            }
            EntityType.m_20642_(tag, this.m_9236_()).ifPresent(this::lambda$spawnConsumedPets$45 /* captured: pos */);
        }
        this.consumedPets.clear();
    }

    public IgnoredTargetsManager getIgnoredTargets() {
        return this.ignoredTargets;
    }

    public List<BlockPos> getPlayingJukeboxes() {
        return (List<BlockPos>)(List)this.playingJukeboxes;
    }

    public float getShineScale() {
        return this.shineScale;
    }

    public void setLookAt(int head, Vec3 pos, int time) {
        this.headManager.getHead(head).setLookPos(pos, time);
    }

    public LivingEntity getTarget(int head) {
        return this.headManager.getHead(head).getTarget();
    }

    public void setTarget(int head, LivingEntity entity) {
        this.headManager.getHead(head).setTarget(entity);
    }

    protected void splitCluster(BlockClusterEntity cluster, List<Entity> toAdd) {
        BlockClusterEntity split = cluster.splitAt(Direction.Axis.m_235688_(this.f_19796_));
        if (split != null) {
            this.m_9236_().m_7967_(split);
            this.segments.ifPresentOrElse(this::lambda$splitCluster$46 /* captured: toAdd, split */, WitherStormEntity::lambda$splitCluster$47 /* captured: toAdd, split */);
        }
    }

    public int loadRadius() {
        return ((Integer)WitherStormModConfig.SERVER.chunkLoadingRadius.get()).intValue();
    }

    public boolean isStillValidForChunkLoading() {
        return (this.m_146911_() == null) || (!(this.m_146911_().m_146965_()));
    }

    public float getPhaseProgress() {
        return this.phaseProgress;
    }

    public int entityConsumptionRadiusHunch() {
        int radiusValue = 12;
        radiusValue = (int)((long)radiusValue + Math.round((double)this.getConsumedEntities() * 0.00445));
        if (radiusValue > 48) {
            radiusValue = 48;
        }
        return radiusValue;
    }

    public int getEntityConsumptionRadius() {
        return this.entityConsumptionRadius;
    }

    public void makeConsumptionLocked(boolean flag) {
        this.isLocked = flag;
    }

    public boolean isConsumptionLocked() {
        return this.isLocked;
    }

    public Vec3 m_21074_(Vec3 vec, float f) {
        this.m_19920_(this.m_6113_(), vec);
        this.m_6478_(MoverType.SELF, (Vec3)this.m_20184_());
        return this.m_20184_();
    }

    private Vec3 wsCollide(Vec3 delta) {
        AABB aabb = this.m_20191_();
        List<VoxelShape> list = (List<VoxelShape>)(List)this.m_9236_().m_183134_(this, aabb.m_82369_(delta));
        return delta.m_82556_() == 0.0 ? delta : WitherStormEntity.m_198894_(this, delta, aabb, this.m_9236_(), list);
    }

    public float getStepHeight() {
        return 0f;
    }

    public void m_6478_(MoverType moverType, Vec3 delta) {
        if (this.f_19794_) {
            this.m_6034_(this.m_20185_() + delta.f_82479_, this.m_20186_() + delta.f_82480_, this.m_20189_() + delta.f_82481_);
        } else {
            this.m_9236_().m_46473_().m_6180_("move");
            if (this.f_19865_.m_82556_() > 1e-7) {
                delta = delta.m_82559_(this.f_19865_);
                this.f_19865_ = Vec3.f_82478_;
                this.m_20256_(Vec3.f_82478_);
            }
            Vec3 vec3 = this.wsCollide(delta);
            double d0 = vec3.m_82556_();
            if (d0 > 1e-7) {
                if (this.f_19789_ != 0f) {
                    if (d0 >= 1.0) {
                        BlockHitResult blockhitresult = this.m_9236_().m_45547_(new ClipContext(this.m_20182_(), this.m_20182_().m_82549_(vec3), ClipContext.Block.FALLDAMAGE_RESETTING, ClipContext.Fluid.WATER, this));
                        if (blockhitresult.m_6662_() != HitResult.Type.MISS) {
                            this.m_183634_();
                        }
                    }
                }
                this.m_6034_(this.m_20185_() + vec3.f_82479_, this.m_20186_() + vec3.f_82480_, this.m_20189_() + vec3.f_82481_);
            }
            this.m_9236_().m_46473_().m_7238_();
            this.m_9236_().m_46473_().m_6180_("rest");
            boolean noXMovement = !Mth.m_14082_(delta.f_82479_, vec3.f_82479_);
            boolean noZMovement = !Mth.m_14082_(delta.f_82481_, vec3.f_82481_);
            this.f_19862_ = (noXMovement) || (!(!noZMovement));
            this.f_19863_ = delta.f_82480_ != vec3.f_82480_;
            this.f_201939_ = !(!this.f_19863_) && (!(delta.f_82480_ >= 0.0));
            this.m_289603_(this.f_201939_, vec3);
            BlockPos pos = this.m_216999_();
            BlockState state = this.m_9236_().m_8055_(pos);
            if (!this.m_213877_()) {
                if (this.f_19862_) {
                    Vec3 vec31 = this.m_20184_();
                    this.m_20334_(noXMovement ? 0.0 : vec31.f_82479_, vec31.f_82480_, noZMovement ? 0.0 : vec31.f_82481_);
                }
                Block block = state.m_60734_();
                if (delta.f_82480_ != vec3.f_82480_) {
                    block.m_5548_((BlockGetter)this.m_9236_(), this);
                }
                if (this.m_20096_()) {
                    block.m_141947_((Level)this.m_9236_(), pos, state, this);
                }
            }
            this.m_9236_().m_46473_().m_7238_();
        }
    }

    protected void m_20101_() {
    }

    protected void m_146872_() {
    }

    protected Entity.MovementEmission m_142319_() {
        return Entity.MovementEmission.NONE;
    }

    public void lerpBodyRotationTo(float xBodyRot, float yBodyRot, int steps) {
        this.lerpBodyXRot = xBodyRot;
        this.lerpBodyYRot = yBodyRot;
        this.bodyLerpSteps = steps;
    }

    private double attributeOrConfigValue(Attribute attribute, ForgeConfigSpec.ConfigValue<Double> config) {
        AttributeInstance instance = this.m_21051_(attribute);
        if (instance.m_22135_() != attribute.m_22082_()) {
            return instance.m_22135_();
        }
        return ((Double)config.get()).doubleValue();
    }

    public boolean canSee(int head, Entity entity) {
        return this.headManager.getHead(head).canSee(entity);
    }

    public void storePet(Entity entity) {
        this.consumedPets.computeIfAbsent(entity.m_20148_(), WitherStormEntity::lambda$storePet$48 /* captured: entity */);
    }

    public boolean equals(Object obj) {
        if (!super.equals(obj)) {
            return false;
        }
        if (!(obj instanceof WitherStormEntity)) {
            return false;
        }
        WitherStormEntity storm = (WitherStormEntity)obj;
        if ((storm.isOnDistantRenderer()) != (this.isOnDistantRenderer())) {
            return false;
        }
        return true;
    }

    public static boolean isOccludedSound(SoundEvent event) {
        if (event == WitherStormModSoundEvents.WITHER_STORM_GROWL.get()) {
            return true;
        }
        if (event == WitherStormModSoundEvents.WITHER_STORM_HURT.get()) {
            return true;
        }
        if (event == WitherStormModSoundEvents.WITHER_STORM_SHOOT.get()) {
            return true;
        }
        if (event == WitherStormModSoundEvents.WITHER_STORM_BITE.get()) {
            return true;
        }
        if (event == WitherStormModSoundEvents.WITHER_STORM_ROAR.get()) {
            return true;
        }
        return event == WitherStormModSoundEvents.WITHER_STORM_TRACTOR_BEAM_ACTIVATES.get();
    }

    public static <T> EntityDataAccessor<T> registerDataAccessor(EntityDataSerializer<T> serializer, Supplier<T> defaultValue) {
        try {
            Class<?> oclass = (Class<?>)(Class)Class.forName(Thread.currentThread().getStackTrace()[2].getClassName());
            if (oclass.getPackageName().startsWith("nonamecrackers2.witherstormmod.common.entity.ai.witherstorm")) {
                EntityDataAccessor<T> accessor = (EntityDataAccessor<T>)(EntityDataAccessor)SynchedEntityData.m_135353_(WitherStormEntity.class, serializer);
                DATA_ACCESSORS.add(new DataAccessorHolder(accessor, defaultValue));
                return accessor;
            }
            throw new RuntimeException("This method is for internal use only!");
        }
        catch (ClassNotFoundException e2) {
            return null;
        }
    }

    static {
        $assertionsDisabled = !WitherStormEntity.class.desiredAssertionStatus();
        DATA_ACCESSORS = (List<DataAccessorHolder<?>>)(List)Lists.newArrayList();
        INVULNERABLE = (EntityDataAccessor<Integer>)(EntityDataAccessor)SynchedEntityData.m_135353_(WitherStormEntity.class, EntityDataSerializers.f_135028_);
        STARTING_INVULNERABLE = (EntityDataAccessor<Integer>)(EntityDataAccessor)SynchedEntityData.m_135353_(WitherStormEntity.class, EntityDataSerializers.f_135028_);
        PHASE = (EntityDataAccessor<Integer>)(EntityDataAccessor)SynchedEntityData.m_135353_(WitherStormEntity.class, EntityDataSerializers.f_135028_);
        CONSUMED_ENTITIES = (EntityDataAccessor<Integer>)(EntityDataAccessor)SynchedEntityData.m_135353_(WitherStormEntity.class, EntityDataSerializers.f_135028_);
        MIRRORED = (EntityDataAccessor<Boolean>)(EntityDataAccessor)SynchedEntityData.m_135353_(WitherStormEntity.class, EntityDataSerializers.f_135035_);
        SHOULD_SHOW_HOLE = (EntityDataAccessor<Boolean>)(EntityDataAccessor)SynchedEntityData.m_135353_(WitherStormEntity.class, EntityDataSerializers.f_135035_);
        HEALTH_MODIFIER_UUID = UUID.fromString("9B8DA22B-138B-4B68-879D-3FD329FAF903");
        ARMOR_MODIFIER_UUID = UUID.fromString("C806DBFA-2B10-4BEA-B16C-C3233707399C");
        DESTROYER_LIVING_ENTITY_SELECTOR = ((EntityPredicateBuilder)((EntityPredicateBuilder)((EntityPredicateBuilder)((EntityPredicateBuilder)((EntityPredicateBuilder)((EntityPredicateBuilder)((EntityPredicateBuilder)((EntityPredicateBuilder)((EntityPredicateBuilder)((EntityPredicateBuilder)((EntityPredicateBuilder)((EntityPredicateBuilder)EntityPredicateBuilder.and().addTest(Entity::m_6097_)).isNotTag(WitherStormModEntityTags.WITHER_STORM_TARGETING_BLACKLIST).isNotInstanceOf(WitherBoss.class)).isNotInstanceOf(FlyingMob.class)).isNotInstanceOf(EnderDragon.class)).isNotInstanceOf(WitherStormEntity.class)).isNotInstanceOf(WitherSickened.class)).isNotInstanceOf(CommandBlockEntity.class)).isNotInstanceOf(WitheredSymbiontEntity.class)).isNotInstanceOf(WitherStormHeadEntity.class)).isNotInstanceOf(TentacleEntity.class)).isNotInstanceOf(AmbientCreature.class)).isNotInstanceOf(ArmorStand.class)).build();
        HUNCHBACK_LIVING_ENTITY_SELECTOR = (Predicate<LivingEntity>)(Predicate)((EntityPredicateBuilder)((EntityPredicateBuilder)((EntityPredicateBuilder)EntityPredicateBuilder.and().addTest(DESTROYER_LIVING_ENTITY_SELECTOR)).isNotInstanceOf(AbstractSchoolingFish.class)).isNotInstanceOf(Squid.class)).build();
        DISTRACTION_SELECTOR = (Predicate<Entity>)(Predicate)((EntityPredicateBuilder)EntityPredicateBuilder.or().isInstanceOf(FireworkRocketEntity.class)).build();
        TRACTOR_BEAM_PULLABLE = (Predicate<Entity>)(Predicate)((EntityPredicateBuilder)((EntityPredicateBuilder)EntityPredicateBuilder.or().isExactly(EntityType.f_20515_).isInstanceOf(Boat.class)).isInstanceOf(AbstractMinecart.class)).build();
        ABSORBABLE = (Predicate<Entity>)(Predicate)((EntityPredicateBuilder)((EntityPredicateBuilder)EntityPredicateBuilder.and().isNotInstanceOf(Player.class)).isNotInstanceOf(PrimedTnt.class)).build();
        CAN_TRAVEL_TO_BOWELS = (Predicate<Entity>)(Predicate)((EntityPredicateBuilder)((EntityPredicateBuilder)((EntityPredicateBuilder)((EntityPredicateBuilder)EntityPredicateBuilder.and().isNotInstanceOf(BlockClusterEntity.class)).isNotInstanceOf(Projectile.class)).isNotInstanceOf(ItemEntity.class)).isNotInstanceOf(Phantom.class)).build();
        PICKABLE = ((EntityPredicateBuilder)((EntityPredicateBuilder)EntityPredicateBuilder.or().isInstanceOf(ItemEntity.class)).addTest(WitherStormEntity::lambda$static$0)).build();
        STARTING_SIZE = EntityDimensions.m_20395_(0.9f, 3.5f);
        DESTROYER_SIZE = EntityDimensions.m_20395_(10f, 30f);
        EVOLVED_DESTROYER_SIZE = EntityDimensions.m_20395_(10f, 60f);
        DEVOURER_SIZE = EntityDimensions.m_20395_(15f, 90f);
        EVOLVED_DEVOURER_SIZE = EntityDimensions.m_20395_(15f, 120f);
        double[] tmp0 = new double[2];
        tmp0[0] = 75.0;
        tmp0[1] = 75.0;
        SEGMENT_DESIRED_X = tmp0;
        double[] tmp1 = new double[2];
        tmp1[0] = 50.0;
        tmp1[1] = -50.0;
        SEGMENT_DESIRED_Z = tmp1;
        String[] tmp2 = new String[3];
        tmp2[0] = "lookGoals0";
        tmp2[1] = "lookGoals1";
        tmp2[2] = "lookGoals2";
        REMOVABLE_LOOK_GOALS = tmp2;
        String[] tmp3 = new String[3];
        tmp3[0] = "targetGoals0";
        tmp3[1] = "targetGoals1";
        tmp3[2] = "targetGoals2";
        REMOVABLE_TARGET_GOALS = tmp3;
    }
}
