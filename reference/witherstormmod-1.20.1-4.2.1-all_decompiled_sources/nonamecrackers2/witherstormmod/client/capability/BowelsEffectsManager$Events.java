/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.capability;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.client.capability.BowelsEffectsManager;
import nonamecrackers2.witherstormmod.client.init.WitherStormModClientCapabilities;
import nonamecrackers2.witherstormmod.common.util.BowelsSpecialEffects;

public class BowelsEffectsManager$Events {
    @SubscribeEvent
    public static void tickAmbience(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.m_91087_();
        if (event.phase == TickEvent.Phase.END) {
            ClientLevel world = mc.f_91073_;
            if (world != null) {
                if (!mc.m_91104_()) {
                    world.getCapability(WitherStormModClientCapabilities.BOWELS_EFFECTS_MANAGER).ifPresent(BowelsEffectsManager.Events::lambda$tickAmbience$0);
                }
            }
        }
    }

    public static void registerSpecialEffects(RegisterDimensionSpecialEffectsEvent event) {
        event.register((ResourceLocation)WitherStormMod.id("bowels"), new BowelsSpecialEffects());
    }
}
