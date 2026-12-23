/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import nonamecrackers2.witherstormmod.common.entity.SickenedSpider;

class SickenedSpider$AttackGoal
extends MeleeAttackGoal {
    public SickenedSpider$AttackGoal(SickenedSpider entity) {
        super(entity, 1.0, true);
    }

    public boolean m_8036_() {
        return !(!super.m_8036_()) && (!(this.f_25540_.m_20160_()));
    }

    protected double m_6639_(LivingEntity target) {
        return (double)(4f + target.m_20205_());
    }
}
