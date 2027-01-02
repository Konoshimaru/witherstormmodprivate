package nonamecrackers2.witherstormmod.common.entity;

import nonamecrackers2.witherstormmod.api.common.event.WitherStormModifyFlyingSpeedEvent;

import nonamecrackers2.witherstormmod.api.common.event.WitherStormModifyEvolutionSpeedEvent;

import nonamecrackers2.witherstormmod.api.common.event.WitherStormEvolveEvent;

import nonamecrackers2.witherstormmod.api.common.event.WitherStormChangePhaseEvent;

import nonamecrackers2.witherstormmod.common.SickenedEvents;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.entity.PartEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.Heightmap;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.api.common.entity.WitherStormBase;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import nonamecrackers2.witherstormmod.common.init.WitherStormModDamageTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.tags.WitherStormModItemTags;
import nonamecrackers2.witherstormmod.common.tags.WitherStormModEntityTags;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.WitherStormUltimateTargetManager;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.PersistentTrackedEntities;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.PlayDeadManager;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.WitherStormBodyController;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.util.TractorBeamHelper;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.common.NeoForge;
import nonamecrackers2.witherstormmod.api.common.event.WitherStormConsumeEvent;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.WitherStormWorldInteractions;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.pullbehavior.WitherStormPullBehavior;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.clustersource.BlockClusterSource;
import nonamecrackers2.witherstormmod.common.network.ShakeScreenPayload;

/** Phase progression, multipart heads, per-head targeting, absorption and Storm-specific flight behaviour. */
public class WitherStormEntity extends WitherBoss implements WitherStormBase {
   public static final int MAX_PHASE = 7;
   private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> RESUMMONED =
      SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> SHOULD_SHOW_HOLE =
      SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> CONSUMED = SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> REVIVED_THEME =
      SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> HEAD_TARGET_A = SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> HEAD_TARGET_B = SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> HEAD_TARGET_C = SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> HEAD_INJURY_A = SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> HEAD_INJURY_B = SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> HEAD_INJURY_C = SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> HEAD_SHAKE_A = SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> HEAD_SHAKE_B = SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> HEAD_SHAKE_C = SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> HEAD_YAW_A = SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> HEAD_YAW_B = SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> HEAD_YAW_C = SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> HEAD_PITCH_A = SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> HEAD_PITCH_B = SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> HEAD_PITCH_C = SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> HEAD_MOUTH_A = SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> HEAD_MOUTH_B = SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> HEAD_MOUTH_C = SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDimensions[] SIZES = {
      EntityDimensions.scalable(0.9F, 3.5F), EntityDimensions.scalable(0.9F, 3.5F), EntityDimensions.scalable(0.9F, 3.5F), EntityDimensions.scalable(0.9F, 3.5F),
      EntityDimensions.scalable(10.0F, 30.0F), EntityDimensions.scalable(10.0F, 60.0F),
      EntityDimensions.scalable(15.0F, 90.0F), EntityDimensions.scalable(15.0F, 120.0F)
   };

   private final float[] headYRotO = new float[3];
   private final float[] headXRotO = new float[3];
   private final boolean[] beamLocked = new boolean[3];
   private final int[] headTargetUnseenTicks = new int[3];
   private final double[] headTractorBeamCutoffDistance = {-1.0D, -1.0D, -1.0D};
   private final int[] headInjuryCooldown = new int[3];
   private final int[] headBiteCooldown = new int[3];
   private final int[] headHits = new int[3];
   private final int[] requiredHeadHits = {3, 3, 3};
   private final int[] nextBeamClusterPickup = new int[3];
   private int nextClusterPickupTick;
   private final WitherStormHeadPart[] headParts;
   private final WitherStormUltimateTargetManager ultimateTargetManager;
   private final PersistentTrackedEntities trackedEntities = new PersistentTrackedEntities();
   private double cachedFlightHeight = Double.NaN;
   private int nextFlightHeightCheck;
   private double currentFlyingHeight = 10.0D;
   private int lastFlyingSwitchTime;
   private final ServerBossEvent stormBossEvent = createStormBossEvent();
   private boolean distantRenderReplica;
   private boolean onDistantRenderer;
   private boolean isLocked;

   private EntityDataAccessor<Integer> headInjuryAccessor(int head) {
      return switch (head) {
         case 0 -> HEAD_INJURY_A;
         case 1 -> HEAD_INJURY_B;
         case 2 -> HEAD_INJURY_C;
         default -> throw new IllegalArgumentException("Invalid Wither Storm head index: " + head);
      };
   }

   private EntityDataAccessor<Float> headShakeAccessor(int head) {
      return switch (head) {
         case 0 -> HEAD_SHAKE_A;
         case 1 -> HEAD_SHAKE_B;
         case 2 -> HEAD_SHAKE_C;
         default -> throw new IllegalArgumentException("Invalid Wither Storm head index: " + head);
      };
   }

   private EntityDataAccessor<Float> headYawAccessor(int head) {
      return switch (head) {
         case 0 -> HEAD_YAW_A;
         case 1 -> HEAD_YAW_B;
         case 2 -> HEAD_YAW_C;
         default -> throw new IllegalArgumentException("Invalid Wither Storm head index: " + head);
      };
   }

   private EntityDataAccessor<Float> headPitchAccessor(int head) {
      return switch (head) {
         case 0 -> HEAD_PITCH_A;
         case 1 -> HEAD_PITCH_B;
         case 2 -> HEAD_PITCH_C;
         default -> throw new IllegalArgumentException("Invalid Wither Storm head index: " + head);
      };
   }

   private EntityDataAccessor<Float> headMouthAccessor(int head) {
      return switch (head) {
         case 0 -> HEAD_MOUTH_A;
         case 1 -> HEAD_MOUTH_B;
         case 2 -> HEAD_MOUTH_C;
         default -> throw new IllegalArgumentException("Invalid Wither Storm head index: " + head);
      };
   }

