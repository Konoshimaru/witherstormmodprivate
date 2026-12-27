package nonamecrackers2.witherstormmod.common.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SymbiontSpell;
import nonamecrackers2.witherstormmod.common.entity.goal.symbiont.PrepareSpellGoal;
import nonamecrackers2.witherstormmod.common.entity.goal.symbiont.SummonMobsGoal;
import nonamecrackers2.witherstormmod.common.entity.goal.symbiont.SymbiontDoNothingGoal;
import nonamecrackers2.witherstormmod.common.entity.goal.symbiont.UseSpellGoal;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSymbiontSpellTypes;

/** Withered Symbiont boss with the original ATTACKING, SUMMONING and VULNERABLE stages. */
public class WitheredSymbiontEntity extends Monster {
   public enum BossfightStage { ATTACKING, SUMMONING, VULNERABLE }

   public static final java.util.function.Predicate<LivingEntity> TARGET_PREDICATE =
      target -> target.isAlive() && !target.isSpectator()
         && (!(target instanceof Player player) || !player.isCreative());
   public static final java.util.function.Predicate<LivingEntity> MOB_TARGET_PREDICATE =
      target -> TARGET_PREDICATE.test(target) && !(target instanceof WitherSickened);
   public static final java.util.function.Predicate<LivingEntity> PULSE_PREDICATE =
      target -> MOB_TARGET_PREDICATE.test(target) && !(target instanceof WitheredSymbiontEntity);

