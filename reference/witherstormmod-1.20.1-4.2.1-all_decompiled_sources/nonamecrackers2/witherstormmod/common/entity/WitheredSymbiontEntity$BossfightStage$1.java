/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSymbiontSpellTypes;

final class WitheredSymbiontEntity$BossfightStage$1
extends WitheredSymbiontEntity.BossfightStage {
    public void init(WitheredSymbiontEntity entity) {
        super.init(entity);
        if (!entity.m_9236_().f_46443_) {
            entity.spellsUsed = 0;
            entity.clearBossFightGoals();
            entity.addBossFightGoal(1, entity.prepareSpellGoal);
            entity.addBossFightGoal(2, entity.useSpellGoal);
            entity.addBossFightGoal(3, entity.attackGoal);
        }
    }

    public void finish(WitheredSymbiontEntity entity) {
        super.finish(entity);
        if (!entity.m_9236_().f_46443_) {
            entity.spellsUsed = 0;
            entity.setSpell((SpellType)WitherStormModSymbiontSpellTypes.EMPTY.get());
        }
    }

    public boolean shouldMoveToNextStage(WitheredSymbiontEntity entity) {
        return !(entity.getSpellsUsed() <= 5) && (!(entity.isCastingSpell()) && (!(entity.getStageTicks() % 80 != 0) && (!(entity.m_5448_() == null))));
    }
}
