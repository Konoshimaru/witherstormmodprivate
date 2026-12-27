package nonamecrackers2.witherstormmod.common.entity.goal.symbiont;

import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;

public final class SymbiontDoNothingGoal extends Goal {
   private final WitheredSymbiontEntity entity;
   public SymbiontDoNothingGoal(WitheredSymbiontEntity entity) {
      this.entity = entity;
      setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP, Goal.Flag.TARGET));
   }
   @Override public boolean canUse() { return entity.getStage() == WitheredSymbiontEntity.BossfightStage.VULNERABLE; }
   @Override public void tick() {
      entity.setXRot(entity.getXRot() + net.minecraft.util.Mth.clamp(
         net.minecraft.util.Mth.degreesDifference(entity.getXRot(), 55.0F), -3.0F, 3.0F));
   }
}
