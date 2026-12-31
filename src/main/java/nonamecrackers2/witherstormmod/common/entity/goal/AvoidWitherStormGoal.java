package nonamecrackers2.witherstormmod.common.entity.goal;

import java.util.Comparator;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

public class AvoidWitherStormGoal extends AvoidEntityGoal<WitherStormEntity> {
   private final float smallPhaseMaxDist;

   public AvoidWitherStormGoal(PathfinderMob mob, float maxDist, double walkSpeed, double sprintSpeed) {
      super(mob, WitherStormEntity.class, maxDist, walkSpeed, sprintSpeed);
      this.smallPhaseMaxDist = maxDist / 8.0F;
   }

   @Override
   public boolean canUse() {
      this.toAvoid = this.mob.level().getEntitiesOfClass(WitherStormEntity.class,
            this.mob.getBoundingBox().inflate(this.maxDist), storm -> storm.isAlive())
         .stream().min(Comparator.comparingDouble((WitherStormEntity storm) -> this.mob.distanceToSqr(storm))).orElse(null);
      WitherStormEntity storm = this.toAvoid;
      if (storm == null || storm.isDeadOrPlayingDead() || !canRun(storm) || !storm.canSeeOrIsNotInASmallArea(this.mob)) {
         return false;
      }
      int phase = storm.getPhase();
      boolean close = this.mob.getBoundingBox().inflate(this.smallPhaseMaxDist).contains(storm.position());
      if (phase < 4 && !((phase == 2 || phase == 3) && close)) return false;
      if (this.path == null || this.path.isDone()) {
         BlockPos portal = WitherStormModConfig.MOBS_RUN_INTO_PORTALS.get() ? findPortal() : null;
         Vec3 goal = portal != null
            ? new Vec3(portal.getX() + 0.5, portal.getY() + 1, portal.getZ() + 0.5)
            : this.mob.position().subtract(storm.position()).normalize().scale(16.0).add(this.mob.position());
         this.path = this.pathNav.createPath(goal.x, goal.y, goal.z, 0);
         this.mob.setTarget(null);
      }
      return this.path != null;
   }

   @Override
   public boolean canContinueToUse() {
      return super.canContinueToUse() && (this.toAvoid == null || canRun(this.toAvoid));
   }

   /** A mob lifted by a tractor beam cannot run. */
   private boolean canRun(WitherStormEntity storm) {
      return this.mob.onGround() || !StormBeamCheck.inBeam(this.mob, storm);
   }

   @Nullable
   private BlockPos findPortal() {
      BlockPos center = this.mob.blockPosition();
      for (BlockPos pos : BlockPos.betweenClosed(center.offset(-16, -4, -16), center.offset(16, 4, 16))) {
         if (this.mob.level().getBlockState(pos).is(Blocks.NETHER_PORTAL)) return pos.immutable();
      }
      return null;
   }
}
