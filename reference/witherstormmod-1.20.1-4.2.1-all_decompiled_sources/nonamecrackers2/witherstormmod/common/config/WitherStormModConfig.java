/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.config;

import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.config.ModConfig;
import nonamecrackers2.crackerslib.common.config.preset.ConfigPreset;
import nonamecrackers2.crackerslib.common.config.preset.RegisterConfigPresetsEvent;
import org.apache.commons.lang3.tuple.Pair;

public class WitherStormModConfig {
    public static final ClientConfig CLIENT;
    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final CommonConfig COMMON;
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final ServerConfig SERVER;
    public static final ForgeConfigSpec SERVER_SPEC;

    public static void registerPresets(RegisterConfigPresetsEvent event) {
        event.exclude(CLIENT.playWitherStormTheme).exclude(CLIENT.playSymbiontTheme).exclude(CLIENT.chromaticAberration).exclude(CLIENT.blindingEffects).exclude(CLIENT.cameraShakeEffects).exclude(CLIENT.distantFog).exclude(CLIENT.earRingingEffects).exclude(CLIENT.renderTractorBeamOverlay).exclude(CLIENT.renderSkyAmbienceEffects).exclude(CLIENT.tractorBeamParticles).exclude(CLIENT.renderShine).exclude(CLIENT.distantRenderer).exclude(CLIENT.witherSicknessLayer).exclude(CLIENT.vertexBufferRendering).exclude(CLIENT.optifineWarning).exclude(CLIENT.aprilFools).exclude(CLIENT.patronCosmetic).exclude(CLIENT.customPanorama).exclude(CLIENT.asyncBufferBuilders).exclude(CLIENT.hideDebrisRingsUntilSplit).exclude(CLIENT.playMinecraftMusic);
        event.registerPreset(ModConfig.Type.CLIENT, (ConfigPreset)ConfigPreset.builder(Component.m_237115_("config.witherstormmod.preset.client.medium.title")).setPreset(CLIENT.renderDebrisCloud, Boolean.valueOf(false)).setPreset(CLIENT.tractorBeamParticles, Boolean.valueOf(false)).setPreset(CLIENT.lowResModels, Boolean.valueOf(false)).setPreset(CLIENT.witherStormLOD, Boolean.valueOf(false)).setPreset(CLIENT.blockClusterRendering, Boolean.valueOf(true)).setDescription(Component.m_237115_("config.witherstormmod.preset.client.medium.description")).build());
        event.registerPreset(ModConfig.Type.CLIENT, (ConfigPreset)ConfigPreset.builder(Component.m_237115_("config.witherstormmod.preset.client.low.title")).setPreset(CLIENT.renderDebrisCloud, Boolean.valueOf(false)).setPreset(CLIENT.tractorBeamParticles, Boolean.valueOf(false)).setPreset(CLIENT.lowResModels, Boolean.valueOf(false)).setPreset(CLIENT.witherStormLOD, Boolean.valueOf(true)).setPreset(CLIENT.blockClusterRendering, Boolean.valueOf(false)).setDescription(Component.m_237115_("config.witherstormmod.preset.client.low.description")).build());
        event.registerPreset(ModConfig.Type.CLIENT, (ConfigPreset)ConfigPreset.builder(Component.m_237115_("config.witherstormmod.preset.client.ultra_low.title")).setPreset(CLIENT.renderDebrisCloud, Boolean.valueOf(false)).setPreset(CLIENT.tractorBeamParticles, Boolean.valueOf(false)).setPreset(CLIENT.lowResModels, Boolean.valueOf(true)).setPreset(CLIENT.witherStormLOD, Boolean.valueOf(false)).setPreset(CLIENT.blockClusterRendering, Boolean.valueOf(false)).setDescription(Component.m_237115_("config.witherstormmod.preset.client.ultra_low.description")).build());
        event.registerPreset(ModConfig.Type.SERVER, (ConfigPreset)ConfigPreset.builder(Component.m_237115_("config.witherstormmod.preset.server.performance.title")).setPreset(SERVER.squashHitbox, Boolean.valueOf(true)).setDescription(Component.m_237115_("config.witherstormmod.preset.server.performance.description")).build());
        event.registerPreset(ModConfig.Type.SERVER, (ConfigPreset)ConfigPreset.builder(Component.m_237115_("config.witherstormmod.preset.server.mass_destruction.title")).setPreset(SERVER.hunchbackClusterPickupInterval, Integer.valueOf(10)).setPreset(SERVER.clusterPickupInterval, Integer.valueOf(10)).setPreset(SERVER.devourerClusterPickupInterval, Integer.valueOf(10)).setPreset(SERVER.flamingSkullExplosionSize, Double.valueOf(12.0)).setPreset(SERVER.flamingSkullSpeedModifier, Double.valueOf(4.0)).setDescription(Component.m_237115_("config.witherstormmod.preset.server.mass_destruction.description")).build());
    }

    static {
        Pair<ClientConfig, ForgeConfigSpec> clientSpecPair = new ForgeConfigSpec.Builder().configure(ClientConfig::new);
        CLIENT_SPEC = (ForgeConfigSpec)clientSpecPair.getRight();
        CLIENT = (ClientConfig)clientSpecPair.getLeft();
        Pair<CommonConfig, ForgeConfigSpec> commonSpecPair = new ForgeConfigSpec.Builder().configure(CommonConfig::new);
        COMMON_SPEC = (ForgeConfigSpec)commonSpecPair.getRight();
        COMMON = (CommonConfig)commonSpecPair.getLeft();
        Pair<ServerConfig, ForgeConfigSpec> serverSpecPair = new ForgeConfigSpec.Builder().configure(ServerConfig::new);
        SERVER_SPEC = (ForgeConfigSpec)serverSpecPair.getRight();
        SERVER = (ServerConfig)serverSpecPair.getLeft();
    }
}
