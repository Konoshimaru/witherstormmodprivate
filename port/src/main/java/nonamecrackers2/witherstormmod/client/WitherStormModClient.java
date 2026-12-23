package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.RegisterMenuScreensEvent;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import nonamecrackers2.witherstormmod.client.dimension.BowelsFogColorConfig;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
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
import nonamecrackers2.witherstormmod.client.gui.WitheredSupportBeaconScreen;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMenuTypes;

@Mod.EventBusSubscriber(modid = WitherStormMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class WitherStormModClient {
    private WitherStormModClient() {}

    @SubscribeEvent
    public static void registerDimensionEffects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(new ResourceLocation(WitherStormMod.MODID, "bowels"), new BowelsSpecialEffects());
    }

    @SubscribeEvent
    public static void registerClientReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(BowelsFogColorConfig.INSTANCE);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(WitherStormModMenuTypes.WITHERED_PHLEGM.get(), WitheredPhlegmScreen::new);
        event.register(WitherStormModMenuTypes.SUPER_BEACON.get(), WitheredBeaconScreen::new);
        event.register(WitherStormModMenuTypes.SUPER_SUPPORT_BEACON.get(), WitheredSupportBeaconScreen::new);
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
