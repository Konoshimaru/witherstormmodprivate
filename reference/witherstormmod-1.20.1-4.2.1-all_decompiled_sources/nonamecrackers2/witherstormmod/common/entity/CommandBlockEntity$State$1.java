/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;

final class CommandBlockEntity$State$1
extends CommandBlockEntity.State {
    public void tick(CommandBlockEntity entity) {
        super.tick(entity);
        if (this.modeTickDelay() < entity.getStateTicks()) {
            entity.getMode().idleTick(entity);
        }
    }
}
