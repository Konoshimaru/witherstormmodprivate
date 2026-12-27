/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.entity.TentacleEntity;

class TentacleEntity$StrangleGoal
extends Goal {
    private final TentacleEntity entity;
    private int grabWait;
    private int nextStrangle;

    public TentacleEntity$StrangleGoal(TentacleEntity entity) {
        this.entity = entity;
    }

    public boolean m_8036_() {
        LivingEntity target = this.entity.m_5448_();
        return !(this.entity.isDormant()) && (!(target == null) && (!(!target.m_6084_()) && (!(!this.entity.m_6084_()) && (!(this.entity.isDoingSwingAttack())))));
    }

    public void m_8037_() {
        LivingEntity target = this.entity.m_5448_();
        if (!this.entity.m_142582_(target)) {
            target.m_8127_();
            this.entity.m_6710_(null);
        } else {
            this.grabWait = this.grabWait + 1;
            if (this.grabWait > 5) {
                target.m_20329_(this.entity);
            }
            if (this.nextStrangle > 0) {
                this.nextStrangle = this.nextStrangle - 1;
                if (this.nextStrangle <= 0) {
                    this.entity.doStrangle();
                    this.nextStrangle = 20 + this.entity.m_217043_().m_188503_(40);
                    this.entity.m_7327_(target);
                }
            }
        }
    }

    public void m_8056_() {
        LivingEntity target = this.entity.m_5448_();
        this.entity.doSwingAnimation((Vec3)target.m_20182_(), 0f, 4);
        TentacleEntity.access$000(this.entity).m_135381_(TentacleEntity.LASTXCURLANIM, Float.valueOf(0.3f));
        this.nextStrangle = 20 + this.entity.m_217043_().m_188503_(40);
    }

    public void m_8041_() {
        this.entity.m_20153_();
        this.grabWait = 0;
        this.entity.stopSwingAnimation(true);
        this.entity.stopStrangle();
        TentacleEntity.access$100(this.entity).m_135381_(TentacleEntity.LASTXCURLANIM, Float.valueOf(0f));
    }
}
