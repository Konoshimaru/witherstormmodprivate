/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.commandblock.BowelsBossFightStages;

final class CommandBlockEntity$State$5
extends CommandBlockEntity.State {
    public void tick(CommandBlockEntity entity) {
        super.tick(entity);
        if (!entity.m_9236_().f_46443_) {
            entity.getBossfightManager().tick();
            if (!entity.getCurrentPhase().equals(BowelsBossFightStages.IDLE) || entity.m_21223_() < entity.m_21233_()) {
                entity.bossInfo.m_8321_(true);
            }
        }
        entity.getMode().idleTick(entity);
    }

    public void init(CommandBlockEntity entity) {
        super.init(entity);
    }
}
