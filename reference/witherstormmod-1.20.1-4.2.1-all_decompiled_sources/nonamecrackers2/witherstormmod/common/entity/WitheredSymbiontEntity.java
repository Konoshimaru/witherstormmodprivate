/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

public class WitheredSymbiontEntity
extends net.minecraft.world.entity.monster.Monster
implements nonamecrackers2.witherstormmod.common.entity.BossThemeEntity {
    private static final net.minecraft.network.syncher.EntityDataAccessor<nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.BossfightStage> BOSSFIGHT_STAGE;
    private static final net.minecraft.network.syncher.EntityDataAccessor<nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType> SPELL_TYPE;
    private static final net.minecraft.network.syncher.EntityDataAccessor<java.lang.Boolean> NON_BOSS_MODE;
    private static final net.minecraft.network.syncher.EntityDataAccessor<java.lang.Boolean> RUSH_MODE;
    private static final net.minecraft.network.syncher.EntityDataAccessor<java.lang.Boolean> SHOULD_NOT_GO_OVER_HALF;
    public static final com.google.common.base.Predicate<net.minecraft.world.entity.LivingEntity> TARGET_PREDICATE;
    public static final com.google.common.base.Predicate<net.minecraft.world.entity.LivingEntity> MOB_TARGET_PREDICATE;
    public static final com.google.common.base.Predicate<net.minecraft.world.entity.LivingEntity> PULSE_PREDICATE;
    private static final net.minecraft.util.random.SimpleWeightedRandomList<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> SYMBIONT_NORMAL_MOBS;
    private static final net.minecraft.util.random.SimpleWeightedRandomList<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> SYMBIONT_HARDER_MOBS;
    private java.util.List<net.minecraft.world.entity.ai.goal.Goal> bossFightGoals;
    private net.minecraft.world.entity.ai.goal.MeleeAttackGoal attackGoal;
    private nonamecrackers2.witherstormmod.common.entity.goal.symbiont.PrepareSpellGoal prepareSpellGoal;
    private nonamecrackers2.witherstormmod.common.entity.goal.symbiont.UseSpellGoal useSpellGoal;
    private nonamecrackers2.witherstormmod.common.entity.goal.symbiont.SummonMobsGoal summonMobsGoal;
    private nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.DoNothingGoal doNothingGoal;
    private int stageTicks;
    private int spellCastingTime;
    private int nextSpellPickCount;
    private boolean isDoingSmash;
    private int smashAirTime;
    private java.util.List<net.minecraft.world.entity.LivingEntity> entitiesToThrow = new java.util.ArrayList();
    private int spellsUsed;
    private float crouchAnim;
    private float crouchAnimO;
    private final net.minecraft.server.level.ServerBossEvent bossInfo = new net.minecraft.server.level.ServerBossEvent(this.m_5446_(), net.minecraft.world.BossEvent.BossBarColor.PURPLE, net.minecraft.world.BossEvent.BossBarOverlay.PROGRESS);
    private int specialDeathTime;
    @javax.annotation.Nullable
    private java.util.UUID summoner;
    private int attackDelay;
    private java.util.List<net.minecraft.world.item.ItemStack> dropItems = (java.util.List<net.minecraft.world.item.ItemStack>)(java.util.List)com.google.common.collect.Lists.newArrayList();
    private float tearAlpha;
    private float tearAlphaO;
    private java.util.List<java.util.UUID> fightContributors = (java.util.List<java.util.UUID>)(java.util.List)com.google.common.collect.Lists.newArrayList();
    @javax.annotation.Nullable
    private nonamecrackers2.witherstormmod.api.common.ai.symbiont.SymbiontSpell spellInstance;
    static final /* synthetic */ boolean $assertionsDisabled;

    public WitheredSymbiontEntity(net.minecraft.world.entity.EntityType<? extends nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity> type, net.minecraft.world.level.Level world) {
        super(type, world);
        this.f_21364_ = 150;
        this.f_21365_ = new nonamecrackers2.witherstormmod.common.util.ConditionalLookController(this, nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity::lambda$new$3);
    }

    private static net.minecraft.world.entity.ai.targeting.TargetingConditions protectPredicate(double radius) {
        return net.minecraft.world.entity.ai.targeting.TargetingConditions.m_148353_().m_26883_(radius).m_26888_(nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity::lambda$protectPredicate$4);
    }

    public float getStepHeight() {
        return 1f;
    }

    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(BOSSFIGHT_STAGE, nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.BossfightStage.ATTACKING);
        this.f_19804_.m_135372_(SPELL_TYPE, (nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType)nonamecrackers2.witherstormmod.common.init.WitherStormModSymbiontSpellTypes.EMPTY.get());
        this.f_19804_.m_135372_(NON_BOSS_MODE, java.lang.Boolean.valueOf(false));
        this.f_19804_.m_135372_(RUSH_MODE, java.lang.Boolean.valueOf(false));
        this.f_19804_.m_135372_(SHOULD_NOT_GO_OVER_HALF, java.lang.Boolean.valueOf(true));
    }

    protected void m_8099_() {
        this.bossFightGoals = new java.util.ArrayList();
        this.attackGoal = new net.minecraft.world.entity.ai.goal.MeleeAttackGoal(this, 1.0, true);
        this.prepareSpellGoal = new nonamecrackers2.witherstormmod.common.entity.goal.symbiont.PrepareSpellGoal(this);
        this.useSpellGoal = new nonamecrackers2.witherstormmod.common.entity.goal.symbiont.UseSpellGoal(this);
        this.summonMobsGoal = new nonamecrackers2.witherstormmod.common.entity.goal.symbiont.SummonMobsGoal(this, SYMBIONT_NORMAL_MOBS, SYMBIONT_HARDER_MOBS);
        this.doNothingGoal = new nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.DoNothingGoal(this);
        this.bossFightGoals.add(this.attackGoal);
        this.bossFightGoals.add(this.prepareSpellGoal);
        this.bossFightGoals.add(this.useSpellGoal);
        this.bossFightGoals.add(this.summonMobsGoal);
        this.bossFightGoals.add(this.doNothingGoal);
        this.f_21345_.m_25352_(1, this.prepareSpellGoal);
        this.f_21345_.m_25352_(2, this.useSpellGoal);
        this.f_21345_.m_25352_(3, this.attackGoal);
        this.f_21345_.m_25352_(4, new net.minecraft.world.entity.ai.goal.FloatGoal(this));
        this.f_21345_.m_25352_(5, new net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal(this, 0.699999988079071));
        this.f_21345_.m_25352_(6, new net.minecraft.world.entity.ai.goal.LookAtPlayerGoal(this, net.minecraft.world.entity.player.Player.class, 6f));
        this.f_21345_.m_25352_(7, new net.minecraft.world.entity.ai.goal.RandomLookAroundGoal(this));
        this.f_21346_.m_25352_(1, (net.minecraft.world.entity.ai.goal.Goal)new net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal(this, new java.lang.Class[0]).m_26044_(new java.lang.Class[0]));
        this.f_21346_.m_25352_(2, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal(this, net.minecraft.world.entity.player.Player.class, 10, true, false, TARGET_PREDICATE));
        if (((java.lang.Boolean)nonamecrackers2.witherstormmod.common.config.WitherStormModConfig.SERVER.shouldSymbiontAttackMobs.get()).booleanValue()) {
            this.f_21346_.m_25352_(3, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal(this, net.minecraft.world.entity.Mob.class, 10, true, false, MOB_TARGET_PREDICATE));
        }
    }

    public void m_7380_(@org.jetbrains.annotations.NotNull net.minecraft.nbt.@org.jetbrains.annotations.NotNull CompoundTag compound) {
        super.m_7380_(compound);
        compound.m_128379_("IsNonBossMode", this.isNonBossMode());
        compound.m_128379_("IsRushMode", this.isRushMode());
        compound.m_128405_("Stage", this.getStage().ordinal());
        compound.m_128405_("StageTicks", this.getStageTicks());
        compound.m_128359_("Spell", (java.lang.String)((net.minecraft.resources.ResourceLocation)java.util.Objects.requireNonNull(((net.minecraftforge.registries.IForgeRegistry)nonamecrackers2.witherstormmod.api.common.registry.WitherStormModRegistries.SPELL_TYPES.get()).getKey(this.getSpell()), "Unregistered spell")).toString());
        compound.m_128405_("SpellCastingTicks", this.spellCastingTime);
        compound.m_128405_("NextSpellPick", this.nextSpellPickCount);
        compound.m_128379_("Smashing", this.isSmashing());
        compound.m_128405_("SmashAirTime", this.smashAirTime);
        compound.m_128405_("SpellsUsed", this.getSpellsUsed());
        if (this.summoner != null) {
            compound.m_128362_("Summoner", this.summoner);
        }
        compound.m_128405_("AttackDelay", this.attackDelay);
        if (!this.dropItems.isEmpty()) {
            net.minecraft.nbt.ListTag dropItems = new net.minecraft.nbt.ListTag();
            Iterator var3 = this.dropItems.iterator();
            while (true) {
                if (!var3.hasNext()) break;
                net.minecraft.world.item.ItemStack stack = (net.minecraft.world.item.ItemStack)var3.next();
                if (stack.m_41619_()) {
                    continue;
                }
                net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
                stack.m_41739_(tag);
                dropItems.add(tag);
            }
            compound.m_128365_("DropItems", dropItems);
        }
        compound.m_128379_("ShouldNotGoOverHalf", ((java.lang.Boolean)this.f_19804_.m_135370_(SHOULD_NOT_GO_OVER_HALF)).booleanValue());
        net.minecraft.nbt.ListTag fightContributors = new net.minecraft.nbt.ListTag();
        Iterator var3 = this.fightContributors.iterator();
        while (true) {
            if (!var3.hasNext()) break;
            java.util.UUID id = (java.util.UUID)var3.next();
            fightContributors.add(net.minecraft.nbt.NbtUtils.m_129226_(id));
        }
        compound.m_128365_("FightContributors", fightContributors);
    }

    public void m_7378_(@org.jetbrains.annotations.NotNull net.minecraft.nbt.@org.jetbrains.annotations.NotNull CompoundTag compound) {
        super.m_7378_(compound);
        if (compound.m_128441_("IsNonBossMode")) {
            this.setNonBossMode(compound.m_128471_("IsNonBossMode"));
        }
        if (compound.m_128441_("IsRushMode")) {
            this.setRushMode(compound.m_128471_("IsRushMode"));
        }
        if (compound.m_128441_("Stage")) {
            int ordinal = compound.m_128451_("Stage");
            if (ordinal >= 0) {
                if (ordinal < nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.BossfightStage.values().length) {
                    this.setStage(nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.BossfightStage.values()[ordinal]);
                }
            }
        }
        this.setStageTicks(compound.m_128451_("StageTicks"));
        if (compound.m_128425_("Spell", 8)) {
            java.lang.String rawId = compound.m_128461_("Spell");
            net.minecraft.resources.ResourceLocation loc = net.minecraft.resources.ResourceLocation.m_135820_(rawId);
            if (loc != null) {
                nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType type = (nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType)((net.minecraftforge.registries.IForgeRegistry)nonamecrackers2.witherstormmod.api.common.registry.WitherStormModRegistries.SPELL_TYPES.get()).getValue(loc);
                if (type != null) {
                    this.setSpell(type);
                }
            }
        }
        this.spellCastingTime = compound.m_128451_("SpellCastingTicks");
        this.nextSpellPickCount = compound.m_128451_("NextSpellPick");
        this.setSmashing(compound.m_128471_("Smashing"));
        this.smashAirTime = compound.m_128451_("SmashAirTime");
        this.spellsUsed = compound.m_128451_("SpellsUsed");
        if (compound.m_128441_("Summoner")) {
            this.summoner = compound.m_128342_("Summoner");
        }
        this.attackDelay = compound.m_128451_("AttackDelay");
        if (compound.m_128441_("DropItems")) {
            net.minecraft.nbt.ListTag dropItems = compound.m_128437_("DropItems", 10);
            int i = 0;
            while (true) {
                if (i >= dropItems.size()) break;
                this.dropItems.add(net.minecraft.world.item.ItemStack.m_41712_(dropItems.m_128728_(i)));
                i++;
            }
        }
        if (compound.m_128441_("ShouldNotGoOverHalf")) {
            this.f_19804_.m_135381_(SHOULD_NOT_GO_OVER_HALF, java.lang.Boolean.valueOf(compound.m_128471_("ShouldNotGoOverHalf")));
        }
        this.fightContributors.clear();
        net.minecraft.nbt.ListTag fightContributors = compound.m_128437_("FightContributors", 11);
        Iterator var3 = fightContributors.iterator();
        while (true) {
            if (!var3.hasNext()) break;
            net.minecraft.nbt.Tag tag = (net.minecraft.nbt.Tag)var3.next();
            this.fightContributors.add(net.minecraft.nbt.NbtUtils.m_129233_(tag));
        }
    }

    public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
        return net.minecraft.world.entity.monster.Monster.m_33035_().m_22268_(net.minecraft.world.entity.ai.attributes.Attributes.f_22276_, 60.0).m_22268_(net.minecraft.world.entity.ai.attributes.Attributes.f_22279_, 0.15).m_22268_(net.minecraft.world.entity.ai.attributes.Attributes.f_22278_, 1.0).m_22268_(net.minecraft.world.entity.ai.attributes.Attributes.f_22281_, 16.0).m_22268_(net.minecraft.world.entity.ai.attributes.Attributes.f_22277_, 45.0);
    }

    protected int m_7302_(int supply) {
        return supply;
    }

    protected void m_7324_(@org.jetbrains.annotations.NotNull net.minecraft.world.entity.@org.jetbrains.annotations.NotNull Entity entity) {
        if (net.minecraft.world.entity.EntitySelector.f_20406_.test(entity) && entity instanceof net.minecraft.world.entity.LivingEntity && TARGET_PREDICATE.test((net.minecraft.world.entity.LivingEntity)entity) && this.m_217043_().m_188503_(20) == 0) {
            this.m_6710_((net.minecraft.world.entity.LivingEntity)entity);
        }
        super.m_7324_(entity);
    }

    public void m_8107_() {
        block571: {
            block419: {
                super.m_8107_();
                this.stageTicks = this.stageTicks + 1;
                if (this.spellCastingTime > 0) {
                    this.spellCastingTime = this.spellCastingTime - 1;
                    this.doSpellCasting();
                    if (this.spellCastingTime <= 0) {
                        this.castSpell();
                    }
                    nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType type = this.getSpell();
                    if (type.doProtection()) {
                        double radius = type.protectionRadius();
                        java.util.List<net.minecraft.world.entity.player.Player> entities = (java.util.List<net.minecraft.world.entity.player.Player>)(java.util.List)this.m_9236_().m_45976_(net.minecraft.world.entity.player.Player.class, this.m_20191_().m_82400_(radius));
                        Iterator var5 = entities.iterator();
                        while (true) {
                            if (!var5.hasNext()) break;
                            net.minecraft.world.entity.player.Player player = (net.minecraft.world.entity.player.Player)var5.next();
                            if (this.entitiesToThrow.contains(player)) {
                                continue;
                            }
                            if (!nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.protectPredicate(radius).m_26885_(this, player)) {
                                continue;
                            }
                            this.entitiesToThrow.add(player);
                            if (this.m_9236_().f_46443_) {
                                continue;
                            }
                            this.m_5496_((net.minecraft.sounds.SoundEvent)nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents.WITHERED_SYMBIONT_LAUNCH_MOB.get(), 16f, 1f);
                            continue;
                        }
                    }
                    int i = 0;
                    while (true) {
                        if (i >= this.entitiesToThrow.size()) break;
                        net.minecraft.world.entity.LivingEntity entity = (net.minecraft.world.entity.LivingEntity)this.entitiesToThrow.get(i);
                        if (nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.protectPredicate(type.protectionRadius()).m_26885_(this, entity)) {
                            net.minecraft.world.phys.Vec3 delta = this.m_20182_().m_82546_(entity.m_20182_()).m_82541_().m_82520_(0.0, -0.5, 0.0).m_82490_(-type.protectionThrowStrength());
                            entity.m_20256_(delta);
                            i++;
                            continue;
                        }
                        this.entitiesToThrow.remove(i);
                        i++;
                    }
                }
                if (this.nextSpellPickCount > 0) {
                    this.nextSpellPickCount = this.nextSpellPickCount - 1;
                }
                if (this.isSmashing()) {
                    if (this.smashAirTime > 0) {
                        this.smashAirTime = this.smashAirTime - 1;
                        if (this.smashAirTime > 0) break block419;
                        this.m_20334_(this.m_20184_().m_7096_(), -5.0, this.m_20184_().m_7094_());
                    } else {
                        if (this.m_20096_()) {
                            this.setSmashing(false);
                            if (!this.m_9236_().m_5776_()) {
                                float strength = 1.5f;
                                if (this.shouldIncreaseDifficulty()) {
                                    strength = 2.5f;
                                }
                                this.m_9236_().m_254849_(this, this.m_20185_(), this.m_20186_(), this.m_20189_(), strength, net.minecraft.world.level.Level.ExplosionInteraction.MOB);
                            }
                        }
                    }
                }
            }
            if (!this.isCastingSpell()) {
                if (!this.isSummoningMobs()) break block571;
            }
            int i = 0;
            while (true) {
                if (i >= 5) break;
                double x = this.m_20185_() + this.f_19796_.m_188583_() * 2.0;
                double y = this.m_20188_() + this.f_19796_.m_188583_() * 2.0;
                double z = this.m_20189_() + this.f_19796_.m_188583_() * 2.0;
                net.minecraft.world.phys.Vec3 delta = this.m_20299_(1f).m_82492_(x, y, z).m_82541_().m_82542_(0.2, 0.2, 0.2);
                this.m_9236_().m_7106_((net.minecraft.core.particles.ParticleOptions)nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes.COMMAND_BLOCK.get(), x, y, z, delta.m_7096_(), delta.m_7098_(), delta.m_7094_());
                i++;
                continue;
            }
        }
        if (this.m_20184_().m_165925_() > 2.500000277905201e-7) {
            if (this.f_19796_.m_188503_(5) == 0) {
                int i = net.minecraft.util.Mth.m_14107_(this.m_20185_());
                int j = net.minecraft.util.Mth.m_14107_(this.m_20186_() - 0.20000000298023224);
                int k = net.minecraft.util.Mth.m_14107_(this.m_20189_());
                net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(i, j, k);
                net.minecraft.world.level.block.state.BlockState state = this.m_9236_().m_8055_(pos);
                if (!state.m_60713_(net.minecraft.world.level.block.Blocks.f_50016_)) {
                    this.m_9236_().m_7106_((net.minecraft.core.particles.ParticleOptions)new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.f_123794_, state).setPos(pos), this.m_20185_() + ((double)this.f_19796_.m_188501_() - 0.5) * (double)this.m_20205_(), this.m_20186_() + 0.1, this.m_20189_() + ((double)this.f_19796_.m_188501_() - 0.5) * (double)this.m_20205_(), 4.0 * ((double)this.f_19796_.m_188501_() - 0.5), 0.5, ((double)this.f_19796_.m_188501_() - 0.5) * 4.0);
                }
            }
        }
        if (!this.m_9236_().m_5776_() && this.getStage().shouldMoveToNextStage(this)) {
            this.nextStage();
        }
        if (this.attackDelay > 0) {
            this.attackDelay = this.attackDelay - 1;
            if (this.attackDelay <= 0) {
                if (this.isVulnerable()) {
                    this.setStage(nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.BossfightStage.ATTACKING);
                }
            }
        }
    }

    public void m_8119_() {
        super.m_8119_();
        this.crouchAnimO = this.crouchAnim;
        if (this.isVulnerable()) {
            this.crouchAnim = this.crouchAnim + ((1f - this.crouchAnim) * 0.1f + 0.02f);
            if (this.crouchAnim > 0.6f) {
                this.crouchAnim = 0.6f;
            }
        } else {
            this.crouchAnim = this.crouchAnim + (-this.crouchAnim * 0.4f - 0.1f);
            if (this.crouchAnim < 0f) {
                this.crouchAnim = 0f;
            }
        }
        this.tearAlphaO = this.tearAlpha;
        if (((java.lang.Boolean)nonamecrackers2.witherstormmod.common.config.WitherStormModConfig.SERVER.attackableWhenNotVulnerable.get()).booleanValue() || this.isVulnerable()) {
            if (this.tearAlpha < 1f) {
                this.tearAlpha = this.tearAlpha + 0.05f;
            }
        } else {
            if (this.tearAlpha > 0f) {
                this.tearAlpha = this.tearAlpha - 0.05f;
            }
        }
        if (!this.m_9236_().m_5776_()) {
            this.bossInfo.m_142711_(this.m_21223_() / this.m_21233_());
        }
    }

    public boolean m_7327_(net.minecraft.world.entity.Entity entity) {
        float f = this.getAttackDamage();
        float f1 = (int)f > 0 ? f / 2f + (float)this.f_19796_.m_188503_((int)f) : f;
        boolean flag = entity.m_6469_((net.minecraft.world.damagesource.DamageSource)this.m_269291_().m_269333_(this), f1);
        if (flag) {
            entity.m_20256_((net.minecraft.world.phys.Vec3)entity.m_20184_().m_82520_(0.0, 0.8, 0.0));
            this.m_19970_(this, entity);
        }
        return flag;
    }

    private float getAttackDamage() {
        return (float)this.m_21133_(net.minecraft.world.entity.ai.attributes.Attributes.f_22281_);
    }

    protected net.minecraft.sounds.SoundEvent m_7515_() {
        return this.isVulnerable() ? null : (net.minecraft.sounds.SoundEvent)nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents.WITHERED_SYMBIONT_AMBIENT.get();
    }

    public boolean m_214076_(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.LivingEntity entity) {
        if (!(entity instanceof net.minecraft.world.entity.Mob)) {
            return false;
        }
        net.minecraft.world.entity.Mob mob = (net.minecraft.world.entity.Mob)entity;
        if (!nonamecrackers2.witherstormmod.common.world.tainting.WorldTainting.getInstance().convertMob(mob, false)) {
            return false;
        }
        return true;
    }

    protected net.minecraft.sounds.SoundEvent m_7975_(@org.jetbrains.annotations.NotNull net.minecraft.world.damagesource.@org.jetbrains.annotations.NotNull DamageSource source) {
        return (net.minecraft.sounds.SoundEvent)nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents.WITHERED_SYMBIONT_HURT.get();
    }

    protected net.minecraft.sounds.SoundEvent m_5592_() {
        if (this.isNonBossMode()) {
            return (net.minecraft.sounds.SoundEvent)nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents.WITHERED_SYMBIONT_NORMAL_DEATH.get();
        }
        return (net.minecraft.sounds.SoundEvent)nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents.WITHERED_SYMBIONT_DEATH.get();
    }

    public float m_6100_() {
        return this.m_21224_() ? 1f : super.m_6100_();
    }

    protected void m_7355_(@org.jetbrains.annotations.NotNull net.minecraft.core.@org.jetbrains.annotations.NotNull BlockPos pos, @org.jetbrains.annotations.NotNull net.minecraft.world.level.block.state.@org.jetbrains.annotations.NotNull BlockState state) {
        this.m_5496_((net.minecraft.sounds.SoundEvent)nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents.WITHERED_SYMBIONT_STEP.get(), 0.3f, 1f);
    }

    public boolean m_6573_(@org.jetbrains.annotations.NotNull net.minecraft.world.entity.player.@org.jetbrains.annotations.NotNull Player player) {
        return false;
    }

    public void m_6043_() {
        if (this.m_9236_().m_46791_() == net.minecraft.world.Difficulty.PEACEFUL && this.m_8028_()) {
            this.m_146870_();
        } else {
            if (!this.m_21532_() && !this.m_8023_()) {
                java.util.List<nonamecrackers2.witherstormmod.common.entity.WitherStormEntity> entities = (java.util.List<nonamecrackers2.witherstormmod.common.entity.WitherStormEntity>)(java.util.List)nonamecrackers2.witherstormmod.common.util.WorldUtil.getPerformantEntitiesOfClass((net.minecraft.server.level.ServerLevel)this.m_9236_(), nonamecrackers2.witherstormmod.common.entity.WitherStormEntity.class, this.m_20191_().m_82400_(400.0));
                if (entities.isEmpty()) {
                    super.m_6043_();
                } else {
                    this.f_20891_ = 0;
                }
            } else {
                this.f_20891_ = 0;
            }
        }
    }

    public boolean m_142535_(float p_225503_1_, float p_225503_2_, @org.jetbrains.annotations.NotNull net.minecraft.world.damagesource.@org.jetbrains.annotations.NotNull DamageSource source) {
        return false;
    }

    @org.jetbrains.annotations.NotNull
    public net.minecraft.world.entity.@org.jetbrains.annotations.NotNull MobType m_6336_() {
        return nonamecrackers2.witherstormmod.common.init.WitherStormModMobTypes.SICKENED;
    }

    @org.jetbrains.annotations.NotNull
    public net.minecraft.world.phys.@org.jetbrains.annotations.NotNull AABB m_6921_() {
        return super.m_6921_().m_82400_(3.0);
    }

    public boolean m_6469_(net.minecraft.world.damagesource.DamageSource source, float amount) {
        block362: {
            if (source.m_7640_() instanceof net.minecraft.world.entity.projectile.AbstractHurtingProjectile || source.m_7640_() instanceof net.minecraft.world.entity.projectile.AbstractArrow) {
                net.minecraft.world.entity.projectile.Projectile projectile = (net.minecraft.world.entity.projectile.Projectile)source.m_7640_();
                if ((projectile.m_19749_() instanceof nonamecrackers2.witherstormmod.common.entity.WitherSickened) || (!(!(projectile.m_19749_() instanceof nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity)))) {
                    return false;
                }
            }
            if (source.m_269533_(net.minecraft.tags.DamageTypeTags.f_268738_)) {
                return super.m_6469_(source, amount);
            }
            if (this.isCastingSpell() || !((java.lang.Boolean)nonamecrackers2.witherstormmod.common.config.WitherStormModConfig.SERVER.attackableWhenNotVulnerable.get()).booleanValue()) {
                if (!this.isVulnerable()) break block362;
            }
            net.minecraft.world.entity.Entity entity = source.m_7639_();
            if (entity != null) {
                double angle = java.lang.Math.atan2(entity.m_20185_() - this.m_20185_(), entity.m_20189_() - this.m_20189_()) * 57.29577951308232;
                double angleDiff = ((double)-this.f_20883_ - angle + 180.0 + 360.0) % 360.0;
                if (angleDiff <= 40.0 || angleDiff >= 320.0) {
                    if (this.isVulnerable() && this.attackDelay <= 0) {
                        this.attackDelay = 20;
                    }
                    if (!this.isVulnerable() && entity instanceof net.minecraft.world.entity.LivingEntity && !this.m_21224_()) {
                        ((nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType)nonamecrackers2.witherstormmod.common.init.WitherStormModSymbiontSpellTypes.SMASH.get()).makeSpell(this).cast((net.minecraft.world.entity.LivingEntity)entity);
                    }
                    if (source.m_269533_(net.minecraft.tags.DamageTypeTags.f_268415_)) {
                        amount = amount / 4f;
                    }
                    if (this.shouldNotGoOverHalfHealth()) {
                        float predictedHealth = this.m_21223_() - amount;
                        float maxHealthHalf = this.m_21233_() / 2f;
                        amount = java.lang.Math.min(amount - (maxHealthHalf - predictedHealth), amount);
                    }
                    float healthCurrent = this.m_21223_();
                    boolean flag = super.m_6469_(source, amount);
                    float damageDealt = healthCurrent - this.m_21223_();
                    if (damageDealt >= 5f && entity instanceof net.minecraft.world.entity.player.Player && !this.fightContributors.contains(entity.m_20148_())) {
                        this.fightContributors.add(entity.m_20148_());
                    }
                    return flag;
                }
            }
            return false;
        }
        return false;
    }

    public int getStageTicks() {
        return this.stageTicks;
    }

    public void setStageTicks(int ticks) {
        this.stageTicks = ticks;
    }

    public nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.BossfightStage getStage() {
        return (nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.BossfightStage)this.f_19804_.m_135370_(BOSSFIGHT_STAGE);
    }

    protected void clearBossFightGoals() {
        java.util.Objects.requireNonNull(this.f_21345_);
        this.bossFightGoals.forEach(this.f_21345_::m_25363_);
    }

    protected void addBossFightGoal(int level, net.minecraft.world.entity.ai.goal.Goal goal) {
        this.f_21345_.m_25352_(level, goal);
    }

    public void setStage(nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.BossfightStage stage) {
        if (this.getStage() != stage) {
            this.getStage().finish(this);
        }
        this.f_19804_.m_135381_(BOSSFIGHT_STAGE, stage);
        this.getStage().init(this);
    }

    public void nextStage() {
        nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.BossfightStage nextStage = this.getNextStage(1);
        if (nextStage == nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.BossfightStage.SUMMONING && this.isNonBossMode()) {
            this.setStage((nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.BossfightStage)this.getNextStage(2));
        } else {
            this.setStage(nextStage);
        }
    }

    private nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.BossfightStage getNextStage(int advance) {
        int next = this.getStage().ordinal() + advance;
        if (next < nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.BossfightStage.values().length) {
            return nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.BossfightStage.values()[next];
        }
        return nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.BossfightStage.values()[0];
    }

    public nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType getSpell() {
        return (nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType)this.f_19804_.m_135370_(SPELL_TYPE);
    }

    public void setSpell(nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType spell) {
        this.f_19804_.m_135381_(SPELL_TYPE, spell);
        if (!this.m_9236_().m_5776_()) {
            this.spellInstance = spell.makeSpell(this);
        }
    }

    public @javax.annotation.Nullable nonamecrackers2.witherstormmod.api.common.ai.symbiont.SymbiontSpell getSpellInstance() {
        return this.spellInstance;
    }

    public void m_7350_(@org.jetbrains.annotations.NotNull net.minecraft.network.syncher.@org.jetbrains.annotations.NotNull EntityDataAccessor<?> parameter) {
        super.m_7350_((net.minecraft.network.syncher.EntityDataAccessor)parameter);
        if (BOSSFIGHT_STAGE.equals((net.minecraft.network.syncher.EntityDataAccessor)parameter)) {
            this.getStage().init(this);
        }
    }

    public boolean hasSpell() {
        return this.getSpell() != nonamecrackers2.witherstormmod.common.init.WitherStormModSymbiontSpellTypes.EMPTY.get();
    }

    public void beginSpellCasting() {
        if (!this.m_9236_().m_5776_() && this.spellInstance != null) {
            this.spellInstance.start((net.minecraft.world.entity.LivingEntity)this.m_5448_());
            this.spellCastingTime = this.getSpell().spellTime();
            nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers.MAIN.send(net.minecraftforge.network.PacketDistributor.TRACKING_ENTITY.with(this::lambda$beginSpellCasting$5), new nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.SetSpellTimeMessage(this.m_19879_(), this.spellCastingTime));
        }
    }

    public boolean isCastingSpell() {
        return this.spellCastingTime > 0;
    }

    public boolean isSummoningMobs() {
        return this.getStage() == nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.BossfightStage.SUMMONING;
    }

    public boolean isVulnerable() {
        return this.getStage() == nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.BossfightStage.VULNERABLE;
    }

    public void breakSpell() {
        if (this.isCastingSpell()) {
            this.spellCastingTime = 0;
            if (!this.m_9236_().m_5776_() && this.spellInstance != null) {
                this.spellInstance.finish();
            }
            this.m_9236_().m_7605_(this, (byte)11);
        }
    }

    public void m_7822_(byte event) {
        if (event == 11) {
            this.breakSpell();
        } else {
            if (event == 12) {
                this.activateAttackDelay();
            } else {
                super.m_7822_(event);
            }
        }
    }

    public void castSpell() {
        if (!this.m_9236_().f_46443_) {
            if (this.spellInstance != null) {
                if (this.m_5448_() != null) {
                    this.spellInstance.cast((net.minecraft.world.entity.LivingEntity)this.m_5448_());
                }
                this.spellInstance.finish();
            }
        } else {
            for (int i = 0; i < 10; i++) {
                this.m_9236_().m_7106_((net.minecraft.core.particles.ParticleOptions)nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes.COMMAND_BLOCK.get(), this.m_20185_(), this.m_20188_(), this.m_20189_(), this.f_19796_.m_188583_() * 0.5, this.f_19796_.m_188583_() * 0.5, this.f_19796_.m_188583_() * 0.5);
            }
        }
    }

    public void doSpellCasting() {
        if (!this.m_9236_().m_5776_()) {
            if (this.spellInstance != null) {
                int spellCastingTime = this.getSpell().spellTime() - this.spellCastingTime;
                if (this.m_5448_() != null && this.m_5448_().m_6084_()) {
                    this.spellInstance.doCasting((net.minecraft.world.entity.LivingEntity)this.m_5448_());
                } else {
                    if (spellCastingTime % 20 == 0) {
                        this.breakSpell();
                    }
                }
            }
        }
    }

    public boolean canPickSpell() {
        return (!this.hasSpell()) || (!(this.nextSpellPickCount > 0));
    }

    public void setAndCastSpell(nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType type) {
        if (type != nonamecrackers2.witherstormmod.common.init.WitherStormModSymbiontSpellTypes.EMPTY.get()) {
            if (!this.isVulnerable()) {
                this.nextSpellPickCount = 0;
                this.setSpell(type);
                this.useSpellGoal.nextAttackTickCount = this.f_19797_ + 1;
                this.m_5496_((net.minecraft.sounds.SoundEvent)nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents.WITHERED_SYMBIONT_PREPARE_SPELL.get(), 4f, 1f);
                this.nextSpellPickCount = 400 + this.m_217043_().m_188503_(400) - (this.shouldIncreaseDifficulty() ? 320 : 0);
                if (this.shouldNotGoOverHalfHealth()) {
                    if (this.m_21223_() / this.m_21233_() <= 0.5f) {
                        this.f_19804_.m_135381_(SHOULD_NOT_GO_OVER_HALF, java.lang.Boolean.valueOf(false));
                    }
                }
            }
        }
    }

    public void setSmashing(boolean flag) {
        this.isDoingSmash = flag;
        if (flag) {
            this.smashAirTime = 20;
        }
    }

    public boolean isSmashing() {
        return this.isDoingSmash;
    }

    public int getSpellsUsed() {
        return this.spellsUsed;
    }

    public void spellUsed() {
        this.spellsUsed = this.spellsUsed + 1;
    }

    public float getVulnerableAnim(float partialTicks) {
        return net.minecraft.util.Mth.m_14179_(partialTicks, this.crouchAnimO, this.crouchAnim);
    }

    public void m_6457_(@org.jetbrains.annotations.NotNull net.minecraft.server.level.@org.jetbrains.annotations.NotNull ServerPlayer player) {
        super.m_6457_(player);
        this.bossInfo.m_6543_(player);
    }

    public void m_6452_(@org.jetbrains.annotations.NotNull net.minecraft.server.level.@org.jetbrains.annotations.NotNull ServerPlayer player) {
        super.m_6452_(player);
        this.bossInfo.m_6539_(player);
    }

    public boolean shouldIncreaseDifficulty() {
        return (this.isRushMode()) || (!(this.m_21223_() / this.m_21233_() > 0.5f));
    }

    public boolean shouldNotGoOverHalfHealth() {
        return !(this.isNonBossMode()) && (!(!((java.lang.Boolean)this.f_19804_.m_135370_(SHOULD_NOT_GO_OVER_HALF)).booleanValue()));
    }

    protected void m_6153_() {
        if (this.isNonBossMode()) {
            super.m_6153_();
        } else {
            int totalTime = 320;
            this.specialDeathTime = this.specialDeathTime + 1;
            for (int i = 0; i < (totalTime - this.specialDeathTime) / 40; i++) {
                this.m_9236_().m_7106_(net.minecraft.core.particles.ParticleTypes.f_123755_, this.m_20208_(1.0), this.m_20187_(), this.m_20262_(1.0), this.f_19796_.m_188583_() * 0.02, this.f_19796_.m_188583_() * 0.02, this.f_19796_.m_188583_() * 0.02);
            }
            float speed = 3f;
            float f = net.minecraft.util.Mth.m_14118_(this.m_146909_(), -50f);
            float f1 = net.minecraft.util.Mth.m_14036_(f, -speed, speed);
            this.m_146926_(this.m_146909_() + f1);
            if (this.specialDeathTime == totalTime) {
                this.m_142687_(net.minecraft.world.entity.Entity.RemovalReason.KILLED);
                if (!this.m_9236_().m_5776_()) {
                    if (this.dropItems != null) {
                        java.util.List<net.minecraft.world.entity.player.Player> players = (java.util.List<net.minecraft.world.entity.player.Player>)(java.util.List)this.m_9236_().m_6443_(net.minecraft.world.entity.player.Player.class, this.m_20191_().m_82400_(20.0), net.minecraft.world.entity.EntitySelector.f_20408_);
                        if (players.size() > 1 && !this.fightContributors.isEmpty()) {
                            Iterator var6 = this.fightContributors.iterator();
                            while (true) {
                                if (!var6.hasNext()) break;
                                java.util.UUID id = (java.util.UUID)var6.next();
                                players.stream().filter(nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity::lambda$tickDeath$6 /* captured: id */).findFirst().ifPresent(this::lambda$tickDeath$7 /* captured: id */);
                            }
                        } else {
                            this.dropDrops();
                        }
                    }
                }
                for (int i = 0; i < 20; i++) {
                    this.m_9236_().m_7106_(net.minecraft.core.particles.ParticleTypes.f_123759_, this.m_20208_(1.0), this.m_20187_(), this.m_20262_(1.0), this.f_19796_.m_188583_() * 0.02, this.f_19796_.m_188583_() * 0.02, this.f_19796_.m_188583_() * 0.02);
                }
            }
        }
    }

    private void dropDrops() {
        Iterator var1 = this.dropItems.iterator();
        while (true) {
            if (!var1.hasNext()) break;
            net.minecraft.world.item.ItemStack stack = (net.minecraft.world.item.ItemStack)var1.next();
            if (stack.m_41619_()) {
                continue;
            }
            net.minecraft.world.entity.item.ItemEntity entity = this.m_5552_(stack, 8f);
            if (!($assertionsDisabled) && (!(entity != null))) {
                throw new java.lang.AssertionError();
            }
            entity.m_20334_(0.0, -0.08, 0.0);
            entity.m_20242_(true);
        }
        this.dropItems.clear();
    }

    public void m_6667_(@org.jetbrains.annotations.NotNull net.minecraft.world.damagesource.@org.jetbrains.annotations.NotNull DamageSource source) {
        super.m_6667_(source);
        LivingEntity var3 = this.m_21232_();
        if (var3 instanceof net.minecraft.world.entity.player.Player) {
            net.minecraft.world.entity.player.Player player = (net.minecraft.world.entity.player.Player)var3;
            player.getCapability(nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities.PLAYER_WITHER_STORM_DATA).ifPresent(this::lambda$die$8);
        }
        Iterator var2 = this.m_9236_().m_45976_(net.minecraft.world.entity.player.Player.class, this.m_20191_().m_82400_(20.0)).iterator();
        while (true) {
            if (!var2.hasNext()) break;
            net.minecraft.world.entity.player.Player player = (net.minecraft.world.entity.player.Player)var2.next();
            player.getCapability(nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities.PLAYER_WITHER_STORM_DATA).ifPresent(nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity::lambda$die$9 /* captured: player */);
        }
    }

    public void setOwner(nonamecrackers2.witherstormmod.common.entity.WitherStormEntity entity) {
        this.summoner = entity.m_20148_();
    }

    public @javax.annotation.Nullable nonamecrackers2.witherstormmod.common.entity.WitherStormEntity getOwner() {
        if (!this.m_9236_().m_5776_()) {
            net.minecraft.server.level.ServerLevel world = (net.minecraft.server.level.ServerLevel)this.m_9236_();
            Iterator var2 = world.m_8583_().iterator();
            while (true) {
                if (!var2.hasNext()) break;
                net.minecraft.world.entity.Entity entity = (net.minecraft.world.entity.Entity)var2.next();
                if (!entity.m_20148_().equals(this.summoner)) {
                    continue;
                }
                if (!(entity instanceof nonamecrackers2.witherstormmod.common.entity.WitherStormEntity)) {
                    continue;
                }
                return (nonamecrackers2.witherstormmod.common.entity.WitherStormEntity)entity;
            }
        }
        return null;
    }

    public net.minecraft.sounds.SoundEvent getBossTheme() {
        if (!this.shouldIncreaseDifficulty()) {
            return (net.minecraft.sounds.SoundEvent)nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents.WITHERED_SYMBIONT_THEME.get();
        }
        return (net.minecraft.sounds.SoundEvent)nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents.WITHERED_SYMBIONT_INTENSE_THEME.get();
    }

    public boolean isStillAlive() {
        return this.m_6084_();
    }

    public net.minecraft.world.phys.Vec3 getPosition() {
        return this.m_20182_();
    }

    public double distanceToPlay() {
        return 45.0;
    }

    public int priority() {
        return 2;
    }

    public int getFadeTime() {
        return 120;
    }

    public boolean checkConfig() {
        return ((java.lang.Boolean)nonamecrackers2.witherstormmod.common.config.WitherStormModConfig.CLIENT.playSymbiontTheme.get()).booleanValue();
    }

    public void activateAttackDelay() {
        this.attackDelay = 20;
        if (!this.m_9236_().m_5776_()) {
            this.m_9236_().m_7605_(this, (byte)12);
        }
    }

    public boolean hasAttackDelay() {
        return this.attackDelay > 0;
    }

    public boolean isNonBossMode() {
        return ((java.lang.Boolean)this.f_19804_.m_135370_(NON_BOSS_MODE)).booleanValue();
    }

    public void setNonBossMode(boolean mode) {
        this.f_19804_.m_135381_(NON_BOSS_MODE, java.lang.Boolean.valueOf(mode));
        if (mode) {
            this.f_21364_ = 25;
        } else {
            this.f_21364_ = 150;
        }
    }

    public boolean isRushMode() {
        return ((java.lang.Boolean)this.f_19804_.m_135370_(RUSH_MODE)).booleanValue();
    }

    public void setRushMode(boolean mode) {
        this.f_19804_.m_135381_(RUSH_MODE, java.lang.Boolean.valueOf(mode));
    }

    protected void m_7625_(@org.jetbrains.annotations.NotNull net.minecraft.world.damagesource.@org.jetbrains.annotations.NotNull DamageSource source, boolean player) {
        net.minecraft.resources.ResourceLocation id = this.m_5743_();
        net.minecraft.world.level.storage.loot.LootTable table = this.m_9236_().m_7654_().m_278653_().m_278676_(id);
        net.minecraft.world.level.storage.loot.LootParams.Builder builder = new net.minecraft.world.level.storage.loot.LootParams.Builder((net.minecraft.server.level.ServerLevel)this.m_9236_()).m_287286_(net.minecraft.world.level.storage.loot.parameters.LootContextParams.f_81455_, this).m_287286_(net.minecraft.world.level.storage.loot.parameters.LootContextParams.f_81460_, this.m_20182_()).m_287286_(net.minecraft.world.level.storage.loot.parameters.LootContextParams.f_81457_, source).m_287289_(net.minecraft.world.level.storage.loot.parameters.LootContextParams.f_81458_, source.m_7639_()).m_287289_(net.minecraft.world.level.storage.loot.parameters.LootContextParams.f_81459_, source.m_7640_());
        if (player && this.f_20888_ != null) {
            builder = builder.m_287286_(net.minecraft.world.level.storage.loot.parameters.LootContextParams.f_81456_, this.f_20888_).m_287239_(this.f_20888_.m_36336_());
        }
        net.minecraft.world.level.storage.loot.LootParams params = builder.m_287235_(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.f_81415_);
        this.dropItems = (java.util.List<net.minecraft.world.item.ItemStack>)(java.util.List)table.m_287214_(params, this.m_287233_());
    }

    protected boolean m_7341_(@org.jetbrains.annotations.NotNull net.minecraft.world.entity.@org.jetbrains.annotations.NotNull Entity entity) {
        return !(!super.m_7341_(entity)) && (!(entity instanceof net.minecraft.world.entity.vehicle.Boat) && (!(entity instanceof net.minecraft.world.entity.vehicle.AbstractMinecart)));
    }

    public net.minecraft.network.chat.Component getWatermark() {
        return net.minecraft.network.chat.Component.m_237115_("witherstormmod.watermark.withered_symbiont_theme");
    }

    public float getTearAlpha(float partialTicks) {
        return net.minecraft.util.Mth.m_14179_(partialTicks, this.tearAlphaO, this.tearAlpha);
    }

    public net.minecraft.world.entity.SpawnGroupData m_6518_(net.minecraft.world.level.ServerLevelAccessor level, @org.jetbrains.annotations.NotNull net.minecraft.world.@org.jetbrains.annotations.NotNull DifficultyInstance difficulty, @org.jetbrains.annotations.NotNull net.minecraft.world.entity.@org.jetbrains.annotations.NotNull MobSpawnType spawnType, net.minecraft.world.entity.SpawnGroupData groupData, net.minecraft.nbt.CompoundTag tag) {
        java.util.List<net.minecraft.world.entity.player.Player> nearbyPlayers = level.m_6443_(net.minecraft.world.entity.player.Player.class, this.m_20191_().m_82400_(150.0), nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity::lambda$finalizeSpawn$10);
        if (nearbyPlayers.size() > 1) {
            double healthAddition = (double)nearbyPlayers.size() * ((java.lang.Double)nonamecrackers2.witherstormmod.common.config.WitherStormModConfig.SERVER.healthScalePerPlayer.get()).doubleValue();
            if (healthAddition > 0.0) {
                ((net.minecraft.world.entity.ai.attributes.AttributeInstance)java.util.Objects.requireNonNull(this.m_21051_(net.minecraft.world.entity.ai.attributes.Attributes.f_22276_))).m_22125_(new net.minecraft.world.entity.ai.attributes.AttributeModifier("Health scaling", healthAddition, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
                this.m_21153_(this.m_21233_());
            }
        }
        return super.m_6518_(level, difficulty, spawnType, groupData, tag);
    }

    public net.minecraft.world.entity.LivingEntity getRandomNearbyTargetOrFallback(net.minecraft.world.entity.LivingEntity entity, com.google.common.base.Predicate<net.minecraft.world.entity.LivingEntity> selector) {
        java.util.List<net.minecraft.world.entity.LivingEntity> entities = (java.util.List)((java.util.stream.Stream<net.minecraft.world.entity.LivingEntity>)(java.util.stream.Stream)this.getNearbyTargets(selector)).filter(nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity::lambda$getRandomNearbyTargetOrFallback$11 /* captured: entity */).collect(java.util.stream.Collectors.toList());
        if (!(entities.isEmpty()) && (!(this.f_19796_.m_188503_(entities.size() + 1) == 0))) {
            java.util.Collections.shuffle(entities);
            return (net.minecraft.world.entity.LivingEntity)entities.get(0);
        }
        return entity;
    }

    public java.util.stream.Stream<net.minecraft.world.entity.LivingEntity> getNearbyTargets(com.google.common.base.Predicate<net.minecraft.world.entity.LivingEntity> selector) {
        double range = this.m_21133_(net.minecraft.world.entity.ai.attributes.Attributes.f_22277_);
        net.minecraft.world.entity.ai.targeting.TargetingConditions conditions = net.minecraft.world.entity.ai.targeting.TargetingConditions.m_148352_().m_26883_(this.m_21133_(net.minecraft.world.entity.ai.attributes.Attributes.f_22277_)).m_26888_(selector);
        return (java.util.stream.Stream<net.minecraft.world.entity.LivingEntity>)(java.util.stream.Stream)this.m_9236_().m_45971_(net.minecraft.world.entity.LivingEntity.class, conditions, this, this.m_20191_().m_82400_(range)).stream().filter(this::lambda$getNearbyTargets$12);
    }

    public int getSpellCastingTime() {
        return this.spellCastingTime;
    }

    public float m_6118_() {
        return super.m_6118_();
    }

    public nonamecrackers2.witherstormmod.common.entity.goal.symbiont.UseSpellGoal getUseSpellGoal() {
        return this.useSpellGoal;
    }

    public void setHalfHealthLimit(boolean flag) {
        this.f_19804_.m_135381_(SHOULD_NOT_GO_OVER_HALF, java.lang.Boolean.valueOf(flag));
    }

    public int getNextSpellPickCount() {
        return this.nextSpellPickCount;
    }

    public void setNextSpellPickCount(int count) {
        this.nextSpellPickCount = count;
    }

    static {
        $assertionsDisabled = !nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.class.desiredAssertionStatus();
        BOSSFIGHT_STAGE = (net.minecraft.network.syncher.EntityDataAccessor<nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.BossfightStage>)(net.minecraft.network.syncher.EntityDataAccessor)net.minecraft.network.syncher.SynchedEntityData.m_135353_(nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.class, nonamecrackers2.witherstormmod.common.serializer.WitherStormModDataSerializers.BOSSFIGHT_STAGE_ENUM);
        SPELL_TYPE = (net.minecraft.network.syncher.EntityDataAccessor<nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType>)(net.minecraft.network.syncher.EntityDataAccessor)net.minecraft.network.syncher.SynchedEntityData.m_135353_(nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.class, nonamecrackers2.witherstormmod.common.serializer.WitherStormModDataSerializers.SPELL_TYPE);
        NON_BOSS_MODE = (net.minecraft.network.syncher.EntityDataAccessor<java.lang.Boolean>)(net.minecraft.network.syncher.EntityDataAccessor)net.minecraft.network.syncher.SynchedEntityData.m_135353_(nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.class, net.minecraft.network.syncher.EntityDataSerializers.f_135035_);
        RUSH_MODE = (net.minecraft.network.syncher.EntityDataAccessor<java.lang.Boolean>)(net.minecraft.network.syncher.EntityDataAccessor)net.minecraft.network.syncher.SynchedEntityData.m_135353_(nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.class, net.minecraft.network.syncher.EntityDataSerializers.f_135035_);
        SHOULD_NOT_GO_OVER_HALF = (net.minecraft.network.syncher.EntityDataAccessor<java.lang.Boolean>)(net.minecraft.network.syncher.EntityDataAccessor)net.minecraft.network.syncher.SynchedEntityData.m_135353_(nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity.class, net.minecraft.network.syncher.EntityDataSerializers.f_135035_);
        TARGET_PREDICATE = nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity::lambda$static$0;
        MOB_TARGET_PREDICATE = nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity::lambda$static$1;
        PULSE_PREDICATE = nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity::lambda$static$2;
        SYMBIONT_NORMAL_MOBS = (net.minecraft.util.random.SimpleWeightedRandomList<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>>)(net.minecraft.util.random.SimpleWeightedRandomList)net.minecraft.util.random.SimpleWeightedRandomList.m_146263_().m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_ZOMBIE.get(), 8).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_VILLAGER.get(), 4).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_SKELETON.get(), 8).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_SPIDER.get(), 4).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_CREEPER.get(), 1).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_SNOW_GOLEM.get(), 2).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_CHICKEN.get(), 3).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_COW.get(), 3).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_MUSHROOM_COW.get(), 1).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_PIG.get(), 3).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_BEE.get(), 4).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_PARROT.get(), 4).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_WOLF.get(), 4).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_CAT.get(), 4).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_PILLAGER.get(), 3).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_VINDICATOR.get(), 3).m_146270_();
        SYMBIONT_HARDER_MOBS = (net.minecraft.util.random.SimpleWeightedRandomList<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>>)(net.minecraft.util.random.SimpleWeightedRandomList)net.minecraft.util.random.SimpleWeightedRandomList.m_146263_().m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_ZOMBIE.get(), 8).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_VILLAGER.get(), 6).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_SKELETON.get(), 8).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_SPIDER.get(), 6).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_CREEPER.get(), 1).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_SNOW_GOLEM.get(), 1).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_PHANTOM.get(), 3).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_BEE.get(), 6).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_PARROT.get(), 1).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_WOLF.get(), 2).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_CAT.get(), 2).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_PILLAGER.get(), 3).m_146271_((net.minecraft.world.entity.EntityType)nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_VINDICATOR.get(), 6).m_146270_();
    }
}
