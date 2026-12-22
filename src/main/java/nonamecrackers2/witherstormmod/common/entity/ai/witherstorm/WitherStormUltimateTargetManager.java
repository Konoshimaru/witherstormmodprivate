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

   public WitherStormUltimateTargetManager(WitherStormEntity storm) {
      this.storm = storm;
   }

   public void tick() {
      if (!(this.storm.level() instanceof ServerLevel level) || this.storm.isNoAi()
            || !this.storm.isAlive() || this.storm.isDeadOrDying()) {
         return;
      }

      LivingEntity selected = this.resolveOverride(level);
      if (selected == null) {
         selected = this.findStrongerStorm(level);
      }
      if (selected == null) {
         List<ServerPlayer> players = level.players();
         selected = players.stream()
            .filter(player -> player.isAlive() && !player.isSpectator())
            .min(Comparator.comparingDouble((ServerPlayer player) -> this.storm.distanceToSqr(player)))
            .orElse(null);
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
   }
}
