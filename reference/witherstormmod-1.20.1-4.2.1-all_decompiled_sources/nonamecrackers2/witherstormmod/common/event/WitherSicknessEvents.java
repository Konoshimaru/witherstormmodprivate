/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.event;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.accessor.LivingEntityAccessor;
import nonamecrackers2.witherstormmod.common.capability.WitherSicknessTracker;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEffects;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.packet.UpdateWitherSicknessTrackerMessage;

public class WitherSicknessEvents {
    @SubscribeEvent
    public static void onWorldTick(TickEvent.LevelTickEvent event) {
        Level var2 = event.level;
        if (var2 instanceof ServerLevel) {
            ServerLevel world = (ServerLevel)var2;
            if (event.phase == TickEvent.Phase.START) {
                List<WitherStormEntity> storms = (List<WitherStormEntity>)(List)Lists.newArrayList();
                Iterator var3 = world.m_8583_().iterator();
                while (true) {
                    if (!var3.hasNext()) break;
                    Entity entity = (Entity)var3.next();
                    if (!(entity instanceof WitherStormEntity)) {
                        continue;
                    }
                    WitherStormEntity storm = (WitherStormEntity)entity;
                    if (storm.getPhase() <= 1) {
                        continue;
                    }
                    storms.add(storm);
                }
                var3 = world.m_8583_().iterator();
                while (true) {
                    if (!var3.hasNext()) break;
                    Entity entity = (Entity)var3.next();
                    if (!(entity instanceof LivingEntity)) {
                        continue;
                    }
                    LivingEntity living = (LivingEntity)entity;
                    living.getCapability(WitherStormModCapabilities.WITHER_SICKNESS_TRACKER).ifPresent(WitherSicknessEvents::lambda$onWorldTick$0 /* captured: storms, living, entity */);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.isWasDeath()) {
            Player original = event.getOriginal();
            Player player = event.getEntity();
            original.reviveCaps();
            LazyOptional<WitherSicknessTracker> optional = (LazyOptional<WitherSicknessTracker>)(LazyOptional)original.getCapability(WitherStormModCapabilities.WITHER_SICKNESS_TRACKER);
            if (optional.isPresent()) {
                WitherSicknessTracker oldTracker = (WitherSicknessTracker)optional.resolve().get();
                player.getCapability(WitherStormModCapabilities.WITHER_SICKNESS_TRACKER).ifPresent(WitherSicknessEvents::lambda$onPlayerClone$1 /* captured: oldTracker, original, player */);
            }
            original.invalidateCaps();
        }
    }

    @SubscribeEvent
    public static void onCheckDespawn(MobSpawnEvent.AllowDespawn event) {
        LivingEntity entity = event.getEntity();
        entity.getCapability(WitherStormModCapabilities.WITHER_SICKNESS_TRACKER).ifPresent(WitherSicknessEvents::lambda$onCheckDespawn$2 /* captured: event */);
        if (entity.m_6095_().equals(EntityType.f_20509_)) {
            if (((Boolean)WitherStormModConfig.COMMON.phantomsOrbitWitherStorm.get()).booleanValue()) {
                List<Phantom> phantoms = (List<Phantom>)(List)entity.m_9236_().m_45976_(Phantom.class, entity.m_20191_().m_82400_(100.0));
                List<WitherStormEntity> storms = (List<WitherStormEntity>)(List)entity.m_9236_().m_45976_(WitherStormEntity.class, entity.m_20191_().m_82400_(100.0));
                if (phantoms.size() < 12) {
                    if (storms.size() >= 1) {
                        event.setResult(Event.Result.DENY);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        UpdateWitherSicknessTrackerMessage message = new UpdateWitherSicknessTrackerMessage(event.getEntity());
        WitherStormModPacketHandlers.MAIN.send(PacketDistributor.PLAYER.with(WitherSicknessEvents::lambda$onPlayerJoin$3 /* captured: event */), message);
    }

    @SubscribeEvent
    public static void onPlayerChangedDimensions(PlayerEvent.PlayerLoggedInEvent event) {
        UpdateWitherSicknessTrackerMessage message = new UpdateWitherSicknessTrackerMessage(event.getEntity());
        WitherStormModPacketHandlers.MAIN.send(PacketDistributor.PLAYER.with(WitherSicknessEvents::lambda$onPlayerChangedDimensions$4 /* captured: event */), message);
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        UpdateWitherSicknessTrackerMessage message = new UpdateWitherSicknessTrackerMessage(event.getEntity());
        WitherStormModPacketHandlers.MAIN.send(PacketDistributor.PLAYER.with(WitherSicknessEvents::lambda$onPlayerRespawn$5 /* captured: event */), message);
    }

    @SubscribeEvent
    public static void onPlayerStartTracking(PlayerEvent.StartTracking event) {
        UpdateWitherSicknessTrackerMessage message = new UpdateWitherSicknessTrackerMessage(event.getTarget());
        WitherStormModPacketHandlers.MAIN.send(PacketDistributor.PLAYER.with(WitherSicknessEvents::lambda$onPlayerStartTracking$6 /* captured: event */), message);
    }

    @SubscribeEvent
    public static void onMobEffectRemove(MobEffectEvent.Remove event) {
        LivingEntity entity = event.getEntity();
        if (((LivingEntityAccessor)entity).hasDeathProtection() && event.getEffect() == WitherStormModEffects.WITHER_SICKNESS.get()) {
            event.setCanceled(true);
        }
    }
}
