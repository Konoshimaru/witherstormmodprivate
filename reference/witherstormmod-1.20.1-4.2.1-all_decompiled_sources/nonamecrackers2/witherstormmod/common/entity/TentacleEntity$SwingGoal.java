/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import nonamecrackers2.witherstormmod.common.entity.TentacleEntity;

class TentacleEntity$SwingGoal
extends Goal {
    private final TentacleEntity entity;

    public TentacleEntity$SwingGoal(TentacleEntity entity) {
        this.entity = entity;
    }

    public boolean m_8036_() {
        LivingEntity target = this.entity.m_5448_();
        return !(this.entity.isDormant()) && (!(target == null) && (!(!target.m_6084_()) && (!(!this.entity.m_6084_()) && ((this.entity.m_21223_() < this.entity.m_21233_()) ? (!(!this.entity.canDoSwingAttack())) : (!(this.entity.canStrangle) && (!(!this.entity.canDoSwingAttack())))))));
    }

    public boolean m_8045_() {
        LivingEntity target = this.entity.m_5448_();
        return !(target == null) && (!(!target.m_6084_()) && (!(!this.entity.m_6084_()) && (!(!this.entity.isDoingSwingAttack()))));
    }

    public void m_8056_() {
        LivingEntity target = this.entity.m_5448_();
        this.entity.doSwingAttack(target);
        this.entity.nextSwing = 120 + this.entity.m_217043_().m_188503_(120);
    }
}
