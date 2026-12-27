/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.ultimatetarget;

import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.ultimatetarget.UltimateTargetManager;

final class UltimateTargetManager$TargetingType$2
extends UltimateTargetManager.TargetingType {
    public @Nullable ServerPlayer getPlayer(UltimateTargetManager manager, WitherStormEntity storm, List<ServerPlayer> players, Predicate<Entity> predicate) {
        long currentTime = System.currentTimeMillis();
        long timeThreshold = (long)(((Integer)WitherStormModConfig.SERVER.farthestTargetingTime.get()).intValue() * 60 * 1000);
        ServerPlayer farthestPlayer = manager.farthestPlayer != null ? (ServerPlayer)storm.m_9236_().m_46003_(manager.farthestPlayer) : null;
        if (currentTime - manager.farthestLastSwitchTime >= timeThreshold || farthestPlayer == null) {
            double d0 = -1.0;
            Iterator var12 = players.iterator();
            while (true) {
                if (!var12.hasNext()) break;
                ServerPlayer player = (ServerPlayer)var12.next();
                if (!predicate.test(player)) {
                    continue;
                }
                double d1 = player.m_20280_(storm);
                if (d1 > d0 || d0 == -1.0) {
                    d0 = player.m_20280_(storm);
                    manager.farthestPlayer = player.m_20148_();
                    farthestPlayer = player;
                    UltimateTargetManager.LOGGER.info("FARTHEST: Farthest Player was " + player + ", Going to them for " + WitherStormModConfig.SERVER.farthestTargetingTime.get() + " minute(s)");
                }
            }
            manager.farthestLastSwitchTime = currentTime;
        }
        return farthestPlayer;
    }
}
