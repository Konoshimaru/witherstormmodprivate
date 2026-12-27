/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.packet.ShakeScreenMessage;

final class CommandBlockEntity$State$4
extends CommandBlockEntity.State {
    public void tick(CommandBlockEntity entity) {
        super.tick(entity);
        if (this.modeTickDelay() < entity.getStateTicks()) {
            entity.getMode().protectTick(entity);
        }
        if (!entity.m_9236_().f_46443_) {
            if (entity.getOwner() != null) {
                if (entity.getStateTicks() > 60) {
                    WitherStormEntity owner = entity.getOwner();
                    if (!owner.isReviving()) {
                        owner.reviveFromPlayingDead();
                    }
                }
            }
        }
    }

    public void init(CommandBlockEntity entity) {
        super.init(entity);
        if (!entity.m_9236_().f_46443_) {
            ShakeScreenMessage message = new ShakeScreenMessage(120f, 5f);
            WitherStormModPacketHandlers.MAIN.send(PacketDistributor.TRACKING_ENTITY.with(CommandBlockEntity.State.4::lambda$init$0 /* captured: entity */), message);
        }
        entity.m_9236_().m_5594_(null, (BlockPos)entity.m_20183_(), (SoundEvent)WitherStormModSoundEvents.TREMBLE.get(), SoundSource.AMBIENT, 10f, 1f);
    }

    public boolean shouldShowOwnerBossBar() {
        return true;
    }

    public int modeTickDelay() {
        return 20;
    }
}
