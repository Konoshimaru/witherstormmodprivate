package nonamecrackers2.witherstormmod.common.entity;

import java.util.EnumSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.Level;
import nonamecrackers2.witherstormmod.common.entity.part.TentaclePartEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

/** Multipart tentacle used by the Bowels Command Block arena. */
public class TentacleEntity extends Mob implements IMultipartHurtable {
   private static final EntityDataAccessor<Boolean> DORMANT = SynchedEntityData.defineId(TentacleEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> ANIMATION_OFFSET = SynchedEntityData.defineId(TentacleEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> BASE_YAW = SynchedEntityData.defineId(TentacleEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> BASE_X_ROT = SynchedEntityData.defineId(TentacleEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> BASE_X_CURL = SynchedEntityData.defineId(TentacleEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> BASE_Y_CURL = SynchedEntityData.defineId(TentacleEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> CURL = SynchedEntityData.defineId(TentacleEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> AWAKE = SynchedEntityData.defineId(TentacleEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> THRASHING = SynchedEntityData.defineId(TentacleEntity.class, EntityDataSerializers.BOOLEAN);

   private final TentaclePartEntity[] parts;
   private boolean canSwing = true;
   private boolean canStrangle = true;
   private int nextSwing;
   private int swingTicks;
   private int strangleTicks;
   private int nextStrangle;
   private int grabWait;
   private float animationSpeed = 1.0F;
   private float animationReach = 1.0F;
   private int animationTicks;

   public TentacleEntity(EntityType<? extends TentacleEntity> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
      this.parts = new TentaclePartEntity[] {
         new TentaclePartEntity(this, 0, 1.5F, 1.5F),
         new TentaclePartEntity(this, 1, 1.5F, 2.0F),
         new TentaclePartEntity(this, 2, 1.5F, 2.5F),
         new TentaclePartEntity(this, 3, 1.5F, 3.0F),
         new TentaclePartEntity(this, 4, 1.5F, 3.0F)
      };
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 80.0).add(Attributes.MOVEMENT_SPEED, 0.0)
         .add(Attributes.ARMOR, 12.0).add(Attributes.ATTACK_DAMAGE, 8.0).add(Attributes.ATTACK_KNOCKBACK, 1.5);
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new DormantGoal(this));
      this.goalSelector.addGoal(1, new SwingGoal(this));
      this.goalSelector.addGoal(2, new StrangleGoal(this));
      this.targetSelector.addGoal(0, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, true,
         target -> isValidTarget(target) && !anotherTentacleHasTarget(target)));
      this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Animal.class, 10, true, true,
         target -> isValidTarget(target) && !anotherTentacleHasTarget(target)));
   }

   public static boolean isValidTarget(LivingEntity target) {
      return target.isAlive() && !target.isSpectator()
         && (!(target instanceof Player player) || !player.isCreative())
         && !(target instanceof WitherSickened);
   }

   private boolean anotherTentacleHasTarget(LivingEntity target) {
      for (TentacleEntity other : level().getEntitiesOfClass(TentacleEntity.class, getBoundingBox().inflate(20.0D))) {
         if (other != this && other.isAlive() && other.getTarget() == target) return true;
      }
      return false;
   }

   public boolean isDormant() { return entityData.get(DORMANT); }
   public void setDormant(boolean dormant) { entityData.set(DORMANT, dormant); }
   public int getAnimationOffset() { return entityData.get(ANIMATION_OFFSET); }
   public void setAnimationOffset(int offset) { entityData.set(ANIMATION_OFFSET, offset); }
   public float getBaseYaw() { return entityData.get(BASE_YAW); }
   public void setBaseYaw(float yaw) {
      entityData.set(BASE_YAW, yaw);
      setYRot(yaw);
      setYBodyRot(yaw);
   }
   private float homeYaw;

   /** The resting facing. Applied unless an attack or curl is currently steering the tentacle. */
   public void setHomeYaw(float yaw) {
      homeYaw = yaw;
      if (getCurl() == 0.0F) setBaseYaw(yaw);
   }

   public float getBaseXRot() { return entityData.get(BASE_X_ROT); }
   public void setBaseXRot(float rotation) { entityData.set(BASE_X_ROT, rotation); }
   public float getBaseXCurl() { return entityData.get(BASE_X_CURL); }
   public void setBaseXCurl(float curl) { entityData.set(BASE_X_CURL, curl); }
   public float getBaseYCurl() { return entityData.get(BASE_Y_CURL); }
   public void setBaseYCurl(float curl) { entityData.set(BASE_Y_CURL, curl); }
   public float getCurl() { return entityData.get(CURL); }
   public boolean isAwakening() { return entityData.get(AWAKE) > 0; }
   public boolean isThrashing() { return entityData.get(THRASHING); }
   public boolean isDoingSwingAttack() { return swingTicks > 0; }
   public boolean canDoSwingAttack() { return nextSwing <= 0 && !isDoingSwingAttack(); }
   public boolean canStrangle() { return canStrangle; }
   public boolean canSwing() { return canSwing; }

   public void setCanStrangle(boolean value) {
      canStrangle = value;
   }

   public void setCanSwing(boolean value) {
      canSwing = value;
   }

   public void awaken() {
      setDormant(false);
      canStrangle = true;
      entityData.set(THRASHING, false);
      entityData.set(AWAKE, 40);
      animationSpeed = 6.0F;
      animationReach = 4.0F;
      playSound(WitherStormModSoundEvents.WHOOSH.get(), 3.0F, 1.0F);
   }

   public void thrashForever() {
      awaken();
      entityData.set(THRASHING, true);
      entityData.set(AWAKE, 0);
   }

   public void stopAwakeAnimation() {
      animationSpeed = 1.0F;
      animationReach = 1.0F;
      entityData.set(CURL, 0.0F);
   }

   public void curlAround(Vec3 pos) {
      Vec3 delta = pos.subtract(position());
      float angle = (float)Math.toDegrees(Math.atan2(delta.x, delta.z));
      setBaseYaw(-angle - 90.0F);
      entityData.set(CURL, 0.1F);
   }

   public void stopCurling() {
      stopCurlingAround();
   }

   public void stopCurlingAround() {
      entityData.set(CURL, 0.0F);
      setBaseYaw(homeYaw);
   }

   public void doSwingAttack(LivingEntity target) {
      if (target == null) return;
      swingTicks = 40;
      nextSwing = 120 + random.nextInt(120);
      doSwingAnimation(target.position(), 20.0F, 4);
   }

   public void doSwingAnimation(Vec3 target, float overReach, int steps) {
      Vec3 delta = target.subtract(position());
      setBaseYaw(-(float)Math.toDegrees(Math.atan2(delta.x, delta.z)) - 180.0F - overReach);
      entityData.set(CURL, 0.1F);
      playSound(WitherStormModSoundEvents.WHOOSH.get(), 3.0F, 1.0F);
   }

   public void stopSwingAnimation(boolean setBase) {
      entityData.set(CURL, 0.0F);
      if (setBase) setBaseYaw(homeYaw);
   }

   public void doStrangle() {
      strangleTicks = 20;
      animationSpeed = 15.0F;
   }

   public void stopStrangle() {
      strangleTicks = 0;
      animationSpeed = 1.0F;
   }

   /**
    * Pitch of a segment from straight up, in degrees. Each segment's rotation is 1.5 times the one
    * below it, as in the original's linked parts.
    */
   public float getSegmentPitch(int segment, float baseXRot) {
      // Each tentacle has its own curl factor; attacks add to it.
      float factor = (getBaseXCurl() > 0.0F ? getBaseXCurl() : 1.5F) + getCurl();
      return -((float) (baseXRot * Math.pow(factor, segment)) + 90.0F);
   }

   /** Chains the hitboxes along the same curve the model draws. */
   private void updateParts() {
      float yaw = getYRot() * Mth.DEG_TO_RAD;
      Vec3 joint = position();
      for (int i = 0; i < parts.length; i++) {
         TentaclePartEntity part = parts[i];
         double length = part.getBbHeight();
         float pitch = getSegmentPitch(i, getXRot()) * Mth.DEG_TO_RAD;
         Vec3 direction = new Vec3(Mth.sin(pitch) * Mth.sin(yaw), Mth.cos(pitch), -Mth.sin(pitch) * Mth.cos(yaw));
         Vec3 center = joint.add(direction.scale(length * 0.5D));
         part.setPos(center.x, center.y - length * 0.5D, center.z);
         part.setXRot(getXRot());
         part.setYRot(getYRot());
         joint = joint.add(direction.scale(length));
      }
   }

   @Override
   public void aiStep() {
      super.aiStep();
      setDeltaMovement(Vec3.ZERO);
      if (!isDormant()) {
         animationTicks++;
         int awake = entityData.get(AWAKE);
         if (awake > 0 && !isThrashing()) {
            entityData.set(AWAKE, awake - 1);
            if (awake == 1) stopAwakeAnimation();
         }
         if (nextSwing > 0) nextSwing--;
         if (strangleTicks > 0) {
            strangleTicks--;
            if (strangleTicks == 0) animationSpeed = 1.0F;
         }
         if (swingTicks > 0) {
            swingTicks--;
            LivingEntity target = getTarget();
            if (swingTicks == 25 && target != null) doSwingAnimation(target.position(), 35.0F, 4);
            if (swingTicks == 15 && target != null && target.isAlive()) doHurtTarget(target);
            if (swingTicks == 0) stopSwingAnimation(false);
         }
      }

      // 4.2.1 server-side rotation: both the tentacle clock and vanilla walk cycle
      // contribute, while a dormant tentacle keeps its animation clock fixed.
      float vanillaAnim = walkAnimation.speed() - walkAnimation.position() * 2.0F;
      float phase = animationTicks + getAnimationOffset();
      if (level().isClientSide) {
         // The speed and reach are not synced; derive the awakening ones from the synced state.
         animationSpeed = isAwakening() ? 6.0F : 1.0F;
         animationReach = isAwakening() ? 4.0F : 1.0F;
      }
      float xWave = Mth.sin(phase * 0.05F * animationSpeed) + Mth.sin(vanillaAnim);
      float yWave = Mth.cos(phase * 0.06F * animationSpeed) + Mth.cos(vanillaAnim);
      setXRot((float)Math.toDegrees(xWave) * 0.05F * animationReach - 90.0F + getBaseXRot()
);
      setYRot(getBaseYaw() + (float)Math.toDegrees(yWave) * 0.14F * animationReach);
      setYBodyRot(getYRot());
      updateParts();
   }

   @Override
   public boolean isMultipartEntity() {
      return true;
   }

   @Override
   public PartEntity<?>[] getParts() {
      PartEntity<?>[] result = new PartEntity<?>[parts.length];
      for (int i = 0; i < parts.length; i++) result[i] = parts[parts.length - 1 - i];
      return result;
   }

   @Override
   public void setId(int id) {
      super.setId(id);
      for (int i = 0; i < parts.length; i++) parts[i].setId(id + i + 1);
   }

   @Override
   public void recreateFromPacket(ClientboundAddEntityPacket packet) {
      super.recreateFromPacket(packet);
      setId(getId());
      updateParts();
   }

   public AABB getMultipartBoundingBox() {
      AABB box = getBoundingBox();
      for (TentaclePartEntity part : parts) box = box.minmax(part.getBoundingBox());
      return box;
   }

   public boolean hurt(TentaclePartEntity part, DamageSource source, float amount) {
      return (!isDormant() || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) && super.hurt(source, amount);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(source, amount);
      return false;
   }

   @Override
   public boolean canAttack(LivingEntity target) {
      return !(target instanceof WitherSickened) && super.canAttack(target);
   }

   @Override
   public boolean canBeAffected(MobEffectInstance effect) { return false; }
   @Override
   public boolean isPushable() { return false; }
   @Override
   protected void doPush(Entity entity) { }
   @Override
   public void checkDespawn() { }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DORMANT, true);
      builder.define(ANIMATION_OFFSET, 0);
      builder.define(BASE_YAW, 0.0F);
      builder.define(BASE_X_ROT, 40.0F);
      builder.define(BASE_X_CURL, 0.0F);
      builder.define(BASE_Y_CURL, 0.0F);
      builder.define(CURL, 0.0F);
      builder.define(AWAKE, 0);
      builder.define(THRASHING, false);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("Dormant", isDormant());
      tag.putInt("AnimationOffset", getAnimationOffset());
      tag.putFloat("BaseYaw", getBaseYaw());
      tag.putFloat("BaseXRot", getBaseXRot());
      tag.putFloat("BaseXCurl", getBaseXCurl());
      tag.putFloat("BaseYCurl", getBaseYCurl());
      tag.putFloat("Curl", getCurl());
      tag.putInt("Awake", entityData.get(AWAKE));
      tag.putBoolean("Thrashing", isThrashing());
      tag.putInt("NextSwing", nextSwing);
      tag.putBoolean("CanSwing", canSwing);
      tag.putBoolean("CanStrangle", canStrangle);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      setDormant(!tag.contains("Dormant") || tag.getBoolean("Dormant"));
      setAnimationOffset(tag.getInt("AnimationOffset"));
      setBaseYaw(tag.getFloat("BaseYaw"));
      setBaseXRot(tag.contains("BaseXRot") ? tag.getFloat("BaseXRot") : 40.0F);
      setBaseXCurl(tag.getFloat("BaseXCurl"));
      setBaseYCurl(tag.getFloat("BaseYCurl"));
      entityData.set(CURL, tag.getFloat("Curl"));
      entityData.set(AWAKE, tag.getInt("Awake"));
      entityData.set(THRASHING, tag.getBoolean("Thrashing"));
      nextSwing = tag.getInt("NextSwing");
      canSwing = !tag.contains("CanSwing") || tag.getBoolean("CanSwing");
      canStrangle = !tag.contains("CanStrangle") || tag.getBoolean("CanStrangle");
   }

   private static final class DormantGoal extends Goal {
      private final TentacleEntity tentacle;
      DormantGoal(TentacleEntity tentacle) {
         this.tentacle = tentacle;
         setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP, Goal.Flag.TARGET));
      }
      @Override public boolean canUse() { return tentacle.isDormant(); }
   }

   private static final class SwingGoal extends Goal {
      private final TentacleEntity tentacle;
      SwingGoal(TentacleEntity tentacle) { this.tentacle = tentacle; }
      @Override public boolean canUse() {
         LivingEntity target = tentacle.getTarget();
         return !tentacle.isDormant() && tentacle.canSwing() && tentacle.canDoSwingAttack()
            && target != null && target.isAlive() && tentacle.distanceToSqr(target) <= 24.0D * 24.0D;
      }
      @Override public void start() { tentacle.doSwingAttack(tentacle.getTarget()); }
      @Override public boolean canContinueToUse() { return tentacle.isDoingSwingAttack(); }
   }

   private static final class StrangleGoal extends Goal {
      private final TentacleEntity tentacle;
      private int ticks;
      private int nextAttack;
      StrangleGoal(TentacleEntity tentacle) { this.tentacle = tentacle; }
      @Override public boolean canUse() {
         LivingEntity target = tentacle.getTarget();
         return !tentacle.isDormant() && tentacle.canStrangle() && !tentacle.isDoingSwingAttack()
            && target != null && target.isAlive() && tentacle.distanceToSqr(target) <= 16.0D * 16.0D;
      }
      @Override public void start() {
         ticks = 0;
         nextAttack = 20 + tentacle.random.nextInt(40);
         LivingEntity target = tentacle.getTarget();
         if (target != null) tentacle.doSwingAnimation(target.position(), 0.0F, 4);
      }
      @Override public void tick() {
         LivingEntity target = tentacle.getTarget();
         if (target == null || !target.isAlive()) return;
         ticks++;
         Vec3 tip = tentacle.parts[tentacle.parts.length - 1].position();
         if (ticks > 5 && target.distanceToSqr(tip) > 2.0D) {
            Vec3 pull = tip.subtract(target.position()).normalize().scale(0.08D);
            target.setDeltaMovement(target.getDeltaMovement().add(pull));
            target.hurtMarked = true;
         }
         if (--nextAttack <= 0) {
            tentacle.doStrangle();
            tentacle.doHurtTarget(target);
            nextAttack = 20 + tentacle.random.nextInt(40);
         }
      }
      @Override public void stop() {
         tentacle.stopStrangle();
         tentacle.stopSwingAnimation(true);
      }
   }
}
