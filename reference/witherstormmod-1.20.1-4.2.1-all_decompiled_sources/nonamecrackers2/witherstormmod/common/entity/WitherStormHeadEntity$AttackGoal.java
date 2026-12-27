/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.phys.AABB;
import nonamecrackers2.witherstormmod.common.entity.WitherStormHeadEntity;
import org.jetbrains.annotations.NotNull;

class WitherStormHeadEntity$AttackGoal<T extends LivingEntity>
extends NearestAttackableTargetGoal<T> {
    public WitherStormHeadEntity$AttackGoal(WitherStormHeadEntity entity, Class<T> clazz, int randomInterval, boolean mustSee, boolean mustReach, Predicate<LivingEntity> predicate) {
        super(entity, clazz, randomInterval, mustSee, mustReach, predicate);
    }

    @NotNull
    protected @NotNull AABB m_7255_(double followRange) {
        return this.f_26135_.m_20191_().m_82400_(followRange);
    }
}
