/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.packet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.AbstractSuperBeaconMenu;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.WitherStormHead;
import nonamecrackers2.witherstormmod.common.packet.InjureHeadMessage;
import nonamecrackers2.witherstormmod.common.packet.SuperBeaconSetEffectMessage;
import nonamecrackers2.witherstormmod.common.packet.SuperBeaconToggleAreaMessage;
import nonamecrackers2.witherstormmod.common.util.WorldUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WitherStormModMessageHandlerServer {
    public static final Logger LOGGER = LogManager.getLogger();

    public static void processInjureHeadMessage(InjureHeadMessage message, ServerPlayer player) {
        ServerLevel world = player.m_284548_();
        double pickRange = player.m_21051_((Attribute)ForgeMod.BLOCK_REACH.get()).m_22135_();
        Vec3 pos = player.m_20299_(1f);
        Vec3 eye = player.m_20252_(1f);
        Vec3 reach = pos.m_82520_(eye.f_82479_ * pickRange, eye.f_82480_ * pickRange, eye.f_82481_ * pickRange);
        Entity entity = world.m_6815_(message.getEntityID());
        int headIndex = message.getHead();
        if (entity instanceof WitherStormEntity) {
            WitherStormEntity storm = (WitherStormEntity)entity;
            WitherStormHead head = storm.getHeadManager().getHead(headIndex);
            if (storm.tractorBeamActive(headIndex)) {
                if (WorldUtil.checkForIntersect((AABB)head.getBoundingBox(), pos, reach)) {
                    if (head.getHeadInjureAttemptCooldown() <= 0 && head.getHeadInjuryTicks() <= 0) {
                        head.setHeadInjureAttemptCooldown(20);
                        if (head.checkAndCountAttack()) {
                            head.hurt(player, storm.getHeadManager().getHeadInjuryTime());
                        }
                        player.m_6330_(SoundEvents.f_12313_, (SoundSource)player.m_5720_(), 1f, 1f);
                    } else {
                        player.m_6330_(SoundEvents.f_12318_, (SoundSource)player.m_5720_(), 1f, 1f);
                    }
                }
            }
        } else {
            LOGGER.warn("Received entity " + entity + " that is not an instance of WitherStormEntity");
        }
    }

    public static void processSuperBeaconSetEffectMessage(SuperBeaconSetEffectMessage message, ServerPlayer player) {
        AbstractContainerMenu var3 = player.f_36096_;
        if (var3 instanceof AbstractSuperBeaconMenu) {
            AbstractSuperBeaconMenu menu = (AbstractSuperBeaconMenu)var3;
            MobEffect effect = MobEffect.m_19453_(message.getEffectId());
            if (menu.getCooldown() == 0 || effect == null) {
                if (effect != null && effect != menu.getPrimaryEffect()) {
                    menu.doPowerUp(player);
                    menu.activateCooldown(200);
                }
                menu.updateEffects(message.getEffectId());
            }
        }
    }

    public static void processSuperBeaconToggleAreaMessage(SuperBeaconToggleAreaMessage message, ServerPlayer player) {
        AbstractContainerMenu var3 = player.f_36096_;
        if (var3 instanceof AbstractSuperBeaconMenu) {
            AbstractSuperBeaconMenu menu = (AbstractSuperBeaconMenu)var3;
            menu.setShowArea(message.shouldShowArea());
        }
    }
}
