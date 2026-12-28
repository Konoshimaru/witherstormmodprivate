package nonamecrackers2.witherstormmod.common.entity;

import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.SymbiontPlayerData;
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
import net.minecraft.world.entity.Mob;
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
      target -> target.isAttackable() && target instanceof Player;
   public static final java.util.function.Predicate<LivingEntity> MOB_TARGET_PREDICATE =
      target -> target.isAttackable()
         && !(target instanceof WitherSickened) && !(target instanceof WitheredSymbiontEntity)
         && !(target instanceof WitherStormEntity) && !(target instanceof WitherStormHeadEntity)
         && !(target instanceof TentacleEntity) && !(target instanceof net.minecraft.world.entity.monster.EnderMan)
         && !(target instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon)
         && !(target instanceof net.minecraft.world.entity.boss.wither.WitherBoss)
         && !(target instanceof net.minecraft.world.entity.monster.WitherSkeleton)
         && (target instanceof net.minecraft.world.entity.npc.AbstractVillager
            || target instanceof net.minecraft.world.entity.animal.AbstractGolem || target instanceof Monster
            || target instanceof net.minecraft.world.entity.animal.Animal
            || target instanceof net.minecraft.world.entity.NeutralMob || target instanceof Player);
   public static final java.util.function.Predicate<LivingEntity> PULSE_PREDICATE =
      target -> target.isAttackable() && !(target instanceof WitheredSymbiontEntity)
         && !(target instanceof WitherStormEntity) && !(target instanceof WitherStormHeadEntity)
         && !(target instanceof TentacleEntity) && !(target instanceof CommandBlockEntity);

   private static final EntityDataAccessor<Boolean> ATTACK_DELAYED =
      SynchedEntityData.defineId(WitheredSymbiontEntity.class, EntityDataSerializers.BOOLEAN);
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
   private int smashAirTime;
   private int attackDelay;
   private int specialDeathTime;
   private final List<LivingEntity> entitiesToThrow = new ArrayList<>();
   private final List<UUID> fightContributors = new ArrayList<>();
   private final List<net.minecraft.world.item.ItemStack> dropItems = new ArrayList<>();
   private boolean halfHealthLimit = true;
   private float tearAlpha;
   private float oldTearAlpha;
   private float crouchAnim;
   private float oldCrouchAnim;
   private SymbiontSpell spellInstance;
   private UUID summoner;

   public WitheredSymbiontEntity(EntityType<? extends WitheredSymbiontEntity> type, Level level) {
      super(type, level);
      this.xpReward = 150;
      this.lookControl = new net.minecraft.world.entity.ai.control.LookControl(this) {
         @Override protected boolean resetXRotOnTick() {
            return !isVulnerable() && !isDeadOrDying();
         }
      };
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 60.0D)
         .add(Attributes.MOVEMENT_SPEED, 0.15D)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
         .add(Attributes.ATTACK_DAMAGE, 16.0D)
         .add(Attributes.STEP_HEIGHT, 1.0D)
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
      targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
      targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, TARGET_PREDICATE::test));
      if (WitherStormModConfig.SHOULD_SYMBIONT_ATTACK_MOBS.get()) {
         targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false, MOB_TARGET_PREDICATE::test));
      }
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
   public void setNonBossMode(boolean mode) {
      entityData.set(NON_BOSS_MODE, mode);
      xpReward = mode ? 25 : 150;
   }
   public boolean isRushMode() { return entityData.get(RUSH_MODE); }
   public void setRushMode(boolean mode) { entityData.set(RUSH_MODE, mode); }
   public boolean hasAttackDelay() { return entityData.get(ATTACK_DELAYED); }
   public boolean isSmashing() { return smashing; }
   public void setSmashing(boolean value) {
      smashing = value;
      if (value) smashAirTime = 20;
   }
   @Override public float getJumpPower() { return super.getJumpPower(); }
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
      ((net.minecraft.server.level.ServerLevel) level()).sendParticles(
         nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes.COMMAND_BLOCK.get(),
         getX(), getEyeY(), getZ(), 10, 0.1D, 0.1D, 0.1D, 0.5D);
   }

   public void breakSpell() {
      if (spellCastingTime <= 0) return;
      spellCastingTime = 0;
      entityData.set(SPELL_CASTING_TICKS, 0);
      if (spellInstance != null) spellInstance.finish();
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
      double range = getAttributeValue(Attributes.FOLLOW_RANGE);
      return level().getNearbyEntities(LivingEntity.class,
         net.minecraft.world.entity.ai.targeting.TargetingConditions.forCombat().range(range).selector(predicate::test),
         this, getBoundingBox().inflate(range)).stream().filter(target -> target != this);
   }

   public LivingEntity getRandomNearbyTargetOrFallback(LivingEntity fallback,
         java.util.function.Predicate<LivingEntity> predicate) {
      List<LivingEntity> nearby = getNearbyTargets(predicate).filter(target -> target != fallback).toList();
      if (nearby.isEmpty() || random.nextInt(nearby.size() + 1) == 0) return fallback;
      return nearby.get(random.nextInt(nearby.size()));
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
      else crouchAnim = Math.max(0.0F, crouchAnim + (-crouchAnim * 0.4F - 0.1F));
      oldTearAlpha = tearAlpha;
      boolean tearShown = isVulnerable() || WitherStormModConfig.ATTACKABLE_WHEN_NOT_VULNERABLE.get();
      tearAlpha = Mth.clamp(tearAlpha + (tearShown ? 0.05F : -0.05F), 0.0F, 1.0F);
      if (!level().isClientSide) {
         bossInfo.setName(getDisplayName());
         bossInfo.setProgress(getMaxHealth() <= 0.0F ? 0.0F : getHealth() / getMaxHealth());
      }
   }

   @Override
   public void aiStep() {
      super.aiStep();
      stageTicks++;
      if (!level().isClientSide) tickCombat();
      else if (getSyncedCastingTicks() > 0 || isSummoningMobs()) spawnCastingParticles();
      if (getDeltaMovement().horizontalDistanceSqr() > 2.5E-7D && random.nextInt(5) == 0) {
         BlockPos below = BlockPos.containing(getX(), getY() - 0.2D, getZ());
         BlockState state = level().getBlockState(below);
         if (!state.isAir()) {
            level().addParticle(new net.minecraft.core.particles.BlockParticleOption(
                  net.minecraft.core.particles.ParticleTypes.BLOCK, state).setPos(below),
               getX() + (random.nextFloat() - 0.5D) * getBbWidth(), getY() + 0.1D,
               getZ() + (random.nextFloat() - 0.5D) * getBbWidth(),
               4.0D * (random.nextFloat() - 0.5D), 0.5D, (random.nextFloat() - 0.5D) * 4.0D);
         }
      }
   }

   private void spawnCastingParticles() {
      for (int i = 0; i < 5; i++) {
         double x = getX() + random.nextGaussian() * 2.0D;
         double y = getEyeY() + random.nextGaussian() * 2.0D;
         double z = getZ() + random.nextGaussian() * 2.0D;
         net.minecraft.world.phys.Vec3 delta = getEyePosition(1.0F).subtract(x, y, z).normalize().scale(0.2D);
         level().addParticle(nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes.COMMAND_BLOCK.get(),
            x, y, z, delta.x, delta.y, delta.z);
      }
   }

   private void tickCombat() {
      if (spellCastingTime > 0) {
         spellCastingTime--;
         entityData.set(SPELL_CASTING_TICKS, spellCastingTime);
         doSpellCasting();
         if (spellCastingTime <= 0) castSpell();
         tickProtection(getSpell());
      }
      if (nextSpellPickCount > 0) nextSpellPickCount--;
      tickSmash();
      if (getStage() == BossfightStage.ATTACKING && getTarget() != null && spellsUsed > 5
            && !isCastingSpell() && stageTicks % 80 == 0) {
         nextStage();
      } else if (getStage() == BossfightStage.VULNERABLE && stageTicks > 4800) {
         nextStage();
      }
      if (attackDelay > 0 && --attackDelay <= 0 && isVulnerable()) setStage(BossfightStage.ATTACKING);
      entityData.set(ATTACK_DELAYED, attackDelay > 0);
   }

   /** Players who get close while a protected spell is being cast are thrown back. */
   private void tickProtection(SpellType type) {
      if (!type.doProtection()) return;
      var conditions = net.minecraft.world.entity.ai.targeting.TargetingConditions.forNonCombat()
         .range(type.protectionRadius()).selector(target -> target instanceof Player);
      for (Player player : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(type.protectionRadius()))) {
         if (!entitiesToThrow.contains(player) && conditions.test(this, player)) {
            entitiesToThrow.add(player);
            playSound(WitherStormModSoundEvents.WITHERED_SYMBIONT_LAUNCH_MOB.get(), 16.0F, 1.0F);
         }
      }
      for (var iterator = entitiesToThrow.iterator(); iterator.hasNext(); ) {
         LivingEntity target = iterator.next();
         if (conditions.test(this, target)) {
            target.setDeltaMovement(position().subtract(target.position()).normalize().add(0.0D, -0.5D, 0.0D)
               .scale(-type.protectionThrowStrength()));
            target.hurtMarked = true;
         } else {
            iterator.remove();
         }
      }
   }

   /** A smash hangs for 20 ticks, slams down, and explodes on landing. */
   private void tickSmash() {
      if (!smashing) return;
      if (smashAirTime > 0) {
         if (--smashAirTime <= 0) setDeltaMovement(getDeltaMovement().x, -5.0D, getDeltaMovement().z);
      } else if (onGround()) {
         smashing = false;
         level().explode(this, getX(), getY(), getZ(), shouldIncreaseDifficulty() ? 2.5F : 1.5F,
            net.minecraft.world.level.Level.ExplosionInteraction.MOB);
      }
   }

   public float getTearAlpha(float partialTick) { return Mth.lerp(partialTick, oldTearAlpha, tearAlpha); }

   /** Only the tear on its back can be hurt. */
   @Override
   public boolean hurt(DamageSource source, float amount) {
      net.minecraft.world.entity.Entity direct = source.getDirectEntity();
      if (direct instanceof net.minecraft.world.entity.projectile.AbstractHurtingProjectile
            || direct instanceof net.minecraft.world.entity.projectile.AbstractArrow) {
         var owner = ((net.minecraft.world.entity.projectile.Projectile) direct).getOwner();
         if (owner instanceof WitherSickened || owner instanceof WitheredSymbiontEntity) return false;
      }
      if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(source, amount);
      boolean needsVulnerable = isCastingSpell() || !WitherStormModConfig.ATTACKABLE_WHEN_NOT_VULNERABLE.get();
      if (needsVulnerable && !isVulnerable()) return false;
      net.minecraft.world.entity.Entity attacker = source.getEntity();
      if (attacker == null) return false;
      double angle = Math.atan2(attacker.getX() - getX(), attacker.getZ() - getZ()) * Mth.RAD_TO_DEG;
      // positiveModulo: the original's plain % lets large body yaws count as a hit from any side.
      double difference = Mth.positiveModulo(-yBodyRot - angle + 540.0D, 360.0D);
      if (difference > 40.0D && difference < 320.0D) return false;
      if (level().isClientSide) return super.hurt(source, amount);
      if (isVulnerable() && attackDelay <= 0) attackDelay = 20;
      if (!isVulnerable() && attacker instanceof LivingEntity living && !isDeadOrDying()) {
         WitherStormModSymbiontSpellTypes.SMASH.makeSpell(this).cast(living);
      }
      if (source.is(DamageTypeTags.IS_EXPLOSION)) amount /= 4.0F;
      if (shouldNotGoOverHalfHealth()) {
         float predicted = getHealth() - amount;
         amount = Math.min(amount - (getMaxHealth() / 2.0F - predicted), amount);
      }
      float before = getHealth();
      boolean hurt = super.hurt(source, amount);
      if (before - getHealth() >= 5.0F && attacker instanceof Player && !fightContributors.contains(attacker.getUUID())) {
         fightContributors.add(attacker.getUUID());
      }
      return hurt;
   }

   @Override
   public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
      float base = (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
      float amount = (int) base > 0 ? base / 2.0F + random.nextInt((int) base) : base;
      DamageSource source = damageSources().mobAttack(this);
      boolean hurt = target.hurt(source, amount);
      if (hurt) {
         target.setDeltaMovement(target.getDeltaMovement().add(0.0D, 0.8D, 0.0D));
         target.hurtMarked = true;
         if (level() instanceof net.minecraft.server.level.ServerLevel server) {
            net.minecraft.world.item.enchantment.EnchantmentHelper.doPostAttackEffects(server, target, source);
         }
         setLastHurtMob(target);
      }
      return hurt;
   }

   @Override
   protected void doPush(net.minecraft.world.entity.Entity entity) {
      if (net.minecraft.world.entity.EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity)
            && entity instanceof LivingEntity living && TARGET_PREDICATE.test(living) && random.nextInt(20) == 0) {
         setTarget(living);
      }
      super.doPush(entity);
   }

   @Override public int decreaseAirSupply(int air) { return air; }
   @Override public boolean canBeLeashed() { return false; }
   @Override public float getVoicePitch() { return isDeadOrDying() ? 1.0F : super.getVoicePitch(); }
   @Override protected float getSoundVolume() { return isDeadOrDying() ? 1.0F : super.getSoundVolume(); }
   @Override public net.minecraft.world.phys.AABB getBoundingBoxForCulling() {
      return super.getBoundingBoxForCulling().inflate(3.0D);
   }

   @Override
   protected boolean canRide(net.minecraft.world.entity.Entity vehicle) {
      return super.canRide(vehicle) && !(vehicle instanceof net.minecraft.world.entity.vehicle.Boat)
         && !(vehicle instanceof net.minecraft.world.entity.vehicle.AbstractMinecart);
   }

   /** Never despawns while a Wither Storm is within 400 blocks. */
   @Override
   public void checkDespawn() {
      if (level().getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL && shouldDespawnInPeaceful()) {
         discard();
      } else if (!isPersistenceRequired() && !requiresCustomPersistence()
            && level().getEntitiesOfClass(WitherStormEntity.class, getBoundingBox().inflate(400.0D)).isEmpty()) {
         super.checkDespawn();
      } else {
         noActionTime = 0;
      }
   }

   @Override
   public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level,
         net.minecraft.world.DifficultyInstance difficulty, net.minecraft.world.entity.MobSpawnType spawnType,
         net.minecraft.world.entity.SpawnGroupData data) {
      int players = level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(150.0D),
         player -> player.isAlive() && !player.isSpectator()).size();
      double bonus = players * WitherStormModConfig.HEALTH_SCALE_PER_PLAYER.get();
      var health = getAttribute(Attributes.MAX_HEALTH);
      if (players > 1 && bonus > 0.0D && health != null) {
         health.addOrReplacePermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("witherstormmod", "health_scaling"),
            bonus, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
         setHealth(getMaxHealth());
      }
      return super.finalizeSpawn(level, difficulty, spawnType, data);
   }

   /** The loot is rolled at death but only handed out when the long death animation ends. */
   @Override
   protected void dropFromLootTable(DamageSource source, boolean attackedRecently) {
      if (isNonBossMode()) {
         super.dropFromLootTable(source, attackedRecently);
         return;
      }
      var server = (net.minecraft.server.level.ServerLevel) level();
      var table = server.getServer().reloadableRegistries().getLootTable(getLootTable());
      var builder = new net.minecraft.world.level.storage.loot.LootParams.Builder(server)
         .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, this)
         .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, position())
         .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.DAMAGE_SOURCE, source)
         .withOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ATTACKING_ENTITY, source.getEntity())
         .withOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.DIRECT_ATTACKING_ENTITY, source.getDirectEntity());
      if (attackedRecently && lastHurtByPlayer != null) {
         builder.withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.LAST_DAMAGE_PLAYER, lastHurtByPlayer)
            .withLuck(lastHurtByPlayer.getLuck());
      }
      dropItems.clear();
      dropItems.addAll(table.getRandomItems(
         builder.create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.ENTITY), getLootTableSeed()));
   }

   @Override
   protected void tickDeath() {
      if (isNonBossMode()) {
         super.tickDeath();
         return;
      }
      specialDeathTime++;
      if (level().isClientSide) {
         for (int i = 0; i < (320 - specialDeathTime) / 40; i++) {
            deathParticle(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE);
         }
      }
      setXRot(getXRot() + Mth.clamp(Mth.degreesDifference(getXRot(), -50.0F), -3.0F, 3.0F));
      if (specialDeathTime != 320) return;
      if (level().isClientSide) {
         for (int i = 0; i < 20; i++) deathParticle(net.minecraft.core.particles.ParticleTypes.POOF);
      } else {
         handOutDrops();
      }
      remove(net.minecraft.world.entity.Entity.RemovalReason.KILLED);
   }

   private void deathParticle(net.minecraft.core.particles.ParticleOptions particle) {
      level().addParticle(particle, getRandomX(1.0D), getRandomY(), getRandomZ(1.0D),
         random.nextGaussian() * 0.02D, random.nextGaussian() * 0.02D, random.nextGaussian() * 0.02D);
   }

   /** With several players nearby each contributor gets a copy; otherwise the loot floats where it died. */
   private void handOutDrops() {
      List<Player> players = level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(20.0D),
         player -> !player.isSpectator());
      if (players.size() > 1 && !fightContributors.isEmpty() && WitherStormModConfig.BOOK_DROPS_IN_INVENTORY.get()) {
         for (UUID id : fightContributors) {
            for (Player player : players) {
               if (!player.getUUID().equals(id)) continue;
               for (var stack : dropItems) {
                  var copy = stack.copy();
                  if (!copy.isEmpty() && !player.getInventory().add(copy)) {
                     var item = spawnAtLocation(copy);
                     if (item != null) {
                        item.moveTo(player.position());
                        item.setTarget(id);
                     }
                  }
               }
            }
         }
      } else {
         for (var stack : dropItems) {
            net.minecraft.world.entity.item.ItemEntity item = stack.isEmpty() ? null : spawnAtLocation(stack, 8.0F);
            if (item != null) {
               item.setDeltaMovement(0.0D, -0.08D, 0.0D);
               item.setNoGravity(true);
            }
         }
      }
      dropItems.clear();
   }

   @Override
   public void die(DamageSource source) {
      super.die(source);
      if (level().isClientSide) return;
      WitherStormEntity owner = getOwner();
      if (getKillCredit() instanceof Player player && owner != null) SymbiontPlayerData.markKilled(player, owner);
      for (Player player : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(20.0D))) {
         SymbiontPlayerData.makeInvulnerable(player,
            WitherStormModConfig.PLAYER_INVULNERABLE_TIME.get() * 1200 + player.getRandom().nextInt(1200));
      }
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
      builder.define(ATTACK_DELAYED, false);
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

      attackDelay = tag.getInt("AttackDelay");
      smashing = tag.getBoolean("Smashing");
      smashAirTime = tag.getInt("SmashAirTime");
      setNonBossMode(tag.getBoolean("NonBossMode"));
      fightContributors.clear();
      for (var entry : tag.getList("FightContributors", net.minecraft.nbt.Tag.TAG_INT_ARRAY)) {
         fightContributors.add(net.minecraft.nbt.NbtUtils.loadUUID(entry));
      }
      dropItems.clear();
      for (var entry : tag.getList("DropItems", net.minecraft.nbt.Tag.TAG_COMPOUND)) {
         net.minecraft.world.item.ItemStack.parse(registryAccess(), entry).ifPresent(dropItems::add);
      }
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
      tag.putInt("AttackDelay", attackDelay);
      tag.putBoolean("Smashing", smashing);
      tag.putInt("SmashAirTime", smashAirTime);
      var contributors = new net.minecraft.nbt.ListTag();
      for (UUID id : fightContributors) contributors.add(net.minecraft.nbt.NbtUtils.createUUID(id));
      tag.put("FightContributors", contributors);
      var drops = new net.minecraft.nbt.ListTag();
      for (var stack : dropItems) if (!stack.isEmpty()) drops.add(stack.save(registryAccess()));
      tag.put("DropItems", drops);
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
      return isNonBossMode() ? WitherStormModSoundEvents.WITHERED_SYMBIONT_NORMAL_DEATH.get()
         : WitherStormModSoundEvents.WITHERED_SYMBIONT_DEATH.get();
   }
   @Override
   protected void playStepSound(BlockPos pos, BlockState state) {
      playSound(WitherStormModSoundEvents.WITHERED_SYMBIONT_STEP.get(), 0.3F, 1.0F);
   }
}
