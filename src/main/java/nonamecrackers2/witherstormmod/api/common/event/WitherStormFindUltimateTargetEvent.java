package nonamecrackers2.witherstormmod.api.common.event;

import javax.annotation.Nullable;
import net.minecraft.world.entity.LivingEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/**
 * Fired after the Storm selects its ultimate target. Listeners may replace or clear
 * the candidate before the target manager begins steering toward it.
 */
public class WitherStormFindUltimateTargetEvent extends WitherStormEvent {
   @Nullable
   private LivingEntity target;

   public WitherStormFindUltimateTargetEvent(WitherStormEntity storm, @Nullable LivingEntity originalTarget) {
      super(storm);
      this.target = originalTarget;
   }

   @Nullable
   public LivingEntity getOriginalUltimateTarget() {
      return target;
   }

   public void setUltimateTarget(@Nullable LivingEntity target) {
      this.target = target;
   }
}
