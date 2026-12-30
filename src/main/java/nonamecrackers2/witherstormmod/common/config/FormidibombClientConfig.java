package nonamecrackers2.witherstormmod.common.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class FormidibombClientConfig {
   private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
   public static final ModConfigSpec.BooleanValue CAMERA_SHAKE = BUILDER.comment("Specifies whether camera shake effects should be used.").
      define("cameraShakeEffects", true);
   public static final ModConfigSpec.BooleanValue BLINDING = BUILDER.comment("Specifies whether a white overlay should cover the screen during certain events.").
      define("blindingEffects", true);
   public static final ModConfigSpec.BooleanValue CHROMATIC_ABERRATION = BUILDER.comment("Toggles the chromatic aberration effect.").
      define("chromaticAberration", true);
   public static final ModConfigSpec.BooleanValue EAR_RINGING = BUILDER.comment("Disables the ear-ringing effects used in the mod when set to false.").
      define("earRingingEffects", true);
   public static final ModConfigSpec.BooleanValue PLAY_SYMBIONT_THEME = BUILDER.comment("Toggles the Withered Symbiont theme.").
      define("playSymbiontTheme", true);
   public static final ModConfigSpec.BooleanValue RENDER_SKY_AMBIENCE = BUILDER.comment("Specifies whether sky ambience effects should render when a Wither Storm is nearby.").
      define("renderSkyAmbienceEffects", true);
   public static final ModConfigSpec.BooleanValue DISTANT_STORM_RENDERER =
      BUILDER.comment("Enables rendering the Wither Storm from much greater distances than vanilla allows; disable if compatibility issues occur.").
      define("distantRenderer", true);
   public static final ModConfigSpec.BooleanValue BLOCK_CLUSTER_RENDERING = defineBlockClusterRendering();
   public static final ModConfigSpec.BooleanValue RENDER_DISTANT_DEBRIS = defineRenderDistantDebris();
   public static final ModConfigSpec.BooleanValue DISTANT_FOG = defineDistantFog();
   public static final ModConfigSpec.BooleanValue WITHER_STORM_LOD = defineWitherStormLod();
   public static final ModConfigSpec.BooleanValue LOW_RES_MODELS = defineLowResModels();
   public static final ModConfigSpec.BooleanValue RENDER_DEBRIS_CLOUD = defineClientToggle("renderDebrisCloud", "Toggles the rendering of the debris cloud surrounding the Wither Storm.", true);
   public static final ModConfigSpec.BooleanValue WITHER_SICKNESS_LAYER = defineClientToggle("witherSicknessLayer", "Specifies if the Wither Sickness overlay should be rendered on infected entities.", true);
   public static final ModConfigSpec.BooleanValue RENDER_EMISSIVE_DECAL_FOR_HEADS = defineClientToggle("renderEmissiveDecalForHeads", "Specifies if the emissive decal (eyes and teeth) for the Wither Storm heads should be rendered.", true);
   public static final ModConfigSpec SPEC = BUILDER.build();

   private static ModConfigSpec.BooleanValue defineClientToggle(String name, String comment, boolean defaultValue) {
      BUILDER.push("client");
      ModConfigSpec.BooleanValue value = BUILDER.comment(comment).define(name, defaultValue);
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
