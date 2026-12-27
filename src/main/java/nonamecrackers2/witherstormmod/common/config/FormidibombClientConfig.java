package nonamecrackers2.witherstormmod.common.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class FormidibombClientConfig {
   private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
   public static final ModConfigSpec.BooleanValue CAMERA_SHAKE = BUILDER.define("cameraShakeEffects", true);
   public static final ModConfigSpec.BooleanValue BLINDING = BUILDER.define("blindingEffects", true);
   public static final ModConfigSpec.BooleanValue CHROMATIC_ABERRATION = BUILDER.define("chromaticAberration", true);
   public static final ModConfigSpec.BooleanValue EAR_RINGING = BUILDER.define("earRingingEffects", true);
   public static final ModConfigSpec.BooleanValue PLAY_SYMBIONT_THEME = BUILDER.define("playSymbiontTheme", true);
   public static final ModConfigSpec.BooleanValue RENDER_SKY_AMBIENCE = BUILDER.define("renderSkyAmbienceEffects", true);
   public static final ModConfigSpec.BooleanValue DISTANT_STORM_RENDERER =
      BUILDER.define("distantRenderer", true);
   public static final ModConfigSpec SPEC = BUILDER.build();

   private FormidibombClientConfig() {
   }
}
