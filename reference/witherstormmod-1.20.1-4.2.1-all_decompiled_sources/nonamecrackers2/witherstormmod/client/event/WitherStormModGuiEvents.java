/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.event;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import nonamecrackers2.crackerslib.common.compat.CompatHelper;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.client.instancing.RenderBufferer;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;

public class WitherStormModGuiEvents {
    @SubscribeEvent
    public static void onRenderOverlay(CustomizeGuiOverlayEvent.DebugText event) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91066_.f_92063_) {
            List<String> text = (List<String>)(List)event.getRight();
            text.add("");
            text.add("witherstormmod: " + WitherStormMod.getVersion());
            text.add("Buffered Instances: " + RenderBufferer.INSTANCE.getTotalInstances());
            boolean flag = RenderBufferer.shouldUse();
            String s = String.valueOf(flag);
            if (flag) {
                s = ChatFormatting.GREEN + s;
            } else {
                s = ChatFormatting.RED + s;
            }
            text.add("Render Bufferer Active: " + s);
        }
    }

    @SubscribeEvent
    public static void onPlayerJoinLevel(ClientPlayerNetworkEvent.LoggingIn event) {
        if (CompatHelper.isOptifineLoaded() && ((Boolean)WitherStormModConfig.CLIENT.optifineWarning.get()).booleanValue()) {
            Minecraft mc = Minecraft.m_91087_();
            ClickEvent clickEvent = new ClickEvent(ClickEvent.Action.OPEN_URL, "https://github.com/nonamecrackers2/crackers-wither-storm-mod/wiki/Known-Compatibility-Issues");
            mc.f_91065_.m_93076_().m_93785_((Component)Component.m_237115_("chat.witherstormmod.optifine.notice").m_130948_(Style.f_131099_.m_131157_(ChatFormatting.RED).m_131142_(clickEvent)));
            WitherStormModConfig.CLIENT.optifineWarning.set(Boolean.valueOf(false));
        }
    }
}
