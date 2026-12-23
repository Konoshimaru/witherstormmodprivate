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
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.phys.AABB;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.ultimatetarget.UltimateTargetManager;

final class UltimateTargetManager$TargetingType$3
extends UltimateTargetManager.TargetingType {
    public @Nullable ServerPlayer getPlayer(UltimateTargetManager manager, WitherStormEntity storm, List<ServerPlayer> players, Predicate<Entity> predicate) {
        double size = -1.0;
        ServerPlayer toTarget = null;
        Iterator var8 = players.iterator();
        while (true) {
            if (!var8.hasNext()) break;
            ServerPlayer player = (ServerPlayer)var8.next();
            if (!predicate.test(player)) {
                continue;
            }
            AABB box = player.m_20191_().m_82400_(20.0);
            List<ServerPlayer> nearby = (List<ServerPlayer>)(List)storm.m_9236_().m_6443_(ServerPlayer.class, box, EntitySelector.f_20403_.and(EntitySelector.f_20408_));
            if ((double)nearby.size() <= size) {
                continue;
            }
            size = (double)nearby.size();
            toTarget = player;
        }
        return toTarget;
    }
}
