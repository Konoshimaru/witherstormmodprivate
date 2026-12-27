package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/**
 * Server-authoritative global target used for long-distance travel.
 *
 * This is intentionally separate from the three head targets: head targets are
 * short-range combat choices, while this target determines where the Storm
 * travels when it is not actively pursuing a nearby head target.
 */
public final class WitherStormUltimateTargetManager {
   private final WitherStormEntity storm;
   @Nullable
   private LivingEntity target;
   @Nullable
   private UUID targetUuid;
   @Nullable
   private UUID targetOverride;
   @Nullable
   private BlockPos blockTargetOverride;
   @Nullable
   private BlockPos alternativeTarget;
   @Nullable
   private UUID ignoredTarget;
   private int ignoringTargetFor;
   private int cannotReachTargetFor;
   private int timeTillIgnoreTarget = 1500;
   // Original defaults: 8 chunk radius, 30 minutes to start chasing, 25 minute distraction.
   private static final int STATIONARY_CHUNKS = 8;
   private static final int STATIONARY_TICKS = 30 * 1200;
   private static final int DISTRACTION_TICKS = 25 * 1200;
   @Nullable
   private BlockPos stationaryCenter;
   private int stationaryTicks;
   private int distractedTicks;

   public boolean isTargetStationary() {
      return this.stationaryTicks >= STATIONARY_TICKS;
   }

   public boolean isDistracted() {
      return this.distractedTicks > 0;
   }

   public void makeDistracted() {
      this.distractedTicks = DISTRACTION_TICKS;
      this.stationaryTicks = 0;
      double angle = this.storm.getRandom().nextDouble() * Math.PI * 2.0;
      double reach = 300.0 + this.storm.getRandom().nextInt(500);
      this.alternativeTarget = this.storm.blockPosition().offset((int) (Math.cos(angle) * reach), 0, (int) (Math.sin(angle) * reach));
      this.setUltimateTarget(null);
   }

   /** A target that stays in one area gets chased; if it then leaves, the Storm may lose interest. */
   private void trackStationary(LivingEntity target) {
      if (this.stationaryCenter != null
            && Math.abs((target.getBlockX() >> 4) - (this.stationaryCenter.getX() >> 4)) <= STATIONARY_CHUNKS
            && Math.abs((target.getBlockZ() >> 4) - (this.stationaryCenter.getZ() >> 4)) <= STATIONARY_CHUNKS) {
         if (this.stationaryTicks < STATIONARY_TICKS) this.stationaryTicks++;
         return;
      }
      boolean wasChasing = this.isTargetStationary();
      this.stationaryCenter = target.blockPosition();
      this.stationaryTicks = 0;
      if (wasChasing && this.storm.getPhase() > 3 && this.storm.getRandom().nextInt(30) != 1) {
         this.makeDistracted();
      }
   }

   public WitherStormUltimateTargetManager(WitherStormEntity storm) {
      this.storm = storm;
   }

   public void tick() {
      if (!(this.storm.level() instanceof ServerLevel level) || this.storm.isNoAi()
            || !this.storm.isAlive() || this.storm.isDeadOrDying()) {
         return;
      }

      if (this.ignoringTargetFor > 0) {
         this.ignoringTargetFor--;
         if (this.ignoringTargetFor == 0) {
            this.ignoredTarget = null;
         }
      }

      if (this.distractedTicks > 0) {
         this.distractedTicks--;
         this.setUltimateTarget(null);
         return;
      }

      LivingEntity selected = this.resolveOverride(level);
      boolean automaticPlayerTarget = false;
      if (selected == null) {
         selected = this.findStrongerStorm(level);
      }
      if (selected == null) {
         List<ServerPlayer> players = level.players();
         selected = players.stream()
            .filter(player -> player.isAlive()
               && !player.isSpectator()
               && (this.ignoredTarget == null || !this.ignoredTarget.equals(player.getUUID())))
            .min(Comparator.comparingDouble((ServerPlayer player) -> this.storm.distanceToSqr(player)))
            .orElse(null);
         automaticPlayerTarget = selected != null;
      }

      UUID selectedUuid = selected == null ? null : selected.getUUID();
      boolean targetChanged = this.targetUuid == null
         ? selectedUuid != null
         : !this.targetUuid.equals(selectedUuid);
      if (targetChanged) {
         this.cannotReachTargetFor = 0;
         this.timeTillIgnoreTarget = 1200 + this.storm.getRandom().nextInt(600);
      }

      // Original default: ignore a player target after roughly 60-90 seconds without
      // line of sight, but only in multiplayer. Keep explicit overrides and stronger
      // Storm targets authoritative.
      if (automaticPlayerTarget && level.players().size() > 1 && this.ignoredTarget == null
            && selected != null
            && !this.storm.hasLineOfSight(selected)
            && this.storm.position().subtract(selected.position()).horizontalDistance() < 150.0) {
         this.cannotReachTargetFor++;
         if (this.cannotReachTargetFor > this.timeTillIgnoreTarget) {
            this.ignoredTarget = selected.getUUID();
            this.ignoringTargetFor = 12000 + this.storm.getRandom().nextInt(6000);
         }
      } else if (this.cannotReachTargetFor > 0) {
         this.cannotReachTargetFor--;
      }

      if (selected != null) {
         this.trackStationary(selected);
         if (this.distractedTicks > 0) return;
      }

      this.setUltimateTarget(selected);
      if (selected != null) {
         this.alternativeTarget = selected.blockPosition();
      }
   }

