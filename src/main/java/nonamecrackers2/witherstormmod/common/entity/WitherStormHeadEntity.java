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
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.monster.WitherSkeleton;
import nonamecrackers2.witherstormmod.common.tags.WitherStormModEntityTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.api.common.entity.WitherStormBase;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.init.WitherStormModDamageTypes;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.network.PlayerMotionPayload;
import net.neoforged.neoforge.network.PacketDistributor;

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
   private Vec3 distractedPos;
   private int distractedTime;
   private Goal lookTargetGoal;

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
      setRoar(false);
      roarTime = time;
   }

   public void setRoar(boolean screaming) {
      entityData.set(ROARING, true);
      playSound(screaming ? WitherStormModSoundEvents.WITHER_STORM_HURT.get()
         : WitherStormModSoundEvents.WITHER_STORM_ROAR.get(), getSoundVolume(), 1.0F);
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
            return isPlayingDead();
         }
      });
      goalSelector.addGoal(1, new LookAtDistractionGoal());
      lookTargetGoal = new Goal() {
         private LivingEntity target;

         {
            setFlags(EnumSet.of(Flag.LOOK));
         }

         @Override
         public boolean canUse() {
            LivingEntity current = getTarget();
            if (current == null || !current.isAlive()) return false;
            target = current;
            return true;
         }

         @Override
         public boolean canContinueToUse() {
            return target != null && target.isAlive() && getTarget() == target && !isHurt();
         }

         @Override
         public void stop() {
            target = null;
            super.stop();
         }

         @Override
         public void tick() {
            if (target != null) getLookControl().setLookAt(target);
         }
      };
      goalSelector.addGoal(2, lookTargetGoal);
      goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 12.0F));
      goalSelector.addGoal(4, new RandomLookAroundGoal(this));

      targetSelector.addGoal(0, new HurtByTargetGoal(this));
      targetSelector.addGoal(1, new NearestDistractionGoal());
      // The reference keeps a head's target while it is hurt so it can spit skulls at it.
      // setHurt() disables only the target-look goal; it does not erase the target.
      targetSelector.addGoal(2, new NearestAttackableTargetGoal<LivingEntity>(this, LivingEntity.class, 100, true, false,
            target -> isActive() && isPrey(target)) {
         @Override
         protected AABB getTargetSearchArea(double range) {
            return mob.getBoundingBox().inflate(range);
         }
      });
   }

   private boolean isDestroyerLivingType(LivingEntity target) {
      return target.isAlive()
         && !target.getType().is(WitherStormModEntityTags.WITHER_STORM_TARGETING_BLACKLIST)
         && !(target instanceof net.minecraft.world.entity.boss.wither.WitherBoss)
         && !(target instanceof FlyingMob)
         && !(target instanceof EnderDragon)
         && !(target instanceof WitherStormEntity)
         && !(target instanceof WitherSickened)
         && !(target instanceof CommandBlockEntity)
         && !(target instanceof WitheredSymbiontEntity)
         && !(target instanceof WitherStormHeadEntity)
         && !(target instanceof TentacleEntity)
         && !(target instanceof AmbientCreature)
         && !(target instanceof ArmorStand);
   }

   private boolean isPrey(LivingEntity target) {
      if (!isDestroyerLivingType(target)) return false;

      // Each active head takes a separate victim, matching the original isATarget check.
      return level().getEntitiesOfClass(WitherStormHeadEntity.class, getBoundingBox().inflate(getAttributeValue(Attributes.FOLLOW_RANGE)),
         other -> other != this && !other.isHurt() && other.getTarget() == target).isEmpty();
   }

   private boolean canBeDistracted() {
      return tractorBeamActive(0);
   }

   private boolean isDistracted() {
      return distractedPos != null;
   }

   @javax.annotation.Nullable
   public Vec3 getDistractedPos(int head) {
      return head == 0 ? distractedPos : null;
   }

   public void setDistractedPos(int head, @javax.annotation.Nullable Vec3 pos) {
      if (head == 0) distractedPos = pos;
   }

   public void makeDistracted(Vec3 pos, int time, int head) {
      if (head == 0) {
         distractedTime = time;
         distractedPos = pos;
      }
   }

   public boolean isPosBehindBack(Vec3 pos) {
      // The original severed head never rejects distraction positions as behind its back.
      return false;
   }

   public void setLookAt(int head, @javax.annotation.Nullable Vec3 pos, int steps) {
      if (head == 0 && pos != null) getLookControl().setLookAt(pos.x, pos.y, pos.z);
   }

   public void setHurt(boolean hurt) {
      entityData.set(HURT, hurt);
      if (lookTargetGoal == null) return;
      goalSelector.removeGoal(lookTargetGoal);
      if (!hurt) goalSelector.addGoal(2, lookTargetGoal);
   }

   private final class LookAtDistractionGoal extends Goal {
      private Vec3 target;

      private LookAtDistractionGoal() {
         setFlags(EnumSet.of(Flag.LOOK));
      }

      @Override
      public boolean canUse() {
         Vec3 pos = getDistractedPos(0);
         if (pos == null || pos.distanceToSqr(position()) > getAttributeValue(Attributes.FOLLOW_RANGE) * getAttributeValue(Attributes.FOLLOW_RANGE)
               || isPosBehindBack(pos)) return false;
         target = pos;
         return true;
      }

      @Override
      public boolean canContinueToUse() {
         Vec3 pos = getDistractedPos(0);
         return target != null && pos != null
            && pos.distanceToSqr(position()) <= getAttributeValue(Attributes.FOLLOW_RANGE) * getAttributeValue(Attributes.FOLLOW_RANGE);
      }

      @Override
      public void stop() {
         target = null;
         setDistractedPos(0, null);
      }

      @Override
      public void tick() {
         Vec3 pos = getDistractedPos(0);
         if (pos != null) setLookAt(0, pos, 10);
      }
   }

   private final class NearestDistractionGoal extends Goal {
      private Entity target;
      private int unseenTicks;
      private static final int UNSEEN_TIME = 180;

      private NearestDistractionGoal() {
         setFlags(EnumSet.of(Flag.TARGET));
      }

      @Override
      public boolean canUse() {
         if (!canBeDistracted() || isDistracted() || random.nextInt(8) != 0) return false;
         findTarget();
         return target != null;
      }

      @Override
      public boolean canContinueToUse() {
         if (isDistracted()) {
            if (target == null || !target.isAlive()) {
               if (random.nextInt(8) == 0 && distractedPos != null) {
                  distractedPos = distractedPos.add(random.nextGaussian(), random.nextGaussian(), random.nextGaussian());
               }
               Entity previous = target;
               findTarget();
               if (target != null && target != previous) {
                  makeDistracted(target.position(), random.nextInt(80) + 80, 0);
               }
            }
            return true;
         }

         if (target == null || !target.isAlive() || distanceTo(target) > getAttributeValue(Attributes.FOLLOW_RANGE)) {
            return false;
         }
         if (hasLineOfSight(target)) unseenTicks = 0;
         else if (unseenTicks++ > UNSEEN_TIME) return false;

         if (!isDistracted()) makeDistracted(target.position(), random.nextInt(80) + 80, 0);
         else setDistractedPos(0, target.position());
         return true;
      }

      @Override
      public void start() {
         unseenTicks = 0;
         setTarget((LivingEntity)null);
      }

      @Override
      public void stop() {
         setDistractedPos(0, null);
         target = null;
      }

      private void findTarget() {
         AABB area = getBoundingBox().inflate(getAttributeValue(Attributes.FOLLOW_RANGE));
         double best = Double.MAX_VALUE;
         Entity nearest = null;
         for (FireworkRocketEntity firework : level().getEntitiesOfClass(FireworkRocketEntity.class, area)) {
            if (!firework.isAlive() || isPosBehindBack(firework.position())) continue;
            double distance = firework.position().distanceToSqr(getHeadPos(0));
            if (distance < best) {
               best = distance;
               nearest = firework;
            }
         }
         target = nearest;
      }
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (distractedTime > 0 && --distractedTime == 0) setDistractedPos(0, null);
      if (isDeadOrPlayingDead()) return;

      if (!level().isClientSide) {
         if (--nextRoar <= 0) {
            nextRoar = 400 + random.nextInt(600);
            setRoar(false);
            roarTime = 40;
         }
         if (roarTime > 0 && --roarTime == 0) entityData.set(ROARING, false);
         if (biteTime > 0 && --biteTime == 0) {
            entityData.set(BITING, false);
            playSound(WitherStormModSoundEvents.WITHER_STORM_BITE.get(), getSoundVolume(), 1.0F);
         }
      }

      // The reference advances this local timer on both sides: shake first, aim below 60,
      // and shoot/reset when it reaches zero.
      if (isHurt() && tickCount % 20 == 0 && shootTime > 60) {
         shaking = true;
      }
      if (isHurt() && shootTime > 0) {
         shootTime--;
         if (shootTime < 60) {
            LivingEntity target = getTarget();
            if (target != null) {
               setLookAt(0, target.position(), 10);
               shaking = false;
            }
         }
         if (shootTime == 0) {
            shootSkullAtTarget();
            shootTime = 60 + random.nextInt(40);
            shaking = false;
         }
      }
   }

   /** Matches the original head's targeted skull constructor and launch direction. */
   private void shootSkullAtTarget() {
      LivingEntity target = getTarget();
      if (target == null) return;

      Vec3 direction = target.position().subtract(position()).normalize();
      WitherSkull skull = new WitherSkull(level(), this, direction.x, direction.y, direction.z);
      level().addFreshEntity(skull);
      if (random.nextInt(16) == 1) skull.setDangerous(true);
      skull.playSound(SoundEvents.WITHER_SHOOT, 2.0F, 1.0F);
   }

   @Override
   protected void customServerAiStep() {
      if (isPlayingDead() || isHurt()) return;

      LivingEntity target = getTarget();
      if (target != null) {
         Vec3 delta = position().subtract(target.position()).normalize().scale(0.2D);
         Entity vehicle = target.getVehicle();
         boolean pullVehicle = target.isPassenger() && vehicle != null
            && WitherStormModConfig.SHOULD_PICKUP_VEHICLES.get()
            && (!(vehicle instanceof LivingEntity vehicleLiving) || isDestroyerLivingType(vehicleLiving));
         Entity moved = pullVehicle ? vehicle : target;
         moved.setDeltaMovement(delta);
         moved.hurtMarked = true;
         target.hurtMarked = true;

         if (target instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player, new PlayerMotionPayload(delta));
         }

         if (getBoundingBox().intersects(target.getBoundingBox())) {
            if (target instanceof Player player) {
               if (player.isAlive() && !player.isDeadOrDying() && !player.getAbilities().invulnerable) {
                  player.hurt(WitherStormModDamageTypes.witherStormAttack(this), 3.5F);
               }
            } else {
               target.hurt(WitherStormModDamageTypes.witherStormAttackMob(this), Float.MAX_VALUE);
            }
            bite();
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
      if (shaking && (shake += 0.02F + random.nextFloat() * 0.05F) >= 2.0F) {
         shake = shakeOld = 0.0F;
         shaking = false;
      }
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(source, amount);
      if (!isActive() || isHurt()) return false;
      if (!level().isClientSide && !isRoaring()) {
         setRoar(true);
         roarTime = 20;
      }
      boolean hit = super.hurt(source, amount);
      if (!level().isClientSide && getHealth() < getMaxHealth() / 1.5F) setHurt(true);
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
      tag.putBoolean("IsRoaring", isRoaring());
      tag.putInt("RoarTime", roarTime);
      tag.putBoolean("IsHurt", isHurt());
      if (distractedPos != null) {
         CompoundTag pos = new CompoundTag();
         pos.putDouble("X", distractedPos.x);
         pos.putDouble("Y", distractedPos.y);
         pos.putDouble("Z", distractedPos.z);
         tag.put("DistractedPos", pos);
      }
      tag.putInt("DistractedTime", distractedTime);
      tag.putFloat("YBodyRot", yBodyRot);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("IsActive")) setActive(tag.getBoolean("IsActive"));
      entityData.set(ROARING, tag.getBoolean("IsRoaring"));
      roarTime = tag.getInt("RoarTime");
      setHurt(tag.getBoolean("IsHurt"));
      if (tag.contains("DistractedPos", CompoundTag.TAG_COMPOUND)) {
         CompoundTag pos = tag.getCompound("DistractedPos");
         distractedPos = new Vec3(pos.getDouble("X"), pos.getDouble("Y"), pos.getDouble("Z"));
      } else {
         distractedPos = null;
      }
      distractedTime = tag.getInt("DistractedTime");
      if (tag.contains("YBodyRot")) yBodyRot = yBodyRotO = tag.getFloat("YBodyRot");
   }

   public boolean isPlayingDead() { return !isActive(); }

   public boolean canSee(int head, Entity entity) {
      return head == 0 && hasLineOfSight(entity);
   }

   public LivingEntity getTarget(int head) {
      return head == 0 ? getTarget() : null;
   }

   public void setTarget(int head, LivingEntity target) {
      if (head == 0) setTarget(target);
   }

   public int getTotalHeads() { return 1; }

   public boolean isATarget(LivingEntity target) {
      return level().getEntitiesOfClass(WitherStormHeadEntity.class,
         getBoundingBox().inflate(getAttributeValue(Attributes.FOLLOW_RANGE)),
         other -> !other.isHurt() && other.getTarget() == target).stream().anyMatch(other -> other != this);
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
