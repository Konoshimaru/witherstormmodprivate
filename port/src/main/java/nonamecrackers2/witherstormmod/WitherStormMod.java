package nonamecrackers2.witherstormmod;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;

@Mod(WitherStormMod.MODID)
public final class WitherStormMod {
    public static final String MODID = "witherstormmod";

    public WitherStormMod(IEventBus modEventBus) {
        WitherStormModBlocks.BLOCKS.register(modEventBus);
        WitherStormModBlocks.ITEMS.register(modEventBus);
        modEventBus.addListener(this::addCreative);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.BUILDING_BLOCKS)) {
            event.accept(WitherStormModBlocks.TAINTED_FLESH_BLOCK_ITEM.get());
        }
    }
}
