package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.Stats;
import nonamecrackers2.witherstormmod.WitherStormMod;

public final class WitherStormModStats {
    public static ResourceLocation INTERACT_WITH_SUPER_BEACON;

    public static void register() {
        INTERACT_WITH_SUPER_BEACON = register("interact_with_super_beacon", StatFormatter.DEFAULT);
    }

    private static ResourceLocation register(String name, StatFormatter formatter) {
        ResourceLocation id = new ResourceLocation(WitherStormMod.MODID, name);
        Registry.register(BuiltInRegistries.CUSTOM_STAT, id, id);
        Stats.CUSTOM.get(id, formatter);
        return id;
    }

    private WitherStormModStats() {}
}
