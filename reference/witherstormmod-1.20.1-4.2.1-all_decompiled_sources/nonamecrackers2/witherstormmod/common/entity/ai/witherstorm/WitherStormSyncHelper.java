/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm;

import java.util.Objects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.packet.CreateDebrisMessage;
import nonamecrackers2.witherstormmod.common.packet.CreateLoopingSoundMessage;
import nonamecrackers2.witherstormmod.common.packet.RemoveSoundLoopMessage;
import nonamecrackers2.witherstormmod.common.packet.RemoveStormFromDistantRendererMessage;
import nonamecrackers2.witherstormmod.common.packet.WitherStormToDistantRendererMessage;
import nonamecrackers2.witherstormmod.common.util.WorldUtil;

public class WitherStormSyncHelper {
    @SubscribeEvent
    public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        Player var2 = event.getEntity();
        if (var2 instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer)var2;
            WitherStormSyncHelper.sendWitherStormsToPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangeDimensions(PlayerEvent.PlayerChangedDimensionEvent event) {
        Player var2 = event.getEntity();
        if (var2 instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer)var2;
            WitherStormSyncHelper.sendWitherStormsToPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        Player var2 = event.getEntity();
        if (var2 instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer)var2;
            WitherStormSyncHelper.sendWitherStormsToPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerStartTracking(PlayerEvent.StartTracking event) {
        Entity target = event.getTarget();
        Player var4 = event.getEntity();
        if (var4 instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer)var4;
            if (target instanceof WitherStormEntity) {
                WitherStormEntity storm = (WitherStormEntity)target;
                PacketDistributor.PacketTarget packetTarget = PacketDistributor.PLAYER.with(WitherStormSyncHelper::lambda$onPlayerStartTracking$0 /* captured: player */);
                storm.getPlayDeadManager().sendChanges(packetTarget, false);
                WitherStormModPacketHandlers.MAIN.send(packetTarget, new CreateDebrisMessage(storm, storm.isDeadOrPlayingDead()));
            }
        }
    }

    private static void sendWitherStormsToPlayer(ServerPlayer player) {
        WorldUtil.getAllStorms(player.m_284548_()).forEach(WitherStormSyncHelper::lambda$sendWitherStormsToPlayer$2 /* captured: player */);
    }

    public static void sendWitherStormToClient(PacketDistributor.PacketTarget target, WitherStormEntity storm) {
        WitherStormModPacketHandlers.MAIN.send(target, new WitherStormToDistantRendererMessage(WorldUtil.getStormIds(storm), storm));
        if (storm.shouldPlaySoundLoops()) {
            CreateLoopingSoundMessage message = new CreateLoopingSoundMessage(storm);
            WitherStormModPacketHandlers.MAIN.send(target, message);
        }
        storm.getPlayDeadManager().sendChanges(target, false);
        CreateDebrisMessage message = new CreateDebrisMessage(storm, storm.isDeadOrPlayingDead());
        WitherStormModPacketHandlers.MAIN.send(target, message);
    }

    public static void sendWitherStormToClient(WitherStormEntity storm) {
        Level tmp0 = storm.m_9236_();
        Objects.requireNonNull(tmp0);
        WitherStormSyncHelper.sendWitherStormToClient(PacketDistributor.DIMENSION.with(tmp0::m_46472_), storm);
    }

    public static void removeWitherStorm(PacketDistributor.PacketTarget target, WitherStormEntity storm) {
        WitherStormModPacketHandlers.MAIN.send(target, new RemoveStormFromDistantRendererMessage(WorldUtil.getStormIds(storm), storm));
        if (storm.shouldPlaySoundLoop) {
            RemoveSoundLoopMessage message = new RemoveSoundLoopMessage(storm);
            WitherStormModPacketHandlers.MAIN.send(target, message);
        }
    }

    public static void removeWitherStorm(WitherStormEntity storm) {
        Level tmp0 = storm.m_9236_();
        Objects.requireNonNull(tmp0);
        WitherStormSyncHelper.removeWitherStorm(PacketDistributor.DIMENSION.with(tmp0::m_46472_), storm);
    }
}
