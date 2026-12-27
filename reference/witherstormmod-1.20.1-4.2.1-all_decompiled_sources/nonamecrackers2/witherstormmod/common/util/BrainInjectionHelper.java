/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.util;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Pair;
import java.util.Iterator;
import java.util.Optional;
import java.util.Set;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTarget;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetAwayFrom;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.ai.behavior.VillagerCalmDownFromWitherStorm;
import nonamecrackers2.witherstormmod.common.entity.ai.behavior.WitherStormPanicTrigger;
import nonamecrackers2.witherstormmod.common.init.WitherStormModActivities;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMemoryTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSensorTypes;
import nonamecrackers2.witherstormmod.mixin.IMixinBrain;

public class BrainInjectionHelper {
    public static void inject(LivingEntity entity) {
        if (((Boolean)WitherStormModConfig.COMMON.injectCustomAiBehavior.get()).booleanValue()) {
            if (entity.m_6095_().equals(EntityType.f_20492_)) {
                Villager villager = (Villager)entity;
                Brain<Villager> brain = (Brain<Villager>)(Brain)villager.m_6274_();
                if (brain != null) {
                    BrainInjectionHelper.addMemoryType(villager, (MemoryModuleType<?>)(MemoryModuleType)(MemoryModuleType)WitherStormModMemoryTypes.NEAREST_WITHER_STORM.get());
                    BrainInjectionHelper.addSensorType(villager, (SensorType<? extends Sensor<? super Villager>>)(SensorType)(SensorType)WitherStormModSensorTypes.WITHER_STORM_SENSOR.get());
                    BrainInjectionHelper.addToActivity(villager, Activity.f_37978_, (ImmutableList<? extends Pair<Integer, ? extends Behavior<? super Villager>>>)(ImmutableList)(ImmutableList)ImmutableList.of(Pair.of(Integer.valueOf(-1), new WitherStormPanicTrigger())));
                    brain.m_21895_((Activity)WitherStormModActivities.WITHER_STORM_PANIC.get(), 0, (ImmutableList)ImmutableList.of(new VillagerCalmDownFromWitherStorm(), SetWalkTargetAwayFrom.m_257370_((MemoryModuleType)WitherStormModMemoryTypes.NEAREST_WITHER_STORM.get(), 0.75f, 300, true), RandomStroll.m_257965_(1f), new RunOne(ImmutableList.of(Pair.of(SetEntityLookTarget.m_258096_(EntityType.f_20492_, 8f), Integer.valueOf(2)), Pair.of(SetEntityLookTarget.m_258096_(EntityType.f_20532_, 8f), Integer.valueOf(2)), Pair.of(new DoNothing(30, 60), Integer.valueOf(8))))), (MemoryModuleType)WitherStormModMemoryTypes.NEAREST_WITHER_STORM.get());
                }
            }
        }
    }

    private static <E extends LivingEntity> void addToActivity(E entity, Activity activity, ImmutableList<? extends Pair<Integer, ? extends Behavior<? super E>>> behaviors) {
        Brain<E> brain = (Brain<E>)(Brain)entity.m_6274_();
        IMixinBrain<E> mixinBrain = (IMixinBrain<E>)(IMixinBrain)(IMixinBrain)brain;
        Set<Pair<MemoryModuleType<?>, MemoryStatus>> previousRequirements = (Set<Pair<MemoryModuleType<?>, MemoryStatus>>)(Set)(Set)mixinBrain.getActivityRequirements().get(activity);
        Set<MemoryModuleType<?>> previousMemoriesToErase = (Set<MemoryModuleType<?>>)(Set)(Set)mixinBrain.getActivityMemoriesToEraseWhenStopped().getOrDefault(activity, Sets.newHashSet());
        brain.m_21907_(activity, behaviors, previousRequirements, previousMemoriesToErase);
    }

    private static <E extends LivingEntity> IMixinBrain<E> toMixinBrain(E entity) {
        return (IMixinBrain<E>)(IMixinBrain)(IMixinBrain)entity.m_6274_();
    }

    private static <E extends LivingEntity> void addMemoryType(E entity, MemoryModuleType<?> type) {
        IMixinBrain<E> brain = (IMixinBrain<E>)(IMixinBrain)BrainInjectionHelper.toMixinBrain(entity);
        brain.getMemories().put((MemoryModuleType)type, Optional.empty());
    }

    private static <E extends LivingEntity> void addSensorType(E entity, SensorType<? extends Sensor<? super E>> type) {
        IMixinBrain<E> brain = (IMixinBrain<E>)(IMixinBrain)BrainInjectionHelper.toMixinBrain(entity);
        Sensor<? super E> sensor = (Sensor<? super E>)(Sensor)type.m_26827_();
        brain.getSensors().put(type, (Sensor)sensor);
        Iterator var4 = sensor.m_7163_().iterator();
        while (true) {
            if (!var4.hasNext()) break;
            MemoryModuleType<?> memory = (MemoryModuleType<?>)(MemoryModuleType)(MemoryModuleType)var4.next();
            brain.getMemories().put((MemoryModuleType)memory, Optional.empty());
        }
    }
}
