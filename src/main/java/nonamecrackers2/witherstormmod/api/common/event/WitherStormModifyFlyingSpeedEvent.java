package nonamecrackers2.witherstormmod.api.common.event;

import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/** Allows listeners to modify the Storm's calculated horizontal flying speed. */
public class WitherStormModifyFlyingSpeedEvent extends WitherStormEvent {
   private double originalSpeed;

   public WitherStormModifyFlyingSpeedEvent(WitherStormEntity storm, double originalSpeed) {
      super(storm);
      this.originalSpeed = originalSpeed;
   }

   public double getOriginalSpeed() {
      return originalSpeed;
   }

   public void setSpeed(double speed) {
      this.originalSpeed = speed;
   }
}
