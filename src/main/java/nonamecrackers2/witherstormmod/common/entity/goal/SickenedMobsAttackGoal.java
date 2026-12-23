package nonamecrackers2.witherstormmod.common.entity.goal;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import nonamecrackers2.witherstormmod.common.entity.WitherSickened;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;

/** Targets ordinary mobs without turning on other Sickened creatures or the Storm. */
public final class SickenedMobsAttackGoal extends NearestAttackableTargetGoal<Mob> {
   public SickenedMobsAttackGoal(Mob mob) {
      super(mob, Mob.class, 10, true, false,
         target -> target instanceof Mob candidate
            && !(candidate instanceof WitherSickened)
            && !(candidate instanceof WitherStormEntity)
            && !(candidate instanceof WitheredSymbiontEntity)
            && !(candidate instanceof nonamecrackers2.witherstormmod.common.entity.TentacleEntity)
            && !(candidate instanceof nonamecrackers2.witherstormmod.common.entity.WitherStormHeadEntity));
   }
}
