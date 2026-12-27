/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import nonamecrackers2.witherstormmod.common.entity.WitherStormHeadEntity;

class WitherStormHeadEntity$DoNothingGoal
extends Goal {
    private final WitherStormHeadEntity entity;

    public WitherStormHeadEntity$DoNothingGoal(WitherStormHeadEntity entity) {
        this.m_7021_((EnumSet)EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP, Goal.Flag.LOOK));
        this.entity = entity;
    }

    public boolean m_8036_() {
        return this.entity.isPlayingDead();
    }
}
