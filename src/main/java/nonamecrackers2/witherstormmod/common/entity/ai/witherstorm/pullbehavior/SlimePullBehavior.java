package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.pullbehavior;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.pullbehavior.WitherStormPullBehavior;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/** Reference SlimePullBehavior. */
public final class SlimePullBehavior extends WitherStormPullBehavior<Slime> {
   private static final double MAX_SLIME_SPEED = 5.0D;
   private static final double SLIME_ROTATION_SPEED = 0.25D;

   @Override
   public Vec3 pullEntity(Slime slime, WitherStormEntity storm, Vec3 absorptionPoint,
         Vec3 defaultVelocity, double defaultSpeed) {
      double distance = slime.position().distanceTo(absorptionPoint);
      if (distance > storm.getUnmodifiedWidth() * 1.5D) {
         Vec3 direction = absorptionPoint.subtract(slime.position()).normalize();
         Vec3 rotation = direction.cross(new Vec3(0.0D, -1.0D, 0.0D))
            .normalize().scale(SLIME_ROTATION_SPEED);
         Vec3 velocity = direction.scale(defaultSpeed).add(rotation);
         if (velocity.length() > MAX_SLIME_SPEED) {
            velocity = velocity.normalize().scale(MAX_SLIME_SPEED);
         }
         return velocity;
      }
      return defaultVelocity;
   }

   @Override
   public double getSpeed(Slime slime, WitherStormEntity storm, Vec3 absorptionPoint) {
      double speed = 0.375D;
      double modifier = WitherStormModConfig.BLOCK_CLUSTER_PULL_SPEED_MODIFIER.get();
      return speed * modifier * Mth.clamp(slime.position().distanceTo(absorptionPoint) / modifier, 0.1D, 1.0D);
   }
}
