/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import nonamecrackers2.witherstormmod.common.entity.TentacleEntity;

class TentacleEntity$DoNothingGoal
extends Goal {
    private final TentacleEntity entity;

    public TentacleEntity$DoNothingGoal(TentacleEntity entity) {
        this.entity = entity;
        this.m_7021_((EnumSet)EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP, Goal.Flag.TARGET));
    }

    public boolean m_8036_() {
        return this.entity.isDormant();
    }
}
