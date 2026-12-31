package nonamecrackers2.witherstormmod.common.entity.goal;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.phys.AABB;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/** Lets a mob shoot back at the Storm while a tractor beam is lifting it from far away. */
public class NearestAttackingWitherStormGoal extends NearestAttackableTargetGoal<WitherStormEntity> {
   public NearestAttackingWitherStormGoal(Mob mob, int interval) {
      super(mob, WitherStormEntity.class, interval, true, false, null);
   }

   @Override
   protected AABB getTargetSearchArea(double range) {
      return this.mob.getBoundingBox().inflate(range, range * 2.0, range);
   }

   @Override
   protected void findTarget() {
      super.findTarget();
      if (this.target instanceof WitherStormEntity storm
            && !(storm.getPhase() > 3 && storm.distanceTo(this.mob) > 30.0F
               && !this.mob.onGround() && StormBeamCheck.inBeam(this.mob, storm))) {
         this.target = null;
      }
   }

   @Override
   protected double getFollowDistance() {
      return 100.0;
   }
}
