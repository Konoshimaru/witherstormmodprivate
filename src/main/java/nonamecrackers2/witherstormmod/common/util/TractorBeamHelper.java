package nonamecrackers2.witherstormmod.common.util;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.api.common.entity.WitherStormBase;

/** Geometry helpers matching the original head-relative tractor beam calculations. */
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

   /** The original measures head-to-target distance and clamps it at any terrain obstruction. */
   public static Vec3 calculateClosestPoint(Vec3 target, WitherStormBase storm, int head) {
      return calculateClosestPoint(target, storm, head, 0.0D);
   }

   public static Vec3 calculateClosestPoint(Vec3 target, WitherStormBase storm, int head, double distanceOffset) {
      Vec3 headPosition = storm.getHeadPos(head);
      float distanceToHead = (float)(headPosition.distanceTo(target) + distanceOffset);
      double cutoff = storm.getTractorBeamCutoffDistance(head);
      if (cutoff != -1.0D) {
         distanceToHead = Mth.clamp(distanceToHead, 0.0F, (float)cutoff);
      }
      return headPosition.add(getViewVector(storm.getHeadXRot(head), storm.getHeadYRot(head)).scale(distanceToHead));
   }

   public static boolean isInsideTractorBeam(Vec3 target, WitherStormBase storm, double radius, int head) {
      if (head < 0 || !storm.tractorBeamActive(head)) {
         return false;
      }
      Vec3 headPosition = storm.getHeadPos(head);
      Vec3 closestPoint = calculateClosestPoint(target, storm, head);
      double distance = Math.sqrt(target.distanceToSqr(closestPoint));
      double distanceFromHead = Math.sqrt(target.distanceToSqr(headPosition));
      return distance <= radius * ((distanceFromHead + 30.0D) * 0.014D);
   }
}
