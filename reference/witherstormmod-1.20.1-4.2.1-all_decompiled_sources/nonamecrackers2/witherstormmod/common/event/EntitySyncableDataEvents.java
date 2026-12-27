/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.event;

import java.util.Iterator;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.packet.EntitySyncableDataMessage;
import nonamecrackers2.witherstormmod.common.util.EntitySyncableData;

public class EntitySyncableDataEvents {
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        EntitySyncableDataEvents.sendChanges((ServerPlayer)event.getEntity());
    }

    @SubscribeEvent
    public static void onChangedDimensions(PlayerEvent.PlayerChangedDimensionEvent event) {
        EntitySyncableDataEvents.sendChanges((ServerPlayer)event.getEntity());
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        EntitySyncableDataEvents.sendChanges((ServerPlayer)event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerStartTracking(PlayerEvent.StartTracking event) {
        EntitySyncableDataEvents.sendChanges((ServerPlayer)event.getEntity(), (Entity)event.getTarget());
    }

    public static void sendChanges(ServerPlayer player) {
        ServerLevel world = (ServerLevel)player.m_9236_();
        Iterator var2 = world.m_8583_().iterator();
        while (true) {
            if (!var2.hasNext()) break;
            Entity entity = (Entity)var2.next();
            EntitySyncableDataEvents.sendChanges(player, entity);
        }
    }

    public static void sendChanges(ServerPlayer player, Entity entity) {
        if (entity instanceof EntitySyncableData) {
            EntitySyncableDataMessage message = new EntitySyncableDataMessage(entity.m_19879_(), (EntitySyncableData)entity);
            WitherStormModPacketHandlers.MAIN.send(PacketDistributor.PLAYER.with(EntitySyncableDataEvents::lambda$sendChanges$0 /* captured: player */), message);
        }
    }
}
