/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.event;

import java.util.Iterator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities;

public class ClientWitherSicknessEvents {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            Minecraft mc = Minecraft.m_91087_();
            ClientLevel world = mc.f_91073_;
            if (world != null) {
                if (!mc.m_91104_()) {
                    Iterator var3 = world.m_104735_().iterator();
                    while (true) {
                        if (!var3.hasNext()) break;
                        Entity entity = (Entity)var3.next();
                        if (!(entity instanceof LivingEntity)) {
                            continue;
                        }
                        LivingEntity living = (LivingEntity)entity;
                        living.getCapability(WitherStormModCapabilities.WITHER_SICKNESS_TRACKER).ifPresent(ClientWitherSicknessEvents::lambda$onClientTick$0);
                    }
                }
            }
        }
    }
}
