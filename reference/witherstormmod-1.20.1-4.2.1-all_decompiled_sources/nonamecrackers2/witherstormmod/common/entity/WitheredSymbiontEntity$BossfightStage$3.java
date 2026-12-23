/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.sounds.SoundEvent;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

final class WitheredSymbiontEntity$BossfightStage$3
extends WitheredSymbiontEntity.BossfightStage {
    public void init(WitheredSymbiontEntity entity) {
        super.init(entity);
        if (!entity.m_9236_().f_46443_) {
            entity.clearBossFightGoals();
            entity.addBossFightGoal(1, entity.doNothingGoal);
            entity.m_5496_((SoundEvent)WitherStormModSoundEvents.WITHERED_SYMBIONT_POWER_DOWN.get(), 4f, 1f);
        }
    }

    public void finish(WitheredSymbiontEntity entity) {
        super.finish(entity);
    }

    public boolean shouldMoveToNextStage(WitheredSymbiontEntity entity) {
        return entity.getStageTicks() > 4800;
    }
}
