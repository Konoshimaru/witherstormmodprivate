package nonamecrackers2.witherstormmod.common.entity.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/** Drifts towards the storm's main target and hangs back at a stand-off distance, high above it. */
public class StormChaseGoal extends Goal {
   private final WitherStormEntity storm;

   public StormChaseGoal(WitherStormEntity storm) {
      this.storm = storm;
      setFlags(EnumSet.of(Flag.MOVE));
   }

   @Override
   public boolean canUse() {
      LivingEntity target = storm.getChaseTarget();
      return target != null && target.isAlive();
   }

   @Override
   public boolean canContinueToUse() {
      return canUse();
   }

   @Override
   public void tick() {
      LivingEntity target = storm.getChaseTarget();
      if (target == null) return;
      boolean giant = storm.getPhase() >= 4;
      double standOff = giant ? 30.0 : 10.0;
      double height = giant ? 12.0 : 5.0;
      Vec3 away = storm.position().subtract(target.position());
      Vec3 flat = new Vec3(away.x, 0.0, away.z);
      flat = flat.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : flat.normalize();
      Vec3 wanted = target.position().add(flat.scale(standOff)).add(0.0, height, 0.0);
      double speed = giant ? 0.6 : 1.0;
      storm.getMoveControl().setWantedPosition(wanted.x, wanted.y, wanted.z, speed);
   }
}
