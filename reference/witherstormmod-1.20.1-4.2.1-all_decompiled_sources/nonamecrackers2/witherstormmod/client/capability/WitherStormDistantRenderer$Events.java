/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.capability;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import nonamecrackers2.witherstormmod.client.capability.WitherStormDistantRenderer;
import nonamecrackers2.witherstormmod.client.init.WitherStormModClientCapabilities;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;

public class WitherStormDistantRenderer$Events {
    @SubscribeEvent
    public static void renderTickDistantRenderer(RenderLevelStageEvent event) {
        if (event.getStage().equals(RenderLevelStageEvent.Stage.AFTER_PARTICLES)) {
            WitherStormDistantRenderer.Events.render((PoseStack)event.getPoseStack(), event.getPartialTick());
        }
    }

    @SubscribeEvent
    public static void clientTickDistantRenderer(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.m_91087_();
        if (event.phase == TickEvent.Phase.START) {
            ClientLevel world = mc.f_91073_;
            if (world != null) {
                world.getCapability(WitherStormModClientCapabilities.DISTANT_RENDERER).ifPresent(WitherStormDistantRenderer.Events::lambda$clientTickDistantRenderer$0 /* captured: mc */);
            }
        }
    }

    public static void render(PoseStack stack, float partialTicks) {
        if (((Boolean)WitherStormModConfig.CLIENT.distantRenderer.get()).booleanValue()) {
            Minecraft mc = Minecraft.m_91087_();
            ClientLevel world = mc.f_91073_;
            world.getCapability(WitherStormModClientCapabilities.DISTANT_RENDERER).ifPresent(WitherStormDistantRenderer.Events::lambda$render$1 /* captured: mc, partialTicks, stack */);
        }
    }
}
