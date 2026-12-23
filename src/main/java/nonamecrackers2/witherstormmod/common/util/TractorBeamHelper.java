package nonamecrackers2.witherstormmod.common.util;

import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.api.common.entity.WitherStormBase;

/** Geometry-only checks for keeping tractor-beam particles inside an already-active beam. */
public final class TractorBeamHelper {
   private TractorBeamHelper() {
   }

   public static Vec3 getViewVector(float pitchDegrees, float yawDegrees) {
      double pitch = pitchDegrees * (Math.PI / 180.0D);
      double yaw = -yawDegrees * (Math.PI / 180.0D);
      double cosPitch = Math.cos(pitch);
      return new Vec3(
         Math.sin(yaw) * cosPitch,
         -Math.sin(pitch),
         Math.cos(yaw) * cosPitch
      );
   }

   public static boolean isInsideTractorBeam(Vec3 target, WitherStormBase storm, double radius, int head) {
      if (head < 0 || !storm.tractorBeamActive(head)) {
         return false;
      }

      Vec3 headPosition = storm.getHeadPos(head);
      Vec3 direction = getViewVector(storm.getHeadXRot(head), storm.getHeadYRot(head));
      Vec3 offset = target.subtract(headPosition);
      double alongBeam = offset.dot(direction);
      if (alongBeam < 0.0D) {
         return false;
      }

      Vec3 closestPoint = headPosition.add(direction.scale(alongBeam));
      double beamRadius = radius * (headPosition.distanceTo(target) + 30.0D) * 0.014D;
      return target.distanceToSqr(closestPoint) <= beamRadius * beamRadius;
   }
}
