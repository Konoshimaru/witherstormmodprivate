package nonamecrackers2.witherstormmod.common.entity.goal;

import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.util.TractorBeamHelper;

final class StormBeamCheck {
   private StormBeamCheck() {
   }

   /** Whether any of the Storm's three tractor beams currently holds the entity. */
   static boolean inBeam(Entity entity, WitherStormEntity storm) {
      for (int head = 0; head < 3; head++) {
         if (TractorBeamHelper.isInsideTractorBeam(entity.position(), storm, 4.0, head)) return true;
      }
      return false;
   }
}
