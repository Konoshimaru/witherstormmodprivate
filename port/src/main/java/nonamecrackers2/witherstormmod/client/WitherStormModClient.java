package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import nonamecrackers2.witherstormmod.client.dimension.BowelsFogColorConfig;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import nonamecrackers2.witherstormmod.client.particle.PhlegmBlockParticle;
import nonamecrackers2.witherstormmod.client.dimension.BowelsSpecialEffects;
import nonamecrackers2.witherstormmod.client.renderer.WitheredBeaconRenderer;
import nonamecrackers2.witherstormmod.client.renderer.WitheredSupportBeaconRenderer;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEnvironmentalBlocks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEnvironmentalItems;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.client.gui.WitheredPhlegmScreen;
import nonamecrackers2.witherstormmod.client.gui.WitheredBeaconScreen;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMenuTypes;

@Mod.EventBusSubscriber(modid = WitherStormMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class WitherStormModClient {
    private WitherStormModClient() {}

    @SubscribeEvent
    public static void registerDimensionEffects(FMLClientSetupEvent event) {
        event.enqueueWork(() -> DimensionSpecialEffects.EFFECTS.put(
            new ResourceLocation(WitherStormMod.MODID, "bowels"), new BowelsSpecialEffects()));
    }

    @SubscribeEvent
    public static void registerClientReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(BowelsFogColorConfig.INSTANCE);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(WitherStormModMenuTypes.WITHERED_PHLEGM.get(), WitheredPhlegmScreen::new);
        event.register(WitherStormModMenuTypes.SUPER_BEACON.get(), WitheredBeaconScreen::new);
    }

    @SubscribeEvent
    public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(WitherStormModBlockEntityTypes.SUPER_BEACON.get(), WitheredBeaconRenderer::new);
        event.registerBlockEntityRenderer(WitherStormModBlockEntityTypes.WITHERED_SUPPORT_BEACON.get(), WitheredSupportBeaconRenderer::new);
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> 0x4A202A, WitherStormModEnvironmentalBlocks.TAINTED_DUST.get());
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> 0x4A202A, WitherStormModEnvironmentalItems.TAINTED_DUST.get());
    }

    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(WitherStormModParticleTypes.PHLEGM.get(), PhlegmBlockParticle.Provider::new);
    }
}
