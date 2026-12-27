/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm;

import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.PlayDeadManager;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.SegmentsManager;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.WitherStormHead;
import nonamecrackers2.witherstormmod.common.util.DebrisRingSettings;

final class PlayDeadManager$State$3
extends PlayDeadManager.State {
    public void tick(Level world, WitherStormEntity entity, PlayDeadManager manager) {
        super.tick(world, entity, manager);
        if (entity.isOnBack()) {
            if (entity.m_6084_()) {
                if (!entity.m_21224_()) {
                    manager.placePodium();
                    BlockPos pos = manager.getPodiumPos();
                    if (pos != null) {
                        entity.spawnConsumedPets(new Vec3((double)pos.m_123341_() + 0.5, (double)pos.m_123342_() + 12.0, (double)pos.m_123343_() + 0.5));
                    }
                }
            }
        }
        Iterator var4 = entity.getDebrisRings().iterator();
        while (true) {
            if (!var4.hasNext()) break;
            DebrisRingSettings settings = (DebrisRingSettings)var4.next();
            settings.setAlpha(0f);
        }
        entity.setShineAlpha(0f);
        if (!world.f_46443_) {
            CommandBlockEntity commandBlock = manager.getCommandBlock();
            if (commandBlock != null) {
                if (!commandBlock.m_6084_() || (double)commandBlock.m_20270_(entity) > 64.0) {
                    manager.timeSinceCommandBlockMissing = manager.timeSinceCommandBlockMissing + 1;
                }
            }
        }
    }

    public boolean isPastInterval(Level world, WitherStormEntity entity, PlayDeadManager manager) {
        return manager.timeSinceCommandBlockMissing > 200;
    }

    public boolean disablesAi() {
        return true;
    }

    public void init(Level world, WitherStormEntity entity, PlayDeadManager manager) {
        super.init(world, entity, manager);
        manager.timeSinceCommandBlockMissing = 0;
        Iterator var4 = entity.getHeadManager().getHeads().iterator();
        while (true) {
            if (!var4.hasNext()) break;
            WitherStormHead head = (WitherStormHead)var4.next();
            head.lerpHeadTo(40f, entity.f_20883_, 16f);
        }
        if (!world.f_46443_) {
            if (entity.getSegmentsManager().isPresent()) {
                SegmentsManager segmentsManager = (SegmentsManager)entity.getSegmentsManager().get();
                if (entity.getPhase() == 5) {
                    entity.setPhase(6);
                    entity.setOtherHeadsDisabled(true);
                    segmentsManager.createSegments();
                    segmentsManager.addSegments();
                }
            }
        }
    }

    public void finish(Level world, WitherStormEntity entity, PlayDeadManager manager, PlayDeadManager.State next) {
        manager.timeSinceCommandBlockMissing = 0;
        if (next != PlayDeadManager.State.REVIVING) {
            manager.removePodium();
        }
    }
}
