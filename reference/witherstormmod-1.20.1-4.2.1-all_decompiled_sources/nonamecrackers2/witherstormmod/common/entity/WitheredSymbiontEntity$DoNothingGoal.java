/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import java.util.EnumSet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;

public class WitheredSymbiontEntity$DoNothingGoal
extends Goal {
    protected final WitheredSymbiontEntity entity;

    public WitheredSymbiontEntity$DoNothingGoal(WitheredSymbiontEntity entity) {
        this.entity = entity;
        this.m_7021_((EnumSet)EnumSet.of(Goal.Flag.LOOK, Goal.Flag.TARGET, Goal.Flag.MOVE, Goal.Flag.JUMP));
    }

    public boolean m_8036_() {
        return this.entity.isVulnerable();
    }

    public void m_8037_() {
        float speed = 3f;
        float f = Mth.m_14118_(this.entity.m_146909_(), 55f);
        float f1 = Mth.m_14036_(f, -speed, speed);
        this.entity.m_146926_(this.entity.m_146909_() + f1);
    }
}
