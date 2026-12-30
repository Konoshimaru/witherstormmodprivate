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
   public static final ModConfigSpec SPEC = BUILDER.build();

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
