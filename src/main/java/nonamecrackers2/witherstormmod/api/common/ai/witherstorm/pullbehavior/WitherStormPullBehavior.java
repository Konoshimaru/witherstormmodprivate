package nonamecrackers2.witherstormmod.api.common.ai.witherstorm.pullbehavior;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/** Customizes how a registered entity type is drawn into a Wither Storm. */
public abstract class WitherStormPullBehavior<T extends Entity> {
   private final double defaultSpeed;

   public WitherStormPullBehavior() {
      this(0.5D);
   }

   public WitherStormPullBehavior(double defaultSpeed) {
      this.defaultSpeed = defaultSpeed;
   }

   public abstract Vec3 pullEntity(T entity, WitherStormEntity storm, Vec3 absorptionPoint,
      Vec3 defaultVelocity, double defaultSpeed);

   public double getSpeed(T entity, WitherStormEntity storm, Vec3 absorptionPoint) {
      return defaultSpeed;
   }

   public boolean canPullIn(T entity, WitherStormEntity storm) {
      return true;
   }

   public boolean doClientsideVelocityUpdates(T entity, WitherStormEntity storm) {
      return false;
   }
}
