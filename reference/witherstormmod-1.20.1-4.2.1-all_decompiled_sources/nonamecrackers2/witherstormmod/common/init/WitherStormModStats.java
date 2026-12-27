/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.Stats;

public class WitherStormModStats {
    public static ResourceLocation INTERACT_WITH_SUPER_BEACON;

    public static void register() {
        INTERACT_WITH_SUPER_BEACON = WitherStormModStats.makeCustomStat("interact_with_super_beacon", StatFormatter.f_12873_);
    }

    private static ResourceLocation makeCustomStat(String id, StatFormatter formatter) {
        ResourceLocation rl = new ResourceLocation("witherstormmod", id);
        Registry.m_122965_(BuiltInRegistries.f_256771_, rl, rl);
        Stats.f_12988_.m_12899_(rl, formatter);
        return rl;
    }
}
