/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.capability;

import java.util.Iterator;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.client.audio.EntitySoundManager;
import nonamecrackers2.witherstormmod.client.audio.TractorBeamLoop;
import nonamecrackers2.witherstormmod.common.entity.WitherStormHeadEntity;
import nonamecrackers2.witherstormmod.common.util.TractorBeamHelper;

public class WitherStormHeadSoundManager
extends EntitySoundManager<WitherStormHeadEntity, TractorBeamLoop<WitherStormHeadEntity>> {
    public WitherStormHeadSoundManager(Minecraft minecraft) {
        super(minecraft, WitherStormHeadEntity.class);
    }

    protected boolean canPlay(WitherStormHeadEntity entity) {
        double distance = Math.sqrt(this.minecraft.f_91074_.m_20238_((Vec3)TractorBeamHelper.calculateClosestPoint(this.minecraft.f_91074_, entity)));
        return !(!super.canPlay(entity)) && (!(entity.isDeadOrPlayingDead()) && (!(distance > TractorBeamLoop.DISTANCE_REQUIRED) && (!(!entity.tractorBeamActive(0)))));
    }

    protected boolean alreadyHasLoop(WitherStormHeadEntity entity) {
        Iterator var2 = this.loops.iterator();
        while (true) {
            if (!var2.hasNext()) break;
            TractorBeamLoop<WitherStormHeadEntity> loop = (TractorBeamLoop<WitherStormHeadEntity>)(TractorBeamLoop)(TractorBeamLoop)var2.next();
            if (loop.getEntity() != entity) {
                continue;
            }
            return true;
        }
        return false;
    }

    protected TractorBeamLoop<WitherStormHeadEntity> create(WitherStormHeadEntity entity) {
        return new TractorBeamLoop(entity, WitherStormHeadSoundManager::lambda$create$0);
    }

    protected TractorBeamLoop<WitherStormHeadEntity> copyFrom(TractorBeamLoop<WitherStormHeadEntity> loop) {
        return new TractorBeamLoop((WitherStormHeadEntity)loop.getEntity(), WitherStormHeadSoundManager::lambda$copyFrom$1);
    }
}
