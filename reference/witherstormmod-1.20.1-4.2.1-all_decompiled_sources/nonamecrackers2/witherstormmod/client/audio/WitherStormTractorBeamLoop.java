/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.audio;

import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.client.audio.TractorBeamLoop;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.util.TractorBeamHelper;

public class WitherStormTractorBeamLoop
extends TractorBeamLoop<WitherStormEntity> {
    private final int head;

    public WitherStormTractorBeamLoop(WitherStormEntity entity, int head) {
        super(entity);
        this.head = head;
    }

    public int getHead() {
        return this.head;
    }

    public boolean shouldStop(double distance) {
        return (((WitherStormEntity)this.entity).isDeadOrPlayingDead()) || ((!((WitherStormEntity)this.entity).m_6084_()) || ((distance > TractorBeamLoop.DISTANCE_REQUIRED) || (!(((WitherStormEntity)this.entity).tractorBeamActive(this.head)))));
    }

    public void calculateVolume() {
        block72: {
            block67: {
                if (this.head != 0) {
                    if (this.head <= 0) break block67;
                    if (((WitherStormEntity)this.entity).areOtherHeadsDisabled()) break block67;
                }
                this.f_119573_ = Math.max(0f, 0.3f - this.getDistance(new Vec3(this.f_119575_, this.f_119576_, this.f_119577_)) / 60f);
                break block72;
            }
            this.f_119573_ = 0f;
        }
    }

    protected Vec3 calculateClosestPoint() {
        return TractorBeamHelper.calculateClosestPoint(this.player.m_20182_(), (WitherStormEntity)this.entity, this.head);
    }
}
