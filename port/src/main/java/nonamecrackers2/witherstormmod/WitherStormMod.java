package nonamecrackers2.witherstormmod;

import net.neoforged.fml.common.Mod;
import net.neoforged.fml.javafmlmod.FMLJavaModLoadingContext;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCreativeTabs;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEnvironmentalBlocks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEnvironmentalItems;
import nonamecrackers2.witherstormmod.common.init.WitherStormModShapeBlocks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModWoodBlocks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPumpkinBlocks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModOrganicBlocks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModWoodenUtilityBlocks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModUtilityBlocks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSignBlocks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;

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
        WitherStormModPumpkinBlocks.BLOCKS.register(modEventBus);
        WitherStormModPumpkinBlocks.ITEMS.register(modEventBus);
        WitherStormModOrganicBlocks.BLOCKS.register(modEventBus);
        WitherStormModOrganicBlocks.ITEMS.register(modEventBus);
        WitherStormModWoodenUtilityBlocks.BLOCKS.register(modEventBus);
        WitherStormModWoodenUtilityBlocks.ITEMS.register(modEventBus);
        WitherStormModUtilityBlocks.BLOCKS.register(modEventBus);
        WitherStormModUtilityBlocks.ITEMS.register(modEventBus);
        WitherStormModSignBlocks.BLOCKS.register(modEventBus);
        WitherStormModSignBlocks.ITEMS.register(modEventBus);
        WitherStormModItems.ITEMS.register(modEventBus);
    }
}