   private static final EntityDataAccessor<Integer> BOSSFIGHT_STAGE =
      SynchedEntityData.defineId(WitheredSymbiontEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> SPELL_TYPE =
      SynchedEntityData.defineId(WitheredSymbiontEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> NON_BOSS_MODE =
      SynchedEntityData.defineId(WitheredSymbiontEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> RUSH_MODE =
      SynchedEntityData.defineId(WitheredSymbiontEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> SHOULD_NOT_GO_OVER_HALF =
      SynchedEntityData.defineId(WitheredSymbiontEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> SPELL_CASTING_TICKS =
      SynchedEntityData.defineId(WitheredSymbiontEntity.class, EntityDataSerializers.INT);

   private final ServerBossEvent bossInfo = new ServerBossEvent(
      Component.literal("Withered Symbiont"), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
   // Mob invokes registerGoals() from its constructor, before subclass field initializers run.
   // Initialize this list inside registerGoals() so it exists during that virtual call.
   private List<Goal> bossFightGoals;
   private MeleeAttackGoal attackGoal;
   private PrepareSpellGoal prepareSpellGoal;
   private UseSpellGoal useSpellGoal;
   private SummonMobsGoal summonMobsGoal;
   private SymbiontDoNothingGoal doNothingGoal;
   private BossfightStage stage = BossfightStage.ATTACKING;
   private boolean transitioning;
   private int stageTicks;
   private int spellCastingTime;
   private int nextSpellPickCount;
   private int spellsUsed;
   private boolean smashing;
   private boolean halfHealthLimit = true;
   private float tearAlpha;
   private float oldTearAlpha;
   private float crouchAnim;
   private float oldCrouchAnim;
   private SymbiontSpell spellInstance;
   private UUID summoner;

   public WitheredSymbiontEntity(EntityType<? extends WitheredSymbiontEntity> type, Level level) {
      super(type, level);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 60.0D)
         .add(Attributes.MOVEMENT_SPEED, 0.15D)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
         .add(Attributes.ATTACK_DAMAGE, 16.0D)
         .add(Attributes.FOLLOW_RANGE, 45.0D);
   }

   @Override
   protected void registerGoals() {
      bossFightGoals = new ArrayList<>();
      attackGoal = new MeleeAttackGoal(this, 1.0D, true);
      prepareSpellGoal = new PrepareSpellGoal(this);
      useSpellGoal = new UseSpellGoal(this);
      summonMobsGoal = new SummonMobsGoal(this);
      doNothingGoal = new SymbiontDoNothingGoal(this);
      bossFightGoals.add(attackGoal);
      bossFightGoals.add(prepareSpellGoal);
      bossFightGoals.add(useSpellGoal);
      bossFightGoals.add(summonMobsGoal);
      bossFightGoals.add(doNothingGoal);

      goalSelector.addGoal(1, prepareSpellGoal);
      goalSelector.addGoal(2, useSpellGoal);
      goalSelector.addGoal(3, attackGoal);
      goalSelector.addGoal(4, new FloatGoal(this));
      goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7D));
      goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
      goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      targetSelector.addGoal(1, new HurtByTargetGoal(this));
      targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, TARGET_PREDICATE::test));
   }

   private void clearBossFightGoals() {
      for (Goal goal : bossFightGoals) goalSelector.removeGoal(goal);
   }

   private void addBossFightGoal(int priority, Goal goal) {
      goalSelector.addGoal(priority, goal);
   }

   public boolean isTransitioning() { return transitioning; }

   public void setStage(BossfightStage next) {
      if (next == null) return;
      if (level().isClientSide) {
         stage = next;
         entityData.set(BOSSFIGHT_STAGE, next.ordinal());
         return;
      }
      transitioning = true;
      BossfightStage previous = getStage();
      if (previous != next) {
         clearBossFightGoals();
         if (previous == BossfightStage.ATTACKING) {
            spellsUsed = 0;
            setSpell(WitherStormModSymbiontSpellTypes.EMPTY);
         }
      }
      stage = next;
      stageTicks = 0;
      entityData.set(BOSSFIGHT_STAGE, next.ordinal());
      switch (next) {
         case ATTACKING -> {
            spellsUsed = 0;
            setSpell(WitherStormModSymbiontSpellTypes.EMPTY);
            addBossFightGoal(1, prepareSpellGoal);
            addBossFightGoal(2, useSpellGoal);
            addBossFightGoal(3, attackGoal);
         }
         case SUMMONING -> addBossFightGoal(1, summonMobsGoal);
         case VULNERABLE -> {
            addBossFightGoal(1, doNothingGoal);
            playSound(WitherStormModSoundEvents.WITHERED_SYMBIONT_POWER_DOWN.get(), 4.0F, 1.0F);
         }
      }
      transitioning = false;
   }

   public void nextStage() {
      BossfightStage next = BossfightStage.values()[(getStage().ordinal() + 1) % BossfightStage.values().length];
      if (next == BossfightStage.SUMMONING && isNonBossMode()) next = BossfightStage.VULNERABLE;
      setStage(next);
   }

   public BossfightStage getStage() {
      int id = Mth.clamp(entityData.get(BOSSFIGHT_STAGE), 0, BossfightStage.values().length - 1);
      return BossfightStage.values()[id];
   }

   public int getStageTicks() { return stageTicks; }
   public boolean isCastingSpell() { return spellCastingTime > 0; }
   public boolean isSummoningMobs() { return getStage() == BossfightStage.SUMMONING; }
   public boolean isVulnerable() { return getStage() == BossfightStage.VULNERABLE; }
   public int getSpellsUsed() { return spellsUsed; }
   public int getSpellCastingTime() { return spellCastingTime; }
   /** Valid on both sides, unlike the server's countdown. */
   public int getSyncedCastingTicks() { return entityData.get(SPELL_CASTING_TICKS); }
   public UseSpellGoal getUseSpellGoal() { return useSpellGoal; }
   public int getNextSpellPickCount() { return nextSpellPickCount; }
   public void setNextSpellPickCount(int count) { nextSpellPickCount = count; }
   public void setHalfHealthLimit(boolean value) {
      halfHealthLimit = value;
      entityData.set(SHOULD_NOT_GO_OVER_HALF, value);
   }
   public boolean shouldNotGoOverHalfHealth() { return !isNonBossMode() && halfHealthLimit; }
   public boolean shouldIncreaseDifficulty() { return isRushMode() || getHealth() / getMaxHealth() <= 0.5F; }
   public boolean isNonBossMode() { return entityData.get(NON_BOSS_MODE); }
   public void setNonBossMode(boolean mode) { entityData.set(NON_BOSS_MODE, mode); }
   public boolean isRushMode() { return entityData.get(RUSH_MODE); }
   public void setRushMode(boolean mode) { entityData.set(RUSH_MODE, mode); }
   public boolean isSmashing() { return smashing; }
   public void setSmashing(boolean value) { smashing = value; }
   public float getVulnerableAnim(float partialTick) { return Mth.lerp(partialTick, oldCrouchAnim, crouchAnim); }

   public SpellType getSpell() { return WitherStormModSymbiontSpellTypes.byId(entityData.get(SPELL_TYPE)); }
   public void setSpell(SpellType spell) {
      entityData.set(SPELL_TYPE, WitherStormModSymbiontSpellTypes.idOf(spell));
      if (!level().isClientSide) spellInstance = spell.makeSpell(this);
   }
   public SymbiontSpell getSpellInstance() { return spellInstance; }
   public boolean hasSpell() { return getSpell() != WitherStormModSymbiontSpellTypes.EMPTY; }
   public boolean canPickSpell() { return !hasSpell() || nextSpellPickCount <= 0; }
   public void spellUsed() { spellsUsed++; }

   public void beginSpellCasting() {
      if (level().isClientSide || spellInstance == null) return;
      LivingEntity target = getTarget();
      if (target == null) return;
      spellInstance.start(target);
      spellCastingTime = getSpell().spellTime();
      entityData.set(SPELL_CASTING_TICKS, spellCastingTime);
   }

   public void doSpellCasting() {
      if (level().isClientSide || spellInstance == null) return;
      LivingEntity target = getTarget();
      if (target != null && target.isAlive()) {
         spellInstance.doCasting(target);
      } else if ((getSpell().spellTime() - spellCastingTime) % 20 == 0) {
         breakSpell();
      }
   }

   public void castSpell() {
      if (level().isClientSide || spellInstance == null) return;
      LivingEntity target = getTarget();
      if (target != null && target.isAlive()) spellInstance.cast(target);
      spellInstance.finish();
      spellInstance = null;
   }

   public void breakSpell() {
      if (spellCastingTime <= 0) return;
      spellCastingTime = 0;
      entityData.set(SPELL_CASTING_TICKS, 0);
      if (spellInstance != null) spellInstance.finish();
      spellInstance = null;
   }

   public void setAndCastSpell(SpellType type) {
      if (type == WitherStormModSymbiontSpellTypes.EMPTY || isVulnerable()) return;
      nextSpellPickCount = 0;
      setSpell(type);
      useSpellGoal.setNextAttackTickCount(tickCount + 1);
      playSound(WitherStormModSoundEvents.WITHERED_SYMBIONT_PREPARE_SPELL.get(), 4.0F, 1.0F);
      nextSpellPickCount = 400 + random.nextInt(400) - (shouldIncreaseDifficulty() ? 320 : 0);
      if (shouldNotGoOverHalfHealth() && getHealth() / getMaxHealth() <= 0.5F) setHalfHealthLimit(false);
   }

   public Stream<LivingEntity> getNearbyTargets(java.util.function.Predicate<LivingEntity> predicate) {
      return level().getEntitiesOfClass(LivingEntity.class,
         getBoundingBox().inflate(getAttributeValue(Attributes.FOLLOW_RANGE)),
         target -> target != this && predicate.test(target)).stream();
   }

   public LivingEntity getRandomNearbyTargetOrFallback(LivingEntity fallback,
         java.util.function.Predicate<LivingEntity> predicate) {
      List<LivingEntity> nearby = getNearbyTargets(predicate).toList();
      return nearby.isEmpty() ? fallback : nearby.get(random.nextInt(nearby.size()));
   }

   public void setOwner(WitherStormEntity storm) {
      summoner = storm == null ? null : storm.getUUID();
   }

   public WitherStormEntity getOwner() {
      if (summoner == null || !(level() instanceof net.minecraft.server.level.ServerLevel server)) return null;
      for (var candidate : server.getServer().getAllLevels()) {
         if (candidate.getEntity(summoner) instanceof WitherStormEntity storm) return storm;
      }
      return null;
   }

   @Override
   public void tick() {
      super.tick();
      oldCrouchAnim = crouchAnim;
      if (isVulnerable()) crouchAnim = Math.min(0.6F, crouchAnim + ((1.0F - crouchAnim) * 0.1F + 0.02F));
      else crouchAnim = Math.max(0.0F, crouchAnim - 0.1F);
      oldTearAlpha = tearAlpha;
      float targetAlpha = isVulnerable() ? 1.0F : 0.0F;
      tearAlpha = Mth.clamp(tearAlpha + (targetAlpha - tearAlpha) * 0.05F, 0.0F, 1.0F);

      if (!level().isClientSide) {
         bossInfo.setName(getDisplayName());
         bossInfo.setProgress(getMaxHealth() <= 0.0F ? 0.0F : getHealth() / getMaxHealth());
         stageTicks++;
         if (nextSpellPickCount > 0) nextSpellPickCount--;
         if (spellCastingTime > 0) {
            spellCastingTime--;
            entityData.set(SPELL_CASTING_TICKS, spellCastingTime);
            doSpellCasting();
            if (spellCastingTime <= 0) castSpell();
         }
         if (getStage() == BossfightStage.ATTACKING && getTarget() != null && spellsUsed > 5
               && !isCastingSpell() && stageTicks % 80 == 0) {
            setStage(BossfightStage.SUMMONING);
         } else if (getStage() == BossfightStage.VULNERABLE && stageTicks > 4800) {
            setStage(BossfightStage.ATTACKING);
         }
      }
   }

   public void setTearsVisible(boolean visible) {
      if (visible && !isVulnerable()) setStage(BossfightStage.VULNERABLE);
      else if (!visible && isVulnerable()) setStage(BossfightStage.ATTACKING);
   }
   public float getTearAlpha(float partialTick) { return Mth.lerp(partialTick, oldTearAlpha, tearAlpha); }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!isVulnerable() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
      return super.hurt(source, amount);
   }

