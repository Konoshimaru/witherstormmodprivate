/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.phys.AABB;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMemoryTypes;

public class WitherStormSensor
extends Sensor<LivingEntity> {
    protected void m_5578_(ServerLevel level, LivingEntity entity) {
        AABB box = entity.m_20191_().m_82400_(300.0);
        List<WitherStormEntity> storms = level.m_6443_(WitherStormEntity.class, box, WitherStormSensor::lambda$doTick$0 /* captured: entity */);
        Objects.requireNonNull(entity);
        storms.sort(Comparator.comparingDouble(entity::m_20280_));
        Optional<WitherStormEntity> storm = (Optional<WitherStormEntity>)(Optional)storms.stream().findFirst();
        entity.m_6274_().m_21886_((MemoryModuleType)WitherStormModMemoryTypes.NEAREST_WITHER_STORM.get(), storm);
    }

    public Set<MemoryModuleType<?>> m_7163_() {
        return (Set<MemoryModuleType<?>>)(Set)ImmutableSet.of((MemoryModuleType)WitherStormModMemoryTypes.NEAREST_WITHER_STORM.get());
    }
}
