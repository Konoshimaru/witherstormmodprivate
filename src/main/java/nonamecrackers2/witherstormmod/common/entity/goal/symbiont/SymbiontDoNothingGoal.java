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
}
