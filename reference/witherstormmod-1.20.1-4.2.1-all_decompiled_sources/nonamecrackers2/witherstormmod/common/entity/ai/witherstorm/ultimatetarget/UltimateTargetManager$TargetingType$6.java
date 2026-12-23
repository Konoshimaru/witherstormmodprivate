/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.ultimatetarget;

import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.ultimatetarget.UltimateTargetManager;

final class UltimateTargetManager$TargetingType$6
extends UltimateTargetManager.TargetingType {
    public @Nullable ServerPlayer getPlayer(UltimateTargetManager manager, WitherStormEntity storm, List<ServerPlayer> players, Predicate<Entity> predicate) {
        long currentTime = System.currentTimeMillis();
        long timeThreshold = 300000L;
        ServerPlayer randomPlayer = manager.randomPlayer != null ? (ServerPlayer)storm.m_9236_().m_46003_(manager.randomPlayer) : null;
        if (currentTime - manager.randomPlayerLastSwitchTime >= timeThreshold || randomPlayer == null) {
            Random random = new Random();
            List<ServerPlayer> survivalPlayers = players.stream().filter(UltimateTargetManager.TargetingType.6::lambda$getPlayer$0).filter(predicate).toList();
            if (!survivalPlayers.isEmpty()) {
                int randomizer = random.nextInt(survivalPlayers.size());
                randomPlayer = (ServerPlayer)survivalPlayers.get(randomizer);
                manager.randomPlayer = randomPlayer.m_20148_();
                UltimateTargetManager.LOGGER.info("RANDOM_PLAYER: Chose a player: " + randomPlayer + ", Going to them for 5 minutes");
            } else {
                ServerPlayer nearestPlayer = NEAREST.getPlayer(manager, storm, players, predicate);
                if (nearestPlayer != null) {
                    manager.randomPlayer = nearestPlayer.m_20148_();
                    randomPlayer = nearestPlayer;
                    UltimateTargetManager.LOGGER.info("RANDOM_PLAYER: Couldn't find a valid player in Survival, changing to NEAREST for 5 minutes");
                }
            }
            manager.randomPlayerLastSwitchTime = currentTime;
        }
        return randomPlayer;
    }
}
