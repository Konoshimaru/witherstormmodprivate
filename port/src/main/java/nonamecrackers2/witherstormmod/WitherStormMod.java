package nonamecrackers2.witherstormmod;

import net.neoforged.fml.common.Mod;
import net.neoforged.fml.javafmlmod.FMLJavaModLoadingContext;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCreativeTabs;

@Mod(WitherStormMod.MODID)
public final class WitherStormMod {
    public static final String MODID = "witherstormmod";

    public WitherStormMod() {
        // NeoForge 1.20.1 uses the legacy FML context access pattern.
        var modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        WitherStormModBlocks.BLOCKS.register(modEventBus);
        WitherStormModBlocks.ITEMS.register(modEventBus);
        WitherStormModCreativeTabs.TABS.register(modEventBus);
        WitherStormModEnvironmentalBlocks.BLOCKS.register(modEventBus);
        WitherStormModEnvironmentalItems.ITEMS.register(modEventBus);
        WitherStormModShapeBlocks.BLOCKS.register(modEventBus);
        WitherStormModShapeBlocks.ITEMS.register(modEventBus);
        WitherStormModWoodBlocks.BLOCKS.register(modEventBus);
        WitherStormModWoodBlocks.ITEMS.register(modEventBus);
    }
}
