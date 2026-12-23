package nonamecrackers2.witherstormmod;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import nonamecrackers2.witherstormmod.common.init.*;

@Mod(WitherStormMod.MODID)
public final class WitherStormMod {
    public static final String MODID = "witherstormmod";
    public WitherStormMod() {
        WitherStormModStats.register();
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        WitherStormModBlocks.BLOCKS.register(bus);
        WitherStormModBeaconBlocks.BLOCKS.register(bus);
        WitherStormModBeaconBlocks.ITEMS.register(bus);
        WitherStormModBlocks.ITEMS.register(bus);
        WitherStormModCreativeTabs.TABS.register(bus);
        WitherStormModEnvironmentalBlocks.BLOCKS.register(bus);
        WitherStormModEnvironmentalItems.ITEMS.register(bus);
        WitherStormModShapeBlocks.BLOCKS.register(bus);
        WitherStormModShapeBlocks.ITEMS.register(bus);
        WitherStormModWoodBlocks.BLOCKS.register(bus);
        WitherStormModWoodBlocks.ITEMS.register(bus);
        WitherStormModPumpkinBlocks.BLOCKS.register(bus);
        WitherStormModPumpkinBlocks.ITEMS.register(bus);
        WitherStormModOrganicBlocks.BLOCKS.register(bus);
        WitherStormModOrganicBlocks.ITEMS.register(bus);
        WitherStormModWoodenUtilityBlocks.BLOCKS.register(bus);
        WitherStormModWoodenUtilityBlocks.ITEMS.register(bus);
        WitherStormModUtilityBlocks.BLOCKS.register(bus);
        WitherStormModUtilityBlocks.ITEMS.register(bus);
        WitherStormModSignBlocks.BLOCKS.register(bus);
        WitherStormModSignBlocks.ITEMS.register(bus);
        WitherStormModItems.ITEMS.register(bus);
        WitherStormModBlockEntityTypes.TYPES.register(bus);
        WitherStormModMenuTypes.TYPES.register(bus);
        WitherStormModSounds.SOUNDS.register(bus);
        WitherStormModRecipeTypes.TYPES.register(bus);
        WitherStormModRecipeSerializers.SERIALIZERS.register(bus);
        WitherStormModParticleTypes.PARTICLE_TYPES.register(bus);
    }
}