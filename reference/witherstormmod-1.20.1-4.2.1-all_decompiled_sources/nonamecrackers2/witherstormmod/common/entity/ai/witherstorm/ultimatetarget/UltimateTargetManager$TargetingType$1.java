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
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.ultimatetarget.UltimateTargetManager;

final class UltimateTargetManager$TargetingType$1
extends UltimateTargetManager.TargetingType {
    public @Nullable ServerPlayer getPlayer(UltimateTargetManager manager, WitherStormEntity storm, List<ServerPlayer> players, Predicate<Entity> predicate) {
        double d0 = -1.0;
        ServerPlayer closest = null;
        Iterator var8 = players.iterator();
        while (true) {
            if (!var8.hasNext()) break;
            ServerPlayer player = (ServerPlayer)var8.next();
            if (!predicate.test(player)) {
                continue;
            }
            double d1 = player.m_20280_(storm);
            if (d1 < d0 || d0 == -1.0) {
                d0 = player.m_20280_(storm);
                closest = player;
            }
        }
        return closest;
    }
}
