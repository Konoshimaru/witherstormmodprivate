/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;

final class WitheredSymbiontEntity$BossfightStage$2
extends WitheredSymbiontEntity.BossfightStage {
    public void init(WitheredSymbiontEntity entity) {
        super.init(entity);
        if (!entity.m_9236_().f_46443_) {
            entity.clearBossFightGoals();
            entity.addBossFightGoal(1, entity.summonMobsGoal);
        }
    }
}
