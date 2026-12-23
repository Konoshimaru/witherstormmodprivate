/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.event;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.AbstractSuperBeaconMenu;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.packet.SuperBeaconValidEffectsMessage;

public class SuperBeaconEvents {
    @SubscribeEvent
    public static void onPlayerOpenContainer(PlayerContainerEvent.Open event) {
        AbstractContainerMenu var2 = event.getContainer();
        if (var2 instanceof AbstractSuperBeaconMenu) {
            AbstractSuperBeaconMenu menu = (AbstractSuperBeaconMenu)var2;
            WitherStormModPacketHandlers.MAIN.send(PacketDistributor.PLAYER.with(SuperBeaconEvents::lambda$onPlayerOpenContainer$0 /* captured: event */), new SuperBeaconValidEffectsMessage(menu.getValidEffects()));
        }
    }
}
