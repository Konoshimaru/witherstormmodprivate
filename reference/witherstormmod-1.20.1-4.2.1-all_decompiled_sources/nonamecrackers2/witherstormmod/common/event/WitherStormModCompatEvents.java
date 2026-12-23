/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.event;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;

public class WitherStormModCompatEvents {
    @SubscribeEvent
    public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        Player var2 = event.getEntity();
        if (var2 instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer)var2;
            ServerLevel level = player.m_284548_();
            if (((Boolean)WitherStormModConfig.SERVER.flyingDisabledWarning.get()).booleanValue()) {
                if (!level.m_7654_().m_129915_()) {
                    if (player.m_20310_(2)) {
                        player.m_213846_((Component)Component.m_237115_("chat.witherstormmod.flyingDisabled.notice").m_130940_(ChatFormatting.RED));
                        WitherStormModConfig.SERVER.flyingDisabledWarning.set(Boolean.valueOf(false));
                    }
                }
            }
        }
    }
}
