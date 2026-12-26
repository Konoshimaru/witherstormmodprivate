package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

/** The tentacles around the Command Block in the bowels. Simplified: one hitbox, no strangling or spikes. */
public class TentacleEntity extends Mob {
   private static final EntityDataAccessor<Boolean> DORMANT = SynchedEntityData.defineId(TentacleEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Float> BASE_YAW = SynchedEntityData.defineId(TentacleEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> CURL = SynchedEntityData.defineId(TentacleEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> AWAKE = SynchedEntityData.defineId(TentacleEntity.class, EntityDataSerializers.INT);
   private boolean thrashing;

   public TentacleEntity(EntityType<? extends TentacleEntity> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 80.0).add(Attributes.MOVEMENT_SPEED, 0.0)
         .add(Attributes.ARMOR, 12.0).add(Attributes.ATTACK_DAMAGE, 6.0).add(Attributes.ATTACK_KNOCKBACK, 6.5);
   }

   public boolean isDormant() { return entityData.get(DORMANT); }
   public float getBaseYaw() { return entityData.get(BASE_YAW); }
   public void setBaseYaw(float yaw) { entityData.set(BASE_YAW, yaw); }
   public float getCurl() { return entityData.get(CURL); }
   public boolean isAwakening() { return entityData.get(AWAKE) > 0; }

   public void awaken() {
      entityData.set(DORMANT, false);
      entityData.set(AWAKE, 40);
      playSound(WitherStormModSoundEvents.WHOOSH.get(), 3.0F, 1.0F);
   }

   public void thrashForever() {
      awaken();
      thrashing = true;
   }

   public void curlAround(Vec3 pos) {
      setBaseYaw((float) Math.toDegrees(Math.atan2(pos.x - getX(), pos.z - getZ())) * -1.0F - 180.0F);
      entityData.set(CURL, 0.1F);
   }

   public void stopCurling() {
      entityData.set(CURL, 0.0F);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      setDeltaMovement(Vec3.ZERO);
      if (level().isClientSide) return;
      int awake = entityData.get(AWAKE);
      if (awake > 0 && !thrashing) entityData.set(AWAKE, awake - 1);
      if (isDormant() || thrashing || getCurl() > 0.0F || tickCount % 40 != 0) return;
      for (Player player : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(6.0))) {
         if (player.isCreative() || player.isSpectator()) continue;
         setBaseYaw((float) Math.toDegrees(Math.atan2(player.getX() - getX(), player.getZ() - getZ())) * -1.0F - 180.0F);
         entityData.set(AWAKE, 20);
         playSound(WitherStormModSoundEvents.WHOOSH.get(), 3.0F, 1.0F);
         doHurtTarget(player);
         return;
      }
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return (!isDormant() || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) && super.hurt(source, amount);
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
      builder.define(BASE_YAW, 0.0F);
      builder.define(CURL, 0.0F);
      builder.define(AWAKE, 0);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("Dormant", isDormant());
      tag.putFloat("BaseYaw", getBaseYaw());
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      entityData.set(DORMANT, !tag.contains("Dormant") || tag.getBoolean("Dormant"));
      setBaseYaw(tag.getFloat("BaseYaw"));
   }
}
