/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import java.util.Iterator;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.phys.AABB;
import nonamecrackers2.witherstormmod.common.entity.TentacleEntity;

public class TentacleEntity$TargetGoal<T extends LivingEntity>
extends NearestAttackableTargetGoal<T> {
    public TentacleEntity$TargetGoal(Mob entity, Class<T> targetType, boolean mustSee, boolean mustReach) {
        super(entity, targetType, 10, mustSee, mustReach, TentacleEntity.TargetGoal::lambda$new$0);
    }

    protected AABB m_7255_(double range) {
        return this.f_26135_.m_20191_().m_82400_(range);
    }

    protected void m_26073_() {
        super.m_26073_();
        Iterator var1 = this.f_26135_.m_9236_().m_45976_(TentacleEntity.class, this.m_7255_(this.m_7623_() + 10.0)).iterator();
        while (true) {
            if (!var1.hasNext()) break;
            Entity entity = (Entity)var1.next();
            TentacleEntity tentacle = (TentacleEntity)entity;
            if (tentacle.m_6084_()) {
                if (tentacle.m_5448_() == this.f_26050_) {
                    this.f_26050_ = null;
                    break;
                }
            }
        }
    }
}