   @Nullable
   private LivingEntity resolveOverride(ServerLevel level) {
      if (this.targetOverride == null) {
         return null;
      }

      Entity entity = level.getEntity(this.targetOverride);
      if (entity instanceof LivingEntity living && entity != this.storm && living.isAlive()) {
         return living;
      }

      return null;
   }

   @Nullable
   private LivingEntity findStrongerStorm(ServerLevel level) {
      AABB search = this.storm.getBoundingBox().inflate(1000.0);
      return level.getEntitiesOfClass(WitherStormEntity.class, search,
            candidate -> candidate != this.storm
               && candidate.isAlive()
               && !candidate.isDeadOrDying()
               && candidate.getConsumedEntities() > this.storm.getConsumedEntities()
               && this.storm.distanceTo(candidate) < 1000.0F)
         .stream()
         .min(Comparator.comparingDouble((WitherStormEntity candidate) -> this.storm.distanceToSqr(candidate)))
         .orElse(null);
   }

   public void setUltimateTarget(@Nullable LivingEntity target) {
      this.target = target;
      this.targetUuid = target == null ? null : target.getUUID();
   }

   @Nullable
   public LivingEntity getUltimateTarget() {
      if (this.target != null && this.target.isAlive()) {
         return this.target;
      }

      if (this.targetUuid != null && this.storm.level() instanceof ServerLevel level) {
         Entity resolved = level.getEntity(this.targetUuid);
         if (resolved instanceof LivingEntity living && living.isAlive()) {
            this.target = living;
            return living;
         }
      }

      this.target = null;
      return null;
   }

   @Nullable
   public Vec3 getUltimateTargetPos() {
      if (this.blockTargetOverride != null) {
         return Vec3.atCenterOf(this.blockTargetOverride);
      }

      LivingEntity current = this.getUltimateTarget();
      if (current != null) {
         return current.position();
      }

      return this.alternativeTarget == null ? null : Vec3.atCenterOf(this.alternativeTarget);
   }

   public void setTargetOverride(@Nullable UUID uuid) {
      this.targetOverride = uuid;
   }

   @Nullable
   public UUID getTargetOverride() {
      return this.targetOverride;
   }

   public void setBlockTargetOverride(@Nullable BlockPos pos) {
      this.blockTargetOverride = pos == null ? null : pos.immutable();
   }

   @Nullable
   public BlockPos getBlockTargetOverride() {
      return this.blockTargetOverride;
   }

   public void save(CompoundTag tag) {
      if (this.targetUuid != null) {
         tag.putUUID("UltimateTargetUUID", this.targetUuid);
      }
      if (this.targetOverride != null) {
         tag.putUUID("UltimateTargetOverride", this.targetOverride);
      }
      if (this.blockTargetOverride != null) {
         tag.putBoolean("HasUltimateBlockOverride", true);
         tag.putInt("UltimateBlockX", this.blockTargetOverride.getX());
         tag.putInt("UltimateBlockY", this.blockTargetOverride.getY());
         tag.putInt("UltimateBlockZ", this.blockTargetOverride.getZ());
      }
      if (this.alternativeTarget != null) {
         tag.putBoolean("HasAlternativeUltimateTarget", true);
         tag.putInt("AlternativeTargetX", this.alternativeTarget.getX());
         tag.putInt("AlternativeTargetY", this.alternativeTarget.getY());
         tag.putInt("AlternativeTargetZ", this.alternativeTarget.getZ());
      }
      if (this.ignoredTarget != null) {
         tag.putUUID("IgnoredTarget", this.ignoredTarget);
      }
      tag.putInt("IgnoringTargetFor", this.ignoringTargetFor);
      tag.putInt("CannotReachTargetFor", this.cannotReachTargetFor);
      tag.putInt("TimeTillIgnoreTarget", this.timeTillIgnoreTarget);
      tag.putInt("StationaryTicks", this.stationaryTicks);
      tag.putInt("DistractedTicks", this.distractedTicks);
      if (this.stationaryCenter != null) tag.putLong("StationaryCenter", this.stationaryCenter.asLong());
   }

   public void read(CompoundTag tag) {
      this.targetUuid = tag.hasUUID("UltimateTargetUUID") ? tag.getUUID("UltimateTargetUUID") : null;
      this.targetOverride = tag.hasUUID("UltimateTargetOverride") ? tag.getUUID("UltimateTargetOverride") : null;
      this.target = null;

      this.blockTargetOverride = tag.getBoolean("HasUltimateBlockOverride")
         ? new BlockPos(tag.getInt("UltimateBlockX"), tag.getInt("UltimateBlockY"), tag.getInt("UltimateBlockZ"))
         : null;
      this.alternativeTarget = tag.getBoolean("HasAlternativeUltimateTarget")
         ? new BlockPos(tag.getInt("AlternativeTargetX"), tag.getInt("AlternativeTargetY"), tag.getInt("AlternativeTargetZ"))
         : null;
      this.ignoredTarget = tag.hasUUID("IgnoredTarget") ? tag.getUUID("IgnoredTarget") : null;
      this.ignoringTargetFor = Math.max(0, tag.getInt("IgnoringTargetFor"));
      this.cannotReachTargetFor = Math.max(0, tag.getInt("CannotReachTargetFor"));
      this.stationaryTicks = tag.getInt("StationaryTicks");
      this.distractedTicks = tag.getInt("DistractedTicks");
      this.stationaryCenter = tag.contains("StationaryCenter") ? BlockPos.of(tag.getLong("StationaryCenter")) : null;
      int savedIgnoreDelay = tag.getInt("TimeTillIgnoreTarget");
      this.timeTillIgnoreTarget = savedIgnoreDelay > 0 ? Math.max(1200, savedIgnoreDelay) : 1500;
   }
}
