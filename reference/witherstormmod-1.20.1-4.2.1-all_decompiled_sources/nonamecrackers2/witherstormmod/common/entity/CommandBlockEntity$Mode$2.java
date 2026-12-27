/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;

final class CommandBlockEntity$Mode$2
extends CommandBlockEntity.Mode {
    public void tick(CommandBlockEntity entity, CommandBlockEntity.State state) {
        super.tick(entity, state);
        if (!entity.m_9236_().f_46443_) {
            entity.tentacleStructure.addTentacles();
            entity.tentacleStructure.updateTentacles();
        }
    }
}
