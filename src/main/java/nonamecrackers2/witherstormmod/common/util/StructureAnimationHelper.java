package nonamecrackers2.witherstormmod.common.util;

import net.minecraft.util.Mth;

/** Smoothed rotation of one rib, ported from the original. */
public class StructureAnimationHelper {
   private final float baseYOffset;
   private final Channel baseX = new Channel(), baseY = new Channel(), x = new Channel(), y = new Channel();

   public StructureAnimationHelper(float baseYOffset) {
      this.baseYOffset = baseYOffset;
   }

   public void tick() {
      baseX.tick();
      baseY.tick();
      x.tick();
      y.tick();
   }

   /** Returns true when the target changed, so the caller can play the bone crack. */
   public boolean lerpBaseTo(float xRot, float yRot, int steps) {
      return baseX.to(xRot, steps) | baseY.to(yRot, steps);
   }

   public boolean lerpTo(float xRot, float yRot, int steps) {
      return x.to(xRot, steps) | y.to(yRot, steps);
   }

   public float baseXRot(float pt) { return baseX.get(pt); }
   public float baseYRot(float pt) { return baseY.get(pt) + baseYOffset; }
   public float xRot(float pt) { return x.get(pt); }
   public float yRot(float pt) { return y.get(pt); }

   private static class Channel {
      private float value, old, target;
      private int steps;

      private void tick() {
         old = value;
         if (steps > 0) value += Mth.wrapDegrees(target - value) / steps--;
      }

      private boolean to(float next, int count) {
         if (target == next) return false;
         target = next;
         steps = count;
         return true;
      }

      private float get(float pt) {
         return Mth.lerp(pt, old, value);
      }
   }
}
