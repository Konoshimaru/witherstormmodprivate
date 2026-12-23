/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.config;

import net.minecraftforge.common.ForgeConfigSpec;
import nonamecrackers2.crackerslib.common.config.ConfigHelper;

public class WitherStormModConfig$ClientConfig
extends ConfigHelper {
    public final ForgeConfigSpec.ConfigValue<Boolean> renderDebrisCloud;
    public final ForgeConfigSpec.ConfigValue<Boolean> renderDebrisRings;
    public final ForgeConfigSpec.ConfigValue<Boolean> renderDistantDebris;
    public final ForgeConfigSpec.ConfigValue<Boolean> witherStormLOD;
    public final ForgeConfigSpec.ConfigValue<Boolean> lowResModels;
    public final ForgeConfigSpec.ConfigValue<Boolean> renderTractorBeams;
    public final ForgeConfigSpec.ConfigValue<Boolean> renderPulse;
    public final ForgeConfigSpec.ConfigValue<Boolean> distantRenderer;
    public final ForgeConfigSpec.ConfigValue<Boolean> blockClusterRendering;
    public final ForgeConfigSpec.ConfigValue<Boolean> witherSicknessLayer;
    public final ForgeConfigSpec.ConfigValue<Boolean> playWitherStormTheme;
    public final ForgeConfigSpec.ConfigValue<Boolean> playSymbiontTheme;
    public final ForgeConfigSpec.ConfigValue<Boolean> chromaticAberration;
    public final ForgeConfigSpec.ConfigValue<Boolean> blindingEffects;
    public final ForgeConfigSpec.ConfigValue<Boolean> cameraShakeEffects;
    public final ForgeConfigSpec.ConfigValue<Boolean> distantFog;
    public final ForgeConfigSpec.ConfigValue<Boolean> earRingingEffects;
    public final ForgeConfigSpec.ConfigValue<Boolean> renderTractorBeamOverlay;
    public final ForgeConfigSpec.ConfigValue<Boolean> renderSkyAmbienceEffects;
    public final ForgeConfigSpec.ConfigValue<Boolean> tractorBeamParticles;
    public final ForgeConfigSpec.ConfigValue<Boolean> renderShine;
    public final ForgeConfigSpec.ConfigValue<Boolean> optifineWarning;
    public final ForgeConfigSpec.ConfigValue<Boolean> aprilFools;
    public final ForgeConfigSpec.ConfigValue<Boolean> vertexBufferRendering;
    public final ForgeConfigSpec.ConfigValue<Boolean> patronCosmetic;
    public final ForgeConfigSpec.ConfigValue<Boolean> customPanorama;
    public final ForgeConfigSpec.ConfigValue<Boolean> asyncBufferBuilders;
    public final ForgeConfigSpec.ConfigValue<Boolean> hideDebrisRingsUntilSplit;
    public final ForgeConfigSpec.ConfigValue<Boolean> playMinecraftMusic;
    public final ForgeConfigSpec.ConfigValue<Boolean> renderEmissiveDecalForHeads;

    private WitherStormModConfig$ClientConfig(ForgeConfigSpec.Builder builder) {
        super(builder, "witherstormmod");
        builder.comment("Client options").push("client");
        this.playMinecraftMusic = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "playMinecraftMusic", false, "Specifies if Minecraft music should play at all. Used for if you want the boss music to play but not the Minecraft music");
        builder.comment("Compatibility").push("compatibility");
        this.distantRenderer = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "distantRenderer", false, "The distant renderer allows for the Wither Storm to be rendered from much greater distances than what vanilla allows. Disable if you're facing issues with it");
        this.witherSicknessLayer = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "witherSicknessLayer", true, "Specifies if an overlay should be applied to entities that renders wither sickness");
        builder.pop();
        builder.comment("Accessibility").push("accessibility");
        this.chromaticAberration = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "chromaticAberration", false, "Toggle to enable/disable the chromatic aberration effect");
        this.blindingEffects = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "blindingEffects", false, "Specifies whether or not a white overlay should cover the screen during certain events");
        this.cameraShakeEffects = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "cameraShakeEffects", false, "Specifies whether or not camera shake effects should be used");
        this.earRingingEffects = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "earRingingEffects", false, "Turn off to disable the ear ringing effects used in the mod");
        builder.pop();
        builder.comment("Preference").push("preference");
        this.renderDebrisCloud = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "renderDebrisCloud", false, "Toggles the rendering of the debris cloud surrounding the Wither Storm");
        this.renderDebrisRings = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "renderDebrisRings", false, "Toggles the rendering of debris rings that surround the Wither Storm (much more performant than the debris cloud)");
        this.renderTractorBeams = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "renderTractorBeams", false, "Toggles the rendering of the tractor beams");
        this.renderTractorBeamOverlay = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "renderTractorBeamOverlay", false, "Turn off to disable the overlay that appears when inside a tractor beam");
        this.renderSkyAmbienceEffects = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "renderSkyAmbienceEffects", false, "Specifies if sky ambience affects (sky darkening) should render when a Wither Storm is nearby");
        this.tractorBeamParticles = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "tractorBeamParticles", false, "Specifies if particles inside the tractor beams of the Wither Storm should render");
        this.distantFog = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "distantFog", false, "Specifies if fog should be applied to Wither Storms being rendered from a distance");
        this.renderShine = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "renderShine", false, "Specifies if a purple shine should render behind the Wither Storm at night");
        this.renderPulse = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "renderPulse", false, "Specifies if a pulsating effect, mimicking endermen pulling the Wither Storm apart, should be rendered once its evolution is complete");
        this.hideDebrisRingsUntilSplit = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(false), "hideDebrisRingsUntilSplit", false, "Hides the debris rings until the Wither Storm has split (phase 6)");
        this.renderEmissiveDecalForHeads = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "renderEmissiveDecalForHeads", false, "Specifies if the emissive decal (eyes and teeth) for the Wither Storm heads should be rendered");
        builder.pop();
        builder.comment("Boss music").push("boss_music");
        this.playWitherStormTheme = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(false), "playWitherStormTheme", false, "Toggles the Wither Storm boss theme. NOTE: this theme is from MC:SM and is subject to copyright");
        this.playSymbiontTheme = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "playSymbiontTheme", false, "Toggles the Withered Symbiont theme, created for CWSM by Mar Mar");
        builder.pop();
        builder.comment("Instancing").push("instancing");
        this.vertexBufferRendering = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "vertexBufferRendering", false, "Specifies if CWSM should use more performant rendering when rendering Block Clusters and the Wither Storm's mass. NOTE: It is not recommended to disable this option unless necessary");
        this.asyncBufferBuilders = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "asyncBufferBuilders", false, "Builds instanced vertex buffers off thread to help reduce stuttering. It is only recommended to disable this if facing compatibility issues");
        builder.pop();
        builder.comment("Performance").push("performance");
        this.renderDistantDebris = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "renderDistantDebris", false, "Setting this value to false will disable the debris cloud when rendering the Wither Storm from large distances");
        this.witherStormLOD = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(false), "witherStormLOD", false, "Specifies if the low res models should be used when being rendered via the distant renderer");
        this.lowResModels = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(false), "lowResModels", false, "Uses larger cubes to make up the the phase 4 and up models. May result in a performance increase");
        this.blockClusterRendering = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "blockClusterRendering", false, "Toggles the rendering of Block Clusters");
        builder.pop();
        this.optifineWarning = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "optifineWarning", false, "Toggles the OptiFine warning upon joining a world");
        this.aprilFools = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "aprilFools", false, "Toggles April Fools special effects");
        this.patronCosmetic = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "patronCosmetic", false, "Toggles the patron cosmetic for nonamecrackers2's Wither Storm backers");
        this.customPanorama = (ForgeConfigSpec.ConfigValue<Boolean>)(ForgeConfigSpec.ConfigValue)this.createValue(Boolean.valueOf(true), "customPanorama", false, "Toggles the custom main menu panorama added by the mod");
        builder.pop();
    }
}
