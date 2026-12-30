package nonamecrackers2.witherstormmod.common.entity;

import java.util.UUID;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A severed segment: its own heads and beams, but it follows and copies its parent Storm. */
public class WitherStormSegmentEntity extends WitherStormEntity {
   private static final EntityDataAccessor<Integer> PARENT_ENTITY_ID =
      SynchedEntityData.defineId(WitherStormSegmentEntity.class, EntityDataSerializers.INT);
   private UUID parentId;
   private int index;
   private int timeWithParent;
   private int orphanedTicks;
   private Vec3 strollPos;
   private int tillNextStroll;
   private float strollYawOffset;
   private int dropTime;
   private int nextDropTime;
   @javax.annotation.Nullable
   private WitherStormEntity.PlayDead lastSyncedParentState;

   public WitherStormSegmentEntity(EntityType<? extends WitherStormSegmentEntity> type, Level level) {
      super(type, level);
      // Both timers are sampled at construction in the reference implementation.
      nextDropTime = 120 + random.nextInt(160);
      tillFreeFall = Math.max(220, random.nextInt(260));
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(PARENT_ENTITY_ID, -1);
   }

   public void setParent(WitherStormEntity parent, int index) {
      this.parentId = parent.getUUID();
      this.entityData.set(PARENT_ENTITY_ID, parent.getId());
      this.index = index;
      copyParent(parent);
   }

   /** Client-visible parent lookup used by the original inherited Jeb shine. */
   @javax.annotation.Nullable
   public WitherStormEntity getParent() {
      int parentEntityId = this.entityData.get(PARENT_ENTITY_ID);
      if (parentEntityId < 0) {
         return null;
      }
      Entity parent = this.level().getEntity(parentEntityId);
      return parent instanceof WitherStormEntity storm ? storm : null;
   }

   @Override
   protected boolean isSegment() {
      return true;
   }

   @Override
   public boolean canFallOnBack() {
      return false;
   }

   @Override
   protected EntityDimensions getDefaultDimensions(Pose pose) {
      return EntityDimensions.scalable(15.0F, 17.5F);
   }

   private void copyParent(WitherStormEntity parent) {
      copyResummoned(parent.isResummoned());
      if (getPhase() != parent.getPhase()) setPhase(parent.getPhase());
      syncConsumedEntitiesFromParent(parent.getConsumedEntities());
      // The original synchronizes state changes, not the timer every tick. A segment
      // can therefore finish falling and settle before its parent does.
      if (lastSyncedParentState == null || lastSyncedParentState != parent.getPlayDeadState()) {
         syncParentPlayDeadState(parent);
      }
   }

   void syncParentPlayDeadState(WitherStormEntity parent) {
      syncPlayDeadStateFrom(parent);
      lastSyncedParentState = parent.getPlayDeadState();
   }

   @Override
   protected void followParent() {
      if (!(level() instanceof ServerLevel server) || parentId == null) return;
      if (!(server.getEntity(parentId) instanceof WitherStormEntity parent)) {
         if (++orphanedTicks > 1200) discard();
         return;
      }
      orphanedTicks = 0;
      // The reference increments this for every tick spent attached to a parent.
      // It is persisted and used to choose the newest copy when recovering duplicates.
      timeWithParent++;
      if (this.entityData.get(PARENT_ENTITY_ID) != parent.getId()) {
         this.entityData.set(PARENT_ENTITY_ID, parent.getId());
      }
      // Segments do not outlive their parent.
      if (parent.isDeadOrDying()) {
         hurt(damageSources().genericKill(), Float.MAX_VALUE);
         return;
      }
      copyParent(parent);
      int slot = getOriginalSegmentIndex();
      Vec3 desired = new Vec3(parent.getDesiredSegmentX(slot), parent.getDesiredSegmentY(slot), parent.getDesiredSegmentZ(slot));
      if (parent.position().subtract(position()).horizontalDistance() > 200.0) {
         setPos(desired.x, desired.y, desired.z);
      }
      updateStroll(parent, desired);
      tickDropping(server, parent);
      // The reference keeps segment steering active for the first 200 ticks of
      // the parent's FALLING state, then lets the segments enter free fall.
      // Their PlayDeadManager timer is independent and advances while AI is suppressed.
      boolean fallingMovementWindow = getPlayDeadState() == PlayDead.FALLING
         && getPlayDeadManager().getTicks() <= 200;
      if (dropTime <= 0 && !isDeadOrDying() && (!isDeadOrPlayingDead() || fallingMovementWindow)) {
         fly(parent, strollPos != null ? strollPos : desired);
      }
      float yaw = parent.yBodyRot + strollYawOffset;
      setYRot(yaw);
      setYBodyRot(yaw);
   }

   private void updateStroll(WitherStormEntity parent, Vec3 desired) {
      if (parent.walkAnimation.speed() >= 0.3F || position().distanceTo(desired) >= 50.0) {
         tillNextStroll = 0;
         strollPos = null;
         strollYawOffset = 0.0F;
         return;
      }
      if (tillNextStroll == 0) {
         strollPos = new Vec3(random.nextDouble() * 20.0 - 10.0 + desired.x,
            random.nextDouble() * 40.0 - 20.0 + desired.y, random.nextDouble() * 20.0 - 10.0 + desired.z);
         tillNextStroll = 200 + random.nextInt(100);
         strollYawOffset = (random.nextFloat() * 20.0F + 20.0F) * (index == 0 ? -1.0F : 1.0F);
      }
      tillNextStroll--;
      if (position().distanceTo(strollPos) < 5.0) tillNextStroll = 0;
   }

