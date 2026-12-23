/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.goal;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;

public class FightSickenedMobsGoal
extends NearestAttackableTargetGoal<Mob> {
    public FightSickenedMobsGoal(Mob mob) {
        super(mob, Mob.class, 10, true, false, FightSickenedMobsGoal::lambda$new$0);
    }
}
