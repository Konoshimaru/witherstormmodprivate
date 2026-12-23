/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;

final class CommandBlockEntity$State$2
extends CommandBlockEntity.State {
    public void tick(CommandBlockEntity entity) {
        super.tick(entity);
        if (this.modeTickDelay() < entity.getStateTicks()) {
            entity.getMode().playingDeadTick(entity);
        }
        if (!entity.m_9236_().f_46443_) {
            Level world = entity.m_9236_();
            Player player = world.m_45946_(entity.searchablePlayersPredicate(), entity);
            if (player != null) {
                entity.setLuringPlayer(player);
                entity.nextState();
            }
            int time = ((Integer)WitherStormModConfig.SERVER.revivalTimeMinutes.get()).intValue();
            if (((Boolean)WitherStormModConfig.SERVER.revivalTimer.get()).booleanValue()) {
                if (time > 0) {
                    if (entity.getStateTicks() > time * 1200) {
                        entity.setState(CommandBlockEntity.State.REACTIVATING);
                    }
                }
            }
        }
    }
}