   @Override
   public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
      // The original Withered Symbiont is immune to fall damage.
      return false;
   }

   @Override
   public void startSeenByPlayer(ServerPlayer player) {
      super.startSeenByPlayer(player);
      bossInfo.addPlayer(player);
   }
   @Override
   public void stopSeenByPlayer(ServerPlayer player) {
      super.stopSeenByPlayer(player);
      bossInfo.removePlayer(player);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(BOSSFIGHT_STAGE, BossfightStage.ATTACKING.ordinal());
      builder.define(SPELL_TYPE, WitherStormModSymbiontSpellTypes.idOf(WitherStormModSymbiontSpellTypes.EMPTY));
      builder.define(NON_BOSS_MODE, false);
      builder.define(RUSH_MODE, false);
      builder.define(SHOULD_NOT_GO_OVER_HALF, true);
      builder.define(SPELL_CASTING_TICKS, 0);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      BossfightStage loadedStage = BossfightStage.values()[Mth.clamp(tag.getInt("BossfightStage"), 0, BossfightStage.values().length - 1)];
      int loadedStageTicks = tag.getInt("StageTicks");
      int loadedSpellTicks = tag.getInt("SpellCastingTicks");
      int loadedNextSpellPick = tag.getInt("NextSpellPick");
      int loadedSpellsUsed = tag.getInt("SpellsUsed");
      String loadedSpell = tag.getString("Spell");
      setNonBossMode(tag.getBoolean("NonBossMode"));
      setRushMode(tag.getBoolean("RushMode"));
      halfHealthLimit = !tag.contains("HalfHealthLimit") || tag.getBoolean("HalfHealthLimit");
      entityData.set(SHOULD_NOT_GO_OVER_HALF, halfHealthLimit);
      summoner = tag.hasUUID("Summoner") ? tag.getUUID("Summoner") : null;

      // setStage initializes the stage's goal set and resets its clock. Restore
      // the saved values only after that initialization to avoid erasing them.
      if (!level().isClientSide) setStage(loadedStage);
      else {
         stage = loadedStage;
         entityData.set(BOSSFIGHT_STAGE, loadedStage.ordinal());
      }
      stageTicks = loadedStageTicks;
      nextSpellPickCount = loadedNextSpellPick;
      spellsUsed = loadedSpellsUsed;
      setSpell(WitherStormModSymbiontSpellTypes.byName(loadedSpell));
      spellCastingTime = loadedSpellTicks;
      entityData.set(SPELL_CASTING_TICKS, spellCastingTime);
   }
   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("BossfightStage", getStage().ordinal());
      tag.putInt("StageTicks", stageTicks);
      tag.putInt("SpellCastingTicks", spellCastingTime);
      tag.putInt("NextSpellPick", nextSpellPickCount);
      tag.putInt("SpellsUsed", spellsUsed);
      tag.putBoolean("NonBossMode", isNonBossMode());
      tag.putBoolean("RushMode", isRushMode());
      tag.putBoolean("HalfHealthLimit", halfHealthLimit);
      tag.putString("Spell", WitherStormModSymbiontSpellTypes.nameOf(getSpell()));
      if (summoner != null) tag.putUUID("Summoner", summoner);
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return isVulnerable() ? null : WitherStormModSoundEvents.WITHERED_SYMBIONT_AMBIENT.get();
   }
   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return WitherStormModSoundEvents.WITHERED_SYMBIONT_HURT.get();
   }
   @Override
   protected SoundEvent getDeathSound() {
      return WitherStormModSoundEvents.WITHERED_SYMBIONT_DEATH.get();
   }
   @Override
   protected void playStepSound(BlockPos pos, BlockState state) {
      playSound(WitherStormModSoundEvents.WITHERED_SYMBIONT_STEP.get(), 0.3F, 1.0F);
   }
}
