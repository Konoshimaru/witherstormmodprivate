/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.PlayDeadManager;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

final class PlayDeadManager$State$4
extends PlayDeadManager.State {
    public void tick(Level world, WitherStormEntity entity, PlayDeadManager manager) {
        super.tick(world, entity, manager);
        if (!world.f_46443_) {
            if (manager.getTicks() > 20) {
                entity.shake(60f, 4f);
                BlockPos pos = manager.getPodiumPos();
                if (pos != null) {
                    world.m_254849_(entity, (double)pos.m_123341_(), (double)pos.m_123342_(), (double)pos.m_123343_(), 16f, Level.ExplosionInteraction.NONE);
                }
                world.m_5594_(null, (BlockPos)entity.m_20183_(), (SoundEvent)WitherStormModSoundEvents.TREMBLE.get(), SoundSource.AMBIENT, 10f, 1f);
                manager.setState(PlayDeadManager.State.NORMAL_BEHAVIOR);
                manager.removePodium();
            }
        }
    }

    public void init(Level world, WitherStormEntity entity, PlayDeadManager manager) {
        manager.setRecentlyRevived(true);
        super.init(world, entity, manager);
        if (!world.f_46443_ && entity.shouldPlayGlobalSounds) {
            entity.playSoundToEveryone((SoundEvent)WitherStormModSoundEvents.WITHER_STORM_REACTIVATES.get(), 10f, 1f);
        }
    }
}
