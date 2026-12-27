/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.capability;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import nonamecrackers2.witherstormmod.client.capability.SoundManagersHolder;
import nonamecrackers2.witherstormmod.client.init.WitherStormModClientCapabilities;

public class SoundManagersHolder$Events {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.m_91087_();
        if (event.phase == TickEvent.Phase.START) {
            ClientLevel world = mc.f_91073_;
            if (world != null) {
                if (!mc.m_91104_()) {
                    world.getCapability(WitherStormModClientCapabilities.SOUND_MANAGERS).ifPresent(SoundManagersHolder.Events::lambda$onClientTick$0);
                }
            }
        }
    }
}
