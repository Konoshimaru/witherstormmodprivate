package nonamecrackers2.witherstormmod;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCreativeTabs;

@Mod(WitherStormMod.MODID)
public final class WitherStormMod {
    public static final String MODID = "witherstormmod";

    public WitherStormMod(IEventBus modEventBus) {
        WitherStormModBlocks.BLOCKS.register(modEventBus);
        WitherStormModBlocks.ITEMS.register(modEventBus);
        WitherStormModCreativeTabs.TABS.register(modEventBus);
    }
}
