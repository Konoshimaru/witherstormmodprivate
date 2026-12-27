/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm;

import java.util.Iterator;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.PlayDeadManager;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.SegmentsManager;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.WitherStormHead;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.packet.PlayAdditionalLoopingSoundMessage;
import nonamecrackers2.witherstormmod.common.packet.RemoveAdditionalLoopingSoundMessage;
import nonamecrackers2.witherstormmod.common.util.DebrisRingSettings;

final class PlayDeadManager$State$2
extends PlayDeadManager.State {
    public void tick(Level world, WitherStormEntity entity, PlayDeadManager manager) {
        super.tick(world, entity, manager);
        if (!world.f_46443_) {
            if (manager.getTicks() % 8 == 0) {
                if (!(entity instanceof WitherStormSegmentEntity)) {
                    for (int i = 0; i < 3; i++) {
                        entity.dropSmallMassCluster(1);
                    }
                }
            }
            if (entity.getSegmentsManager().isPresent()) {
                if (manager.getTicks() == 201) {
                    SegmentsManager segmentsManager = (SegmentsManager)entity.getSegmentsManager().get();
                    if (entity.getPhase() == 5) {
                        entity.setPhase(6);
                        entity.playSoundToEveryone((SoundEvent)WitherStormModSoundEvents.WITHER_STORM_SPLITS.get(), 1f, 1f);
                        entity.setOtherHeadsDisabled(true);
                        segmentsManager.createSegments();
                        segmentsManager.addSegments();
                    }
                }
            }
        }
        if (!entity.m_20096_()) {
            float xOffset = (entity.m_217043_().m_188501_() - 0.5f) * (float)entity.m_20191_().m_82376_();
            float yOffset = (entity.m_217043_().m_188501_() - 0.5f) * (float)entity.m_20191_().m_82376_();
            float zOffset = (entity.m_217043_().m_188501_() - 0.5f) * (float)entity.m_20191_().m_82376_();
            world.m_7106_(ParticleTypes.f_123813_, entity.m_20185_() + (double)xOffset, entity.m_20188_() + (double)yOffset, entity.m_20189_() + (double)zOffset, -5.0, 0.0, 0.0);
        }
        float percentage = (120f - (float)Math.min(manager.ticksSinceInit, 120)) / 120f;
        Iterator var5 = entity.getDebrisRings().iterator();
        while (true) {
            if (!var5.hasNext()) break;
            DebrisRingSettings settings = (DebrisRingSettings)var5.next();
            settings.setAlpha(percentage);
        }
        entity.setShineAlpha(percentage);
    }

    public void init(Level world, WitherStormEntity entity, PlayDeadManager manager) {
        super.init(world, entity, manager);
        if (!world.f_46443_) {
            Iterator var4 = entity.getHeadManager().getHeads().iterator();
            while (true) {
                if (!var4.hasNext()) break;
                WitherStormHead head = (WitherStormHead)var4.next();
                head.doRoar(entity.m_217043_().m_188499_());
            }
            if (entity.shouldPlaySoundLoop) {
                PlayAdditionalLoopingSoundMessage message = new PlayAdditionalLoopingSoundMessage(entity, (SoundEvent)WitherStormModSoundEvents.WITHER_STORM_TREMBLE.get());
                WitherStormModPacketHandlers.MAIN.send(PacketDistributor.TRACKING_ENTITY.with(PlayDeadManager.State.2::lambda$init$0 /* captured: entity */), message);
            }
        }
        Iterator var4 = entity.getHeadManager().getHeads().iterator();
        while (true) {
            if (!var4.hasNext()) break;
            WitherStormHead head = (WitherStormHead)var4.next();
            head.lerpHeadTo(-50f, entity.f_20883_, 64f);
        }
    }

    public void finish(Level world, WitherStormEntity entity, PlayDeadManager manager, PlayDeadManager.State next) {
        super.finish(world, entity, manager, next);
        if (!world.f_46443_ && entity.shouldPlaySoundLoop) {
            RemoveAdditionalLoopingSoundMessage message = new RemoveAdditionalLoopingSoundMessage(entity);
            WitherStormModPacketHandlers.MAIN.send(PacketDistributor.DIMENSION.with(PlayDeadManager.State.2::lambda$finish$1 /* captured: world */), message);
        }
    }

    public boolean disablesAi() {
        return true;
    }

    public boolean isPastInterval(Level world, WitherStormEntity entity, PlayDeadManager manager) {
        return entity.m_20096_();
    }

    public void sendAdditionalPackets(Level world, WitherStormEntity entity, PlayDeadManager manager) {
        super.sendAdditionalPackets(world, entity, manager);
        if (entity.shouldPlaySoundLoop) {
            PlayAdditionalLoopingSoundMessage message = new PlayAdditionalLoopingSoundMessage(entity, (SoundEvent)WitherStormModSoundEvents.WITHER_STORM_TREMBLE.get());
            WitherStormModPacketHandlers.MAIN.send(PacketDistributor.TRACKING_ENTITY.with(PlayDeadManager.State.2::lambda$sendAdditionalPackets$2 /* captured: entity */), message);
        }
    }
}