   private ServerBossEvent createStormBossEvent() {
      ServerBossEvent event = new ServerBossEvent(
         getDisplayName(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS
      );
      event.setDarkenScreen(true);
      return event;
   }
   private final float[] mouthO = new float[3];

   public WitherStormEntity(EntityType<? extends WitherStormEntity> type, Level level) {
      super(type, level);
      this.ultimateTargetManager = new WitherStormUltimateTargetManager(this);
      this.headParts = new WitherStormHeadPart[] {
         new WitherStormHeadPart(this, 0),
         new WitherStormHeadPart(this, 1),
         new WitherStormHeadPart(this, 2)
      };
      this.updateHeadParts();
   }

   /** Registers an extracted cluster with the Storm's persistent absorption tracker. */
   public void trackCluster(BlockClusterEntity cluster) {
      trackedEntities.trackEntityToConsume(cluster);
   }

   public PersistentTrackedEntities getTrackedEntities() {
      return trackedEntities;
   }

   /** Mirrors the original stationary-target speed-up predicate. */
   public boolean shouldSpeedUp() {
      if (getPhase() < 4 || !WitherStormModConfig.SHOULD_CHASE_WHEN_TARGET_STOPPED.get()) {
         return false;
      }
      Vec3 target = ultimateTargetManager.getUltimateTargetPos();
      return target != null
         && ultimateTargetManager.isTargetStationary()
         && position().distanceTo(target) > 122.0D
         && !ultimateTargetManager.isDistracted();
   }

   /** Original target-stationary flight-speed modifier (config fallback). */
   public double getDefaultChasingSpeed() {
      return WitherStormModConfig.CHASING_FLYING_SPEED.get();
   }

   /** Original slow-flight-speed modifier (config fallback). */
   public double getDefaultNormalSpeed() {
      return WitherStormModConfig.NORMAL_FLYING_SPEED.get();
   }

   @Override
   public boolean isMultipartEntity() {
      return true;
   }

   @Override
   public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
      // Original immunities: drowning, other Storms and Sickened mobs.
      if (!source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)
            && (source.is(net.minecraft.world.damagesource.DamageTypes.DROWN)
               || source.getEntity() instanceof WitherStormEntity || source.getEntity() instanceof WitherSickened)) return false;
      // The body box can catch a projectile first; hand it to the head it was flying into.
      if (getPhase() >= 4 && !level().isClientSide && source.getDirectEntity() instanceof Projectile projectile) {
         for (int head = 0; head < 3; head++) {
            if (projectileTouchesHead(head, projectile)) return hurtHeadPart(head, source, amount);
         }
      }
      if (!level().isClientSide && source.getDirectEntity() instanceof Player player) {
         Vec3 eye = player.getEyePosition();
         Vec3 reach = eye.add(player.getViewVector(1.0F).scale(player.entityInteractionRange() + 1.0));
         for (int head = 0; head < 3; head++) {
            if (tractorBeamActive(head) && headParts[head].getBoundingBox().inflate(0.5).clip(eye, reach).isPresent()) {
               return hurtHeadPart(head, source, amount);
            }
         }
      }
      return super.hurt(source, amount);
   }

   private boolean projectileTouchesHead(int head, Projectile projectile) {
      AABB box = headParts[head].getBoundingBox().inflate(1.0);
      Vec3 from = projectile.position().subtract(projectile.getDeltaMovement());
      Vec3 to = projectile.position().add(projectile.getDeltaMovement().scale(2.0));
      return box.contains(projectile.position()) || box.clip(from, to).isPresent();
   }

   /** Original: from phase 4, each active head checks its own box for projectiles every tick. */
   private void checkHeadProjectiles() {
      if (getPhase() < 4) return;
      for (int head = 0; head < 3; head++) {
         if (!tractorBeamActive(head)) continue;
         for (Projectile projectile : level().getEntitiesOfClass(Projectile.class, headParts[head].getBoundingBox().inflate(1.0))) {
            if (projectile.getOwner() == this || !projectile.isAlive()
                  || projectile instanceof net.minecraft.world.entity.projectile.AbstractArrow arrow
                     && arrow.getDeltaMovement().lengthSqr() < 0.01) continue;
            hurtHeadPart(head, damageSources().thrown(projectile, projectile.getOwner()), 1.0F);
            if (!(projectile instanceof net.minecraft.world.entity.projectile.ThrownTrident)) projectile.discard();
         }
      }
   }

   @Override
   protected net.minecraft.world.entity.ai.control.BodyRotationControl createBodyControl() {
      return new WitherStormBodyController(this);
   }

   @Override
   public int getMaxHeadYRot() {
      return getPhase() > 3 ? 180 : super.getMaxHeadYRot();
   }

   /** The original Storm ignores knockback, so hits never shove it or spin it around. */
   /** Matches the original's no-op Entity.push implementation. */
   @Override
   public void push(double x, double y, double z) {
   }

   @Override
   public void knockback(double strength, double x, double z) {
   }

   @Override
   public PartEntity<?>[] getParts() {
      return this.headParts;
   }

   @Override
   public void setId(int id) {
      super.setId(id);
      if (this.headParts != null) {
         for (int i = 0; i < this.headParts.length; i++) {
            this.headParts[i].setId(id + i + 1);
         }
      }
   }

   @Override
   public void recreateFromPacket(ClientboundAddEntityPacket packet) {
      super.recreateFromPacket(packet);
      // Reassign the multipart IDs after client-side entity recreation as well.
      setId(getId());
      updateHeadParts();
   }

   /** The union of the body's bounds and all three independent head hitboxes. */
   public AABB getMultipartBoundingBox() {
      AABB bounds = this.getBoundingBox();
      for (WitherStormHeadPart part : this.headParts) {
         bounds = bounds.minmax(part.getBoundingBox());
      }
      return bounds;
   }

   public AABB getHeadBoundingBox(int head) {
      return this.headParts[Mth.clamp(head, 0, 2)].getBoundingBox();
   }

   private void updateHeadParts() {
      for (int i = 0; i < this.headParts.length; i++) {
         WitherStormHeadPart part = this.headParts[i];
         part.refreshDimensions();
         Vec3 position = this.calculateHeadPosition(i);
         // The original per-head AABBs are centred on the computed head position.
         // Entity#setPos uses the bottom of the part's box, so subtract the half-height.
         double halfHeight = getPhase() >= 4 ? 3.0 : 0.5;
         part.setPos(position.x, position.y - halfHeight, position.z);
      }
   }

   /**
    * Uses the original mod's head-offset transform. Each head is positioned independently
    * relative to the Storm's body rotation rather than guessed from the renderer's scale.
    */
   private Vec3 calculateHeadPosition(int head) {
      double offsetX;
      double offsetY;
      double offsetZ;
      if (getPhase() >= 4) {
         double[][] offsets = {
            {0.0, 12.0, 10.0},
            {-12.0, 22.5, 10.0},
            {8.5, 24.5, 16.0}
         };
         double[] offset = offsets[Mth.clamp(head, 0, 2)];
         offsetX = offset[0];
         offsetY = offset[1];
         offsetZ = offset[2];
      } else if (getPhase() >= 2 && head == 0) {
         offsetX = 0.0;
         offsetY = 2.75;
         offsetZ = 0.5;
      } else {
         offsetX = head == 1 ? -1.3 : head == 2 ? 1.3 : 0.0;
         offsetY = head == 0 ? 3.0 : 2.2;
         offsetZ = 0.0;
      }

      double bodyYaw = Math.toRadians(yBodyRot + 180.0F);
      double bodyYaw90 = Math.toRadians(yBodyRot + 270.0F);
      double bodyPitch = Math.toRadians(-(getXBodyRot() + 270.0F));
      double xYawOffset = Math.cos(bodyYaw) * offsetX;
      double zYawOffset = Math.sin(bodyYaw) * offsetX;
      double offsetAngle = Math.atan2(offsetZ, offsetY);
      double rawX = Math.cos(bodyPitch + offsetAngle) * Math.cos(bodyYaw90);
      double rawY = Math.sin(bodyPitch + offsetAngle);
      double rawZ = Math.cos(bodyPitch + offsetAngle) * Math.sin(bodyYaw90);
      double length = Math.sqrt(offsetZ * offsetZ + offsetY * offsetY);

      return position().add(
         xYawOffset + rawX * length,
         rawY * length,
         zYawOffset + rawZ * length
      );
   }

   public static AttributeSupplier.Builder createStormAttributes() {
      return WitherBoss.createAttributes()
         .add(Attributes.MAX_HEALTH, 400.0)
         .add(Attributes.MOVEMENT_SPEED, 0.6)
         .add(Attributes.FOLLOW_RANGE, 120.0)
         .add(Attributes.FLYING_SPEED, 0.0)
         .add(Attributes.ARMOR, 8.0)
         .add(Attributes.ATTACK_DAMAGE, 3.5);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(PLAY_DEAD, 0);
      builder.define(REVIVED_THEME, false);
      builder.define(PLAY_DEAD_TICKS, 0);
      builder.define(DEBRIS_MASK_A, -1);
      builder.define(DEBRIS_MASK_B, -1);
      builder.define(DEBRIS_MASK_C, -1);
      builder.define(DEBRIS_MASK_D, 15);
      builder.define(BODY_PITCH, 0.0F);
      builder.define(PHASE, 0);
      builder.define(CONSUMED, 0);
      builder.define(RESUMMONED, false);
      builder.define(SHOULD_SHOW_HOLE, false);
      builder.define(HEAD_TARGET_A, -1);
      builder.define(HEAD_TARGET_B, -1);
      builder.define(HEAD_TARGET_C, -1);
      builder.define(HEAD_INJURY_A, 0);
      builder.define(HEAD_INJURY_B, 0);
      builder.define(HEAD_INJURY_C, 0);
      builder.define(HEAD_SHAKE_A, 0.0F);
      builder.define(HEAD_SHAKE_B, 0.0F);
      builder.define(HEAD_SHAKE_C, 0.0F);
      for (int head = 0; head < 3; head++) {
         builder.define(headYawAccessor(head), 0.0F);
         builder.define(headPitchAccessor(head), 0.0F);
         builder.define(headMouthAccessor(head), 0.0F);
      }
   }

   public int getPhase() {
      return entityData.get(PHASE);
   }

   public int getConsumedEntities() {
      return entityData.get(CONSUMED);
   }

   /**
    * A deliberately small visual snapshot for clients beyond vanilla entity tracking range.
    * It contains no targets, AI state, inventories or encounter-control data.
    */
   public CompoundTag createDistantRenderSnapshot() {
      CompoundTag tag = new CompoundTag();
      Vec3 motion = getDeltaMovement();
      tag.putDouble("X", getX());
      tag.putDouble("Y", getY());
      tag.putDouble("Z", getZ());
      tag.putDouble("MotionX", motion.x);
      tag.putDouble("MotionY", motion.y);
      tag.putDouble("MotionZ", motion.z);
      tag.putFloat("YRot", getYRot());
      tag.putFloat("XRot", getXRot());
      tag.putFloat("BodyRot", yBodyRot);
      tag.putFloat("HeadRot", yHeadRot);
      tag.putFloat("Health", getHealth());
      tag.putFloat("MaxHealth", getMaxHealth());
      tag.putBoolean("Segment", isSegment());
      tag.putInt("Phase", getPhase());
      tag.putInt("Consumed", getConsumedEntities());
      tag.putInt("InvulnerableTicks", getInvulnerableTicks());
      tag.putBoolean("ShouldShowHole", entityData.get(SHOULD_SHOW_HOLE));
      tag.putInt("TickCount", tickCount);
      tag.putInt("PlayDeadState", entityData.get(PLAY_DEAD));
      tag.putInt("PlayDeadTicks", playDeadManager.getTicks());
      tag.putFloat("BodyPitch", getXBodyRot());
      tag.putInt("DebrisMaskA", entityData.get(DEBRIS_MASK_A));
      tag.putInt("DebrisMaskB", entityData.get(DEBRIS_MASK_B));
      tag.putInt("DebrisMaskC", entityData.get(DEBRIS_MASK_C));
      tag.putInt("DebrisMaskD", entityData.get(DEBRIS_MASK_D));
      for (int head = 0; head < 3; head++) {
         tag.putInt("HeadInjury" + head, entityData.get(headInjuryAccessor(head)));
         tag.putFloat("HeadYaw" + head, getHeadYRot(head));
         tag.putFloat("HeadPitch" + head, getHeadXRot(head));
         tag.putFloat("HeadMouth" + head, entityData.get(headMouthAccessor(head)));
         tag.putFloat("HeadShake" + head, entityData.get(headShakeAccessor(head)));
      }
      return tag;
   }

   /** Applies only presentation state to an unregistered client-side render replica. */
   public void applyDistantRenderSnapshot(CompoundTag tag) {
      int phase = Mth.clamp(tag.getInt("Phase"), 0, MAX_PHASE);
      if (getPhase() != phase) {
         setPhase(phase);
      }
      entityData.set(CONSUMED, Math.max(0, tag.getInt("Consumed")));

      AttributeInstance maxHealth = getAttribute(Attributes.MAX_HEALTH);
      if (maxHealth != null) {
         maxHealth.setBaseValue(Math.max(1.0D, tag.getFloat("MaxHealth")));
      }
      setHealth(Mth.clamp(tag.getFloat("Health"), 0.0F, (float)getMaxHealth()));
      setInvulnerableTicks(Math.max(0, tag.getInt("InvulnerableTicks")));
      tickCount = Math.max(0, tag.getInt("TickCount"));
      playDeadManager.applySnapshot(PlayDead.values()[Mth.clamp(tag.getInt("PlayDeadState"), 0, PlayDead.values().length - 1)],
         Math.max(0, tag.getInt("PlayDeadTicks")), Math.max(0, tag.getInt("RevivalTicks")), tag.getBoolean("RecentlyRevived"));
      entityData.set(BODY_PITCH, Mth.clamp(tag.getFloat("BodyPitch"), 0.0F, 90.0F));
      entityData.set(DEBRIS_MASK_A, tag.contains("DebrisMaskA") ? tag.getInt("DebrisMaskA") : -1);
      entityData.set(DEBRIS_MASK_B, tag.contains("DebrisMaskB") ? tag.getInt("DebrisMaskB") : -1);
      entityData.set(DEBRIS_MASK_C, tag.contains("DebrisMaskC") ? tag.getInt("DebrisMaskC") : -1);
      entityData.set(DEBRIS_MASK_D, tag.contains("DebrisMaskD") ? tag.getInt("DebrisMaskD") : 15);
      setDeltaMovement(tag.getDouble("MotionX"), tag.getDouble("MotionY"), tag.getDouble("MotionZ"));

      setDistantRenderTransform(
         new Vec3(tag.getDouble("X"), tag.getDouble("Y"), tag.getDouble("Z")),
         tag.getFloat("YRot"), tag.getFloat("XRot"),
         tag.getFloat("BodyRot"), tag.getFloat("HeadRot"));
      for (int head = 0; head < 3; head++) {
         entityData.set(headInjuryAccessor(head), Math.max(0, tag.getInt("HeadInjury" + head)));
         entityData.set(headYawAccessor(head), tag.getFloat("HeadYaw" + head));
         entityData.set(headPitchAccessor(head), tag.getFloat("HeadPitch" + head));
         entityData.set(headMouthAccessor(head), Mth.clamp(tag.getFloat("HeadMouth" + head), 0.0F, 2.0F));
         entityData.set(headShakeAccessor(head), Mth.clamp(tag.getFloat("HeadShake" + head), 0.0F, 1.0F));
         headYRotO[head] = getHeadYRot(head);
         headXRotO[head] = getHeadXRot(head);
         mouthO[head] = entityData.get(headMouthAccessor(head));
      }
      updateHeadParts();
   }

   /** Updates the pose of a remote copy without ticking its AI or world behaviour. */
   public void setDistantRenderTransform(Vec3 position, float yaw, float pitch,
         float bodyYaw, float headYaw) {
      setPos(position);
      setYRot(yaw);
      setXRot(pitch);
      yBodyRot = bodyYaw;
      yHeadRot = headYaw;
      yRotO = yaw;
      xRotO = pitch;
      yBodyRotO = bodyYaw;
      yHeadRotO = headYaw;
      xBodyRotO = getXBodyRot();
      updateHeadParts();
   }

   public void markDistantRenderReplica() {
      this.distantRenderReplica = true;
   }

   public boolean isDistantRenderReplica() {
      return this.distantRenderReplica;
   }

   /** Marks this client Storm as rendered through the detached distant-renderer path. */
   public void setOnDistantRenderer() {
      this.onDistantRenderer = true;
   }

   public boolean isOnDistantRenderer() {
      return this.onDistantRenderer;
   }

   /** Original evolutionAttributeModifier: below 1 evolves faster, above 1 slower. */
   private int scaledRequirement(int phase) {
      if (!isResummoned()) return getConsumptionAmountForPhase(phase);
      // Original resummon modifier: -0.5 on the evolution rate, so phases need less.
      double configured = nonamecrackers2.witherstormmod.common.config.WitherStormModConfig.EVOLUTION_MODIFIER.get();
      return (int) (getConsumptionAmountForPhase(phase) * (Math.max(0.01, configured - 0.5) / configured));
   }

   /** The consumption this particular Storm needs for a phase. */
   public int getRequirement(int phase) { return scaledRequirement(phase); }
   public boolean isResummoned() { return entityData.get(RESUMMONED); }
   void copyResummoned(boolean value) { entityData.set(RESUMMONED, value); }

   /** Halfway point between a phase's start and end, for this Storm. */
   public int getSubRequirement(int phase) {
      int start = scaledRequirement(phase - 1);
      return start + (scaledRequirement(phase) - start) / 2;
   }

   public boolean isUltimateTargetStationary() {
      return ultimateTargetManager.isTargetStationary();
   }

   public boolean isDistracted() {
      return ultimateTargetManager.isDistracted();
   }

   /** Original: the bowels can be entered once a final-phase Storm is fully fed. */
   public boolean isBeingTornApart() {
      if (!WitherStormModConfig.SHOULD_SHOW_HOLE.get() || getPhase() < 7) return false;
      return getConsumedEntities() >= scaledRequirement(7) || entityData.get(SHOULD_SHOW_HOLE);
   }

   /** The original synced flag exposes the phase-7 Bowels hole after its tool-triggered timer. */
   public void setShouldShowHole(boolean visible) {
      entityData.set(SHOULD_SHOW_HOLE, visible);
   }

   /** Progress through the current phase, using the configured evolution speed. */
   /** The original renderer's unmodified phase height, excluding pose scaling. */
   public float getUnmodifiedHeight() {
      return SIZES[Mth.clamp(getPhase(), 0, MAX_PHASE)].height();
   }

   public float getUnmodifiedWidth() {
      return SIZES[Mth.clamp(getPhase(), 0, MAX_PHASE)].width();
   }

   public int getEntityConsumptionRadius() {
      return getPhase() > 3 ? 80 : 12 + Math.round(getConsumedEntities() * 0.00445F);
   }

   public int getHunchbackConsumptionRadius() {
      int radius = 12 + (int)Math.round((double)getConsumedEntities() * 0.00445D);
      return Math.min(48, radius);
   }

   /** Original evolution-speed scaling used by phase thresholds and cluster timing. */
   public double getEvolutionSpeedModifier() {
      double modifier = WitherStormModConfig.EVOLUTION_MODIFIER.get();
      WitherStormModifyEvolutionSpeedEvent event = new WitherStormModifyEvolutionSpeedEvent(this, modifier);
      NeoForge.EVENT_BUS.post(event);
      return event.getOriginalEvolutionSpeedModifier();
   }

   public int adjustAmountForEvolutionSpeed(int amount) {
      double configured = getEvolutionSpeedModifier();
      if (isResummoned()) {
         return (int) (amount * (Math.max(0.01D, configured - 0.5D) / configured));
      }
      return (int) (amount * configured);
   }

   public float getClusterRadius() {
      return (float) (int) Math.max(1.0F, getPhase() * 0.75F);
   }

   public int phaseRadiusMultiplier(int phase) {
      return switch (phase) {
         case 0, 1, 2, 3, 4 -> 1;
         case 5, 6, 7 -> 2;
         default -> throw new IllegalStateException("Unexpected Wither Storm phase: " + phase);
      };
   }

   public int phaseRadiusMultiplierNature(int phase) {
      return switch (phase) {
         case 0, 1, 2, 3, 4, 5, 6 -> 1;
         case 7 -> 2;
         default -> throw new IllegalStateException("Unexpected Wither Storm phase: " + phase);
      };
   }
   public int getPhaseProgressPercent() {
      int phase = getPhase();
      if (phase == 5 || phase >= MAX_PHASE) return 100;
      int start = phase == 0 ? 0 : scaledRequirement(phase - 1);
      int end = scaledRequirement(phase);
      return end <= start ? 100 : Math.round(Mth.clamp((getConsumedEntities() - start) / (float) (end - start), 0.0F, 1.0F) * 100.0F);
   }

   public static int getConsumptionAmountForPhase(int phase) {
      return (int) (baseConsumptionAmount(phase)
         * nonamecrackers2.witherstormmod.common.config.WitherStormModConfig.EVOLUTION_MODIFIER.get());
   }

   private static int baseConsumptionAmount(int phase) {
      return switch (phase) {
         case 0 -> 100;
         case 1 -> 400;
         case 2 -> 1200;
         case 3 -> 18800;
         case 4 -> 195000;
         case 5 -> 351400;
         case 6 -> 580800;
         case 7 -> 2125000;
         default -> 0;
      };
   }

   public void setPhase(int phase) {
      if (phase < 0 || phase > MAX_PHASE) return;

      NeoForge.EVENT_BUS.post(new WitherStormChangePhaseEvent(this, phase));
      int previousPhase = getPhase();
      float previousHealth = getHealth();

      entityData.set(PHASE, phase);
      // The reference resets its target offset to 10 below phase 4 and the configured
      // fixed offset at phase 4+, then optionally starts randomized height changes.
      if (!level().isClientSide) {
         currentFlyingHeight = phase < 4 ? 10.0D : WitherStormModConfig.FLYING_HEIGHT.get();
      }
      cachedFlightHeight = Double.NaN;
      nextFlightHeightCheck = 0;
      if (previousPhase < 4 && phase >= 4) {
         for (int head = 0; head < 3; head++) {
            requiredHeadHits[head] = 3 + random.nextInt(3);
            headHits[head] = 0;
            headInjuryCooldown[head] = 0;
            entityData.set(headInjuryAccessor(head), 0);
            entityData.set(headShakeAccessor(head), 0.0F);
         }
      }
      entityData.set(CONSUMED, scaledRequirement(phase - 1));

      AttributeInstance maxHealth = getAttribute(Attributes.MAX_HEALTH);
      if (maxHealth != null) {
         maxHealth.setBaseValue(phase >= 4 ? 1024.0 : 400.0);
         // The original mod increases the maximum at phase 4 without healing the Storm.
         // Only clamp if a phase change ever lowers the maximum below its current health.
         setHealth(Math.min(previousHealth, (float) getMaxHealth()));
      }

      Vec3 pos = position();
      refreshDimensions();
      setPos(pos);
      updateHeadParts();
   }

   /** Sets the consumed count directly, for the phase and consumedEntities commands. */
   public void setConsumedEntities(int amount) {
      entityData.set(CONSUMED, amount);
   }

   public nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.WitherStormUltimateTargetManager getTargetManager() {
      return ultimateTargetManager;
   }

   public boolean playsRevivalTheme() {
      return entityData.get(REVIVED_THEME);
   }

   public boolean evolve() {
      if (getPhase() >= MAX_PHASE) return false;
      int nextPhase = getPhase() + 1;
      // The reference event is informational (not cancellable) and fires before the phase change.
      NeoForge.EVENT_BUS.post(new WitherStormEvolveEvent(this, nextPhase));
      evolveToPhase(nextPhase);
      return true;
   }

   /**
    * Applies a direct phase transition. The reference uses this for forced
    * transitions that must not advance one phase at a time.
    */
   public void evolveToPhase(int phase) {
      setPhase(phase);
      if (getPhase() == 4) {
         stormSound(WitherStormModSoundEvents.WITHER_STORM_EVOLVES.get(), 4.0F, 10.0F);
      }
   }

   @Override
   protected EntityDimensions getDefaultDimensions(Pose pose) {
      EntityDimensions size = SIZES[Mth.clamp(getPhase(), 0, MAX_PHASE)];
      // Original: a Storm lying dead has a tenth of its height.
      return getPlayDeadState() == PlayDead.PLAYING_DEAD ? size.scale(1.0F, 0.1F) : size;
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
      super.onSyncedDataUpdated(accessor);
       if (PLAY_DEAD.equals(accessor)) {
          auraTicks = 0;
          // Mouth-open state is local animation data, not synced entity data.
          // Recreate the original 40-tick roar pose when FALLING syncs to clients.
          if (level().isClientSide && getPlayDeadState() == PlayDead.FALLING) {
             for (int head = 0; head < 3; head++) roarOpenUntil[head] = tickCount + 40;
          }
       }
      if (PHASE.equals(accessor) || PLAY_DEAD.equals(accessor)) {
         refreshDimensions();
         if (this.headParts != null) {
            updateHeadParts();
         }
      }
   }

   private boolean isEntityTicking(BlockPos pos) {
      return level() instanceof net.minecraft.server.level.ServerLevel serverLevel
         && serverLevel.isPositionEntityTicking(pos);
   }

   private double absorptionRadius() {
      return getPhase() <= 3 ? getHunchbackConsumptionRadius() : getEntityConsumptionRadius();
   }

   private Vec3 absorptionCenter() {
      return position().add(0.0, getBbHeight() * 0.5, 0.0);
   }

   private AABB absorptionSearchBox(double radius) {
      Vec3 center = absorptionCenter();
      return new AABB(
         center.x - radius, center.y - radius, center.z - radius,
         center.x + radius, center.y + radius, center.z + radius
      );
   }

   private Vec3 absorptionTargetCenter(Entity entity) {
      Vec3 targetCenter = entity.position();
      if (entity instanceof LivingEntity living) {
         targetCenter = targetCenter.add(0.0, living.getBbHeight() * 0.5, 0.0);
      }
      return targetCenter;
   }

   private boolean isWithinAbsorptionRange(Entity entity, double radiusSqr) {
      return absorptionCenter().distanceToSqr(absorptionTargetCenter(entity)) <= radiusSqr;
   }

   @Override
   public void tick() {
      if (level().isClientSide) auraTicks++;
      xBodyRotO = getXBodyRot();
      super.tick();
      // The revival flag lives on the server; the client music needs it too.
      if (!level().isClientSide) entityData.set(REVIVED_THEME, playDeadManager.hasRecentlyBeenRevived());
      updateHeadParts();
      if (!level().isClientSide) {
         // Keep distant visual replicas synchronized while vanilla entity tracking is out of range.
         // The client interpolates between these two-tick snapshots and never ticks the replica.
         if (!isSegment() && tickCount % 2 == 0
               && level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            nonamecrackers2.witherstormmod.common.network.DistantStormSnapshotPayload.sendSnapshot(serverLevel, this);
         }
         if (!isSegment()) ultimateTargetManager.tick();
         tickHeadInjuries();
         if (tickCount % 5 == 0) {
            updateHeadTargets();
         }
         if (tickCount % 100 == 0) {
            LivingEntity hunted = ultimateTargetManager.isDistracted() ? null : ultimateTargetManager.getUltimateTarget();
            com.mojang.logging.LogUtils.getLogger().info("[StormDebug] phase={} invul={} heads={} / {} / {} hunted={} distance={}",
               getPhase(), getInvulnerableTicks(), getHeadTarget(0), getHeadTarget(1), getHeadTarget(2),
               hunted, hunted == null ? -1.0F : distanceTo(hunted));
         }
         for (int head = 0; head < 3; head++) {
            if (tractorBeamActive(head) && tickCount >= nextBeamClusterPickup[head]) {
               nextBeamClusterPickup[head] = tickCount + getBeamClusterPickupInterval();
               createClusterFromLook(head);
            }
         }
      }
      for (int i = 0; i < 3; i++) {
         headYRotO[i] = getHeadYRot(i);
         headXRotO[i] = getHeadXRot(i);
         mouthO[i] = entityData.get(headMouthAccessor(i));
         if (level().isClientSide) {
            updateTractorBeamCutoffDistance(i);
            continue;
         }

         float wantYaw = yBodyRot;
         float wantPitch = 0.0F;
         LivingEntity target = getHeadTarget(i);
         if (tickCount < distractedUntil[i]) {
            Vec3 toward = distractionPos[i].subtract(getHeadPos(i));
            wantYaw = (float) (Mth.atan2(toward.z, toward.x) * (180.0 / Math.PI)) - 90.0F;
            wantPitch = (float) -(Mth.atan2(toward.y, Math.sqrt(toward.x * toward.x + toward.z * toward.z)) * (180.0 / Math.PI));
         } else if (target == null || !target.isAlive()) {
            // Original LookRandomly goal: idle heads pick a point 30 blocks out, below and ahead, and hold it.
            if (idleLookPos[i] == null || tickCount >= idleLookUntil[i]) {
               double down = Math.toRadians(Mth.clamp(-random.nextInt(180), -140, -30));
               double around = Math.toRadians(Mth.wrapDegrees(yBodyRot) + 90.0F + Mth.clamp(random.nextInt(360) - 180, -80, 80));
               idleLookPos[i] = new Vec3(Math.cos(around) * 30.0, Math.sin(down) * 30.0, Math.sin(around) * 30.0);
               int hold = getPhase() < 4 || isHeadInjured(i) ? 20 : 120;
               idleLookUntil[i] = tickCount + 2 * (hold + random.nextInt(20));
            }
            Vec3 look = idleLookPos[i];
            wantYaw = (float) (Mth.atan2(look.z, look.x) * (180.0 / Math.PI)) - 90.0F;
            wantPitch = (float) -(Mth.atan2(look.y, Math.sqrt(look.x * look.x + look.z * look.z)) * (180.0 / Math.PI));
         } else {
            idleLookPos[i] = null;
            Vec3 from = getHeadPos(i);
            Vec3 to = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0).subtract(from);
            wantYaw = (float) (Mth.atan2(to.z, to.x) * (180.0 / Math.PI)) - 90.0F;
            wantPitch = (float) -(Mth.atan2(to.y, Math.sqrt(to.x * to.x + to.z * to.z)) * (180.0 / Math.PI));
         }

         float currentYaw = i == 0 ? yHeadRot : entityData.get(headYawAccessor(i));
         float currentPitch = entityData.get(headPitchAccessor(i));
         if (getPhase() <= 3) {
            wantYaw = yBodyRot + Mth.clamp(Mth.wrapDegrees(wantYaw - yBodyRot), -75.0F, 75.0F);
         }
         float lookSteps = getPhase() > 3 ? 50.0F : 3.0F;
         // Original: heads are thrown up while falling and slump once it lies there.
         if (playDeadDisablesAi()) {
            boolean falling = getPlayDeadState() == PlayDead.FALLING;
            wantYaw = yBodyRot;
            wantPitch = falling ? -50.0F : 40.0F;
            lookSteps = falling ? 64.0F : 16.0F;
         }
         float yaw = currentYaw + Mth.wrapDegrees(wantYaw - currentYaw) / lookSteps;
         float pitch = currentPitch + (Mth.clamp(wantPitch, -70.0F, 70.0F) - currentPitch) / lookSteps;
         float mouth = entityData.get(headMouthAccessor(i));
         if (tickCount < biteUntil[i]) {
            mouth = Math.min(1.4F, mouth + (1.0F - mouth) * 0.16F + 0.1F);
         } else if (tickCount < roarOpenUntil[i]) {
            mouth = Math.min(2.0F, mouth + (1.0F - mouth) * 0.15F + 0.04F);
         } else {
            mouth = Math.max(0.0F, mouth - mouth * 0.16F - 0.02F);
         }
         // The original main head uses the Wither's native head rotations; only heads 1 and 2
         // maintain independent rotation values.
         if (i == 0) {
            setYHeadRot(yaw);
         }
         entityData.set(headYawAccessor(i), yaw);
         entityData.set(headPitchAccessor(i), pitch);
         updateTractorBeamCutoffDistance(i);
         entityData.set(headMouthAccessor(i), mouth);
      }

   }

   @Override
   public void onAddedToLevel() {
      super.onAddedToLevel();
      if (level().isClientSide) {
         nonamecrackers2.witherstormmod.client.StormLoopSound.start(this);
      }
   }

   // ---- Attacks (0.0.8 add-on): wither skulls from the main head in phases 1-3, plus the flaming "super shot".
   private final int[] nextHeadUpdate = new int[3];
   private final int[] idleHeadUpdates = new int[3];
   private final int[] nextRoarTick = new int[3];
   private final int[] roarOpenUntil = new int[3];
   private final int[] biteUntil = new int[3];

   private int attackingHeads() {
      return areOtherHeadsDisabled() ? 1 : 3;
   }

   private void headAttacks() {
      if (isDeadOrDying() || getInvulnerableTicks() > 0) return;
      for (int head = 0; head < attackingHeads(); head++) {
         LivingEntity target = getHeadTarget(head);
         boolean beam = tractorBeamActive(head);
         boolean smallPhase = getPhase() < 4;
         boolean canShootSkulls = !beam;
         boolean canShootFlaming = (beam || (smallPhase && head == 0 && target != null))
            && !isAttractingFormidibomb();

         if (tickCount >= nextHeadUpdate[head]) {
            // The original first schedules a short update, then chooses a separate cadence
            // for a target or an idle head below.
            nextHeadUpdate[head] = tickCount + (smallPhase ? 10 + random.nextInt(10) : 1200 + random.nextInt(120));
            int previousIdleUpdates = idleHeadUpdates[head]++;
            if (previousIdleUpdates > 15) {
               if (canShootSkulls) {
                  Vec3 pos = getHeadPos(head);
                  shootWitherSkull(head,
                     pos.x + Mth.nextDouble(random, -10.0, 10.0),
                     pos.y + Mth.nextDouble(random, -5.0, 5.0),
                     pos.z + Mth.nextDouble(random, -10.0, 10.0), true);
               }
               idleHeadUpdates[head] = 0;
            }

            if (target != null) {
               if (canShootSkulls) {
                  shootWitherSkull(head, target.getX(), target.getY() + target.getEyeHeight() * 0.5,
                     target.getZ(), head == 0 && random.nextFloat() < 0.001F);
               }
               nextHeadUpdate[head] = tickCount
                  + (smallPhase ? 40 + random.nextInt(20) : 1800 + random.nextInt(160));
               idleHeadUpdates[head] = 0;
            } else {
               // Idle heads continue checking every 40–59 ticks in every phase. This is
               // independent of the much longer target reacquisition/attack cooldown.
               nextHeadUpdate[head] = tickCount + 40 + random.nextInt(20);
            }
         }

         if (nextRoarTick[head] == 0) {
            nextRoarTick[head] = tickCount + 200 + random.nextInt(200);
         }
         if (tickCount > nextRoarTick[head]) {
            if (canShootFlaming) {
               Vec3 view = getHeadViewVector(head);
               spawnFlamingWitherSkull(head, view.x, view.y, view.z);
            }
            roarHead(head);
            int minimum = WitherStormModConfig.MINIMUM_ROAR_INTERVAL.get() * 20;
            int maximum = WitherStormModConfig.MAXIMUM_ROAR_INTERVAL.get() * 20;
            int randomMaximum = maximum - minimum;
            int randomInterval = randomMaximum > 0 ? random.nextInt(randomMaximum) : 0;
            nextRoarTick[head] = tickCount + minimum + randomInterval;
         }
      }
   }

   /** Mirrors the original head-specific roar sound, injured-head voice and 40-tick mouth pose. */
   private void roarHead(int head) {
      roarOpenUntil[head] = tickCount + 40;
      boolean otherHeadsDisabled = areOtherHeadsDisabled();
      boolean shouldPlaySound = (!otherHeadsDisabled && getPhase() >= 4)
         || (head == 0 && (otherHeadsDisabled || (getPhase() >= 2 && getPhase() < 4)));
      if (!shouldPlaySound) return;

      Vec3 pos = getHeadPos(head);
      var sound = isHeadInjured(head)
         ? WitherStormModSoundEvents.WITHER_STORM_HURT.get()
         : WitherStormModSoundEvents.WITHER_STORM_ROAR.get();
      level().playSound(null, pos.x, pos.y, pos.z, sound, SoundSource.HOSTILE,
         Math.max(6.0F, getSoundVolume() + 2.5F), 1.0F);
   }

   public void shootWitherSkull(int head, double x, double y, double z, boolean dangerous) {
      if (!isSilent()) {
         level().levelEvent(null, 1024, blockPosition(), 0);
      }
      Vec3 pos = getHeadPos(head);
      WitherSkull skull = new WitherSkull(level(), this, new Vec3(x - pos.x, y - pos.y, z - pos.z));
      skull.setOwner(this);
      skull.setDangerous(dangerous);
      skull.setPos(pos.x, pos.y, pos.z);
      level().addFreshEntity(skull);
   }

   /** The super shot: direction is the head's view vector; speed modifier is the original config default (1.0). */
   private void spawnBlueFlamingWitherSkull(int head, Vec3 direction) {
      Vec3 pos = getHeadPos(head);
      FlamingWitherSkullEntity skull = new BlueFlamingWitherSkullEntity(level(), this, direction.x, direction.y, direction.z);
      skull.setPos(pos.x, pos.y, pos.z);
      level().addFreshEntity(skull);
   }

   public void spawnFlamingWitherSkull(int head, double dx, double dy, double dz) {
      Vec3 pos = getHeadPos(head);
      level().playSound(null, pos.x, pos.y, pos.z, WitherStormModSoundEvents.WITHER_STORM_SHOOT.get(),
         SoundSource.HOSTILE, Math.max(5.0F, getSoundVolume() - 5.0F), 1.0F);
      double speed = WitherStormModConfig.FLAMING_SKULL_SPEED_MODIFIER.get();
      FlamingWitherSkullEntity skull = new FlamingWitherSkullEntity(level(), this,
         dx * speed, dy * speed, dz * speed);
      skull.setOwner(this);
      skull.setPos(pos.x, pos.y, pos.z);
      level().addFreshEntity(skull);
   }

   /** The original PlayDeadManager states. */
   public enum PlayDead { NORMAL, FALLING, PLAYING_DEAD, REVIVING }

   private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> PLAY_DEAD =
      net.minecraft.network.syncher.SynchedEntityData.defineId(WitherStormEntity.class, net.minecraft.network.syncher.EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> PLAY_DEAD_TICKS =
      SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DEBRIS_MASK_A =
      SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DEBRIS_MASK_B =
      SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DEBRIS_MASK_C =
      SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DEBRIS_MASK_D =
      SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> BODY_PITCH =
      SynchedEntityData.defineId(WitherStormEntity.class, EntityDataSerializers.FLOAT);
   private final PlayDeadManager playDeadManager = new PlayDeadManager(this);
   private float xBodyRotO;
   private int auraTicks = 120;
   private final java.util.Map<java.util.UUID, CompoundTag> consumedPets = new java.util.HashMap<>();
   private final java.util.UUID[] segmentIds = new java.util.UUID[2];
   private final int[] segmentMissingTicks = new int[2];

   protected boolean isSegment() {
      return false;
   }

   protected void followParent() {
   }

   /** Original: past phase 5 the Storm is accompanied by two severed segments. */
   private void maintainSegments() {
      maintainSegments(false);
   }

   /**
    * The original creates the two segments immediately on the phase-6 split, then keeps
    * retrying while the play-dead states suppress normal Storm AI. Forced checks bypass
    * only the 40-tick cadence; unloaded saved segments still receive the normal grace period.
    */
   private void maintainSegments(boolean force) {
      if (getPhase() < 6 || (!force && tickCount % 40 != 0)
            || !(level() instanceof net.minecraft.server.level.ServerLevel server)) return;
      for (int i = 0; i < 2; i++) {
         Entity tracked = segmentIds[i] == null ? null : server.getEntity(segmentIds[i]);

         // Match the reference SegmentsManager.findSegments(): scan for every loaded
         // member of this parent/slot, even when the saved UUID still resolves. If
         // duplicates exist, keep the one with the longest parent relationship.
         // same parent and slot. If duplicates exist, keep the one with the longest
         // uninterrupted parent relationship (TimeWithParent).
         final int slot = i;
         // The reference manager scans all loaded entities in the ServerLevel, not
         // a radius around the parent's current position. Segments can be displaced
         // beyond that radius while chunks load or entities recover from a save.
         List<WitherStormSegmentEntity> candidates = new java.util.ArrayList<>();
         for (Entity entity : server.getAllEntities()) {
            if (entity instanceof WitherStormSegmentEntity candidate
                  && candidate.isAlive()
                  && getUUID().equals(candidate.getParentUUID())
                  && candidate.getSegmentSlotIndex() == slot) {
               candidates.add(candidate);
            }
         }
         if (!candidates.isEmpty()) {
            WitherStormSegmentEntity recovered = candidates.stream()
               .max((first, second) -> Integer.compare(first.getTimeWithParent(), second.getTimeWithParent()))
               .orElseThrow();
            for (WitherStormSegmentEntity candidate : candidates) {
               if (candidate != recovered) candidate.discard();
            }
            recovered.setParent(this, i);
            segmentIds[i] = recovered.getUUID();
            segmentMissingTicks[i] = 0;
            continue;
         }

         if (tracked instanceof WitherStormSegmentEntity segment && segment.isAlive()) {
            segmentMissingTicks[i] = 0;
            continue;
         }

         if (tracked != null) {
            segmentIds[i] = null;
            segmentMissingTicks[i] = 0;
         } else if (segmentIds[i] != null && (segmentMissingTicks[i] += 40) < 600) {
            // Give an unloaded saved segment time to load before replacing it.
            continue;
         }

         // Original createSegment(0) sets mirrored=true, mapping it to desired slot 1.
         // Created index 1 is unmirrored and maps to desired slot 2.
         int desiredSegmentIndex = i == 0 ? 1 : 2;
         Vec3 desired = new Vec3(
            getDesiredSegmentX(desiredSegmentIndex),
            getDesiredSegmentY(desiredSegmentIndex),
            getDesiredSegmentZ(desiredSegmentIndex));
         BlockPos at = BlockPos.containing(desired);
         if (!server.isPositionEntityTicking(at)) {
            server.getChunkSource().addRegionTicket(CHUNK_TICKET, new net.minecraft.world.level.ChunkPos(at), 3, getUUID());
            continue;
         }

         WitherStormSegmentEntity segment = nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.WITHER_STORM_SEGMENT.get().create(server);
         if (segment == null) continue;
         segment.setParent(this, i);
         segment.moveTo(desired.x, desired.y, desired.z, yBodyRot, 0.0F);
         segment.setYBodyRot(yBodyRot);
         if (!server.addFreshEntity(segment)) continue;

         segmentIds[i] = segment.getUUID();
         segmentMissingTicks[i] = 0;
         // SegmentsManager.addSegment copied the parent's raw play-dead state and tick age.
         ((WitherStormEntity) segment).setPlayDeadStateRaw(getPlayDeadState(), playDeadManager.getTicks());
      }
   }

   /** Removes the segments along with a Storm that is really gone. */
   private void discardSegments() {
      if (!(level() instanceof net.minecraft.server.level.ServerLevel server)) return;
      for (java.util.UUID id : segmentIds) {
         if (id != null && server.getEntity(id) instanceof WitherStormSegmentEntity segment) segment.discard();
      }
   }
   private final nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.SymbiontSummoningManager symbiontSummoning =
      new nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.SymbiontSummoningManager(this);

   public boolean isChasingStationaryTarget() { return ultimateTargetManager.isTargetStationary(); }

   /** Marks a Storm brought back by the Super Beacon. */
   public void setResummoned() {
      entityData.set(RESUMMONED, true);
      playDeadManager.markRecentlyRevived();
   }

   public boolean hasRecentlyBeenRevived() { return playDeadManager.hasRecentlyBeenRevived(); }
   @javax.annotation.Nullable public java.util.UUID getCommandBlockId() { return playDeadManager.getCommandBlockId(); }
   @javax.annotation.Nullable public CommandBlockEntity getBowelsCommandBlock() { return playDeadManager.getCommandBlock(); }
   public boolean isSegmentEntity() { return isSegment(); }

   /** The entrance hole: a 16 block box at the original offset (-3, 34, -24) from the body. */
   public AABB bowelsHoleBox() {
      float yaw = yBodyRot * Mth.DEG_TO_RAD;
      float yaw90 = (yBodyRot + 90.0F) * Mth.DEG_TO_RAD;
      float pitch = (getXBodyRot() + 90.0F) * Mth.DEG_TO_RAD;
      float tilt = (float) Math.atan2(-24.0, 34.0);
      double length = Math.sqrt(24.0 * 24.0 + 34.0 * 34.0);
      double x = getX() + Mth.cos(yaw) * -3.0 + Mth.cos(pitch + tilt) * Mth.cos(yaw90) * length;
      double y = getY() + Mth.sin(pitch + tilt) * length;
      double z = getZ() + Mth.sin(yaw) * -3.0 + Mth.cos(pitch + tilt) * Mth.sin(yaw90) * length;
      return new AABB(x - 8.0, y, z - 8.0, x + 8.0, y + 16.0, z + 8.0);
   }

   /** Flying, gliding or pearling into the hole takes a player into the bowels. */
   private void tickBowelsHole() {
      if (isSegment() || !isBeingTornApart() || !(level() instanceof net.minecraft.server.level.ServerLevel server)) return;
      AABB hole = bowelsHoleBox();
      if (tickCount % 10 == 0) {
         server.sendParticles(net.minecraft.core.particles.ParticleTypes.PORTAL, hole.getCenter().x, hole.getCenter().y,
            hole.getCenter().z, 60, 4.0, 4.0, 4.0, 0.1);
      }
      for (net.minecraft.world.entity.projectile.ThrownEnderpearl pearl
            : server.getEntitiesOfClass(net.minecraft.world.entity.projectile.ThrownEnderpearl.class, hole)) {
         if (pearl.getOwner() instanceof net.minecraft.server.level.ServerPlayer owner && owner.level() == server && !owner.isSleeping()) {
            owner.stopRiding();
            owner.teleportTo(pearl.getX(), pearl.getY(), pearl.getZ());
            owner.fallDistance = 0.0F;
            owner.hurt(damageSources().fall(), 5.0F);
            pearl.discard();
            nonamecrackers2.witherstormmod.common.world.BowelsFight.enter(owner, getUUID());
         }
      }
      for (net.minecraft.server.level.ServerPlayer player : server.getEntitiesOfClass(net.minecraft.server.level.ServerPlayer.class, hole)) {
         if (player.isAlive() && !player.isSpectator()) {
            nonamecrackers2.witherstormmod.common.world.BowelsFight.enter(player, getUUID());
         }
      }
   }

   public PlayDead getPlayDeadState() {
      return PlayDead.values()[Mth.clamp(entityData.get(PLAY_DEAD), 0, PlayDead.values().length - 1)];
   }
   public PlayDeadManager getPlayDeadManager() { return playDeadManager; }
   private boolean playDeadDisablesAi() { return playDeadManager.disablesAi(); }
   public void setPlayDeadStateData(PlayDead state) { entityData.set(PLAY_DEAD, state.ordinal()); }
   public int getPlayDeadTicksData() { return entityData.get(PLAY_DEAD_TICKS); }
   public void setPlayDeadTicksData(int ticks) { entityData.set(PLAY_DEAD_TICKS, Math.max(0, ticks)); }

   /** Original: the 100 orbital debris clumps are independently disabled as the Storm falls. */
   public boolean isDebrisClusterEnabled(int index) {
      if (index < 0 || index >= 100) return false;
      int mask = switch (index >>> 5) {
         case 0 -> entityData.get(DEBRIS_MASK_A);
         case 1 -> entityData.get(DEBRIS_MASK_B);
         case 2 -> entityData.get(DEBRIS_MASK_C);
         default -> entityData.get(DEBRIS_MASK_D);
      };
      return (mask & (1 << (index & 31))) != 0;
   }

   /** Runs the original five/ten-tick random disable/restore pass over the orbiting clumps. */
   public void tickPlayDeadDebrisClusters(boolean disable) {
      int[] masks = {
         entityData.get(DEBRIS_MASK_A), entityData.get(DEBRIS_MASK_B),
         entityData.get(DEBRIS_MASK_C), entityData.get(DEBRIS_MASK_D)
      };
      int passes = Math.max(10, random.nextInt(15));
      for (int pass = 0; pass < passes; pass++) {
         for (int index = 0; index < 100; index++) {
            int word = index >>> 5;
            int bit = 1 << (index & 31);
            boolean enabled = (masks[word] & bit) != 0;
            if ((disable && !enabled) || (!disable && enabled)) continue;
            if (random.nextInt(100) == 0) {
               if (disable) masks[word] &= ~bit;
               else masks[word] |= bit;
            }
         }
      }
      entityData.set(DEBRIS_MASK_A, masks[0]);
      entityData.set(DEBRIS_MASK_B, masks[1]);
      entityData.set(DEBRIS_MASK_C, masks[2]);
      entityData.set(DEBRIS_MASK_D, masks[3]);
   }

   protected final void syncConsumedEntitiesFromParent(int consumed) {
      entityData.set(CONSUMED, Math.max(0, consumed));
   }
   protected final void syncPlayDeadStateFrom(WitherStormEntity parent) {
      playDeadManager.setStateRaw(parent.getPlayDeadState(), parent.getPlayDeadManager().getTicks());
   }
   public void setXBodyRot(float pitch) { entityData.set(BODY_PITCH, Mth.clamp(pitch, 0.0F, 90.0F)); }
   @Override public float getXBodyRot() { return entityData.get(BODY_PITCH); }
   @Override public float getXBodyRotO() { return xBodyRotO; }
   public boolean canFallOnBack() { return true; }
   public boolean isOnBack() { return getXBodyRot() >= 90.0F; }
   public float getStormBodyYaw() { return yBodyRot; }
   public void onFallOnBack() {
      playSound(WitherStormModSoundEvents.WITHER_STORM_THUMP.get(), getSoundVolume() + 3.0F, 1.0F);
      if (level() instanceof net.minecraft.server.level.ServerLevel) {
         net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntity(this,
            new nonamecrackers2.witherstormmod.common.network.ShakeScreenPayload(30.0F, 12.0F));
      }
   }
   public float getAuraAlpha(float partialTick) {
      float ticks = playDeadManager.getTicks() + partialTick;
      return switch (getPlayDeadState()) {
         case FALLING -> (120.0F - Math.min(ticks, 120.0F)) / 120.0F;
         case PLAYING_DEAD -> 0.0F;
         default -> Math.min(ticks, 80.0F) / 80.0F;
      };
   }

   private void setPlayDeadState(PlayDead state) { playDeadManager.setState(state); }
   private void setPlayDeadStateRaw(PlayDead state,int ticks) { playDeadManager.setStateRaw(state,ticks); }

   public void onPlayDeadStateChanged(PlayDead previous,PlayDead state) {
      if(state==PlayDead.FALLING||state==PlayDead.PLAYING_DEAD) {
         dropCarriedClusters();
         for(int head=0;head<3;head++) entityData.set(headTargetAccessor(head),-1);
      }
      if(state==PlayDead.FALLING) {
         if(!isSegment()) for(int head=0;head<3;head++) {
            roarOpenUntil[head]=tickCount+40;
            SoundEvent roar=random.nextBoolean()?WitherStormModSoundEvents.WITHER_STORM_HURT.get():WitherStormModSoundEvents.WITHER_STORM_ROAR.get();
            Vec3 headPos=getHeadPos(head);
            level().playSound(null,headPos.x,headPos.y,headPos.z,roar,SoundSource.HOSTILE,Math.max(6.0F,getSoundVolume()+2.5F),1.0F);
         }
         if(level() instanceof net.minecraft.server.level.ServerLevel server) {
            for(net.minecraft.world.entity.Mob mob:server.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,getBoundingBox().inflate(150.0)))
               if(mob.getTarget()==this) mob.setTarget(null);
            if(!isSegment()) awardNearby(server,nonamecrackers2.witherstormmod.common.init.WitherStormModTriggers.PLAY_DEAD.get());
         }
         stormSound(WitherStormModSoundEvents.WITHER_STORM_TREMBLE.get(),10.0F,1.0F);
      } else if(state==PlayDead.PLAYING_DEAD) {
         splitIntoSegments();
      } else if(state==PlayDead.REVIVING) {
         stormSound(WitherStormModSoundEvents.WITHER_STORM_REACTIVATES.get(),10.0F,1.0F);
         if(!isSegment()&&level() instanceof net.minecraft.server.level.ServerLevel server)
            awardNearby(server,nonamecrackers2.witherstormmod.common.init.WitherStormModTriggers.REVIVAL.get());
      }
      stormBossEvent.setVisible(!playDeadDisablesAi());
      refreshDimensions();
      if(level() instanceof net.minecraft.server.level.ServerLevel server)
         for(java.util.UUID id:segmentIds)
            if(id!=null&&server.getEntity(id) instanceof WitherStormSegmentEntity segment)
               segment.syncParentPlayDeadState(this);
   }

   public void splitIntoSegmentsForPlayDead() { splitIntoSegments(); }
   public void dropPlayDeadDebris(net.minecraft.server.level.ServerLevel server) { dropDebrisCluster(server); }
   public void spawnConsumedPetsAt(Vec3 pos) {
      if(level() instanceof net.minecraft.server.level.ServerLevel server) spawnConsumedPets(server,pos);
   }
   public void playStormSound(SoundEvent sound,float volume,float pitch) { stormSound(sound,volume,pitch); }

   private void splitIntoSegments() {
      if(isSegment()) return;
      if(getPhase()==5) {
         setPhase(6);
         stormSound(WitherStormModSoundEvents.WITHER_STORM_SPLITS.get(),1.0F,1.0F);
      }
      if(getPhase()>=6) maintainSegments(true);
   }

   private void dropCarriedClusters() {
      for (BlockClusterEntity cluster : level().getEntitiesOfClass(BlockClusterEntity.class, getBoundingBox().inflate(200.0))) {
         if (getUUID().equals(cluster.getStormOwner())) cluster.dropAll();
      }
   }

   /** The boss bar returns as soon as the Command Block stirs. */
   public void showBossBarWhileReviving() {
      stormBossEvent.setVisible(true);
   }

   /** Original explode(): only a standing Storm past phase 3 can be blown out of the sky. */
   public boolean explodeIntoPlayingDead() {
      if (getPhase() <= 3 || isDeadOrPlayingDead() || isSegment()) return false;
      playDeadManager.explode();
      return getPlayDeadState()==PlayDead.FALLING;
   }

   /** Original storePet: a tamed animal the Storm eats is given back when it falls. */
   private void storePet(Entity entity) {
      if (!(entity instanceof net.minecraft.world.entity.TamableAnimal pet) || pet.getOwnerUUID() == null) return;
      String id = net.minecraft.world.entity.EntityType.getKey(pet.getType()).toString();
      if (id == null) return;
      consumedPets.computeIfAbsent(pet.getUUID(), key -> {
         CompoundTag tag = new CompoundTag();
         tag.putString("id", id);
         pet.saveWithoutId(tag);
         return tag;
      });
   }

   private void spawnConsumedPets(net.minecraft.server.level.ServerLevel server, Vec3 pos) {
      for (CompoundTag tag : consumedPets.values()) {
         net.minecraft.world.entity.EntityType.create(tag, server).ifPresent(pet -> {
            pet.setPos(pos);
            if (pet instanceof LivingEntity living) {
               living.setHealth(living.getMaxHealth());
               living.removeAllEffects();
               living.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.CONFUSION, 200, 0));
            }
            server.addWithUUID(pet);
         });
      }
      consumedPets.clear();
   }

   private void awardNearby(net.minecraft.server.level.ServerLevel server, net.minecraft.advancements.critereon.PlayerTrigger trigger) {
      for (var player : server.players()) {
         if (player.distanceTo(this) <= 300.0F) trigger.trigger(player);
      }
   }

   @Override
   public void die(DamageSource source) {
      super.die(source);
      if (level() instanceof net.minecraft.server.level.ServerLevel server && isDeadOrDying()) {
         spawnConsumedPets(server, Vec3.atBottomCenterOf(server.getHeightmapPos(
            net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockPosition())));
         // The original releases tracked entities during phase 4+ death; at earlier
         // phases, onRemovedFromWorld destroys carried clusters before releasing others.
         if (getPhase() > 3) trackedEntities.clearAndMakeAllFall();

         // The original death pass cures tracker progress and restores nearby Sickened mobs.
         for (LivingEntity living : server.getEntitiesOfClass(LivingEntity.class, getSearchBox())) {
            WitherSicknessTracker.cureFromStormDeath(living);
            if (living instanceof net.minecraft.world.entity.Mob mob && living instanceof WitherSickened) {
               SickenedEvents.cureFromStormDeath(mob);
            }
         }

         // The original SegmentsManager::killSegments runs at death start, not after
         // the root entity's delayed death animation finishes.
         discardSegments();
      }
   }

   /** Called when the podium's Command Block has been struck. */
   /** Starts the play-dead sequence, for the original explode command. */
   public void startPlayingDead() {
      setPlayDeadState(PlayDead.FALLING);
   }

   public void reviveFromPlayingDead() { playDeadManager.revive(); }

   /** Server side of the fake death. Returns true while the Storm must not act. */
   private void dropDebrisCluster(net.minecraft.server.level.ServerLevel server) {
      BlockClusterEntity cluster = nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.BLOCK_CLUSTER.get().create(server);
      if (cluster == null) return;
      cluster.makeDebris(random);
      cluster.setPos(getX() + random.nextGaussian() * 20.0, getY() + getBbHeight() / 2.0 + random.nextGaussian() * 40.0,
         getZ() + random.nextGaussian() * 20.0);
      cluster.setDeltaMovement(random.nextGaussian() * 0.6, random.nextGaussian() * 0.3, random.nextGaussian() * 0.6);
      server.addFreshEntity(cluster);
   }

   @javax.annotation.Nullable
   private FormidibombEntity formidibomb;

   public boolean isFormidibombThemeReady() {
      return !isSegment() && isAlive() && !isDeadOrPlayingDead() && getPhase() == 5 && getConsumedEntities() > scaledRequirement(5);
   }

   public boolean isNearbyTickingFormidibomb() {
      return formidibomb != null && formidibomb.isAlive() && formidibomb.getStartFuse() > 0 && formidibomb.getFuse() <= 800;
   }

   public boolean isAttractingFormidibomb() {
      return canBeFormidibombed(false) && !isDeadOrPlayingDead();
   }

   /** Original: players carrying a live bomb, and anything within 20 blocks of the noticed bomb, are left alone. */
   private boolean isRestrictedByFormidibomb(LivingEntity entity) {
      if (isNearbyTickingFormidibomb() && entity.distanceToSqr(formidibomb) <= 400.0) return true;
      if (entity instanceof Player player) {
         for (net.minecraft.world.item.ItemStack stack : player.getInventory().items) {
            if (stack.getItem() instanceof nonamecrackers2.witherstormmod.common.item.FormidibombItem
                  && nonamecrackers2.witherstormmod.common.item.FormidibombItem.getStartFuse(stack) > 0) return true;
         }
      }
      return false;
   }

   /** Original rule for whether the bomb this Storm has noticed can hurt it. */
   public boolean canBeFormidibombed(boolean exploding) {
      FormidibombEntity bomb = formidibomb;
      if (isSegment() || getPhase() < 5 || (getPhase() > 6 && isBeingTornApart()) || bomb == null) return false;
      if (nonamecrackers2.witherstormmod.common.config.WitherStormModConfig.PHASE_FIVE_END_ONLY.get()
            && getConsumedEntities() < scaledRequirement(5)) return false;
      if (!exploding && !bomb.isAlive()) return false;
      return bomb.getFuse() <= 600.0F + distanceTo(bomb);
   }

   /** Notices a visible bomb, roars, and draws it up toward the main head. */
   private void tickFormidibombInterest() {
      if (formidibomb != null && !formidibomb.isAlive()) formidibomb = null;
      if (formidibomb == null && tickCount % 10 == 0 && !isSegment() && !isDeadOrPlayingDead()) {
         double range = getAttributeValue(Attributes.FOLLOW_RANGE) + 50.0;
         AABB search = getPhase() > 3 ? getBoundingBox().inflate(range, range + 255.0, range) : getBoundingBox().inflate(40.0, 20.0, 40.0);
         double best = range * range;
         for (FormidibombEntity bomb : level().getEntitiesOfClass(FormidibombEntity.class, search)) {
            if (!bomb.isAlive()) continue;
            double distance = distanceToSqr(bomb);
            // Match the original FindNearestFormidibombGoal: visibility is checked from
            // the main head, not from the Storm's body/eye position.
            if (distance <= best && canHeadSeeEntity(0, bomb)) {
               formidibomb = bomb;
               best = distance;
            }
         }
      }
      if (formidibomb == null) return;
      if (!canBeFormidibombed(false) || isDeadOrPlayingDead()) {
         formidibomb.setNoGravity(false);
         return;
      }
      if (!formidibomb.isNoGravity()) roarOpenUntil[0] = tickCount + 40;
      formidibomb.setNoGravity(true);
      formidibomb.setDeltaMovement(getHeadPos(0).subtract(formidibomb.position()).normalize().scale(0.1));
      formidibomb.hasImpulse = true;
      distractionPos[0] = formidibomb.position();
      distractedUntil[0] = tickCount + 2;
      entityData.set(headTargetAccessor(0), -1);
   }

   /** Called by the Formidibomb explosion. */
   public void onFormidibombed() {
      if (isDeadOrDying()) return;
      if (getPhase() > 3 && !isDeadOrPlayingDead() && !isSegment()) setPlayDeadState(PlayDead.FALLING);


   }
   public LivingEntity getChaseTarget() {
      return getHeadTarget(0);
   }

   private EntityDataAccessor<Integer> headTargetAccessor(int head) {
      return switch (head) {
         case 0 -> HEAD_TARGET_A;
         case 1 -> HEAD_TARGET_B;
         case 2 -> HEAD_TARGET_C;
         default -> throw new IllegalArgumentException("Invalid Wither Storm head index: " + head);
      };
   }

   private LivingEntity getHeadTarget(int head) {
      Entity target = level().getEntity(entityData.get(headTargetAccessor(head)));
      return target instanceof LivingEntity living && isHeadTargetEligible(living) ? living : null;
   }

   private boolean isHeadTargetEligible(LivingEntity entity) {
      if (!isPullTarget(entity) || isInIgnoredRegion(entity)) return false;
      if (entity instanceof Player player && nonamecrackers2.witherstormmod.common.entity.ai.witherstorm
            .SymbiontPlayerData.hasKilledRecently(player)) return false;
      if (getPhase() > 3 && entity.isInvisible()) return false;
      if (getPhase() > 3 && isBehindBack(entity)) return false;
      // Original: nothing directly under or against the body is targeted.
      return !getBoundingBox().inflate(10.0, 255.0, 10.0).intersects(entity.getBoundingBox());
   }

   /** Original isPosBehindBack: more than 80 degrees away from where the body faces. */
   private boolean isBehindBack(Entity entity) {
      float angle = (float) (Mth.atan2(entity.getX() - getX(), entity.getZ() - getZ()) * (180.0 / Math.PI));
      float difference = (Mth.wrapDegrees(-yBodyRot) - angle + 180.0F + 360.0F) % 360.0F - 180.0F;
      return difference > 80.0F || difference < -80.0F;
   }

   private final Vec3[] lastHeadTargetPos = new Vec3[3];
   private final LivingEntity[] lastHeadTarget = new LivingEntity[3];

   /** Original canContinueToUse checks: creative switch, behind the back, teleports and teams. */
   private boolean mustDropTarget(int head, LivingEntity target) {
      Vec3 previous = lastHeadTarget[head] == target ? lastHeadTargetPos[head] : null;
      lastHeadTarget[head] = target;
      lastHeadTargetPos[head] = target.position();
      return target instanceof Player player && player.getAbilities().invulnerable
         || getPhase() > 3 && isBehindBack(target)
         || previous != null && previous.distanceTo(target.position()) > 20.0
         || getTeam() != null && target.getTeam() == getTeam();
   }

   private final List<AABB> ignoredRegions = new ArrayList<>();
   private long ignoredRegionsTime = Long.MIN_VALUE;

   /** Original search box: the hunchback phases look 40 blocks out, later ones use the follow range. */
   public AABB getSearchBox() {
      double range = getAttributeValue(Attributes.FOLLOW_RANGE);
      if (getPhase() > 3) return getBoundingBox().inflate(range, range + 255.0, range);
      range = Math.min(range, 40.0);
      return getBoundingBox().inflate(range, range * 2.0, range);
   }

   private void rebuildIgnoredRegions() {
      ignoredRegions.clear();
      AABB box = getSearchBox();
      for (Entity other : level().getEntitiesOfClass(Entity.class, box)) {
         double size = -1.0;
         if (other instanceof FormidibombEntity bomb) {
            if (bomb.isAlive() && bomb.getStartFuse() > 0) size = 20.0;
         } else if (other instanceof Player player) {
            for (var stack : player.getInventory().items) {
               if (stack.getItem() instanceof nonamecrackers2.witherstormmod.common.item.FormidibombItem
                     && nonamecrackers2.witherstormmod.common.item.FormidibombItem.getStartFuse(stack) > 0) size = 20.0;
            }
         } else if (other instanceof WitheredSymbiontEntity) {
            size = 50.0;
         }
         if (size > 0.0) ignoredRegions.add(new AABB(other.blockPosition()).inflate(size));
      }
      // Placed bombs are block entities; only already loaded chunks are inspected.
      for (int x = Mth.floor(box.minX / 16.0); x < Mth.ceil(box.maxX / 16.0); x++) {
         for (int z = Mth.floor(box.minZ / 16.0); z < Mth.ceil(box.maxZ / 16.0); z++) {
            var chunk = level().getChunkSource().getChunk(x, z, false);
            if (chunk == null) continue;
            for (BlockPos pos : chunk.getBlockEntitiesPos()) {
               if (box.contains(Vec3.atBottomCenterOf(pos)) && chunk.getBlockEntity(pos)
                     instanceof nonamecrackers2.witherstormmod.common.blockentity.FormidibombBlockEntity bomb
                     && bomb.getStartFuse() > 0) {
                  ignoredRegions.add(new AABB(pos).inflate(20.0));
               }
            }
         }
      }
   }

   /** Original IgnoredTargetsManager: live bombs, their carriers and Symbionts shelter their surroundings. */
   private boolean isInIgnoredRegion(Entity entity) {
      if (level().getGameTime() - ignoredRegionsTime >= 5L || ignoredRegionsTime == Long.MIN_VALUE) {
         ignoredRegionsTime = level().getGameTime();
         rebuildIgnoredRegions();
      }
      Vec3 eyes = entity.getEyePosition();
      for (AABB region : ignoredRegions) if (region.contains(eyes)) return true;
      return false;
   }

   private boolean canHeadSee(int head, LivingEntity target) {
      // The multipart head position is a visual/collision anchor and may sit inside the
      // Storm's own geometry. Use the owning Mob's LOS routine so its own body cannot
      // occlude every candidate before the head has acquired one.
      return hasLineOfSight(target);
   }

   private boolean canHeadSeeEntity(int head, Entity target) {
      if (target.level() != level()) return false;
      Vec3 headPosition = getHeadPos(head);
      Vec3 targetPosition = target.getEyePosition();
      return level().clip(new ClipContext(headPosition, targetPosition,
         ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
   }

   private boolean isAlreadyTargetedByAnotherHead(int head, LivingEntity target) {
      if (isTargetedByFamily(target)) return true;
      for (int other = 0; other < 3; other++) {
         if (other != head && getHeadTarget(other) == target) return true;
      }
      return false;
   }

   boolean hasHeadOn(LivingEntity target) {
      for (int head = 0; head < 3; head++) if (getHeadTarget(head) == target) return true;
      return false;
   }

   /** Original targetInUseBySegment: a Storm and its segments never share a target. */
   protected boolean isTargetedByFamily(LivingEntity target) {
      return segmentHasHeadOn(target, this);
   }

   boolean segmentHasHeadOn(LivingEntity target, WitherStormEntity asking) {
      if (!(level() instanceof net.minecraft.server.level.ServerLevel server)) return false;
      for (var id : segmentIds) {
         if (id != null && server.getEntity(id) instanceof WitherStormSegmentEntity segment
               && segment != asking && segment.hasHeadOn(target)) return true;
      }
      return false;
   }

   private void tickHeadInjuries() {
      for (int head = 0; head < 3; head++) {
         int injury = entityData.get(headInjuryAccessor(head));
         if (injury > 0) {
            entityData.set(headInjuryAccessor(head), injury - 1);
            // The beam becomes available again automatically when the synced timer reaches zero.
         }
         if (headInjuryCooldown[head] > 0) headInjuryCooldown[head]--;
         if (headBiteCooldown[head] > 0) headBiteCooldown[head]--;
         float shake = entityData.get(headShakeAccessor(head));
         if (shake > 0.0F) {
            entityData.set(headShakeAccessor(head), Math.max(0.0F, shake - 0.08F));
         }
      }
   }

   /**
    * Multipart head damage. Before phase 4, hits damage the Storm normally. From phase 4
    * onward, repeated projectile hits can injure an individual head and disable its beam,
    * matching the original head-injury system.
    */
   public boolean hurtHeadPart(int head, DamageSource source, float amount) {
      if (!isAlive() || isDeadOrDying()) return false;
      entityData.set(headShakeAccessor(head), 1.0F);
      net.minecraft.world.entity.Entity attacker = source.getEntity();
      lastHeadAttacker = attacker instanceof Player player ? player : null;
      // Original: punching a head whose beam is on counts against that head, in every phase that has a beam.
      if (source.getDirectEntity() instanceof Player && tractorBeamActive(head)) {
         return countHeadHit(head, 20);
      }
      if (getPhase() < 4) {
         return hurt(source, amount);
      }
      // From phase 4 a head hit only affects that head.
      if (!(source.getDirectEntity() instanceof Projectile)) return false;
      // Original: a head can only be broken while its tractor beam is on.
      return countHeadHit(head, 40);
   }

   /** Original explosion rule: within 5 blocks of an active head before phase 4, 12 afterwards. No attempt cooldown. */
   public void explosionNearHeads(Vec3 center) {
      if (isDeadOrPlayingDead()) return;
      for (int head = 0; head < 3; head++) {
         if (tractorBeamActive(head) && center.distanceTo(getHeadPos(head)) < (getPhase() < 4 ? 5.0 : 12.0)) {
            countHeadHit(head, 0);
         }
      }
   }

   private static final String ESCAPE_UNTIL = "WitherStormEscapeUntil";
   @javax.annotation.Nullable
   private Player lastHeadAttacker;

   private boolean isTargetedByAnyHead(LivingEntity entity) {
      for (int head = 0; head < 3; head++) if (getHeadTarget(head) == entity) return true;
      return false;
   }

   private boolean hasEscaped(LivingEntity entity) {
      return entity instanceof Player && entity.getPersistentData().getLong(ESCAPE_UNTIL) > level().getGameTime();
   }

   private boolean countHeadHit(int head, int cooldown) {
      if (!nonamecrackers2.witherstormmod.common.config.WitherStormModConfig.CAN_ATTACK_HEADS.get()) return false;
      if (!tractorBeamActive(head) || (cooldown > 0 && headInjuryCooldown[head] > 0)) return false;

      headInjuryCooldown[head] = cooldown;
      headHits[head]++;
      entityData.set(headShakeAccessor(head), 1.0F);
      // Original: 3-5 hits from phase 4, only 1-2 before it.
      int needed = getPhase() >= 4 ? requiredHeadHits[head] : 1 + requiredHeadHits[head] % 2;
      if (headHits[head] >= needed) {
         entityData.set(headInjuryAccessor(head), getPhase() >= 4 ? 720 : 180);
         headHits[head] = 0;
         requiredHeadHits[head] = 3 + random.nextInt(3);
         // Original headEscapeTime: the player who broke a head that wanted them is left alone for 40 s or so.
         if (lastHeadAttacker != null && isTargetedByAnyHead(lastHeadAttacker)) {
            lastHeadAttacker.getPersistentData().putLong(ESCAPE_UNTIL,
               level().getGameTime() + 800L + lastHeadAttacker.getRandom().nextInt(80));
            for (int other = 0; other < 3; other++) {
               if (getHeadTarget(other) == lastHeadAttacker) entityData.set(headTargetAccessor(other), -1);
            }
         }
         // The broken head roars and spits a skull; its beam stays off until the injury timer ends.
         roarOpenUntil[head] = tickCount + 20;
         Vec3 view = getHeadViewVector(head);
         spawnBlueFlamingWitherSkull(head, view);
         level().playSound(null, getHeadPos(head).x, getHeadPos(head).y, getHeadPos(head).z,
            WitherStormModSoundEvents.WITHER_STORM_HURT.get(), SoundSource.HOSTILE, 10.0F, 1.0F);
      } else {
         level().playSound(null, getHeadPos(head).x, getHeadPos(head).y, getHeadPos(head).z,
            WitherStormModSoundEvents.WITHER_STORM_HURT.get(), SoundSource.HOSTILE, 6.0F, 1.0F);
      }
      return true;
   }

   @Override
   protected void registerGoals() {
      // The original uses independent look/target selectors for its three heads. Those
      // selectors are evaluated directly in updateHeadTargets() below; no vanilla Wither
      // movement, target or ranged-attack goals should compete with them.
   }

   @Override
   protected void customServerAiStep() {
      // Keep the Storm-specific boss bar and invulnerability countdown.
      if (getInvulnerableTicks() > 0) {
         setInvulnerableTicks(getInvulnerableTicks() - 1);
      }

      // Original passive regeneration: 10 health every 20 ticks while the
      // witherStormInvulnerability option is enabled.
      if (!isDeadOrDying() && tickCount % 20 == 0 && isCompletelyInvulnerable()) {
         heal(10.0F);
      }
      stormBossEvent.setProgress(getMaxHealth() <= 0.0F ? 0.0F : Mth.clamp(getHealth() / getMaxHealth(), 0.0F, 1.0F));
   }

   public boolean isCompletelyInvulnerable() {
      return WitherStormModConfig.WITHER_STORM_INVULNERABILITY.get();
   }

   @Override
   public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
      if (calculateFallDamage(distance, multiplier) > 15) onBigFall();
      return false;
   }

   /** Original impact response; segments extend it with the ground-impact explosions. */
   public void onBigFall() {
      if (getPhase() > 3) {
         playSound(WitherStormModSoundEvents.WITHER_STORM_THUMP.get(), getSoundVolume() + 3.0F, 1.0F);
         shake(30.0F, 12.0F);
      }
   }

   /** Sends the same camera-shake payload used by the Formidibomb to tracking clients. */
   public void shake(float duration, float power) {
      if (!level().isClientSide) {
         PacketDistributor.sendToPlayersTrackingEntity(this, new ShakeScreenPayload(duration, power));
      }
   }

   @Override
   public void startSeenByPlayer(ServerPlayer player) {
      if (!isSegment()) stormBossEvent.addPlayer(player);
   }

   @Override
   public void stopSeenByPlayer(ServerPlayer player) {
      stormBossEvent.removePlayer(player);
   }

   @Override
   public void setCustomName(Component name) {
      super.setCustomName(name);
      stormBossEvent.setName(getDisplayName());
   }

   @Override
   public float getSoundVolume() {
      return getPhase() > 3 ? 25.0F : super.getSoundVolume();
   }

   private void stormSound(SoundEvent sound, float volumeFor3, float volumeFor4) {
      level().playSound(null, getX(), getY() + getBbHeight() * 0.5, getZ(), sound, SoundSource.HOSTILE, getPhase() >= 4 ? volumeFor4 : volumeFor3, 1.0F);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return WitherStormModSoundEvents.WITHER_STORM_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return WitherStormModSoundEvents.WITHER_STORM_DEATH.get();
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return null;
   }

   private boolean isPullTarget(LivingEntity entity) {
      if (entity == this || !entity.isAlive()) return false;
      // A Storm never targets or pulls its own kind: segments, other Storms or severed heads.
      if (entity instanceof WitherStormEntity || entity instanceof WitherStormHeadEntity) return false;
      if (entity instanceof Player player) {
         if (hasEscaped(player) || playDeadManager.hasRecentlyBeenRevived()) return false;
      if (player.isUsingItem() && player.getUseItem().getItem() instanceof net.minecraft.world.item.ShieldItem) return false;
         return !player.isCreative() && !player.isSpectator() && !player.getAbilities().invulnerable;
      }
      // Every other living creature is eligible, including Withered/Sickened mobs and
      // vanilla Withers. The Storm itself remains excluded above.
      return true;
   }

   /**
    * Each head retains its own target and independently searches from its own head position.
    * This follows the original per-head TargetingGoal pattern rather than assigning the same
    * globally sorted list to the three heads.
    */
   private int handledHurtTimestamp;
   private static final net.minecraft.server.level.TicketType<java.util.UUID> CHUNK_TICKET =
      net.minecraft.server.level.TicketType.create("witherstormmod:storm", java.util.UUID::compareTo, 60);
   private final Vec3[] distractionPos = new Vec3[3];
   private final int[] distractedUntil = new int[3];

   /** Original goat horn distraction: each beaming head has a one in three chance to look for 4 seconds. */
   public void distractByHorn(Vec3 pos) {
      if (isDeadOrPlayingDead()) return;
      for (int head = 0; head < 3; head++) {
         if (!tractorBeamActive(head) || random.nextInt(3) != 0) continue;
         distractionPos[head] = pos;
         distractedUntil[head] = tickCount + 80;
         entityData.set(headTargetAccessor(head), -1);
      }
   }

   private static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> BEAM_DISTRACTIONS =
      net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,
         net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("witherstormmod", "tractor_beam_distraction_blocks"));

   /** Original block distraction: a beam not holding anyone is drawn to interesting blocks near where it lands. */
   private void tickBlockDistractions() {
      if (tickCount % 60 != 0 || !(level() instanceof net.minecraft.server.level.ServerLevel server)
            || !server.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)) return;
      for (int head = 0; head < 3; head++) {
         LivingEntity target = getHeadTarget(head);
         if (!tractorBeamActive(head) || tickCount < distractedUntil[head] || (target != null && insideBeam(target, head))) continue;
         Vec3 from = getHeadPos(head);
         BlockPos hit = level().clip(new ClipContext(from, from.add(getHeadViewVector(head).scale(200.0)),
            ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getBlockPos()
            .offset(random.nextInt(9) - 4, random.nextInt(9) - 4, random.nextInt(9) - 4);
         if (!level().isLoaded(hit)) continue;
         // Original default tractorBeamBlockSearchRadius = 10; nearest match first.
         for (BlockPos pos : BlockPos.withinManhattan(hit, 10, 10, 10)) {
            if (!level().getBlockState(pos).is(BEAM_DISTRACTIONS)) continue;
            Vec3 look = Vec3.atCenterOf(pos);
            if (nearOtherDistraction(head, look) && random.nextInt(5) != 0) break;
            distractionPos[head] = look;
            distractedUntil[head] = tickCount + random.nextInt(60) + 120;
            entityData.set(headTargetAccessor(head), -1);
            break;
         }
      }
   }

   private boolean nearOtherDistraction(int head, Vec3 pos) {
      for (int other = 0; other < 3; other++) {
         if (other != head && tickCount < distractedUntil[other] && distractionPos[other].distanceToSqr(pos) < 100.0) return true;
      }
      return false;
   }

   /** Original TNT distraction: the head looks at the blast and forgets its target for a while. */
   public void distractHeads(Vec3 pos) {
      for (int head = 0; head < 3; head++) {
         if (!tractorBeamActive(head)) continue;
         int chance = Math.max(1, (int) (position().distanceTo(pos) / 30.0));
         if (random.nextInt(chance) != 0 || level().clip(new ClipContext(getHeadPos(head), pos, ClipContext.Block.COLLIDER,
               ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS
               && getHeadPos(head).distanceTo(pos) > 4.0) continue;
         distractionPos[head] = pos;
         distractedUntil[head] = tickCount + random.nextInt(60) + 120;
         entityData.set(headTargetAccessor(head), -1);
      }
   }
   private final Vec3[] idleLookPos = new Vec3[3];
   private final int[] idleLookUntil = new int[3];

   private void updateHeadTargets() {
      double range = getAttributeValue(Attributes.FOLLOW_RANGE);
      // The original HUNCHBACK_FOLLOW_RANGE is 40 blocks before phase 4.
      if (getPhase() < 4) {
         range = Math.min(range, 40.0);
      }

      AABB searchArea = getPhase() >= 4
         ? getBoundingBox().inflate(range, range + 50.0, range)
         : getBoundingBox().inflate(range, range * 2.0, range);
      List<LivingEntity> candidates = new ArrayList<>(level().getEntitiesOfClass(
         LivingEntity.class, searchArea, this::isHeadTargetEligible
      ));

      for (int head = 0; head < 3; head++) {
         LivingEntity current = getHeadTarget(head);
         if (current != null) {
            double keep = getAttributeValue(Attributes.FOLLOW_RANGE) + 100.0;
            boolean withinFollowRange = distanceToSqr(current) <= keep * keep;
            boolean alreadyTaken = isAlreadyTargetedByAnotherHead(head, current);

            if (!withinFollowRange || alreadyTaken || mustDropTarget(head, current)) {
               current = null;
            } else if (canHeadSee(head, current)) {
               headTargetUnseenTicks[head] = 0;
            } else if ((headTargetUnseenTicks[head] += 5) > (getPhase() < 4 ? 160 : 40)) {
               current = null;
            }

         }

         if (current == null && !isDeadOrDying()) {
            LivingEntity nearest = null;
            double nearestDistance = Double.MAX_VALUE;
            Vec3 headPosition = getHeadPos(head);
            for (LivingEntity candidate : candidates) {
               if (!candidate.isAlive() || isAlreadyTargetedByAnotherHead(head, candidate)) continue;
               if (!canHeadSee(head, candidate)) continue;
               double distance = candidate.position().distanceToSqr(headPosition);
               // Original: very small creatures are skipped three times in four.
               if (candidate.getBoundingBox().getSize() <= 0.5 && candidate.getRandom().nextInt(4) > 0) continue;
               if (distance < nearestDistance) {
                  nearestDistance = distance;
                  nearest = candidate;
               }
            }

            if (nearest != null && !(nearest instanceof Player) && random.nextFloat() < 0.75F) {
               for (LivingEntity candidate : candidates) {
                  if (candidate instanceof Player && candidate.isAlive() && !isAlreadyTargetedByAnotherHead(head, candidate)
                        && canHeadSee(head, candidate)) {
                     nearest = candidate;
                     break;
                  }
               }
            }
            current = nearest;
            headTargetUnseenTicks[head] = 0;
         }

         // Original HurtByTarget goal: a new attacker takes over the main head.
         if (head == 0 && getLastHurtByMobTimestamp() != handledHurtTimestamp) {
            handledHurtTimestamp = getLastHurtByMobTimestamp();
            LivingEntity attacker = getLastHurtByMob();
            double reach = getAttributeValue(Attributes.FOLLOW_RANGE);
            if (attacker != null && isHeadTargetEligible(attacker) && canHeadSee(0, attacker)
                  && distanceToSqr(attacker) <= reach * reach) {
               current = attacker;
               headTargetUnseenTicks[0] = 0;
            }
         }

         if (tickCount < distractedUntil[head] || isAttractingFormidibomb()
               || (current != null && (isRestrictedByFormidibomb(current) || isInIgnoredRegion(current)
                  || current instanceof Player holder && nonamecrackers2.witherstormmod.common.entity.ai.witherstorm
                     .SymbiontPlayerData.hasKilledRecently(holder)))) current = null;
         entityData.set(headTargetAccessor(head), current == null ? -1 : current.getId());
      }
   }

   /** Phases 2 and 3 have one beam from the main head, phase 4 and up have all three. */
   @Override
   public boolean tractorBeamActive(int head) {
      if (distantRenderReplica) {
         return false;
      }
      boolean active = getPhase() < 4 ? head == 0 && getPhase() > 1 : getPhase() > 1;
      if (areOtherHeadsDisabled()) {
         active = active && head == 0;
      }
      return active && !isHeadInjured(head) && !isDeadOrPlayingDead();
   }

   /** The original head manager maintains an injury timer separately for each head. */
   @Override
   public boolean isHeadInjured(int head) {
      return entityData.get(headInjuryAccessor(head)) > 0;
   }

   @Override
   public float getHeadShakeAnim(int head, float partialTick) {
      return Mth.clamp(entityData.get(headShakeAccessor(head)), 0.0F, 1.0F);
   }

   @Override
   public Vec3 getHeadPos(int head) {
      return calculateHeadPosition(head);
   }

   @Override
   public double getTractorBeamCutoffDistance(int head) {
      if (head < 0 || head >= headTractorBeamCutoffDistance.length) return -1.0D;
      return headTractorBeamCutoffDistance[head];
   }

   /** Mirrors the original head tick: raycast 250 blocks forward and remember the first obstruction. */
   private void updateTractorBeamCutoffDistance(int head) {
      Vec3 headPos = getHeadPos(head);
      Vec3 end = headPos.add(getHeadViewVector(head).scale(250.0D));
      HitResult hit = level().clip(new net.minecraft.world.level.ClipContext(
         headPos, end, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty()
      ));
      headTractorBeamCutoffDistance[head] = hit.getType() == HitResult.Type.BLOCK
         ? headPos.distanceTo(hit.getLocation()) : -1.0D;
   }

   /** Current global target used by the long-range flight controller. */
   public LivingEntity getUltimateTarget() {
      return ultimateTargetManager.getUltimateTarget();
   }

   public Vec3 getUltimateTargetPos() {
      return ultimateTargetManager.getUltimateTargetPos();
   }

   public void setUltimateTargetOverride(java.util.UUID target) {
      ultimateTargetManager.setTargetOverride(target);
   }

   public void setUltimateBlockTarget(net.minecraft.core.BlockPos target) {
      ultimateTargetManager.setBlockTargetOverride(target);
   }

   /** Original offsets for the two rear body segments, in world coordinates. */
   public double getDesiredSegmentX(int segment) {
      if (segment <= 0) return getX();
      if (segment > 2) throw new IllegalArgumentException("Segment index must be 1 or 2");
      double staticX = 75.0;
      double staticZ = segment == 1 ? 50.0 : -50.0;
      if (getPlayDeadState() == PlayDead.PLAYING_DEAD) {
         staticX = 45.0;
         staticZ = 0.0;
      }
      float angle = (yBodyRot + (float) (180 * (segment - 1))) * 0.017453292F;
      float offset = (float) Mth.atan2(staticZ, staticX);
      return getX() + Mth.sin(angle + offset) * Math.sqrt(staticX * staticX + staticZ * staticZ);
   }

   public double getDesiredSegmentY(int segment) {
      if (getPlayDeadState() == PlayDead.PLAYING_DEAD) {
         // The original uses the bottom of the Storm's box, not its center.
         return getBoundingBox().minY + 10.0;
      }
      return getEyeY();
   }

   public double getDesiredSegmentZ(int segment) {
      if (segment <= 0) return getZ();
      if (segment > 2) throw new IllegalArgumentException("Segment index must be 1 or 2");
      double staticX = 75.0;
      double staticZ = segment == 1 ? 50.0 : -50.0;
      if (getPlayDeadState() == PlayDead.PLAYING_DEAD) {
         staticX = 45.0;
         staticZ = 0.0;
      }
      float angle = (yBodyRot + (float) (180 * (segment - 1))) * 0.017453292F;
      float offset = (float) Mth.atan2(staticZ, staticX);
      return getZ() + Mth.cos(angle + offset) * Math.sqrt(staticX * staticX + staticZ * staticZ);
   }

   public Vec3 getHeadViewVector(int head) {
      // Use Minecraft's own rotation-to-view conversion. The previous hand-written
      // vector omitted the engine's yaw convention, so beam and terrain raycasts pointed
      // in the opposite horizontal direction from the rendered head.
      return calculateViewVector(getHeadXRot(head), getHeadYRot(head));
   }

   /** Where a beam ends: the full length, or the first block in the way. */
   public double getTractorBeamLength(int head, double maxLength) {
      Vec3 start = getHeadPos(head);
      Vec3 end = start.add(getHeadViewVector(head).scale(maxLength));
      HitResult hit = level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
      return hit.getType() == HitResult.Type.MISS ? maxLength : start.distanceTo(hit.getLocation());
   }

   private boolean insideBeam(Entity target, int head) {
      return TractorBeamHelper.isInsideTractorBeam(target.position(), this, 4.0D, head);
   }


   /**
    * Shared result for beam-assisted and close-range contact bites.
    * Only count a creature as consumed when damage is accepted and actually kills it.
    */
   private void performHeadBite(int head, LivingEntity target, int cooldown) {
      if (headBiteCooldown[head] > 0 || !target.isAlive()) return;

      headBiteCooldown[head] = cooldown;
      Vec3 headPos = getHeadPos(head);
      biteUntil[head] = tickCount + 10;
      level().playSound(null, headPos.x, headPos.y, headPos.z,
         WitherStormModSoundEvents.WITHER_STORM_BITE.get(),
         SoundSource.HOSTILE, 10.0F, 1.0F);

      if (target instanceof Player player) {
         float damage = (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
         boolean damaged = player.hurt(WitherStormModDamageTypes.witherStormAttack(this), damage);
         if (damaged && !player.isAlive()) {
            consumeEntity(player, 1);
         }
      } else {
         storePet(target);
         boolean damaged = target.hurt(WitherStormModDamageTypes.witherStormAttackMob(this), Float.MAX_VALUE);
         if (target.isAlive()) consumedPets.remove(target.getUUID());
         if (damaged && !target.isAlive()) {
            consumeEntity(target, 1);
            if (WitherStormModConfig.HEAL_FROM_CHOMP.get()) {
               heal(target.getMaxHealth() / 2.0F);
            }
         }
      }
   }

   /**
    * Phases 0-1 do not have an active tractor beam. They can still use a close-range
    * contact bite when a tracked creature approaches the head. This supplements, but
    * does not replace, the original ranged-attack cycle that remains unported.
    */


   private void tractorBeams() {
      if (getPhase() <= 3) {
         hunchTractorBeams();
         return;
      }
      Set<Integer> handledTargets = new HashSet<>();
      for (int head = 0; head < 3; head++) {
         LivingEntity target = getHeadTarget(head);
         if (!tractorBeamActive(head) || target == null || !target.isAlive()
               || handledTargets.contains(target.getId()) || !insideBeam(target, head)) {
            beamLocked[head] = false;
            continue;
         }

         Vec3 headPos = getHeadPos(head);
         boolean seen = level().clip(new ClipContext(
            headPos, target.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this
         )).getType() == HitResult.Type.MISS;
         if (!seen || (target instanceof Player blocker && blocker.isBlocking())) continue;

         handledTargets.add(target.getId());
         if (!beamLocked[head]) {
            beamLocked[head] = true;
            level().playSound(null, headPos.x, headPos.y, headPos.z,
               WitherStormModSoundEvents.WITHER_STORM_TRACTOR_BEAM_ACTIVATES.get(),
               SoundSource.HOSTILE, 10.0F, 1.0F);
         }

         double distance = target.position().distanceTo(headPos);
         double speed = WitherStormModConfig.TRACTOR_PULL_SPEED.get() * Mth.clamp(distance, 0.1, 1.0);
         Entity vehicle = target.getVehicle();
         boolean pullVehicle = vehicle != null && WitherStormModConfig.SHOULD_PICKUP_VEHICLES.get()
            && (!(vehicle instanceof LivingEntity vehicleLiving) || canAttack(vehicleLiving));
         Entity moved = pullVehicle ? vehicle : target;
         moved.setDeltaMovement(headPos.subtract(target.position()).normalize().scale(speed));
         moved.hurtMarked = true;
         target.hurtMarked = true;
         target.fallDistance = 0.0F;

         AABB mouthBox = getHeadBoundingBox(head).inflate(0.5, 1.0, 0.5);
         if (mouthBox.intersects(target.getBoundingBox())) {
            performHeadBite(head, target, 10);
         }
      }
      pullAllInGiantBeams(handledTargets);
   }

   private void pullAllInGiantBeams(Set<Integer> handled) {
      if (!WitherStormModConfig.CAN_PICKUP_MOB_CLUSTERS.get()) return;

      for (Entity entity : level().getEntities(this, getSearchBox(), candidate -> !candidate.isSpectator())) {
         if (isInIgnoredRegion(entity) || trackedEntities.contains(entity)) continue;
         for (int head = 0; head < 3; head++) {
            if (!tractorBeamActive(head) || tickCount < distractedUntil[head]
                  || handled.contains(entity.getId()) || !insideBeam(entity, head)) continue;

            if (entity instanceof LivingEntity living) {
               if (!isEligibleForBeamPickup(living) || getHeadTarget(head) == living
                     || isAlreadyTargetedByAnotherHead(head, living)) continue;
            } else if (!isTractorBeamPullable(entity)) {
               continue;
            }

            if (!canHeadSeeEntity(head, entity)) continue;
            double defaultSpeed = WitherStormModConfig.TRACTOR_PULL_SPEED.get();
            double speed = isTractorBeamPullable(entity) ? 0.4D
               : entity instanceof Player ? defaultSpeed
               : defaultSpeed - 0.05D + new java.util.Random(entity.getId()).nextDouble() * 0.1D;
            if (entity instanceof LivingEntity living) pullIn(head, living, speed);
            else pullBeamEntity(head, entity, speed);
            handled.add(entity.getId());
            if (isAbsorbableByStorm(entity) && entity.position().distanceTo(getHeadPos(head)) < 20.0D) {
               trackedEntities.trackEntityToConsume(entity);
            }
            break;
         }
      }
   }

   /** Phases 0-3 pulling, following the original: each head's target, then anything else in its beam. */
   private void hunchTractorBeams() {
      Set<Integer> pulled = new HashSet<>();
      for (int head = 0; head < 3; head++) {
         LivingEntity target = getHeadTarget(head);
         if (tractorBeamActive(head) && target != null && target.isAlive() && pulled.add(target.getId())) {
            // Original config default tractorPullSpeedModifier = 0.2.
            pullIn(head, target, WitherStormModConfig.TRACTOR_PULL_SPEED.get());
         }
      }
      for (int head = 0; head < 3; head++) {
         if (!tractorBeamActive(head)) continue;
         Vec3 headPos = getHeadPos(head);
         for (LivingEntity living : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(100.0))) {
            if (living == this || living instanceof WitherBoss || living instanceof WitherSickened
                  || !living.isAlive() || !canAttack(living) || isInIgnoredRegion(living) || pulled.contains(living.getId())
                  || hasEscaped(living) || living instanceof Player holder && holder.isBlocking()) continue;
            double distance = living.position().distanceTo(headPos);
            double offBeam = living.position().distanceTo(closestBeamPoint(head, living.position(), 0.0));
            if (offBeam > 4.0 * ((distance + 30.0) * 0.014)) continue;
            if (level().clip(new ClipContext(headPos, living.getEyePosition(), ClipContext.Block.COLLIDER,
                  ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) continue;
            pulled.add(living.getId());
            double defaultSpeed = WitherStormModConfig.TRACTOR_PULL_SPEED.get();
            double speed = living instanceof Player ? defaultSpeed
               : defaultSpeed - 0.05 + new java.util.Random(living.getId()).nextDouble() * 0.1;
            pullIn(head, living, speed);
         }
      }
   }

   Vec3 closestBeamPoint(int head, Vec3 target, double offset) {
      return TractorBeamHelper.calculateClosestPoint(target, this, head, offset);
   }

   private void pullIn(int head, LivingEntity target, double speed) {
      Vec3 headPos = getHeadPos(head);
      Vec3 goal = target instanceof Player || target.position().distanceTo(headPos) < 25.0
         ? headPos : closestBeamPoint(head, target.position(), -5.0);
      double scaled = speed * Mth.clamp(target.position().distanceTo(goal), 0.1, 1.0);
      Entity vehicle = target.getVehicle();
      boolean pullVehicle = vehicle != null && WitherStormModConfig.SHOULD_PICKUP_VEHICLES.get()
         && (!(vehicle instanceof LivingEntity vehicleLiving) || canAttack(vehicleLiving));
      Entity moved = pullVehicle ? vehicle : target;
      moved.setDeltaMovement(goal.subtract(target.position()).normalize().scale(scaled));
      moved.hurtMarked = true;
      target.fallDistance = 0.0F;

      AABB mouth = new AABB(headPos.x - 2.0, headPos.y - 4.0, headPos.z - 2.0,
         headPos.x + 2.0, headPos.y + 2.0, headPos.z + 2.0);
      if (mouth.intersects(target.getBoundingBox())) {
         performHeadBite(head, target, 10);
      }
   }

   @Override public float getMouthAnimation(int head, float pt) { return Mth.lerp(pt, mouthO[head], entityData.get(headMouthAccessor(head))); }
   @Override public float getBrokenJawAnimation(int head, float pt) { return 0.0F; }
   @Override public float getTentacleAnimation(float pt) { return tickCount + pt; }
   @Override public float getHeadYRot(int head) { return head == 0 ? yHeadRot : entityData.get(headYawAccessor(head)); }
   @Override public float getHeadYRotO(int head) { return head == 0 ? yHeadRotO : headYRotO[head]; }
   @Override public float getHeadXRot(int head) { return entityData.get(headPitchAccessor(head)); }
   @Override public float getHeadXRotO(int head) { return headXRotO[head]; }
   @Override public boolean areOtherHeadsDisabled() { return getPhase() == 6 && getConsumedEntities() < getSubRequirement(6); }

   public static int getSubPhaseRequirement(int phase) {
      int amount = getConsumptionAmountForPhase(phase - 1);
      return amount + (getConsumptionAmountForPhase(phase) - amount) / 2;
   }
   @Override public boolean isDeadOrPlayingDead() { return isDeadOrDying() || playDeadDisablesAi(); }

   /** Phase 4-7 DefaultClusterSource; Hunchback/Nature/Small are handled separately. */
   private void convertNearbyFallingBlocks(net.minecraft.server.level.ServerLevel serverLevel) {
      for (FallingBlockEntity fallingBlock : serverLevel.getEntitiesOfClass(
            FallingBlockEntity.class, getSearchBox())) {
         BlockPos pos = fallingBlock.blockPosition();
         if (!serverLevel.isPositionEntityTicking(pos) || !canSeeOrIsNotInASmallArea(fallingBlock)) {
            continue;
         }

         BlockClusterEntity cluster = WitherStormModEntityTypes.BLOCK_CLUSTER.get().create(level());
         if (cluster == null) {
            continue;
         }
         HashMap<BlockPos, BlockState> states = new HashMap<>();
         states.put(BlockPos.ZERO, fallingBlock.getBlockState());
         cluster.populate(states);
         cluster.setPos(fallingBlock.position());
         cluster.setRotationDelta(
            random.nextInt(20) * 0.05F,
            random.nextInt(20) * 0.05F
         );
         cluster.setNoGravity(true);
         cluster.setPhysics(false);
         cluster.setCreatedFromFallingBlock(true);
         fallingBlock.discard();
         level().addFreshEntity(cluster);
         trackedEntities.trackEntityToConsume(cluster);
      }
   }

   /** Original visibility rule used for falling-block conversion. */
   public boolean canSeeOrIsNotInASmallArea(Entity target) {
      int lowestSurface = Integer.MAX_VALUE;
      for (int x = -5; x < 5; x++) {
         for (int z = -5; z < 5; z++) {
            int height = level().getHeight(
               Heightmap.Types.WORLD_SURFACE,
               target.getBlockX() + x,
               target.getBlockZ() + z
            );
            lowestSurface = Math.min(lowestSurface, height);
         }
      }
      if (target.getY() >= lowestSurface - 10.0D) {
         return true;
      }

      Vec3 start = getEyePosition();
      Vec3 delta = target.getEyePosition().subtract(start);
      double distance = delta.length();
      if (distance > 300.0D) {
         delta = delta.scale(300.0D / distance);
      }
      Vec3 end = start.add(delta);
      return level().clip(new ClipContext(
         start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this
      )).getType() == HitResult.Type.MISS;
   }

   /** A source block must have at least one open face, as in the original WorldUtil check. */
   private boolean isExposedClusterBlock(BlockPos pos) {
      return HunchClusterSources.isExposed(level(), pos);
   }

   /**
    * The original heads extract a cluster at the first block hit by their tractor beam.
    * Keep each pickup tied to its source head so terrain is removed from the actual beam
    * path instead of appearing as an unrelated clump at a random ground position.
    */
   private void createClusterFromLook(int head) {
      Vec3 origin = getHeadPos(head);
      Vec3 end = origin.add(getHeadViewVector(head).scale(200.0));
      BlockHitResult hit = level().clip(new ClipContext(
         origin, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this
      ));
      if (hit.getType() != HitResult.Type.BLOCK) return;

      BlockPos hitPos = hit.getBlockPos();
      if (!level().isLoaded(hitPos)) return;
      double spread = getPhase() <= 3 ? 1.0 : 2.25;
      for (int attempt = 0; attempt < 512; attempt++) {
         int dx = (int) Math.round(random.nextGaussian() * spread);
         int dy = (int) Math.round(random.nextGaussian() * spread);
         int dz = (int) Math.round(random.nextGaussian() * spread);
         BlockPos candidate = hitPos.offset(dx, dy, dz);
         if (!level().isLoaded(candidate) || !isExposedClusterBlock(candidate)) continue;

         BlockState state = level().getBlockState(candidate);
         if (state.isAir() || !state.getFluidState().isEmpty()
               || state.hasBlockEntity() || state.getDestroySpeed(level(), candidate) < 0.0F) {
            continue;
         }

         float radius = getPhase() <= 3 ? 1.5F : 1.0F;
         if (getPhase() == 4) radius = (float) Mth.clamp(1.0 + 0.125 * random.nextGaussian(), 1.0, 1.5);
         else if (getPhase() == 5) radius = (float) Mth.clamp(1.0 + 0.5 * random.nextGaussian(), 1.0, 3.0);
         else if (getPhase() == 6) radius = (float) Mth.clamp(1.0 + 0.75 * random.nextGaussian(), 1.0, 4.5);
         else if (getPhase() >= 7) radius = (float) Mth.clamp(1.5 + 1.25 * random.nextGaussian(), 1.0, 8.0);

         // Original: blocks beside a Withered Symbiont are left alone.
         if (!level().getEntitiesOfClass(WitheredSymbiontEntity.class, new AABB(candidate).inflate(15.0),
               LivingEntity::isAlive).isEmpty()) continue;
         BlockClusterEntity cluster = WitherStormModEntityTypes.BLOCK_CLUSTER.get().create(level());
         if (cluster == null) return;
         cluster.populateWithRadius(candidate, radius);
         if (cluster.getBlockCount() == 0) continue;
         cluster.setStormOwner(getUUID());
         cluster.setCreatedFromTractorBeam(true);
         cluster.setHeadCreatedFrom(head);
         cluster.setTractorBeamDistanceThreshold(random.nextDouble() * 5.0D);
         cluster.setNoGravity(true);
         cluster.setPhysics(false);
         cluster.setTime(50);
         cluster.setRotationDelta(
            (random.nextInt(120) - 60) * 0.05F / (radius * 3.0F),
            (random.nextInt(120) - 60) * 0.05F / (radius * 3.0F));
         // The beam creates the cluster at its far end; begin moving it back along that beam.
         Vec3 pull = origin.subtract(cluster.position());
         if (pull.lengthSqr() > 1.0E-4) cluster.setDeltaMovement(pull.normalize().scale(0.35));
         if (level().addFreshEntity(cluster)) trackedEntities.trackEntityToConsume(cluster);
         else cluster.restoreToOrigin();
         return;
      }
   }

   private void acquireNearbyAbsorbables() {
      if (!(level() instanceof net.minecraft.server.level.ServerLevel serverLevel)
            || !serverLevel.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;

      double radius = absorptionRadius();
      double extraSearchRadius = getPhase() >= 6 ? 150.0D : 50.0D;
      AABB pickupArea = getBoundingBox().inflate(radius + extraSearchRadius);
      List<AABB> playerBounds = serverLevel.getEntitiesOfClass(ServerPlayer.class, pickupArea)
         .stream().map(Entity::getBoundingBox).toList();

      for (Entity entity : serverLevel.getEntities(this, pickupArea,
            candidate -> candidate instanceof ItemEntity || candidate instanceof net.minecraft.world.entity.monster.Slime)) {
         if (trackedEntities.contains(entity) || random.nextFloat() < 0.9F) continue;

         if (entity instanceof ItemEntity item) {
            ItemStack stack = item.getItem();
            if (getPhase() > 3 && stack.is(WitherStormModItemTags.JUNK)
                  && WitherStormModConfig.REMOVE_NEARBY_JUNK.get()) {
               boolean playerTouching = playerBounds.stream()
                  .anyMatch(bounds -> bounds.intersects(item.getBoundingBox()));
               if (!playerTouching) item.discard();
               continue;
            }

            double distance = entity.distanceTo(this);
            if (distance > radius) continue;
            if (stack.is(WitherStormModItemTags.UNAPPETIZING)
                  && distance >= (getPhase() <= 3 ? 2.0D : 35.0D)) continue;
            if (stack.is(WitherStormModItems.COMMAND_BLOCK_BOOK.get())
                  || stack.is(WitherStormModItemTags.COMMAND_BLOCK_TOOLS)
                  || stack.is(WitherStormModItems.WITHERED_NETHER_STAR.get())) continue;
            if (!canTrackEntity(entity)) continue;
            trackedEntities.trackEntityToConsume(entity);
            entity.setNoGravity(true);
         } else if (entity instanceof net.minecraft.world.entity.monster.Slime) {
            if (entity.distanceTo(this) > radius || !canTrackEntity(entity)) continue;
            trackedEntities.trackEntityToConsume(entity);
            entity.setNoGravity(true);
         }
      }
   }

   /** Mirrors the original visibility and cross-segment duplicate-tracking gate. */
   private boolean canTrackEntity(Entity entity) {
      if (entity.isRemoved() || !canSeeOrIsNotInASmallArea(entity)) return false;
      if (level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
         for (java.util.UUID segmentId : segmentIds) {
            if (segmentId != null && serverLevel.getEntity(segmentId) instanceof WitherStormSegmentEntity segment
                  && segment != this && ((WitherStormEntity)segment).trackedEntities.contains(entity)) return false;
         }
      }
      if (this instanceof WitherStormSegmentEntity segment && segment.getParent() != null
            && ((WitherStormEntity)segment.getParent()).trackedEntities.contains(entity)) return false;
      return true;
   }

   private boolean isAbsorbableByStorm(Entity entity) {
      return !(entity instanceof Player) && !(entity instanceof net.minecraft.world.entity.item.PrimedTnt);
   }

   private boolean isTractorBeamPullable(Entity entity) {
      return entity instanceof net.minecraft.world.entity.vehicle.Boat
         || entity instanceof net.minecraft.world.entity.vehicle.AbstractMinecart;
   }

   /** Original DESTROYER_LIVING_ENTITY_SELECTOR exclusions for multi-target beam pickup. */
   private boolean isEligibleForBeamPickup(LivingEntity living) {
      return living.isAlive()
         && isPullTarget(living)
         && canAttack(living)
         && !(living instanceof WitherBoss)
         && !(living instanceof net.minecraft.world.entity.FlyingMob)
         && !(living instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon)
         && !(living instanceof WitherSickened)
         && !(living instanceof CommandBlockEntity)
         && !(living instanceof WitheredSymbiontEntity)
         && !(living instanceof WitherStormHeadEntity)
         && !(living instanceof TentacleEntity)
         && !(living instanceof net.minecraft.world.entity.ambient.AmbientCreature)
         && !(living instanceof net.minecraft.world.entity.decoration.ArmorStand)
         && !living.getType().is(WitherStormModEntityTags.WITHER_STORM_TARGETING_BLACKLIST);
   }

   private void pullBeamEntity(int head, Entity target, double speed) {
      Vec3 headPos = getHeadPos(head);
      Vec3 goal = target.position().distanceTo(headPos) < 25.0D
         ? headPos : closestBeamPoint(head, target.position(), -5.0D);
      double scaledSpeed = speed * Mth.clamp(target.position().distanceTo(goal), 0.1D, 1.0D);
      Vec3 velocity = goal.subtract(target.position()).normalize().scale(scaledSpeed);
      target.setDeltaMovement(velocity);
      target.hurtMarked = true;
   }

   private <T extends Entity> WitherStormPullBehavior<T> getPullBehavior(EntityType<?> type) {
      WitherStormWorldInteractions interactions = WitherStormWorldInteractions.getInstance();
      return interactions.hasPullBehavior(type) ? interactions.getPullBehavior(type) : null;
   }

   private void sendEntityMotionToClients(Entity entity) {
      if (level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
         ClientboundSetEntityMotionPacket packet = new ClientboundSetEntityMotionPacket(entity);
         for (ServerPlayer player : serverLevel.players()) {
            player.connection.send(packet);
         }
      }
   }

   private void doEntityPulling(Entity entity, Vec3 absorptionPoint, AABB absorptionBox) {
      WitherStormPullBehavior<Entity> behavior = getPullBehavior(entity.getType());
      if (behavior != null && !behavior.canPullIn(entity, this)) return;

      Vec3 delta = absorptionPoint.subtract(entity.position());
      double distance = delta.length();
      double speed = behavior != null ? behavior.getSpeed(entity, this, absorptionPoint) : 0.5D;
      Vec3 defaultVelocity = distance > 1.0E-7D ? delta.scale(speed / distance) : Vec3.ZERO;
      if (distance >= 320.0D || !isEntityTicking(entity.blockPosition())) {
         entity.setPos(absorptionPoint.x, absorptionPoint.y, absorptionPoint.z);
      }

      Vec3 velocity = behavior != null
         ? behavior.pullEntity(entity, this, absorptionPoint, defaultVelocity, speed)
         : defaultVelocity;
      entity.setDeltaMovement(velocity);
      entity.hurtMarked = true;

      // Item entities always receive an explicit velocity update in the reference;
      // registered behaviors can request the same for other entity types.
      if (entity instanceof ItemEntity || behavior != null && behavior.doClientsideVelocityUpdates(entity, this)) {
         sendEntityMotionToClients(entity);
      }

      if (absorptionBox.contains(entity.position())) consumeTrackedEntity(entity);
   }

   private void consumeTrackedEntity(Entity entity) {
      trackedEntities.stopTrackingEntity(entity);
      if (entity instanceof ItemEntity item) {
         consumeEntity(item, item.getItem().getCount());
         item.discard();
      } else if (entity instanceof LivingEntity living) {
         storePet(living);
         consumeEntity(living, 1);
         living.hurt(WitherStormModDamageTypes.witherStormAttackMob(this), Float.MAX_VALUE);
      } else {
         consumeEntity(entity, 1);
         entity.discard();
      }
   }

   private int getBeamClusterPickupInterval() {
      return switch (getPhase()) {
         case 0, 1, 2 -> 24;
         case 3 -> 15;
         case 4 -> 5 + random.nextInt(20);
         case 5 -> 5 + random.nextInt(15);
         default -> random.nextInt(15);
      };
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (level().isClientSide || !isAlive()) return;
      if (level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
         trackedEntities.tick(serverLevel);
      }
      // The original PlayDeadManager keeps ticking during the invulnerability countdown.
      // Segment creation/maintenance must also continue while play-dead suppresses normal AI.
      if (playDeadManager.tick()) {
         if (isSegment()) followParent();
         else maintainSegments();
         return;
      }
      if (getInvulnerableTicks() > 0) return;
      tickBowelsHole();
      if (!isSegment()) {
         symbiontSummoning.tick();
         maintainSegments();
      }

      if (isSegment()) {
         followParent();
      } else {
         applyStormFlightMovement();
      }
      // Match the source registration order: Default, Hunchback, Small, Nature.
      for (BlockClusterSource source : WitherStormWorldInteractions.getInstance().getClusterSources()) {
         source.tick(this);
      }
      if (WitherStormModConfig.CONVERT_FALLING_BLOCKS.get()
            && level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
         convertNearbyFallingBlocks(serverLevel);
      }
      acquireNearbyAbsorbables();

      // Rough chunk loading: the Storm keeps its own area ticking so it does not freeze when players leave.
      if (level() instanceof net.minecraft.server.level.ServerLevel server && tickCount % 20 == 1) {
         server.getChunkSource().addRegionTicket(CHUNK_TICKET, chunkPosition(), 3, getUUID());
      }
      tickFormidibombInterest();
      checkHeadProjectiles();
      tickBlockDistractions();
      tractorBeams();
      headAttacks();

      // Include targets acquired by the tractor-beam scan in this tick's pull pass.
      List<Entity> nearby = new ArrayList<>(trackedEntities.getCurrentTrackedEntities());
      Vec3 center = absorptionCenter();
      AABB absorptionBox = getBoundingBox();
      if (getPhase() > 3) absorptionBox = absorptionBox.deflate(getUnmodifiedWidth() / 1.5D);
      for (Entity entity : nearby) {
         if (entity.isRemoved()) {
            trackedEntities.stopTrackingEntity(entity);
            continue;
         }
         if (entity instanceof BlockClusterEntity cluster) {
            WitherStormPullBehavior<BlockClusterEntity> behavior = getPullBehavior(cluster.getType());
            if (behavior != null && !behavior.canPullIn(cluster, this)) continue;
            cluster.setNoGravity(true);
            cluster.setPhysics(false);

            Vec3 delta = center.subtract(cluster.position());
            double distance = delta.length();
            double speed = behavior != null ? behavior.getSpeed(cluster, this, center) : 0.5D;
            Vec3 defaultVelocity = distance > 1.0E-7D ? delta.scale(speed / distance) : Vec3.ZERO;
            if (distance >= 320.0D || !isEntityTicking(cluster.blockPosition())) {
               cluster.setPos(center.x, center.y, center.z);
            }
            Vec3 velocity = behavior != null
               ? behavior.pullEntity(cluster, this, center, defaultVelocity, speed)
               : defaultVelocity;
            cluster.setDeltaMovement(velocity);
            cluster.hurtMarked = true;
            if (behavior != null && behavior.doClientsideVelocityUpdates(cluster, this)) {
               sendEntityMotionToClients(cluster);
            }

            if (absorptionBox.contains(cluster.position())) {
               trackedEntities.stopTrackingEntity(cluster);
               if (cluster.countsAsConsumption()) consumeEntity(cluster, cluster.getBlockCount());
               cluster.consumeByStorm();
               continue;
            }

            if (isEntityTicking(cluster.blockPosition())
                  && !cluster.isShaking()
                  && cluster.shouldCrumble()
                  && tickCount % 20 == 0
                  && random.nextInt(3) == 0) {
               BlockClusterEntity split = cluster.splitAt(Direction.Axis.values()[random.nextInt(3)]);
               if (split != null) {
                  split.setStormOwner(getUUID());
                  if (level().addFreshEntity(split)) {
                     trackedEntities.trackEntityToConsume(split);
                  } else {
                     split.restoreToOrigin();
                  }
               }
            }
         } else {
            doEntityPulling(entity, center, absorptionBox);
         }
      }

      // Original rule: strictly above the threshold; phases 5 and 7 never advance by consumption.
      if (!isSegment() && getPhase() != 5 && getConsumedEntities() > scaledRequirement(getPhase())) {
         evolve();
      }
   }

   /**
    * Reimplementation of the original flight controller. Nearby hunchback targets have
    * priority before phase 4; otherwise the Storm travels toward its independent global
    * target. Vertical motion is based on the highest nearby surface, not a fixed world Y.
    */
   private void applyStormFlightMovement() {
      if (!isAlive() || isDeadOrPlayingDead() || getInvulnerableTicks() > 0) return;

      boolean giant = getPhase() > 3;
      Vec3 velocity = getDeltaMovement().multiply(1.0, 0.6, 1.0);
      double ascendSpeed = 0.02D;

      if (giant) {
         if (!WitherStormModConfig.DYNAMIC_FLYING_HEIGHT.get()) {
            currentFlyingHeight = WitherStormModConfig.FLYING_HEIGHT.get();
            // The original uses a gentler ascent for a fixed high-phase altitude.
            ascendSpeed = 0.005D;
         } else {
            int timeDiff = tickCount - lastFlyingSwitchTime;
            if (timeDiff >= WitherStormModConfig.DYNAMIC_FLYING_HEIGHT_TIME.get() * 20) {
               lastFlyingSwitchTime = tickCount;
               currentFlyingHeight = 40 + random.nextInt(41);
            }
         }
      }

      if (tickCount >= nextFlightHeightCheck || Double.isNaN(cachedFlightHeight)) {
         double yToStart = Math.min(level().getMaxBuildHeight() - 1.0, getBoundingBox().maxY);
         int radius = Math.max(1, (int) (getBbWidth() * 1.5F));
         Heightmap.Types heightmap = giant
            ? Heightmap.Types.MOTION_BLOCKING_NO_LEAVES
            : Heightmap.Types.WORLD_SURFACE;
         double highest = Double.NEGATIVE_INFINITY;

         for (int x = -radius; x < radius; x++) {
            for (int z = -radius; z < radius; z++) {
               int sampleX = x + getBlockX();
               int sampleZ = z + getBlockZ();
               BlockPos samplePos = new BlockPos(sampleX, getBlockY(), sampleZ);
               if (!level().isLoaded(samplePos)) continue;

               int surface;
               if (giant) {
                  surface = level().getHeight(heightmap, sampleX, sampleZ);
               } else {
                  // Original hunchback rule: scan down from the Storm, so roofs above are ignored.
                  BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(sampleX, (int) Math.floor(yToStart), sampleZ);
                  while (cursor.getY() > level().getMinBuildHeight() && level().getBlockState(cursor).isAir()) {
                     cursor.move(0, -1, 0);
                  }
                  surface = cursor.getY();
               }
               surface = (int) Math.min(surface, yToStart);
               highest = Math.max(highest, surface);
            }
         }

         if (Double.isInfinite(highest)) highest = getBlockY();
         cachedFlightHeight = highest + currentFlyingHeight;
         nextFlightHeightCheck = tickCount + 20;
      }

      double desiredY = cachedFlightHeight;
      if (getY() < desiredY || (!isPowered() && getY() < desiredY + 5.0)) {
         velocity = new Vec3(velocity.x, (desiredY - getY()) * ascendSpeed, velocity.z);
      }

      LivingEntity mainTarget = getHeadTarget(0);
      if (!giant) {
         // Original: chase the main target beyond 20 blocks, otherwise drift to the distant target.
         if (mainTarget != null) {
            Vec3 toTarget = new Vec3(mainTarget.getX() - getX(), 0.0, mainTarget.getZ() - getZ());
            if (toTarget.horizontalDistance() > 20.0) {
               Vec3 direction = toTarget.normalize();
               velocity = velocity.add(direction.x * 0.3 - velocity.x * 0.6, 0.0, direction.z * 0.3 - velocity.z * 0.6);
            }
         } else {
            Vec3 distant = isNearbyTickingFormidibomb() ? null : ultimateTargetManager.getTravelPos();
            if (distant != null) {
               Vec3 toTarget = new Vec3(distant.x - getX(), 0.0, distant.z - getZ());
               if (toTarget.lengthSqr() > 12000.0) {
                  Vec3 direction = toTarget.normalize();
                  // 0.02 is the original normalFlyingSpeed config default.
                  velocity = velocity.add(direction.x * 0.02 - velocity.x * 0.6, 0.0, direction.z * 0.02 - velocity.z * 0.6);
               }
            }
         }
      } else {
         Vec3 ultimateTarget = ultimateTargetManager.getTravelPos();
         if (ultimateTarget != null) {
            Vec3 toTarget = new Vec3(ultimateTarget.x - getX(), 0.0, ultimateTarget.z - getZ());
            double targetDistance = position().distanceTo(ultimateTarget);
            // Original chasingFlyingSpeed 0.4 while chasing a target that settled down.
            double speed = ultimateTargetManager.isTargetStationary() ? Math.min(getDefaultChasingSpeed(), targetDistance * 0.001)
               : targetDistance > 205.0 ? getDefaultNormalSpeed() + 0.03D : getDefaultNormalSpeed();
            // The original posts this event whenever a travel target exists, even inside the stopping radius.
            WitherStormModifyFlyingSpeedEvent speedEvent = new WitherStormModifyFlyingSpeedEvent(this, speed);
            NeoForge.EVENT_BUS.post(speedEvent);
            speed = speedEvent.getOriginalSpeed();

            if (toTarget.lengthSqr() > 6000.0) {
               Vec3 direction = toTarget.normalize();
               velocity = velocity.add(
                  direction.x * speed - velocity.x * 0.6,
                  0.0,
                  direction.z * speed - velocity.z * 0.6
               );
            }
         }
      }

      if (velocity.horizontalDistanceSqr() > 0.05) {
         float yaw = (float) (Mth.atan2(velocity.z, velocity.x) * (180.0 / Math.PI)) - 90.0F;
         setYRot(yaw);
         setYBodyRot(yaw);
      } else if (giant) {
         // Original body controller: turn toward the ultimate target at the rotationSpeed setting.
         Vec3 face = isNearbyTickingFormidibomb() ? formidibomb.position() : ultimateTargetManager.getTravelPos();
         if (face != null) {
            float wanted = (float) (Mth.atan2(face.z - getZ(), face.x - getX()) * (180.0 / Math.PI)) - 90.0F;
            float yaw = Mth.approachDegrees(getYRot(), wanted,
               isNearbyTickingFormidibomb() ? 0.1F
                  : nonamecrackers2.witherstormmod.common.config.WitherStormModConfig.ROTATION_SPEED.get().floatValue());
            setYRot(yaw);
            setYBodyRot(yaw);
         }
      }
      setDeltaMovement(velocity);
   }

   /**
    * Posts the public cancellable consumption event. Cancellation prevents only the
    * consumed-count update; the absorption or removal operation still completes.
    */
   public void consumeEntity(@javax.annotation.Nullable Entity entity, int amount) {
      WitherStormConsumeEvent event = new WitherStormConsumeEvent(this, entity, amount);
      if (!NeoForge.EVENT_BUS.post(event).isCanceled()) {
         addConsumed(event.getConsumedAmount());
      }
   }

   public void makeConsumptionLocked(boolean locked) {
      isLocked = locked;
   }

   public boolean isConsumptionLocked() {
      return isLocked;
   }

   private void addConsumed(int amount) {
      if (!isConsumptionLocked()) {
         entityData.set(CONSUMED, getConsumedEntities() + amount);
      }
   }

   /** Testing aid: a creative player with the Command Block Book can push the storm one phase forward. */
   @Override
   public void remove(Entity.RemovalReason reason) {
      // Match the original onRemovedFromWorld lifecycle. A chunk unload preserves the
      // saved tracker; an actual removal destroys tracked clusters, then releases the
      // remaining tracked entities so they regain gravity.
      if (!level().isClientSide && reason != Entity.RemovalReason.UNLOADED_TO_CHUNK) {
         playDeadManager.removePodium();
         trackedEntities.destroyAllClusters();
         trackedEntities.clearAndMakeAllFall();
      }
      if (reason == Entity.RemovalReason.KILLED || reason == Entity.RemovalReason.DISCARDED) discardSegments();
      super.remove(reason);
   }

   @Override
   protected InteractionResult mobInteract(Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (stack.is(WitherStormModItems.COMMAND_BLOCK_BOOK.get()) && player.getAbilities().instabuild) {
         if (!level().isClientSide && evolve()) {
            player.displayClientMessage(Component.literal("Wither Storm phase " + getPhase()), true);
         }
         return InteractionResult.sidedSuccess(level().isClientSide);
      }
      return super.mobInteract(player, hand);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      playDeadManager.save(tag);
      tag.putFloat("BodyPitch",getXBodyRot());
      tag.putInt("DebrisMaskA", entityData.get(DEBRIS_MASK_A));
      tag.putInt("DebrisMaskB", entityData.get(DEBRIS_MASK_B));
      tag.putInt("DebrisMaskC", entityData.get(DEBRIS_MASK_C));
      tag.putInt("DebrisMaskD", entityData.get(DEBRIS_MASK_D));
      net.minecraft.nbt.ListTag pets = new net.minecraft.nbt.ListTag();
      pets.addAll(consumedPets.values());
      tag.put("ConsumedPets", pets);
      for (int i = 0; i < 2; i++) if (segmentIds[i] != null) tag.putUUID("Segment" + i, segmentIds[i]);
      tag.putInt("SymbiontCooldown", symbiontSummoning.getSummoningDelay());
      tag.putBoolean("Resummoned", isResummoned());
      tag.putBoolean("ShouldShowHole", entityData.get(SHOULD_SHOW_HOLE));
      super.addAdditionalSaveData(tag);
      tag.putInt("Phase", getPhase());
      tag.putInt("ConsumedEntities", getConsumedEntities());
      tag.putBoolean("IsConsumptionLocked", isLocked);
      ultimateTargetManager.save(tag);
      tag.put("TrackedEntities", trackedEntities.save());
      for (int head = 0; head < 3; head++) {
         tag.putInt("HeadInjury" + head, entityData.get(headInjuryAccessor(head)));
         tag.putInt("HeadHits" + head, headHits[head]);
         tag.putInt("HeadRequiredHits" + head, requiredHeadHits[head]);
         tag.putInt("HeadInjuryCooldown" + head, headInjuryCooldown[head]);
         tag.putFloat("HeadYaw" + head, entityData.get(headYawAccessor(head)));
         tag.putFloat("HeadPitch" + head, entityData.get(headPitchAccessor(head)));
         tag.putFloat("HeadMouth" + head, entityData.get(headMouthAccessor(head)));
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      consumedPets.clear();
      for (var entry : tag.getList("ConsumedPets", net.minecraft.nbt.Tag.TAG_COMPOUND)) {
         CompoundTag pet = (CompoundTag) entry;
         if (pet.hasUUID("UUID")) consumedPets.put(pet.getUUID("UUID"), pet);
      }
      for (int i = 0; i < 2; i++) segmentIds[i] = tag.hasUUID("Segment" + i) ? tag.getUUID("Segment" + i) : null;
      symbiontSummoning.setSummoningDelay(tag.getInt("SymbiontCooldown"));
      entityData.set(RESUMMONED, tag.getBoolean("Resummoned"));
      entityData.set(SHOULD_SHOW_HOLE, tag.getBoolean("ShouldShowHole"));
      isLocked = tag.getBoolean("IsConsumptionLocked");
      // Set the phase-dependent maximum before vanilla reads the saved health value.
      if (tag.contains("Phase")) {
         int savedPhase = Mth.clamp(tag.getInt("Phase"), 0, MAX_PHASE);
         entityData.set(PHASE, savedPhase);
         AttributeInstance maxHealth = getAttribute(Attributes.MAX_HEALTH);
         if (maxHealth != null) {
            maxHealth.setBaseValue(savedPhase >= 4 ? 1024.0 : 400.0);
         }
      }
      super.readAdditionalSaveData(tag);
      playDeadManager.load(tag);
      entityData.set(DEBRIS_MASK_A, tag.contains("DebrisMaskA") ? tag.getInt("DebrisMaskA") : -1);
      entityData.set(DEBRIS_MASK_B, tag.contains("DebrisMaskB") ? tag.getInt("DebrisMaskB") : -1);
      entityData.set(DEBRIS_MASK_C, tag.contains("DebrisMaskC") ? tag.getInt("DebrisMaskC") : -1);
      entityData.set(DEBRIS_MASK_D, tag.contains("DebrisMaskD") ? tag.getInt("DebrisMaskD") : 15);
      if(tag.contains("BodyPitch")) entityData.set(BODY_PITCH,Mth.clamp(tag.getFloat("BodyPitch"),0.0F,90.0F));
      ultimateTargetManager.read(tag);
      if (tag.contains("TrackedEntities")) {
         trackedEntities.read(tag.getCompound("TrackedEntities"));
      }
      if (tag.contains("ConsumedEntities")) {
         entityData.set(CONSUMED, Math.max(0, tag.getInt("ConsumedEntities")));
      }
      for (int head = 0; head < 3; head++) {
         entityData.set(headInjuryAccessor(head), Math.max(0, tag.getInt("HeadInjury" + head)));
         headHits[head] = Mth.clamp(tag.getInt("HeadHits" + head), 0, 5);
         requiredHeadHits[head] = Mth.clamp(tag.getInt("HeadRequiredHits" + head),
            getPhase() >= 4 ? 3 : 1, getPhase() >= 4 ? 5 : 2);
         headInjuryCooldown[head] = Math.max(0, tag.getInt("HeadInjuryCooldown" + head));
         entityData.set(headYawAccessor(head), tag.getFloat("HeadYaw" + head));
         entityData.set(headPitchAccessor(head), tag.getFloat("HeadPitch" + head));
         entityData.set(headMouthAccessor(head), tag.getFloat("HeadMouth" + head));
      }
      stormBossEvent.setName(getDisplayName());
      refreshDimensions();
      updateHeadParts();
   }
}
