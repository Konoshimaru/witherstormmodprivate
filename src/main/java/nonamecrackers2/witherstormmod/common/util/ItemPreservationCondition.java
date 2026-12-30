package nonamecrackers2.witherstormmod.common.util;

import java.util.function.BiFunction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/**
 * Determines which Wither Storm deaths produce a Phlegm gravestone and where
 * its cluster is created. The default mode mirrors the original near-head rule.
 */
public enum ItemPreservationCondition {
   ANY_WITHER_STORM_DEATH(false, ItemPreservationCondition::anyDeathPosition),
   CHOMPED_OR_KILLED_NEAR_HEAD(false, (storm, victim) -> closestHeadPosition(storm, victim, false)),
   CHOMPED(true, (storm, victim) -> closestHeadPosition(storm, victim, true)),
   DISABLED(true, (storm, victim) -> null);

   private final boolean directEntity;
   private final BiFunction<WitherStormEntity, LivingEntity, Vec3> positionGetter;

   ItemPreservationCondition(boolean directEntity,
         BiFunction<WitherStormEntity, LivingEntity, Vec3> positionGetter) {
      this.directEntity = directEntity;
      this.positionGetter = positionGetter;
   }

   public boolean useDirectEntity() {
      return this.directEntity;
   }

   public Vec3 getPos(WitherStormEntity storm, LivingEntity victim) {
      return this.positionGetter.apply(storm, victim);
   }

   private static Vec3 anyDeathPosition(WitherStormEntity storm, LivingEntity victim) {
      return closestHeadPosition(storm, victim, true);
   }

   /**
    * The original chooses the nearest head only when it is within 30 blocks.
    * Modes that allow a victim-position fallback use the victim's eye position.
    */
   private static Vec3 closestHeadPosition(WitherStormEntity storm, LivingEntity victim,
         boolean victimPositionIfNoHeadIsClose) {
      Vec3 eyePosition = victim.getEyePosition();
      Vec3 closest = null;
      double closestDistance = 30.0D * 30.0D;
      for (int head = 0; head < 3; head++) {
         Vec3 headPosition = storm.getHeadPos(head);
         double distance = headPosition.distanceToSqr(eyePosition);
         if (distance < closestDistance) {
            closestDistance = distance;
            closest = headPosition;
         }
      }
      return closest != null ? closest : victimPositionIfNoHeadIsClose ? eyePosition : null;
   }
}
