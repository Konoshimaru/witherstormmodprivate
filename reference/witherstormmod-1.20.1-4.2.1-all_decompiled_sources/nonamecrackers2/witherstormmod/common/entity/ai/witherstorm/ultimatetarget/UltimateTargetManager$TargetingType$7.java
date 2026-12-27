/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.ultimatetarget;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.ultimatetarget.UltimateTargetManager;

final class UltimateTargetManager$TargetingType$7
extends UltimateTargetManager.TargetingType {
    static final /* synthetic */ boolean $assertionsDisabled;

    public @Nullable ServerPlayer getPlayer(UltimateTargetManager manager, WitherStormEntity storm, List<ServerPlayer> players, Predicate<Entity> predicate) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - manager.randomizedLastSwitchTime >= (long)(((Integer)WitherStormModConfig.SERVER.randomizedTargetingTime.get()).intValue() * 60 * 1000)) {
            List<UltimateTargetManager.TargetingType> availableTypes;
            if (players.size() <= 1) {
                availableTypes = (List<UltimateTargetManager.TargetingType>)(List)Arrays.asList(NEAREST, RANDOM_STROLL, RANDOM_STROLL_NEAR_PLAYER);
            } else {
                availableTypes = (List<UltimateTargetManager.TargetingType>)(List)Arrays.asList(NEAREST, FARTHEST, GROUP, RANDOM_STROLL, RANDOM_PLAYER);
            }
            UltimateTargetManager.TargetingType lastType = manager.randomizedType;
            do {
                manager.randomizedType = (UltimateTargetManager.TargetingType)availableTypes.get(storm.m_217043_().m_188503_(availableTypes.size()));
            } while (manager.randomizedType == lastType);
            manager.randomizedLastSwitchTime = currentTime;
            UltimateTargetManager.LOGGER.info("RANDOMIZED: Targeting Type has been set to: " + manager.randomizedType);
            if (storm.m_217043_().m_216339_(1, 11) == 1) {
                if (storm.getPhase() >= 4) {
                    if (((Boolean)WitherStormModConfig.SERVER.randomlySpeedUpWithTargetChange.get()).booleanValue()) {
                        manager.accelerate();
                        UltimateTargetManager.LOGGER.info("RANDOMIZED: The Wither Storm will be speeding up!!!");
                    }
                }
            }
        }
        if (!($assertionsDisabled) && (!(manager.randomizedType != null))) {
            throw new AssertionError();
        }
        return manager.randomizedType.getPlayer(manager, storm, players, predicate);
    }

    static {
        $assertionsDisabled = !UltimateTargetManager.class.desiredAssertionStatus();
    }
}