   private void tickDropping(ServerLevel server, WitherStormEntity parent) {
      var bowels = server.getServer().getLevel(nonamecrackers2.witherstormmod.common.world.BowelsFight.BOWELS);
      if (bowels != null && parent.getCommandBlockId() != null
            && bowels.getEntity(parent.getCommandBlockId()) instanceof CommandBlockEntity block
            && block.getHealth() < block.getMaxHealth()) {
         if (--nextDropTime == 0) {
            dropTime = 10 + random.nextInt(5);
            nextDropTime = (int) ((360 + random.nextInt(160))
               * Math.max(0.2, block.getHealth() / block.getMaxHealth()));
         }
      }
      // The original decrements the active drop interval after scheduling a new one.
      if (dropTime > 0) dropTime--;
   }

   private void fly(WitherStormEntity parent, Vec3 wanted) {
      Vec3 velocity = getDeltaMovement().multiply(1.0, 0.6, 1.0);
      double ascend = strollPos == null ? 0.02 : 0.01;
      if (getY() < wanted.y || (!isPowered() && getY() < wanted.y + 5.0)) {
         velocity = new Vec3(velocity.x, (wanted.y - getY()) * ascend, velocity.z);
      }
      Vec3 flat = new Vec3(wanted.x - getX(), 0.0, wanted.z - getZ());
      double speed;
      if (strollPos != null) {
         speed = 0.01;
      } else {
         speed = parent.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
         if (parent.shouldSpeedUp()) {
            speed += parent.getDefaultChasingSpeed() + 0.05D;
         } else {
            speed += parent.getDefaultNormalSpeed() + 0.08D;
         }
      }
      speed = Math.min(speed, Math.sqrt(distanceToSqr(wanted)) * 0.01);
      if (flat.horizontalDistance() > 1.0) {
         Vec3 direction = flat.normalize();
         velocity = velocity.add(direction.x * speed - velocity.x * 0.6, 0.0, direction.z * speed - velocity.z * 0.6);
      }
      setDeltaMovement(velocity);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(source, amount);
      return !isCompletelyInvulnerable() && super.hurt(source, 0.0F);
   }

   /** Original mirrored mapping: created index 0 follows desired slot 1; index 1 follows slot 2. */
   private int tillFreeFall;

   /** Original attributes; phase changes must not replace the segment's 4000 health. */
   public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createSegmentAttributes() {
      return createStormAttributes()
         .add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 4000.0)
         .add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.6)
         .add(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE, 160.0)
         .add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR, 6.0);
   }

   @Override
   public void setPhase(int phase) {
      super.setPhase(phase);
      var health = getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
      if (health != null) health.setBaseValue(4000.0);
   }

   @Override
   protected boolean isTargetedByFamily(net.minecraft.world.entity.LivingEntity target) {
      return level() instanceof ServerLevel server && parentId != null
         && server.getEntity(parentId) instanceof WitherStormEntity parent
         && (parent.hasHeadOn(target) || parent.segmentHasHeadOn(target, this));
   }

   /** Original: hovers briefly, then falls, and is removed after 360 ticks. */
   @Override
   public void onBigFall() {
      super.onBigFall();
      if (!level().isClientSide) {
         for (int i = 0; i < 6; i++) {
            level().explode(this, getX(), getEyeY() - i, getZ(), 16.0F, false, Level.ExplosionInteraction.MOB);
         }
      }
   }

   @Override
   protected void tickDeath() {
      deathTime++;
      if (level().isClientSide) {
         if (!onGround()) {
            level().addParticle(net.minecraft.core.particles.ParticleTypes.EXPLOSION,
               getX() + (random.nextFloat() - 0.5F) * (getBbWidth() + 5.0F),
               getEyeY() + (random.nextFloat() - 0.5F) * (getBbHeight() + 5.0F),
               getZ() + (random.nextFloat() - 0.5F) * (getBbWidth() + 5.0F), -5.0, 0.0, 0.0);
         }
         return;
      }
      if (deathTime < tillFreeFall) {
         setDeltaMovement(getDeltaMovement().scale(0.9));
      } else if (!onGround()) {
         setDeltaMovement(getDeltaMovement().add(0.0, -0.05, 0.0));
      }
      if (deathTime >= 360) remove(net.minecraft.world.entity.Entity.RemovalReason.KILLED);
   }

   private int getOriginalSegmentIndex() {
      return index == 0 ? 1 : 2;
   }

   public int getSegmentSlotIndex() {
      return index;
   }

   public int getTimeWithParent() {
      return timeWithParent;
   }

   @javax.annotation.Nullable
   public UUID getParentUUID() {
      return parentId;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      if (parentId != null) tag.putUUID("Parent", parentId);
      tag.putInt("SegmentIndex", index);
      tag.putInt("TimeWithParent", timeWithParent);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.hasUUID("Parent")) parentId = tag.getUUID("Parent");
      index = tag.getInt("SegmentIndex");
      timeWithParent = Math.max(0, tag.getInt("TimeWithParent"));
      // Do not restore lastSyncedParentState: the parent may have changed state
      // while this segment was unloaded. A null value forces a fresh sync on load.
   }
}
