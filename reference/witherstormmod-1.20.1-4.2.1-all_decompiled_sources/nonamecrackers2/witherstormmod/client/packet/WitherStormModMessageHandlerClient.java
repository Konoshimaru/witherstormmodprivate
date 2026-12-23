/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.packet;

import com.ibm.icu.impl.locale.XCldrStub;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.LazyOptional;
import nonamecrackers2.witherstormmod.client.audio.bosstheme.BossThemeManager;
import nonamecrackers2.witherstormmod.client.capability.WitherStormDistantRenderer;
import nonamecrackers2.witherstormmod.client.capability.WitherStormLoopingSoundManager;
import nonamecrackers2.witherstormmod.client.gui.menu.SuperBeaconScreen;
import nonamecrackers2.witherstormmod.client.init.WitherStormModClientCapabilities;
import nonamecrackers2.witherstormmod.common.entity.FormidibombEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.PlayDeadManager;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.HeadManager;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEffects;
import nonamecrackers2.witherstormmod.common.packet.BlindScreenMessage;
import nonamecrackers2.witherstormmod.common.packet.CreateDebrisMessage;
import nonamecrackers2.witherstormmod.common.packet.CreateLoopingSoundMessage;
import nonamecrackers2.witherstormmod.common.packet.DistantRendererMessage;
import nonamecrackers2.witherstormmod.common.packet.EntitySyncableDataMessage;
import nonamecrackers2.witherstormmod.common.packet.FormidibombExplosionMessage;
import nonamecrackers2.witherstormmod.common.packet.GlobalSoundMessage;
import nonamecrackers2.witherstormmod.common.packet.NotifyHeadInjuryMessage;
import nonamecrackers2.witherstormmod.common.packet.OnHeadAttackedMessage;
import nonamecrackers2.witherstormmod.common.packet.PlayAdditionalLoopingSoundMessage;
import nonamecrackers2.witherstormmod.common.packet.PlayerMotionMessage;
import nonamecrackers2.witherstormmod.common.packet.RemoveAdditionalLoopingSoundMessage;
import nonamecrackers2.witherstormmod.common.packet.RemoveDistantSuperBeaconMessage;
import nonamecrackers2.witherstormmod.common.packet.RemoveSoundLoopMessage;
import nonamecrackers2.witherstormmod.common.packet.RemoveStormFromDistantRendererMessage;
import nonamecrackers2.witherstormmod.common.packet.ShakeScreenMessage;
import nonamecrackers2.witherstormmod.common.packet.StormAttributesMessage;
import nonamecrackers2.witherstormmod.common.packet.StormMetadataMessage;
import nonamecrackers2.witherstormmod.common.packet.StormSoundPositionMessage;
import nonamecrackers2.witherstormmod.common.packet.StormTeleportMessage;
import nonamecrackers2.witherstormmod.common.packet.SuperBeaconValidEffectsMessage;
import nonamecrackers2.witherstormmod.common.packet.UpdateDamagingProjectileMessage;
import nonamecrackers2.witherstormmod.common.packet.UpdateDistantSuperBeaconMessage;
import nonamecrackers2.witherstormmod.common.packet.UpdateEffectInstanceMessage;
import nonamecrackers2.witherstormmod.common.packet.UpdatePlayDeadManagerMessage;
import nonamecrackers2.witherstormmod.common.packet.UpdateStormHeadLookMessage;
import nonamecrackers2.witherstormmod.common.packet.UpdateStormPositionMessage;
import nonamecrackers2.witherstormmod.common.packet.UpdateStormVelocityMessage;
import nonamecrackers2.witherstormmod.common.packet.UpdateWitherSicknessTrackerMessage;
import nonamecrackers2.witherstormmod.common.packet.WitherStormToDistantRendererMessage;
import nonamecrackers2.witherstormmod.common.util.EntitySyncableData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WitherStormModMessageHandlerClient {
    public static final Logger LOGGER = LogManager.getLogger();

    public static void processGlobalSoundMessage(GlobalSoundMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer player = mc.f_91074_;
        if (player != null) {
            player.m_6330_((SoundEvent)message.getSoundEvent(), SoundSource.HOSTILE, message.getVolume(), message.getPitch());
        }
    }

    public static void processPlayerMotionMessage(PlayerMotionMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        Entity vehicle = mc.f_91074_.m_20202_();
        if (mc.f_91074_.m_20159_()) {
            vehicle.m_20256_((Vec3)message.getMotion());
        } else {
            mc.f_91074_.m_20256_((Vec3)message.getMotion());
        }
    }

    public static void processWitherStormToDistantRendererMessage(WitherStormToDistantRendererMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel world = mc.f_91073_;
        WitherStormModMessageHandlerClient.purgeNonApplicable(world, message);
        ((LazyOptional<WitherStormDistantRenderer>)(LazyOptional)WitherStormModMessageHandlerClient.getDistantRenderer(world)).ifPresent(WitherStormModMessageHandlerClient::lambda$processWitherStormToDistantRendererMessage$0 /* captured: message, mc */);
    }

    public static void processRemoveStormFromDistantRendererMessage(RemoveStormFromDistantRendererMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel world = mc.f_91073_;
        WitherStormModMessageHandlerClient.purgeNonApplicable(world, message);
        ((LazyOptional<WitherStormDistantRenderer>)(LazyOptional)WitherStormModMessageHandlerClient.getDistantRenderer(world)).ifPresent(WitherStormModMessageHandlerClient::lambda$processRemoveStormFromDistantRendererMessage$1 /* captured: message */);
    }

    public static void processUpdateStormPositionMessage(UpdateStormPositionMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel world = mc.f_91073_;
        WitherStormModMessageHandlerClient.purgeNonApplicable(world, message);
        ((LazyOptional<WitherStormDistantRenderer>)(LazyOptional)WitherStormModMessageHandlerClient.getDistantRenderer(world)).ifPresent(WitherStormModMessageHandlerClient::lambda$processUpdateStormPositionMessage$2 /* captured: message */);
    }

    public static void processStormTeleportMessage(StormTeleportMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel world = mc.f_91073_;
        WitherStormModMessageHandlerClient.purgeNonApplicable(world, message);
        ((LazyOptional<WitherStormDistantRenderer>)(LazyOptional)WitherStormModMessageHandlerClient.getDistantRenderer(world)).ifPresent(WitherStormModMessageHandlerClient::lambda$processStormTeleportMessage$3 /* captured: message, world */);
    }

    public static void processUpdateStormVelocityMessage(UpdateStormVelocityMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel world = mc.f_91073_;
        WitherStormModMessageHandlerClient.purgeNonApplicable(world, message);
        ((LazyOptional<WitherStormDistantRenderer>)(LazyOptional)WitherStormModMessageHandlerClient.getDistantRenderer(world)).ifPresent(WitherStormModMessageHandlerClient::lambda$processUpdateStormVelocityMessage$4 /* captured: message */);
    }

    public static void processUpdateStormHeadLookMessage(UpdateStormHeadLookMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel world = mc.f_91073_;
        WitherStormModMessageHandlerClient.purgeNonApplicable(world, message);
        ((LazyOptional<WitherStormDistantRenderer>)(LazyOptional)WitherStormModMessageHandlerClient.getDistantRenderer(world)).ifPresent(WitherStormModMessageHandlerClient::lambda$processUpdateStormHeadLookMessage$5 /* captured: message */);
    }

    public static void processStormMetadataMessage(StormMetadataMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel world = mc.f_91073_;
        WitherStormModMessageHandlerClient.purgeNonApplicable(world, message);
        ((LazyOptional<WitherStormDistantRenderer>)(LazyOptional)WitherStormModMessageHandlerClient.getDistantRenderer(world)).ifPresent(WitherStormModMessageHandlerClient::lambda$processStormMetadataMessage$6 /* captured: message */);
    }

    public static void processStormAttributesMessage(StormAttributesMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel world = mc.f_91073_;
        WitherStormModMessageHandlerClient.purgeNonApplicable(world, message);
        ((LazyOptional<WitherStormDistantRenderer>)(LazyOptional)WitherStormModMessageHandlerClient.getDistantRenderer(world)).ifPresent(WitherStormModMessageHandlerClient::lambda$processStormAttributesMessage$7 /* captured: message */);
    }

    public static void processCreateLoopingSoundMessage(CreateLoopingSoundMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel world = mc.f_91073_;
        ((LazyOptional<WitherStormLoopingSoundManager>)(LazyOptional)WitherStormModMessageHandlerClient.getLoopingSoundManager(world)).ifPresent(WitherStormModMessageHandlerClient::lambda$processCreateLoopingSoundMessage$8 /* captured: mc, message */);
    }

    public static void processStormSoundPositionMessage(StormSoundPositionMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel world = mc.f_91073_;
        ((LazyOptional<WitherStormLoopingSoundManager>)(LazyOptional)WitherStormModMessageHandlerClient.getLoopingSoundManager(world)).ifPresent(WitherStormModMessageHandlerClient::lambda$processStormSoundPositionMessage$9 /* captured: message, mc */);
    }

    public static void processRemoveSoundLoopMessage(RemoveSoundLoopMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel world = mc.f_91073_;
        ((LazyOptional<WitherStormLoopingSoundManager>)(LazyOptional)WitherStormModMessageHandlerClient.getLoopingSoundManager(world)).ifPresent(WitherStormModMessageHandlerClient::lambda$processRemoveSoundLoopMessage$10 /* captured: message */);
    }

    public static void processNotifyHeadInjuryMessage(NotifyHeadInjuryMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        WitherStormEntity entity = (WitherStormEntity)mc.f_91073_.m_6815_(message.getEntityID());
        if (entity != null) {
            HeadManager manager = entity.getHeadManager();
            manager.getHead(message.getHead()).hurt(null, manager.getHeadInjuryTime());
        }
    }

    public static void processUpdateEffectInstanceMessage(UpdateEffectInstanceMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        Entity entity = mc.f_91073_.m_6815_(message.getEntityID());
        if (entity instanceof LivingEntity) {
            LivingEntity living = (LivingEntity)entity;
            MobEffectInstance effect = living.m_21124_((MobEffect)WitherStormModEffects.WITHER_SICKNESS.get());
            if (effect != null) {
                MobEffectInstance newEffect = new MobEffectInstance((MobEffect)WitherStormModEffects.WITHER_SICKNESS.get(), message.getDuration(), message.getAmplifier());
                effect.m_19558_(newEffect);
            }
        }
    }

    public static void processUpdateWitherSicknessTrackerMessage(UpdateWitherSicknessTrackerMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel world = mc.f_91073_;
        Entity entity = world.m_6815_(message.getId());
        if (entity != null) {
            entity.getCapability(WitherStormModCapabilities.WITHER_SICKNESS_TRACKER).ifPresent(WitherStormModMessageHandlerClient::lambda$processUpdateWitherSicknessTrackerMessage$11 /* captured: message */);
        }
    }

    public static void processUpdatePlayDeadManagerMessage(UpdatePlayDeadManagerMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel world = mc.f_91073_;
        Entity entity = world.m_6815_(message.getEntityID());
        if (entity != null && entity instanceof WitherStormEntity) {
            WitherStormEntity storm = (WitherStormEntity)entity;
            WitherStormModMessageHandlerClient.updatePlayDeadManager((PlayDeadManager)storm.getPlayDeadManager(), message);
        }
        ((LazyOptional<WitherStormDistantRenderer>)(LazyOptional)WitherStormModMessageHandlerClient.getDistantRenderer(world)).ifPresent(WitherStormModMessageHandlerClient::lambda$processUpdatePlayDeadManagerMessage$12 /* captured: message */);
    }

    private static void updatePlayDeadManager(PlayDeadManager manager, UpdatePlayDeadManagerMessage message) {
        if (!message.shouldUpdateTick()) {
            manager.setState((PlayDeadManager.State)message.getState());
            manager.setTicksSinceRevival(message.getTicksSinceRevival());
        }
        manager.setRecentlyRevived(message.hasRecentlyBeenRevived());
        manager.setTickAmount(message.getTicks());
        manager.setRevivalPlayerProtectionTime(message.getRevivalPlayerProtectionTime());
    }

    public static void processCreateDebrisMessage(CreateDebrisMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel world = mc.f_91073_;
        Entity entity = world.m_6815_(message.getEntityID());
        if (entity != null && entity instanceof WitherStormEntity) {
            WitherStormEntity storm = (WitherStormEntity)entity;
            storm.createDebrisClusters(message.isDebrisHidden());
            storm.createDebrisRings(message.isDebrisHidden());
        }
        ((LazyOptional<WitherStormDistantRenderer>)(LazyOptional)WitherStormModMessageHandlerClient.getDistantRenderer(world)).ifPresent(WitherStormModMessageHandlerClient::lambda$processCreateDebrisMessage$13 /* captured: message */);
    }

    public static void processEntitySyncableDataMessage(EntitySyncableDataMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel world = mc.f_91073_;
        Entity entity = world.m_6815_(message.getId());
        if (entity != null && entity instanceof EntitySyncableData) {
            EntitySyncableData syncable = (EntitySyncableData)entity;
            syncable.readData((FriendlyByteBuf)message.getBuffer());
        }
    }

    public static void processPlayAdditionalLoopingSoundMessage(PlayAdditionalLoopingSoundMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel world = mc.f_91073_;
        ((LazyOptional<WitherStormLoopingSoundManager>)(LazyOptional)WitherStormModMessageHandlerClient.getLoopingSoundManager(world)).ifPresent(WitherStormModMessageHandlerClient::lambda$processPlayAdditionalLoopingSoundMessage$14 /* captured: message, world */);
    }

    public static void processRemoveAdditionalLoopingSoundMessage(RemoveAdditionalLoopingSoundMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel world = mc.f_91073_;
        ((LazyOptional<WitherStormLoopingSoundManager>)(LazyOptional)WitherStormModMessageHandlerClient.getLoopingSoundManager(world)).ifPresent(WitherStormModMessageHandlerClient::lambda$processRemoveAdditionalLoopingSoundMessage$15 /* captured: message */);
    }

    public static void processShakeScreenMessage(ShakeScreenMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        mc.f_91074_.getCapability(WitherStormModClientCapabilities.CAMERA_SHAKER).ifPresent(WitherStormModMessageHandlerClient::lambda$processShakeScreenMessage$16 /* captured: message */);
    }

    public static void processFormidibombExplosionMessage(FormidibombExplosionMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel world = mc.f_91073_;
        Entity entity = world.m_6815_(message.getId());
        FormidibombEntity.explode(world, entity, message.getRadius(), message.getSquish(), message.getX(), message.getY(), message.getZ());
        mc.f_91074_.getCapability(WitherStormModClientCapabilities.CAMERA_SHAKER).ifPresent(WitherStormModMessageHandlerClient::lambda$processFormidibombExplosionMessage$17);
        if (Math.sqrt(mc.f_91074_.m_20275_(message.getX(), message.getY(), message.getZ())) <= 250.0) {
            mc.f_91074_.getCapability(WitherStormModClientCapabilities.SCREEN_BLINDER).ifPresent(WitherStormModMessageHandlerClient::lambda$processFormidibombExplosionMessage$18);
        }
        ((LazyOptional<BossThemeManager>)(LazyOptional)WitherStormModMessageHandlerClient.getBossThemeManager(world)).ifPresent(WitherStormModMessageHandlerClient::lambda$processFormidibombExplosionMessage$19);
    }

    public static void processUpdateDamagingProjectileMessage(UpdateDamagingProjectileMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel world = mc.f_91073_;
        Entity entity = world.m_6815_(message.getEntityId());
        if (entity instanceof AbstractHurtingProjectile) {
            AbstractHurtingProjectile projectile = (AbstractHurtingProjectile)entity;
            projectile.f_36813_ = message.getXPower();
            projectile.f_36814_ = message.getYPower();
            projectile.f_36815_ = message.getZPower();
        }
    }

    public static void processBlindScreenMessage(BlindScreenMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        mc.f_91074_.getCapability(WitherStormModClientCapabilities.SCREEN_BLINDER).ifPresent(WitherStormModMessageHandlerClient::lambda$processBlindScreenMessage$20 /* captured: message */);
    }

    public static void processSuperBeaconValidEffectsMessage(SuperBeaconValidEffectsMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        Screen var3 = mc.f_91080_;
        if (var3 instanceof SuperBeaconScreen) {
            SuperBeaconScreen screen = (SuperBeaconScreen)var3;
            screen.setValidEffects((Set)XCldrStub.ImmutableSet.copyOf(message.getEffects()));
        }
    }

    public static void processUpdateDistantSuperBeaconMessage(UpdateDistantSuperBeaconMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        ((LazyOptional<WitherStormDistantRenderer>)(LazyOptional)WitherStormModMessageHandlerClient.getDistantRenderer(mc.f_91073_)).ifPresent(WitherStormModMessageHandlerClient::lambda$processUpdateDistantSuperBeaconMessage$21 /* captured: message */);
    }

    public static void processRemoveDistantSuperBeaconMessage(RemoveDistantSuperBeaconMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        ((LazyOptional<WitherStormDistantRenderer>)(LazyOptional)WitherStormModMessageHandlerClient.getDistantRenderer(mc.f_91073_)).ifPresent(WitherStormModMessageHandlerClient::lambda$processRemoveDistantSuperBeaconMessage$22 /* captured: message */);
    }

    public static void processOnHeadAttackedMessage(OnHeadAttackedMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        Entity entity = mc.f_91073_.m_6815_(message.getEntityId());
        if (entity instanceof WitherStormEntity) {
            WitherStormEntity storm = (WitherStormEntity)entity;
            storm.getHeadManager().getHead(message.getHeadIndex()).handleHeadAttackedOnClient();
        }
    }

    private static LazyOptional<WitherStormDistantRenderer> getDistantRenderer(ClientLevel world) {
        return (LazyOptional<WitherStormDistantRenderer>)(LazyOptional)world.getCapability(WitherStormModClientCapabilities.DISTANT_RENDERER);
    }

    private static LazyOptional<WitherStormLoopingSoundManager> getLoopingSoundManager(ClientLevel world) {
        return (LazyOptional<WitherStormLoopingSoundManager>)(LazyOptional)world.getCapability(WitherStormModClientCapabilities.LOOPING_MANAGER);
    }

    private static LazyOptional<BossThemeManager> getBossThemeManager(ClientLevel world) {
        return (LazyOptional<BossThemeManager>)(LazyOptional)world.getCapability(WitherStormModClientCapabilities.BOSS_THEME_MANAGER);
    }

    private static void purgeNonApplicable(ClientLevel level, DistantRendererMessage message) {
        ((LazyOptional<WitherStormDistantRenderer>)(LazyOptional)WitherStormModMessageHandlerClient.getDistantRenderer(level)).ifPresent(WitherStormModMessageHandlerClient::lambda$purgeNonApplicable$23 /* captured: message */);
    }
}
