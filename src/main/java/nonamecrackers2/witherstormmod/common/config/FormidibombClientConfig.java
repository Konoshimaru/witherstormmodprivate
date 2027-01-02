package nonamecrackers2.witherstormmod.common.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class FormidibombClientConfig {
   private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
   public static final ModConfigSpec.BooleanValue CAMERA_SHAKE = defineClientToggle("accessibility", "cameraShakeEffects", "Specifies whether camera shake effects should be used.", true);
   public static final ModConfigSpec.BooleanValue BLINDING = defineClientToggle("accessibility", "blindingEffects", "Specifies whether a white overlay should cover the screen during certain events.", true);
   public static final ModConfigSpec.BooleanValue CHROMATIC_ABERRATION = defineClientToggle("accessibility", "chromaticAberration", "Toggles the chromatic aberration effect.", true);
   public static final ModConfigSpec.BooleanValue EAR_RINGING = defineClientToggle("accessibility", "earRingingEffects", "Disables the ear-ringing effects used in the mod when set to false.", true);
   public static final ModConfigSpec.BooleanValue PLAY_SYMBIONT_THEME = defineClientToggle("boss_music", "playSymbiontTheme", "Toggles the Withered Symbiont theme.", true);
   public static final ModConfigSpec.BooleanValue PLAY_WITHER_STORM_THEME = defineClientToggle("boss_music", "playWitherStormTheme", "Toggles the Wither Storm boss theme. The original notes that this theme is from MC:SM and subject to copyright.", false);
   public static final ModConfigSpec.BooleanValue RENDER_TRACTOR_BEAMS = defineClientToggle("rendering", "renderTractorBeams", "Toggles the rendering of the tractor beams.", true);
   public static final ModConfigSpec.BooleanValue RENDER_TRACTOR_BEAM_OVERLAY = defineClientToggle("rendering", "renderTractorBeamOverlay", "Turn off to disable the overlay that appears when inside a tractor beam.", true);
   public static final ModConfigSpec.BooleanValue RENDER_SKY_AMBIENCE = defineClientToggle("preference", "renderSkyAmbienceEffects", "Specifies whether sky ambience effects should render when a Wither Storm is nearby.", true);
   public static final ModConfigSpec.BooleanValue TRACTOR_BEAM_PARTICLES = defineClientToggle("preference", "tractorBeamParticles", "Specifies if particles inside the tractor beams of the Wither Storm should render.", true);
   public static final ModConfigSpec.BooleanValue DISTANT_STORM_RENDERER = defineClientToggle("compatibility", "distantRenderer", "Enables rendering the Wither Storm from much greater distances than vanilla allows; disable if compatibility issues occur.", true);
   public static final ModConfigSpec.BooleanValue BLOCK_CLUSTER_RENDERING = defineBlockClusterRendering();
   public static final ModConfigSpec.BooleanValue RENDER_DISTANT_DEBRIS = defineRenderDistantDebris();
   public static final ModConfigSpec.BooleanValue DISTANT_FOG = defineDistantFog();
   public static final ModConfigSpec.BooleanValue WITHER_STORM_LOD = defineWitherStormLod();
   public static final ModConfigSpec.BooleanValue LOW_RES_MODELS = defineLowResModels();
   public static final ModConfigSpec.BooleanValue RENDER_DEBRIS_CLOUD = defineClientToggle("preference", "renderDebrisCloud", "Toggles the rendering of the debris cloud surrounding the Wither Storm.", true);
   public static final ModConfigSpec.BooleanValue WITHER_SICKNESS_LAYER = defineClientToggle("compatibility", "witherSicknessLayer", "Specifies if the Wither Sickness overlay should be rendered on infected entities.", true);
   public static final ModConfigSpec.BooleanValue RENDER_EMISSIVE_DECAL_FOR_HEADS = defineClientToggle("preference", "renderEmissiveDecalForHeads", "Specifies if the emissive decal (eyes and teeth) for the Wither Storm heads should be rendered.", true);
   public static final ModConfigSpec.BooleanValue RENDER_DEBRIS_RINGS = defineClientToggle("preference", "renderDebrisRings", "Toggles the rendering of debris rings that surround the Wither Storm.", true);
   public static final ModConfigSpec.BooleanValue RENDER_SHINE = defineClientToggle("preference", "renderShine", "Specifies if a purple shine should render behind the Wither Storm at night.", true);
   public static final ModConfigSpec.BooleanValue HIDE_DEBRIS_RINGS_UNTIL_SPLIT = defineClientToggle("preference", "hideDebrisRingsUntilSplit", "Hides the debris rings until the Wither Storm has split (phase 6).", false);
   public static final ModConfigSpec SPEC = BUILDER.build();

   private static ModConfigSpec.BooleanValue defineClientToggle(String section, String name, String comment, boolean defaultValue) {
      BUILDER.push("client");
      BUILDER.push(section);
      ModConfigSpec.BooleanValue value = BUILDER.comment(comment).define(name, defaultValue);
      BUILDER.pop();
      BUILDER.pop();
      return value;
   }

   private static ModConfigSpec.BooleanValue defineRenderDistantDebris() {
      BUILDER.push("client");
      BUILDER.push("performance");
      ModConfigSpec.BooleanValue value = BUILDER
         .comment("Disables the debris cloud when rendering the Wither Storm from large distances when false.")
         .define("renderDistantDebris", true);
      BUILDER.pop();
      BUILDER.pop();
      return value;
   }

   private static ModConfigSpec.BooleanValue defineDistantFog() {
      BUILDER.push("client");
      BUILDER.push("preference");
      ModConfigSpec.BooleanValue value = BUILDER
         .comment("Specifies whether fog should be applied to Wither Storms rendered from a distance.")
         .define("distantFog", true);
      BUILDER.pop();
      BUILDER.pop();
      return value;
   }

   private static ModConfigSpec.BooleanValue defineWitherStormLod() {
      BUILDER.push("client");
      BUILDER.push("performance");
      ModConfigSpec.BooleanValue value = BUILDER
         .comment("Specifies if low-resolution body models should be used when the Wither Storm is rendered through the distant renderer.")
         .define("witherStormLOD", false);
      BUILDER.pop();
      BUILDER.pop();
      return value;
   }

   private static ModConfigSpec.BooleanValue defineLowResModels() {
      BUILDER.push("client");
      BUILDER.push("performance");
      ModConfigSpec.BooleanValue value = BUILDER
         .comment("Uses the original larger-cube low-resolution body models for Wither Storms.")
         .define("lowResModels", false);
      BUILDER.pop();
      BUILDER.pop();
      return value;
   }

   private static ModConfigSpec.BooleanValue defineBlockClusterRendering() {
      BUILDER.push("client");
      BUILDER.push("performance");
      ModConfigSpec.BooleanValue value = BUILDER
         .comment("Toggles the rendering of Block Clusters.")
         .define("blockClusterRendering", true);
      BUILDER.pop();
      BUILDER.pop();
      return value;
   }

   private FormidibombClientConfig() {
   }
}
