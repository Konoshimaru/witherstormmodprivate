/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.goal;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;

public class SickenedMobsAttackGoal
extends NearestAttackableTargetGoal<Mob> {
    public SickenedMobsAttackGoal(Mob mob) {
        super(mob, Mob.class, 10, true, false, SickenedMobsAttackGoal::lambda$new$0);
    }
}
