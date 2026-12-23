/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;
import nonamecrackers2.witherstormmod.common.entity.BossThemeEntity;
import nonamecrackers2.witherstormmod.common.entity.SickenedIronGolem;
import nonamecrackers2.witherstormmod.common.entity.SickenedVindicator;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.commandblock.BowelsBossFightStages;
import nonamecrackers2.witherstormmod.common.entity.bossfight.BossfightManager;
import nonamecrackers2.witherstormmod.common.entity.bossfight.BossfightPhase;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.init.WitherStormModToolActions;
import nonamecrackers2.witherstormmod.common.serializer.WitherStormModDataSerializers;
import nonamecrackers2.witherstormmod.common.tags.WitherStormModItemTags;
import nonamecrackers2.witherstormmod.common.util.EntitySyncableData;
import nonamecrackers2.witherstormmod.common.util.StructureAnimationHelper;
import nonamecrackers2.witherstormmod.common.util.TentacleOffsets;
import nonamecrackers2.witherstormmod.common.util.WorldUtil;
import org.jetbrains.annotations.NotNull;

public class CommandBlockEntity
extends LivingEntity
implements EntitySyncableData,
BossThemeEntity {
    private static final EntityDataAccessor<State> STATE;
    private static final EntityDataAccessor<Mode> MODE;
    private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID;
    private static final EntityDataAccessor<Integer> PHASE_KEY;
    private static final Predicate<LivingEntity> SEARCHABLE_PLAYER_SELECTOR;
    private static final SimpleWeightedRandomList<EntityType<? extends Mob>> IDLE_BOWELS_MOBS;
    public static final int HIT_GLARE_TIME = 60;
    private int modeAnim;
    private int modeAnimO;
    private int stateTicks;
    @Nullable
    private Player toLure;
    private final List<StructureAnimationHelper> ribStructure;
    private final TentacleManager tentacleStructure;
    private float protectionYOffset;
    private float protectionYOffsetO;
    @Nullable
    private WitherStormEntity owner;
    private final BossfightManager<CommandBlockEntity> bossfightManager;
    private final ServerBossEvent bossInfo;
    private final List<ServerPlayer> outsideBossBarViewers;
    private final List<ServerPlayer> tracking;
    @Nullable
    public BlockClusterEntity podiumCluster;
    @Nullable
    public UUID podiumClusterUUID;
    private int specialDeathTime;
    @Nullable
    public LivingEntity killer;
    private int hitGlareTime;
    static final /* synthetic */ boolean $assertionsDisabled;

    public CommandBlockEntity(EntityType<? extends CommandBlockEntity> type, Level world) {
        super(type, world);
        this.ribStructure = new ArrayList();
        this.bossInfo = new ServerBossEvent(this.m_5446_(), BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.PROGRESS);
        this.outsideBossBarViewers = (List<ServerPlayer>)(List)Lists.newArrayList();
        this.tracking = (List<ServerPlayer>)(List)Lists.newArrayList();
        this.createStructureHelpers();
        this.tentacleStructure = new TentacleManager(this, 6, new TentacleOffsets(2.0, -2.0, 3.0, 1.45f, 1f, 40f, -70f), new TentacleOffsets(0.0, -2.0, 4.0, 1.4f, 1f, 35f, -90f), new TentacleOffsets(-2.0, -2.0, 3.0, 1.45f, 1f, 40f, -110f), new TentacleOffsets(2.0, -2.0, -3.0, 1.45f, 1f, 40f, 70f), new TentacleOffsets(0.0, -2.0, -4.0, 1.4f, 1f, 35f, 90f), new TentacleOffsets(-2.0, -2.0, -3.0, 1.45f, 1f, 40f, 110f));
        this.bossfightManager = (BossfightManager<CommandBlockEntity>)(BossfightManager)new BossfightManager(BowelsBossFightStages.IDLE, this).addPhase(1, BowelsBossFightStages.HIT).addPhase(2, BowelsBossFightStages.MOVE_PODIUM).addPhase(3, BowelsBossFightStages.WAIT).addPhase(4, BowelsBossFightStages.MOB_WAVE_1).addPhase(5, BowelsBossFightStages.IDLE).addPhase(6, BowelsBossFightStages.HIT).addPhase(7, BowelsBossFightStages.MOVE_PODIUM).addPhase(8, BowelsBossFightStages.WAIT).addPhase(9, BowelsBossFightStages.MOB_WAVE_2).addPhase(10, BowelsBossFightStages.PROTECT_IDLE).addPhase(11, BowelsBossFightStages.IDLE).addPhase(12, BowelsBossFightStages.HIT).addPhase(13, BowelsBossFightStages.MOVE_PODIUM).addPhase(14, BowelsBossFightStages.MOB_WAVE_3).addPhase(15, BowelsBossFightStages.PROTECT_IDLE).addPhase(16, BowelsBossFightStages.IDLE).addPhase(17, BowelsBossFightStages.DEATH).addPhase(18, BowelsBossFightStages.IDLE);
    }

    public CommandBlockEntity(Level world, WitherStormEntity owner, double x, double y, double z) {
        this((EntityType<? extends CommandBlockEntity>)(EntityType)(EntityType)WitherStormModEntityTypes.COMMAND_BLOCK.get(), world);
        this.m_6034_(x, y, z);
        this.setState(State.PLAYING_DEAD);
        this.setMode(Mode.RIBS);
        this.setOwner(owner);
        this.setOwnerUUID((UUID)owner.m_20148_());
        this.m_146922_(owner.m_146908_());
        this.m_5618_(owner.f_20883_);
        this.m_5616_(owner.m_6080_());
    }

    public static AttributeSupplier.Builder createAttributes() {
        return LivingEntity.m_21183_().m_22268_(Attributes.f_22276_, 64.0).m_22268_(Attributes.f_22284_, 32.0).m_22268_(Attributes.f_22285_, 32.0).m_22268_(Attributes.f_22278_, 1024.0).m_22268_(Attributes.f_22277_, 32.0);
    }

    private void createStructureHelpers() {
        this.ribStructure.add(new StructureAnimationHelper());
        this.ribStructure.add(new StructureAnimationHelper().setBaseRotationAngle(0f, 180f));
        this.ribStructure.add(new StructureAnimationHelper().setBaseRotationAngle(0f, 145f));
        this.ribStructure.add(new StructureAnimationHelper().setBaseRotationAngle(0f, 35f));
        this.ribStructure.add(new StructureAnimationHelper().setBaseRotationAngle(0f, -35f));
        this.ribStructure.add(new StructureAnimationHelper().setBaseRotationAngle(0f, 215f));
    }

    public void m_8119_() {
        if (!this.m_9236_().f_46443_) {
            this.f_19804_.m_135381_(PHASE_KEY, Integer.valueOf(((BossfightManager<CommandBlockEntity>)(BossfightManager)this.getBossfightManager()).getCurrentPhaseIndex()));
            int interval = (int)(this.m_21223_() / this.m_21233_() * 80f);
            int secondaryInterval = (int)(this.m_21223_() / this.m_21233_() * 16f);
            if (!this.tracking.isEmpty() && this.m_21223_() < this.m_21233_() && interval > 0 && this.f_19797_ % interval == 0) {
                this.dropClusterFromCeiling();
            }
            if (!this.tracking.isEmpty() && this.m_21223_() < this.m_21233_() && secondaryInterval > 0 && this.f_19797_ % secondaryInterval == 0) {
                this.dropAdditionalClustersFromCeiling();
            }
            int mobSpawnerTimer = 100;
            if (WorldUtil.areaLoaded((Level)this.m_9236_(), (BlockPos)this.m_20183_(), 8)) {
                if (this.getState().equals(State.BOSSFIGHT)) {
                    if (this.m_9236_().m_46472_().m_135782_().equals(WitherStormMod.bowelsLocation())) {
                        if (this.f_19797_ % mobSpawnerTimer == 0) {
                            if (this.f_19796_.m_188500_() <= 0.25) {
                                this.summonRandomBowelsMobNearPlayer(8, 16, (SimpleWeightedRandomList<EntityType<? extends Mob>>)(SimpleWeightedRandomList)IDLE_BOWELS_MOBS);
                            }
                        }
                    }
                }
            }
        }
        super.m_8119_();
        this.findOwner();
        this.getState().tick(this);
        this.modeAnimO = this.modeAnim;
        this.protectionYOffsetO = this.protectionYOffset;
        ((List<StructureAnimationHelper>)(List)this.getStructures()).forEach(StructureAnimationHelper::tick);
        if (!this.m_9236_().f_46443_) {
            this.tentacleStructure.findTentacles((ServerLevel)this.m_9236_());
            this.bossInfo.m_142711_(this.m_21223_() / this.m_21233_());
            Iterator var1 = this.outsideBossBarViewers.iterator();
            while (true) {
                if (!var1.hasNext()) break;
                ServerPlayer player = (ServerPlayer)var1.next();
                if (!this.m_21224_() && this.m_21223_() < this.m_21233_()) {
                    this.bossInfo.m_6543_(player);
                } else {
                    this.bossInfo.m_6539_(player);
                }
            }
            if (this.getOwner() == null || this.getOwner().getBowelsCommandBlock() != this) {
                var1 = this.outsideBossBarViewers.iterator();
                while (true) {
                    if (!var1.hasNext()) break;
                    ServerPlayer player = (ServerPlayer)var1.next();
                    this.bossInfo.m_6539_(player);
                }
                this.outsideBossBarViewers.clear();
            }
        }
        if (this.hitGlareTime > 0) {
            this.hitGlareTime = this.hitGlareTime - 1;
        }
    }

    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(STATE, State.IDLE);
        this.f_19804_.m_135372_(MODE, Mode.NONE);
        this.f_19804_.m_135372_(OWNER_UUID, Optional.empty());
        this.f_19804_.m_135372_(PHASE_KEY, Integer.valueOf(0));
    }

    public void m_7380_(@NotNull CompoundTag compound) {
        super.m_7380_(compound);
        compound.m_128405_("Mode", this.getMode().ordinal());
        compound.m_128405_("State", this.getState().ordinal());
        compound.m_128405_("StateTicks", this.stateTicks);
        compound.m_128405_("ModeAnim", this.modeAnim);
        compound.m_128350_("YOffset", this.protectionYOffset);
        compound.m_128350_("YBodyRot", this.f_20883_);
        compound.m_128365_("Structures", this.writeStructures());
        if (this.getOwnerUUID() != null) {
            compound.m_128362_("OwnerUUID", (UUID)this.getOwnerUUID());
        }
        this.tentacleStructure.addSaveData(compound);
        if (this.podiumCluster != null && this.podiumCluster.m_6084_()) {
            compound.m_128362_("PodiumCluster", (UUID)this.podiumCluster.m_20148_());
        }
        compound.m_128365_("BossfightManager", this.bossfightManager.write());
    }

    public void m_7378_(@NotNull CompoundTag compound) {
        super.m_7378_(compound);
        this.protectionYOffsetO = this.protectionYOffset;
        int mode = compound.m_128451_("Mode");
        if (mode >= 0 && mode < Mode.values().length) {
            this.setMode(Mode.values()[mode]);
        }
        int state = compound.m_128451_("State");
        if (state >= 0 && state < State.values().length) {
            this.setState(State.values()[state]);
        }
        this.stateTicks = compound.m_128451_("StateTicks");
        this.modeAnim = compound.m_128451_("ModeAnim");
        this.modeAnimO = this.modeAnim;
        this.protectionYOffset = compound.m_128457_("YOffset");
        this.m_5618_(compound.m_128457_("YBodyRot"));
        this.readStructures((ListTag)compound.m_128437_("Structures", 10));
        if (compound.m_128441_("OwnerUUID")) {
            this.setOwnerUUID((UUID)compound.m_128342_("OwnerUUID"));
        }
        this.tentacleStructure.readSaveData(compound);
        if (compound.m_128441_("PodiumCluster")) {
            this.podiumClusterUUID = compound.m_128342_("PodiumCluster");
        }
        if (compound.m_128441_("BossfightManager")) {
            this.bossfightManager.read((CompoundTag)compound.m_128469_("BossfightManager"));
        }
    }

    public Mode getMode() {
        return (Mode)this.f_19804_.m_135370_(MODE);
    }

    public void setMode(Mode mode) {
        this.f_19804_.m_135381_(MODE, mode);
    }

    public State getState() {
        return (State)this.f_19804_.m_135370_(STATE);
    }

    public void setState(State state) {
        this.f_19804_.m_135381_(STATE, state);
        this.initState();
    }

    private void initState() {
        this.getState().init(this);
    }

    public void nextState() {
        if (this.getState().ordinal() + 1 < State.values().length) {
            this.setState(State.values()[this.getState().ordinal() + 1]);
        }
    }

    public void setLuringPlayer(@Nullable Player player) {
        this.toLure = player;
    }

    public @Nullable Player getLuringPlayer() {
        return this.toLure;
    }

    public void m_7350_(@NotNull EntityDataAccessor<?> parameter) {
        super.m_7350_((EntityDataAccessor)parameter);
        if (((EntityDataAccessor)parameter).equals(STATE)) {
            this.initState();
        }
        if (((EntityDataAccessor)parameter).equals(MODE)) {
            this.getMode().init(this, (State)this.getState());
        }
    }

    public BlockState getBlockState() {
        return (BlockState)Blocks.f_50272_.m_49966_().m_61124_(BlockStateProperties.f_61372_, this.m_6350_());
    }

    public int m_213860_() {
        return 10;
    }

    @NotNull
    public @NotNull AABB m_6921_() {
        return this.m_20191_().m_82400_(20.0);
    }

    public void m_147240_(double strength, double x, double z) {
    }

    public boolean m_6128_() {
        return true;
    }

    public boolean m_6469_(DamageSource source, float amount) {
        if (source.m_269533_(DamageTypeTags.f_268738_)) {
            return super.m_6469_(source, amount);
        }
        boolean flag = false;
        Entity var5 = source.m_7640_();
        if (var5 instanceof LivingEntity) {
            LivingEntity entity = (LivingEntity)var5;
            ItemStack stack = entity.m_21205_();
            if (stack.m_204117_(WitherStormModItemTags.COMMAND_BLOCK_TOOLS) || stack.canPerformAction(WitherStormModToolActions.COMMAND_BLOCK_DAMAGE)) {
                this.m_5496_((SoundEvent)WitherStormModSoundEvents.COMMAND_BLOCK_HIT.get(), 4f, 1f);
                if (!(!this.isVulnerable(source))) {
                    boolean hurt = false;
                    float health = this.m_21223_() - this.m_21233_() / 4f;
                    if (health <= 0f) {
                        hurt = super.m_6469_(source, 3.4028235e38f);
                    } else {
                        this.m_21153_(health);
                        hurt = true;
                    }
                    if (!this.m_9236_().f_46443_) {
                        if (hurt) {
                            if (!this.m_21224_()) {
                                ((BossfightManager<CommandBlockEntity>)(BossfightManager)this.getBossfightManager()).goToNextPhase();
                                WitherStormEntity owner = this.getOwner();
                                if (owner != null) {
                                    if (owner.m_6084_()) {
                                        owner.getSegmentsManager().ifPresent(this::lambda$hurt$1);
                                        owner.getTrackedEntities().clearAndMakeAllFall();
                                        int i = 0;
                                        while (true) {
                                            if (i >= owner.getTotalHeads()) break;
                                            if (this.f_19796_.m_188501_() <= 0.6f) {
                                                i++;
                                                continue;
                                            }
                                            owner.getHeadManager().getHead(i).hurt(null, owner.getHeadManager().getHeadInjuryTime());
                                            i++;
                                        }
                                        this.m_5496_((SoundEvent)WitherStormModSoundEvents.COMMAND_BLOCK_DAMAGE.get(), 16f, 1f);
                                        this.m_5496_((SoundEvent)WitherStormModSoundEvents.COMMAND_BLOCK_CRACKS.get(), 16f, 1f);
                                    }
                                }
                            }
                        }
                    }
                    if (this.m_9236_().f_46443_) {
                        for (int i = 0; i < 100; i++) {
                            double x = (double)(this.f_19796_.m_188501_() - 0.5f);
                            double y = (double)(this.f_19796_.m_188501_() - 0.5f);
                            double z = (double)(this.f_19796_.m_188501_() - 0.5f);
                            Vec3 pos = this.m_20191_().m_82399_();
                            this.m_9236_().m_7107_((ParticleOptions)WitherStormModParticleTypes.COMMAND_BLOCK.get(), pos.f_82479_, pos.f_82480_, pos.f_82481_, x, y, z);
                        }
                        if (health > 0f) {
                            this.hitGlareTime = 60;
                        }
                    }
                    return hurt;
                }
                if (this.getState() != State.BOSSFIGHT) {
                    entity.m_147240_(1.0, this.m_20185_() - entity.m_20185_(), this.m_20189_() - entity.m_20189_());
                }
                flag = true;
            }
        }
        if ((source.m_269533_(DamageTypeTags.f_268415_)) ? (!(!this.getState().equals(State.PLAYING_DEAD))) : ((source.m_269533_(DamageTypeTags.f_268415_)) ? (!(!this.getState().equals(State.PLAYING_DEAD))) : (!(!flag) && (!(!this.getState().equals(State.PLAYING_DEAD)))))) {
            this.setState(State.REACTIVATING);
            return false;
        }
        return false;
    }

    public boolean isVulnerable(DamageSource source) {
        BossfightPhase<CommandBlockEntity> currentPhase = (BossfightPhase<CommandBlockEntity>)(BossfightPhase)this.getCurrentPhase();
        return !(this.getState() != State.BOSSFIGHT) && (!(this.m_6673_(source)) && (!(!currentPhase.equals(BowelsBossFightStages.IDLE)) && (!(currentPhase.equals(BowelsBossFightStages.PROTECT_IDLE)))));
    }

    @NotNull
    public @NotNull Iterable<ItemStack> m_6168_() {
        return (Iterable<ItemStack>)(Iterable)Collections.emptyList();
    }

    @NotNull
    public @NotNull ItemStack m_6844_(@NotNull EquipmentSlot slot) {
        return ItemStack.f_41583_;
    }

    public void m_8061_(@NotNull EquipmentSlot slot, @NotNull ItemStack stack) {
    }

    @NotNull
    public @NotNull HumanoidArm m_5737_() {
        return HumanoidArm.RIGHT;
    }

    public boolean m_20068_() {
        return true;
    }

    public boolean m_6094_() {
        return false;
    }

    public boolean m_5829_() {
        return true;
    }

    public void m_7334_(@NotNull Entity entity) {
    }

    public void m_5997_(double x, double y, double z) {
    }

    protected float m_6431_(@NotNull Pose pose, @NotNull EntityDimensions size) {
        return 0.5f;
    }

    public float getModeAnim(float partialTicks) {
        return Mth.m_14179_(partialTicks, (float)this.modeAnimO, (float)this.modeAnim);
    }

    public List<StructureAnimationHelper> getRibStructure() {
        return (List<StructureAnimationHelper>)(List)this.ribStructure;
    }

    public TentacleManager getTentacleStructure() {
        return this.tentacleStructure;
    }

    public List<StructureAnimationHelper> getStructures() {
        return new ArrayList((List<StructureAnimationHelper>)(List)this.getRibStructure());
    }

    public TargetingConditions searchablePlayersPredicate() {
        return TargetingConditions.m_148353_().m_26888_(SEARCHABLE_PLAYER_SELECTOR).m_26883_(6.0);
    }

    public void lerpStructureBaseRotTo(List<StructureAnimationHelper> structure, float xRot, float yRot, int steps) {
        Iterator var5 = structure.iterator();
        while (true) {
            if (!var5.hasNext()) break;
            StructureAnimationHelper helper = (StructureAnimationHelper)var5.next();
            helper.lerpBaseTo(this, xRot, yRot, steps);
        }
    }

    public void lerpStructureRotTo(List<StructureAnimationHelper> structure, float xRot, float yRot, int steps) {
        Iterator var5 = structure.iterator();
        while (true) {
            if (!var5.hasNext()) break;
            StructureAnimationHelper helper = (StructureAnimationHelper)var5.next();
            helper.lerpTo(this, xRot, yRot, steps);
        }
    }

    public void setProtectionYOffsetAndO(float offset) {
        this.protectionYOffset = offset;
        this.protectionYOffsetO = offset;
    }

    public void setProtectionYOffset(float offset) {
        this.protectionYOffset = offset;
    }

    public float getProtectionYOffset() {
        return this.protectionYOffset;
    }

    public float lerpProtectionYOffset(float partialTicks) {
        return Mth.m_14179_(partialTicks, this.protectionYOffsetO, this.protectionYOffset);
    }

    public int getStateTicks() {
        return this.stateTicks;
    }

    public Tag writeStructures() {
        ListTag structures = new ListTag();
        Iterator var2 = ((List<StructureAnimationHelper>)(List)this.getRibStructure()).iterator();
        while (true) {
            if (!var2.hasNext()) break;
            StructureAnimationHelper helper = (StructureAnimationHelper)var2.next();
            CompoundTag ribStructure = new CompoundTag();
            helper.write(ribStructure);
            structures.add(ribStructure);
        }
        return structures;
    }

    public void readStructures(ListTag list) {
        int i = 0;
        while (true) {
            if (i >= list.size()) break;
            CompoundTag ribStructure = list.m_128728_(i);
            if (i >= ((List<StructureAnimationHelper>)(List)this.getRibStructure()).size()) {
                i++;
                continue;
            }
            ((StructureAnimationHelper)((List<StructureAnimationHelper>)(List)this.getRibStructure()).get(i)).read(ribStructure);
            i++;
        }
    }

    public void writeData(FriendlyByteBuf buffer) {
        buffer.writeInt(this.stateTicks);
        buffer.writeInt(this.modeAnim);
        buffer.writeFloat(this.protectionYOffset);
        Iterator var2 = ((List<StructureAnimationHelper>)(List)this.getStructures()).iterator();
        while (true) {
            if (!var2.hasNext()) break;
            StructureAnimationHelper helper = (StructureAnimationHelper)var2.next();
            helper.writeBuffer(buffer);
        }
    }

    public void readData(FriendlyByteBuf buffer) {
        this.stateTicks = buffer.readInt();
        this.modeAnim = buffer.readInt();
        this.modeAnimO = this.modeAnim;
        this.protectionYOffset = buffer.readFloat();
        this.protectionYOffsetO = this.protectionYOffset;
        Iterator var2 = ((List<StructureAnimationHelper>)(List)this.getStructures()).iterator();
        while (true) {
            if (!var2.hasNext()) break;
            StructureAnimationHelper helper = (StructureAnimationHelper)var2.next();
            helper.readBuffer(buffer);
        }
    }

    public void findOwner() {
        if (this.getOwnerUUID() != null) {
            if (this.getOwner() == null) {
                if (this.getState() != State.BOSSFIGHT) {
                    Iterator var1 = this.m_9236_().m_45976_(WitherStormEntity.class, this.m_20191_().m_82400_(100.0)).iterator();
                    while (true) {
                        if (!var1.hasNext()) break;
                        WitherStormEntity entity = (WitherStormEntity)var1.next();
                        if (!entity.m_20148_().equals(this.getOwnerUUID())) {
                            continue;
                        }
                        this.setOwner(entity);
                        entity.getPlayDeadManager().setCommandBlock(this);
                    }
                } else {
                    if (!this.m_9236_().f_46443_) {
                        MinecraftServer server = this.m_9236_().m_7654_();
                        Iterator var2 = server.m_129785_().iterator();
                        while (true) {
                            if (!var2.hasNext()) break;
                            Level level = (Level)var2.next();
                            Entity entity = ((ServerLevel)level).m_8791_(this.getOwnerUUID());
                            if (entity instanceof WitherStormEntity) {
                                this.setOwner((WitherStormEntity)entity);
                                break;
                            }
                        }
                    }
                }
            }
        }
    }

    public void setOwner(@Nullable WitherStormEntity entity) {
        this.owner = entity;
        if (entity != null) {
            this.setOwnerUUID((UUID)entity.m_20148_());
            this.getState().initWithOwner(entity, this);
        } else {
            this.setOwnerUUID(null);
        }
    }

    public @Nullable WitherStormEntity getOwner() {
        return this.owner;
    }

    public @Nullable UUID getOwnerUUID() {
        return (UUID)((Optional)this.f_19804_.m_135370_(OWNER_UUID)).orElse(null);
    }

    public void setOwnerUUID(@Nullable UUID uuid) {
        this.f_19804_.m_135381_(OWNER_UUID, Optional.ofNullable(uuid));
    }

    @NotNull
    public @NotNull Packet<ClientGamePacketListener> m_5654_() {
        WitherStormModPacketHandlers.MAIN.send(PacketDistributor.TRACKING_ENTITY.with(this::lambda$getAddEntityPacket$2), new ModeAnimationMessage(this.m_19879_(), this.modeAnim));
        return (Packet<ClientGamePacketListener>)(Packet)super.m_5654_();
    }

    public void onAddedToWorld() {
        super.onAddedToWorld();
        if (!this.m_9236_().f_46443_) {
            this.tentacleStructure.createTentacles();
        }
    }

    public void onRemovedFromWorld() {
        super.onRemovedFromWorld();
    }

    public void m_6667_(@NotNull DamageSource source) {
        if (!this.m_9236_().f_46443_ && this.getState() == State.BOSSFIGHT && ((BossfightManager<CommandBlockEntity>)(BossfightManager)this.getBossfightManager()).getCurrentPhase() != BowelsBossFightStages.DEATH) {
            ((BossfightManager<CommandBlockEntity>)(BossfightManager)this.getBossfightManager()).setCurrentFromNextInOrder(BowelsBossFightStages.DEATH);
        }
        this.killer = this.m_21232_();
        super.m_6667_(source);
    }

    protected void m_6153_() {
        block114: {
            if (((BossfightPhase<CommandBlockEntity>)(BossfightPhase)this.getCurrentPhase()).equals(BowelsBossFightStages.DEATH)) {
                this.specialDeathTime = this.specialDeathTime + 1;
                if (this.m_9236_().f_46443_) break block114;
                if (this.specialDeathTime > 160) {
                    ((BossfightManager<CommandBlockEntity>)(BossfightManager)this.getBossfightManager()).goToNextPhase();
                } else {
                    this.dropClusterFromCeiling();
                }
                if (this.specialDeathTime <= 240) break block114;
                this.tentacleStructure.killTentacles();
                this.m_142687_(Entity.RemovalReason.KILLED);
            } else {
                super.m_6153_();
                if (!this.m_9236_().f_46443_) {
                    if (this.f_20919_ >= 20) {
                        this.tentacleStructure.removeTentacles();
                    }
                }
            }
        }
    }

    private void dropClusterFromCeiling() {
        if (WorldUtil.areaLoaded((Level)this.m_9236_(), (BlockPos)this.m_20183_(), 2)) {
            float angle = 6.2831855f * this.f_19796_.m_188501_();
            float dist = 8f + this.f_19796_.m_188501_() * 24f;
            int x = Mth.m_14143_(Mth.m_14089_(angle) * dist) + this.m_146903_();
            int z = Mth.m_14143_(Mth.m_14031_(angle) * dist) + this.m_146907_();
            int y = WorldUtil.getCeilingStartingAt((Level)this.m_9236_(), this.m_146904_() + 10, x, z);
            BlockPos pos = new BlockPos(x, y, z);
            if (this.m_9236_().m_46859_((BlockPos)pos.m_7495_())) {
                BlockClusterEntity cluster = (BlockClusterEntity)((EntityType)WitherStormModEntityTypes.BLOCK_CLUSTER.get()).m_20615_(this.m_9236_());
                if (!($assertionsDisabled) && (!(cluster != null))) {
                    throw new AssertionError();
                }
                cluster.populateWithRadius(pos, 1f, CommandBlockEntity::lambda$dropClusterFromCeiling$3);
                cluster.setRotationDelta(new Vec2(10f * (this.f_19796_.m_188501_() - 0.5f), 10f * (this.f_19796_.m_188501_() - 0.5f)));
                cluster.setAntiStacking(true);
                this.m_9236_().m_7967_(cluster);
            }
        }
    }

    private void dropAdditionalClustersFromCeiling() {
        if (WorldUtil.areaLoaded((Level)this.m_9236_(), (BlockPos)this.m_20183_(), 8)) {
            for (int i = 0; i < 128; i++) {
                float angle = 6.2831855f * this.f_19796_.m_188501_();
                float dist = 32f + this.f_19796_.m_188501_() * 80f;
                int x = Mth.m_14143_(Mth.m_14089_(angle) * dist) + this.m_146903_();
                int z = Mth.m_14143_(Mth.m_14031_(angle) * dist) + this.m_146907_();
                int y = WorldUtil.getCeilingStartingAt((Level)this.m_9236_(), this.m_146904_() + (this.f_19796_.m_188503_(49) - 24), x, z);
                BlockPos pos = new BlockPos(x, y, z);
                if (this.m_9236_().m_46859_((BlockPos)pos.m_7495_())) {
                    BlockClusterEntity cluster = (BlockClusterEntity)((EntityType)WitherStormModEntityTypes.BLOCK_CLUSTER.get()).m_20615_(this.m_9236_());
                    if (!($assertionsDisabled) && (!(cluster != null))) {
                        throw new AssertionError();
                    }
                    cluster.populateWithRadius(pos, 1f, CommandBlockEntity::lambda$dropAdditionalClustersFromCeiling$4);
                    cluster.setRotationDelta(new Vec2(10f * (this.f_19796_.m_188501_() - 0.5f), 10f * (this.f_19796_.m_188501_() - 0.5f)));
                    cluster.setAntiStacking(true);
                    this.m_9236_().m_7967_(cluster);
                    break;
                }
            }
        }
    }

    public BossfightManager<CommandBlockEntity> getBossfightManager() {
        return (BossfightManager<CommandBlockEntity>)(BossfightManager)this.bossfightManager;
    }

    public void m_6457_(@NotNull ServerPlayer player) {
        super.m_6457_(player);
        this.bossInfo.m_6543_(player);
        this.tracking.add(player);
    }

    public void m_6452_(@NotNull ServerPlayer player) {
        super.m_6452_(player);
        this.bossInfo.m_6539_(player);
        this.tracking.remove(player);
    }

    public SoundEvent getBossTheme() {
        return (SoundEvent)WitherStormModSoundEvents.WITHER_STORM_FINAL_BOSS_THEME.get();
    }

    public boolean shouldPlayBossTheme() {
        return !(!BossThemeEntity.super.shouldPlayBossTheme()) && (!(this.m_21223_() >= this.m_21233_()) && (!(this.getState() != State.BOSSFIGHT)));
    }

    public Vec3 getPosition() {
        return this.m_20182_();
    }

    public boolean isStillAlive() {
        return this.m_6084_();
    }

    public int priority() {
        return 3;
    }

    public int getFadeTime() {
        return 40;
    }

    public boolean checkConfig() {
        return ((Boolean)WitherStormModConfig.CLIENT.playWitherStormTheme.get()).booleanValue();
    }

    public void createPodiumCluster() {
        if (this.podiumCluster == null) {
            if (this.podiumClusterUUID == null) {
                BlockClusterEntity cluster = (BlockClusterEntity)((EntityType)WitherStormModEntityTypes.BLOCK_CLUSTER.get()).m_20615_(this.m_9236_());
                BlockPos bottomCorner = new BlockPos(-5, -13, -5).m_121955_(this.m_20183_());
                if (!($assertionsDisabled) && (!(cluster != null))) {
                    throw new AssertionError();
                }
                cluster.populate(bottomCorner, (BlockPos)bottomCorner.m_7918_(10, 19, 10), CommandBlockEntity::lambda$createPodiumCluster$5);
                cluster.setResetGravityOnLoad(false);
                cluster.setPhysics(false);
                cluster.m_20242_(true);
                cluster.setForceRender(true);
                this.m_9236_().m_7967_(cluster);
                this.podiumCluster = cluster;
            }
        }
    }

    public void movePodiumCluster(Vec3 delta) {
        if (this.podiumCluster != null) {
            this.podiumCluster.m_20256_(delta);
        }
    }

    public void findPodiumCluster() {
        if (!this.m_9236_().f_46443_) {
            if (this.podiumClusterUUID != null) {
                if (this.podiumCluster == null) {
                    ServerLevel serverWorld = (ServerLevel)this.m_9236_();
                    Entity entity = serverWorld.m_8791_(this.podiumClusterUUID);
                    if (entity instanceof BlockClusterEntity) {
                        this.podiumCluster = (BlockClusterEntity)entity;
                    }
                }
            }
        }
    }

    public @Nullable BlockClusterEntity getPodiumCluster() {
        return this.podiumCluster;
    }

    public @Nullable Mob summonRandomBowelsMobNearPlayer(int minRadius, int maxRadius, SimpleWeightedRandomList<EntityType<? extends Mob>> types) {
        ServerLevel world = (ServerLevel)this.m_9236_();
        List<ServerPlayer> players = (List<ServerPlayer>)(List)world.m_45976_(ServerPlayer.class, this.m_20191_().m_82400_(128.0));
        Iterator var6 = players.iterator();
        while (true) {
            if (!var6.hasNext()) break;
            ServerPlayer player = (ServerPlayer)var6.next();
            Mob entity = (Mob)((EntityType)Objects.requireNonNull((EntityType)types.m_216820_(this.f_19796_).orElse(null))).m_20615_(world);
            if (!($assertionsDisabled) && (!(entity != null))) {
                throw new AssertionError();
            }
            BlockPos playerPos = player.m_20183_();
            BlockPos randomPos = this.getRandomPosAroundPlayer((EntityType<?>)(EntityType)entity.m_6095_(), playerPos, minRadius, maxRadius, 10);
            if (randomPos == null) {
                continue;
            }
            if (!this.hasEnoughSpace(entity, randomPos)) {
                continue;
            }
            entity.m_6034_((double)randomPos.m_123341_() + 0.5, (double)(randomPos.m_123342_() + 1), (double)randomPos.m_123343_() + 0.5);
            ForgeEventFactory.onFinalizeSpawn(entity, world, world.m_6436_(randomPos), MobSpawnType.EVENT, null, null);
            if (entity instanceof Monster || entity instanceof AbstractGolem) {
                this.addSpeedAttribute(entity);
            }
            this.addHealthAttribute(entity);
            entity.m_8032_();
            entity.m_21373_();
            world.m_8767_((SimpleParticleType)WitherStormModParticleTypes.COMMAND_BLOCK.get(), entity.m_20185_(), entity.m_20188_(), entity.m_20189_(), 20, this.f_19796_.m_188583_(), this.f_19796_.m_188583_(), this.f_19796_.m_188583_(), 0.2);
            world.m_8767_(ParticleTypes.f_123755_, entity.m_20185_(), entity.m_20188_(), entity.m_20189_(), 20, this.f_19796_.m_188583_(), this.f_19796_.m_188583_(), this.f_19796_.m_188583_(), 0.01);
            world.m_47205_(entity);
            return entity;
        }
        return null;
    }

    public @Nullable BlockPos getRandomPosAroundPlayer(EntityType<?> type, BlockPos playerPos, int minDistance, int maxDistance, int attempts) {
        int a = 0;
        while (a < attempts) {
            int x = playerPos.m_123341_() + this.f_19796_.m_188503_(maxDistance * 2 + 1) - maxDistance;
            int y = playerPos.m_123342_() + this.f_19796_.m_188503_(maxDistance);
            int z = playerPos.m_123343_() + this.f_19796_.m_188503_(maxDistance * 2 + 1) - maxDistance;
            BlockPos pos = new BlockPos(x, y, z);
            double distanceSquared = playerPos.m_123331_(pos);
            if (distanceSquared >= (double)(minDistance * minDistance)) {
                if (distanceSquared > (double)(maxDistance * maxDistance)) {
                    a++;
                    continue;
                }
                for (int i = 0; i < 30; i++) {
                    if (!this.m_9236_().m_8055_(pos.m_7495_()).m_60713_(Blocks.f_50016_)) break;
                    pos = pos.m_7495_();
                }
                if (!NaturalSpawner.m_47051_(SpawnPlacements.Type.ON_GROUND, (LevelReader)this.m_9236_(), pos, (EntityType)type)) {
                    a++;
                    continue;
                }
                if (Math.sqrt(playerPos.m_123331_(pos)) <= 6.0) {
                    a++;
                    continue;
                }
                return pos;
            }
            a++;
        }
        return null;
    }

    public @Nullable Mob summonRandomMob(int diameter, SimpleWeightedRandomList<EntityType<? extends Mob>> types) {
        ServerLevel world = (ServerLevel)this.m_9236_();
        Mob entity = (Mob)((EntityType)types.m_216820_(this.f_19796_).orElse(null)).m_20615_(world);
        BlockPos pos = this.getRandomNearbyPos((EntityType<?>)(EntityType)entity.m_6095_(), diameter, 5);
        if (pos != null) {
            if (this.hasEnoughSpace(entity, pos)) {
                entity.m_6034_((double)pos.m_123341_() + 0.5, (double)(pos.m_123342_() + 1), (double)pos.m_123343_() + 0.5);
                ForgeEventFactory.onFinalizeSpawn(entity, world, world.m_6436_(pos), MobSpawnType.EVENT, null, null);
                if (entity instanceof Monster || entity instanceof AbstractGolem) {
                    this.addSpeedAttribute(entity);
                }
                this.addHealthAttribute(entity);
                entity.m_8032_();
                entity.m_21373_();
                entity.m_21530_();
                world.m_8767_((SimpleParticleType)WitherStormModParticleTypes.COMMAND_BLOCK.get(), entity.m_20185_(), entity.m_20188_(), entity.m_20189_(), 20, this.f_19796_.m_188583_(), this.f_19796_.m_188583_(), this.f_19796_.m_188583_(), 0.2);
                world.m_8767_(ParticleTypes.f_123755_, entity.m_20185_(), entity.m_20188_(), entity.m_20189_(), 20, this.f_19796_.m_188583_(), this.f_19796_.m_188583_(), this.f_19796_.m_188583_(), 0.01);
                world.m_47205_(entity);
                return entity;
            }
        }
        return null;
    }

    public @Nullable BlockPos getRandomNearbyPos(EntityType<?> type, int diameter, int attempts) {
        BlockPos pos = null;
        BlockPos start = this.m_20183_();
        for (int i = 0; i < attempts; i++) {
            int x = start.m_123341_() + this.f_19796_.m_188503_(diameter) - diameter / 2;
            int z = start.m_123343_() + this.f_19796_.m_188503_(diameter) - diameter / 2;
            int y = start.m_123342_();
            BlockPos currentPos = new BlockPos(x, y, z);
            for (int j = 0; j < 30; j++) {
                if (!this.m_9236_().m_8055_(currentPos.m_7495_()).m_60713_(Blocks.f_50016_)) break;
                currentPos = currentPos.m_7495_();
            }
            if (NaturalSpawner.m_47051_(SpawnPlacements.Type.ON_GROUND, (LevelReader)this.m_9236_(), currentPos, (EntityType)type) && Math.sqrt(this.m_20183_().m_123331_(currentPos)) > 6.0) {
                pos = currentPos;
                break;
            }
        }
        return pos;
    }

    private void addHealthAttribute(Mob mob) {
        ((AttributeInstance)Objects.requireNonNull(mob.m_21051_(Attributes.f_22276_))).m_22125_(new AttributeModifier("194fec31-b36e-41fc-ad72-02a5cb891def", -((mob.m_217043_().m_188500_() + 0.5) * 2.0), AttributeModifier.Operation.ADDITION));
    }

    private void addSpeedAttribute(Mob mob) {
        if (mob instanceof SickenedVindicator || mob instanceof SickenedIronGolem) {
            ((AttributeInstance)Objects.requireNonNull(mob.m_21051_(Attributes.f_22279_))).m_22125_(new AttributeModifier("5965c24d-8ac1-4f04-92ee-3d2724f976e8", -0.08, AttributeModifier.Operation.ADDITION));
        } else {
            ((AttributeInstance)Objects.requireNonNull(mob.m_21051_(Attributes.f_22279_))).m_22125_(new AttributeModifier("5965c24d-8ac1-4f04-92ee-3d2724f976e8", -0.06, AttributeModifier.Operation.ADDITION));
        }
    }

    private boolean hasEnoughSpace(Entity entity, BlockPos spawnPos) {
        Iterator var3 = BlockPos.m_121940_(spawnPos, spawnPos.m_121955_(BlockPos.m_274561_((double)entity.m_20205_(), (double)entity.m_20206_(), (double)entity.m_20205_()))).iterator();
        while (true) {
            if (!var3.hasNext()) break;
            BlockPos pos = (BlockPos)var3.next();
            if (this.m_9236_().m_8055_(pos).m_60812_(this.m_9236_(), pos).m_83281_()) {
                continue;
            }
            return false;
        }
        return true;
    }

    public BossfightPhase<CommandBlockEntity> getCurrentPhase() {
        if (this.m_9236_().f_46443_) {
            return (BossfightPhase<CommandBlockEntity>)(BossfightPhase)((BossfightManager<CommandBlockEntity>)(BossfightManager)this.getBossfightManager()).getPhase(((Integer)this.f_19804_.m_135370_(PHASE_KEY)).intValue());
        }
        return (BossfightPhase<CommandBlockEntity>)(BossfightPhase)((BossfightManager<CommandBlockEntity>)(BossfightManager)this.getBossfightManager()).getCurrentPhase();
    }

    public int getSpecialDeathTime() {
        return this.specialDeathTime;
    }

    protected float m_6121_() {
        return 4f;
    }

    protected SoundEvent m_7975_(@NotNull DamageSource source) {
        return (SoundEvent)WitherStormModSoundEvents.COMMAND_BLOCK_DAMAGE.get();
    }

    protected SoundEvent m_5592_() {
        return (SoundEvent)WitherStormModSoundEvents.COMMAND_BLOCK_DEATH.get();
    }

    public float m_6100_() {
        return 1f;
    }

    public boolean m_6149_() {
        return false;
    }

    protected boolean m_20073_() {
        return false;
    }

    public int getHitGlareTime() {
        return this.hitGlareTime;
    }

    public List<ServerPlayer> getOutsideBossBarViewers() {
        return (List<ServerPlayer>)(List)this.outsideBossBarViewers;
    }

    public void removeOutsideBossBarViewer(ServerPlayer player) {
        this.outsideBossBarViewers.remove(player);
        this.bossInfo.m_6539_(player);
    }

    public boolean m_7301_(@NotNull MobEffectInstance instance) {
        return false;
    }

    @NotNull
    public @NotNull PushReaction m_7752_() {
        return PushReaction.IGNORE;
    }

    static {
        $assertionsDisabled = !CommandBlockEntity.class.desiredAssertionStatus();
        STATE = (EntityDataAccessor<State>)(EntityDataAccessor)SynchedEntityData.m_135353_(CommandBlockEntity.class, WitherStormModDataSerializers.STATE_ENUM);
        MODE = (EntityDataAccessor<Mode>)(EntityDataAccessor)SynchedEntityData.m_135353_(CommandBlockEntity.class, WitherStormModDataSerializers.MODE_ENUM);
        OWNER_UUID = (EntityDataAccessor<Optional<UUID>>)(EntityDataAccessor)SynchedEntityData.m_135353_(CommandBlockEntity.class, EntityDataSerializers.f_135041_);
        PHASE_KEY = (EntityDataAccessor<Integer>)(EntityDataAccessor)SynchedEntityData.m_135353_(CommandBlockEntity.class, EntityDataSerializers.f_135028_);
        SEARCHABLE_PLAYER_SELECTOR = CommandBlockEntity::lambda$static$0;
        IDLE_BOWELS_MOBS = (SimpleWeightedRandomList<EntityType<? extends Mob>>)(SimpleWeightedRandomList)SimpleWeightedRandomList.m_146263_().m_146271_((EntityType)WitherStormModEntityTypes.SICKENED_ZOMBIE.get(), 10).m_146271_((EntityType)WitherStormModEntityTypes.SICKENED_SKELETON.get(), 10).m_146271_((EntityType)WitherStormModEntityTypes.SICKENED_SPIDER.get(), 6).m_146271_((EntityType)WitherStormModEntityTypes.SICKENED_CREEPER.get(), 1).m_146271_((EntityType)WitherStormModEntityTypes.SICKENED_CHICKEN.get(), 4).m_146271_((EntityType)WitherStormModEntityTypes.SICKENED_COW.get(), 4).m_146271_((EntityType)WitherStormModEntityTypes.SICKENED_PIG.get(), 4).m_146271_((EntityType)WitherStormModEntityTypes.SICKENED_PARROT.get(), 2).m_146271_((EntityType)WitherStormModEntityTypes.SICKENED_WOLF.get(), 1).m_146271_((EntityType)WitherStormModEntityTypes.SICKENED_CAT.get(), 1).m_146271_((EntityType)WitherStormModEntityTypes.SICKENED_BEE.get(), 1).m_146271_((EntityType)WitherStormModEntityTypes.SICKENED_PILLAGER.get(), 3).m_146271_((EntityType)WitherStormModEntityTypes.SICKENED_VINDICATOR.get(), 1).m_146271_((EntityType)WitherStormModEntityTypes.SICKENED_VILLAGER.get(), 3).m_146270_();
    }
}
