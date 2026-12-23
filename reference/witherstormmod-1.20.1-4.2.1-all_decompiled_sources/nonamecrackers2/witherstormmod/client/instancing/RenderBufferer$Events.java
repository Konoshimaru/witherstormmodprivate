/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.instancing;

import net.minecraft.client.Minecraft;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import nonamecrackers2.witherstormmod.client.instancing.RenderBufferer;

public class RenderBufferer$Events {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.m_91087_();
        if (event.phase == TickEvent.Phase.START && !mc.m_91104_() && mc.f_91073_ != null) {
            RenderBufferer.INSTANCE.tick();
        }
    }

    @SubscribeEvent
    public static void onRender(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            RenderBufferer.INSTANCE.renderTick();
        }
    }
}
