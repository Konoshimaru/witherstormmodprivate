package nonamecrackers2.witherstormmod.common.entity;

import java.util.EnumSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.api.common.entity.WitherStormBase;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

/** A severed head lying in the bowels. It wakes during the last wave and is silenced by enough damage. */
public class WitherStormHeadEntity extends Monster implements WitherStormBase {
   private static final EntityDataAccessor<Boolean> ACTIVE = define();
   private static final EntityDataAccessor<Boolean> ROARING = define();
   private static final EntityDataAccessor<Boolean> BITING = define();
   private static final EntityDataAccessor<Boolean> HURT = define();

   private int nextRoar = 400 + random.nextInt(600);
   private int roarTime;
   private int shootTime = 100;
   private int biteTime;
   private int deathTicks;
   private float mouth, mouthOld;
   private float shake, shakeOld;
   private boolean shaking;

   public WitherStormHeadEntity(EntityType<? extends WitherStormHeadEntity> type, Level level) {
      super(type, level);
      this.noCulling = true;
      this.setNoGravity(true);
   }

   private static EntityDataAccessor<Boolean> define() {
      return SynchedEntityData.defineId(WitherStormHeadEntity.class, EntityDataSerializers.BOOLEAN);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 60.0).add(Attributes.FOLLOW_RANGE, 40.0)
         .add(Attributes.MOVEMENT_SPEED, 0.0).add(Attributes.ARMOR, 8.0);
   }

   public boolean isActive() { return entityData.get(ACTIVE); }
   public void setActive(boolean value) { entityData.set(ACTIVE, value); }
   public boolean isHurt() { return entityData.get(HURT); }
   public boolean isRoaring() { return entityData.get(ROARING); }
   public boolean isBiting() { return entityData.get(BITING); }

   public void roar(int time) {
      entityData.set(ROARING, true);
      roarTime = time;
      playSound(WitherStormModSoundEvents.WITHER_STORM_ROAR.get(), getSoundVolume(), 1.0F);
   }

   private void bite() {
      biteTime = 10;
      entityData.set(BITING, true);
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
         }
      };
   }

   @Override
   protected void registerGoals() {
      goalSelector.addGoal(0, new Goal() {
         {
            setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
         }

         @Override
         public boolean canUse() {
            return !isActive() || isHurt();
         }
      });
      goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 12.0F));
      goalSelector.addGoal(4, new RandomLookAroundGoal(this));
      targetSelector.addGoal(0, new HurtByTargetGoal(this));
      targetSelector.addGoal(2, new NearestAttackableTargetGoal<LivingEntity>(this, LivingEntity.class, 100, true, false,
            target -> isActive() && !isHurt() && isPrey(target)) {
         @Override
         protected AABB getTargetSearchArea(double range) {
            return mob.getBoundingBox().inflate(range);
         }
      });
   }

   private boolean isPrey(LivingEntity target) {
      if (target instanceof WitherSickened || target instanceof WitheredSymbiontEntity || target instanceof TentacleEntity
            || target instanceof CommandBlockEntity || target instanceof WitherStormHeadEntity || target instanceof WitherStormEntity) {
         return false;
      }
      // Each head takes its own victim.
      return level().getEntitiesOfClass(WitherStormHeadEntity.class, getBoundingBox().inflate(40.0),
         other -> other != this && !other.isHurt() && other.getTarget() == target).isEmpty();
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (level().isClientSide || isDeadOrPlayingDead()) return;
      if (--nextRoar <= 0) {
         nextRoar = 400 + random.nextInt(600);
         roar(40);
      }
      if (roarTime > 0 && --roarTime == 0) entityData.set(ROARING, false);
      if (biteTime > 0 && --biteTime == 0) {
         entityData.set(BITING, false);
         playSound(WitherStormModSoundEvents.WITHER_STORM_BITE.get(), getSoundVolume(), 1.0F);
      }
      // A silenced head can no longer drag prey in, but still spits skulls.
      if (isHurt() && shootTime > 0 && --shootTime == 0) {
         LivingEntity target = getTarget();
         if (target != null) {
            WitherSkull skull = new WitherSkull(level(), this, target.position().subtract(position()).normalize());
            skull.setPos(getX(), getY(0.5), getZ());
            if (random.nextInt(16) == 1) skull.setDangerous(true);
            level().addFreshEntity(skull);
            playSound(SoundEvents.WITHER_SHOOT, 2.0F, 1.0F);
         }
         shootTime = 60 + random.nextInt(40);
      }
   }

   @Override
   protected void customServerAiStep() {
      super.customServerAiStep();
      if (!isActive() || isHurt()) return;
      LivingEntity target = getTarget();
      if (target != null) {
         getLookControl().setLookAt(target);
         target.setDeltaMovement(position().subtract(target.position()).normalize().scale(0.2));
         target.hurtMarked = true;
         if (getBoundingBox().intersects(target.getBoundingBox())) {
            boolean hit = target instanceof Player
               ? target.hurt(damageSources().mobAttack(this), 3.5F)
               : target.hurt(damageSources().mobAttack(this), Float.MAX_VALUE);
            if (hit) bite();
         }
      }
      if (tickCount % 80 == 0) heal(10.0F);
   }

   @Override
   public void tick() {
      super.tick();
      mouthOld = mouth;
      if (isBiting()) mouth = Math.min(1.4F, mouth + (1.0F - mouth) * 0.16F + 0.1F);
      else if (isRoaring()) mouth = Math.min(2.0F, mouth + (1.0F - mouth) * 0.15F + 0.04F);
      else mouth = Math.max(0.0F, mouth - mouth * 0.16F - 0.02F);
      shakeOld = shake;
      if (isHurt() && isActive() && tickCount % 20 == 0) shaking = true;
      if (shaking && (shake += 0.02F + random.nextFloat() * 0.05F) >= 2.0F) {
         shake = shakeOld = 0.0F;
         shaking = false;
      }
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(source, amount);
      if (!isActive() || isHurt()) return false;
      if (!level().isClientSide && !isRoaring()) roar(20);
      boolean hit = super.hurt(source, amount);
      if (!level().isClientSide && getHealth() < getMaxHealth() / 1.5F) entityData.set(HURT, true);
      return hit;
   }

   @Override
   protected void tickDeath() {
      deathTicks++;
      setXRot(Math.max(-50.0F, getXRot() - 1.0F));
      if (!level().isClientSide && deathTicks > 120) remove(RemovalReason.KILLED);
   }

   @Override
   public void knockback(double strength, double x, double z) { }
   @Override
   public boolean isPushable() { return false; }
   @Override
   public boolean isPushedByFluid() { return false; }
   @Override
   public void checkDespawn() { }
   @Override
   public boolean canBeAffected(MobEffectInstance effect) { return false; }
   @Override
   public boolean isInWall() { return false; }
   @Override
   protected float getSoundVolume() { return 8.0F; }
   @Override
   protected SoundEvent getAmbientSound() { return isActive() ? WitherStormModSoundEvents.WITHER_STORM_GROWL.get() : null; }
   @Override
   protected SoundEvent getHurtSound(DamageSource source) { return WitherStormModSoundEvents.WITHER_STORM_HURT.get(); }
   @Override
   public int getAmbientSoundInterval() { return 80 + random.nextInt(40); }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(ACTIVE, true);
      builder.define(ROARING, false);
      builder.define(BITING, false);
      builder.define(HURT, false);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("IsActive", isActive());
      tag.putBoolean("IsHurt", isHurt());
      tag.putFloat("YBodyRot", yBodyRot);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("IsActive")) setActive(tag.getBoolean("IsActive"));
      entityData.set(HURT, tag.getBoolean("IsHurt"));
      if (tag.contains("YBodyRot")) yBodyRot = yBodyRotO = tag.getFloat("YBodyRot");
   }

   @Override
   public Vec3 getHeadPos(int head) { return getBoundingBox().getCenter(); }
   @Override
   public boolean tractorBeamActive(int head) {
      // The reference delegates to WitherStormBase's injury/disabled-head check
      // and then disables the beam only while this severed head is playing dead.
      return isActive() && !isHurt();
   }
   @Override
   public float getMouthAnimation(int head, float pt) { return Mth.lerp(pt, mouthOld, mouth); }
   @Override
   public float getBrokenJawAnimation(int head, float pt) { return 0.0F; }
   @Override
   public float getTentacleAnimation(float pt) { return 0.0F; }
   @Override
   public float getHeadYRot(int head) { return yHeadRot; }
   @Override
   public float getHeadYRotO(int head) { return yHeadRotO; }
   @Override
   public float getHeadXRot(int head) { return getXRot(); }
   @Override
   public float getHeadXRotO(int head) { return xRotO; }
   @Override
   public float getXBodyRot() { return 0.0F; }
   @Override
   public float getXBodyRotO() { return 0.0F; }
   @Override
   public boolean areOtherHeadsDisabled() { return false; }
   @Override
   public boolean isHeadInjured(int head) { return isHurt(); }
   @Override
   public float getHeadShakeAnim(int head, float pt) {
      float lerp = Mth.clamp(Mth.lerp(pt, shakeOld, shake), 0.0F, 1.0F);
      return Mth.sin(lerp * Mth.PI) * Mth.sin(lerp * Mth.PI * 12.0F) * 0.05F * Mth.PI;
   }
   @Override
   public boolean isDeadOrPlayingDead() { return !isActive() || isDeadOrDying(); }
}
