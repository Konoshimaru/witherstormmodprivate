package nonamecrackers2.witherstormmod.common.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Server-side settings for Wither Sickness and Wither Storm utility behaviour. */
public final class WitherStormModConfig {
   private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
   private static final ModConfigSpec.Builder CLIENT_BUILDER = new ModConfigSpec.Builder();

   public static final ModConfigSpec.BooleanValue WITHER_SICKNESS_ENABLED;
   public static final ModConfigSpec.BooleanValue INCREASE_AMPLIFIER;
   public static final ModConfigSpec.BooleanValue KEEP_SICKNESS_AFTER_RESPAWN;
   public static final ModConfigSpec.BooleanValue PRESERVE_DROPS_FOR_ALL_MOBS;
   public static final ModConfigSpec.IntValue REQUIRED_CONTACTS;
   public static final ModConfigSpec.IntValue REQUIRED_PROXIMITY_SECONDS;
   public static final ModConfigSpec.IntValue APPLICATION_DELAY;
   public static final ModConfigSpec.IntValue CURE_DELAY;
   public static final ModConfigSpec.IntValue LOW_IMMUNE_REQUIRED_PROXIMITY_SECONDS;
   public static final ModConfigSpec.IntValue LOW_IMMUNE_APPLICATION_DELAY;
   public static final ModConfigSpec.IntValue LOW_IMMUNE_CURE_DELAY;
   public static final ModConfigSpec.IntValue PROXIMITY_SECONDS_MODIFIER_MAX;
   public static final ModConfigSpec.IntValue APPLICATION_DELAY_MODIFIER_MAX;
   public static final ModConfigSpec.IntValue CURE_DELAY_MODIFIER_MAX;
   public static final ModConfigSpec.IntValue LOW_IMMUNE_PROXIMITY_MODIFIER_MAX;
   public static final ModConfigSpec.IntValue LOW_IMMUNE_APPLICATION_MODIFIER_MAX;
   public static final ModConfigSpec.IntValue LOW_IMMUNE_CURE_DELAY_MODIFIER_MAX;
   public static final ModConfigSpec SPEC;
   public static final ModConfigSpec.BooleanValue PLAY_SYMBIONT_THEME;
   public static final ModConfigSpec CLIENT_SPEC;

   static {
      BUILDER.push("wither_sickness");
      WITHER_SICKNESS_ENABLED = BUILDER
         .comment("Whether entities can acquire Wither Sickness.")
         .define("witherSicknessEnabled", true);
      INCREASE_AMPLIFIER = BUILDER
         .comment("Whether repeated infections increase the strength of the next Wither Sickness effect.")
         .define("increaseAmplifier", false);
      KEEP_SICKNESS_AFTER_RESPAWN = BUILDER
         .comment("Whether Wither Sickness should be preserved after a player respawns.")
         .define("keepSicknessAfterRespawn", false);
      REQUIRED_CONTACTS = BUILDER
         .comment("Number of Storm target contacts required before a low-immunity entity begins infection.")
         .defineInRange("requiredContacts", 6, 1, 40);
      REQUIRED_PROXIMITY_SECONDS = BUILDER
         .comment("Base exposure time for high-immunity entities, in seconds.")
         .defineInRange("requiredProximitySeconds", 600, 12, 1200);
      APPLICATION_DELAY = BUILDER
         .comment("Delay before sickness is applied to high-immunity entities, in seconds.")
         .defineInRange("applicationDelay", 720, 12, 1200);
      CURE_DELAY = BUILDER
         .comment("Time required to finish a gradual cure for high-immunity entities, in seconds.")
         .defineInRange("cureDelay", 480, 12, 1200);
      LOW_IMMUNE_REQUIRED_PROXIMITY_SECONDS = BUILDER
         .comment("Base exposure time for low-immunity entities, in seconds.")
         .defineInRange("lowImmuneRequiredProximitySeconds", 360, 12, 1200);
      LOW_IMMUNE_APPLICATION_DELAY = BUILDER
         .comment("Delay before sickness is applied to low-immunity entities, in seconds.")
         .defineInRange("lowImmuneApplicationDelay", 410, 12, 1200);
      LOW_IMMUNE_CURE_DELAY = BUILDER
         .comment("Time required to finish a gradual cure for low-immunity entities, in seconds.")
         .defineInRange("lowImmuneCureDelay", 480, 12, 1200);
      PROXIMITY_SECONDS_MODIFIER_MAX = BUILDER
         .comment("Maximum positive random exposure-time modifier for high-immunity entities, in seconds.")
         .defineInRange("proximitySecondsModifierMax", 180, 12, 1200);
      APPLICATION_DELAY_MODIFIER_MAX = BUILDER
         .comment("Maximum positive random application-delay modifier for high-immunity entities, in seconds.")
         .defineInRange("applicationDelayModifierMax", 300, 12, 1200);
      CURE_DELAY_MODIFIER_MAX = BUILDER
         .comment("Maximum positive random cure-time modifier for high-immunity entities, in seconds.")
         .defineInRange("cureDelayModifierMax", 180, 12, 1200);
      LOW_IMMUNE_PROXIMITY_MODIFIER_MAX = BUILDER
         .comment("Maximum magnitude of the negative random exposure-time modifier for low-immunity entities, in seconds.")
         .defineInRange("lowImmuneProximityModifierMax", 180, 12, 1200);
      LOW_IMMUNE_APPLICATION_MODIFIER_MAX = BUILDER
         .comment("Maximum magnitude of the negative random application-delay modifier for low-immunity entities, in seconds.")
         .defineInRange("lowImmuneApplicationModifierMax", 140, 12, 1200);
      LOW_IMMUNE_CURE_DELAY_MODIFIER_MAX = BUILDER
         .comment("Maximum magnitude of the negative random cure-time modifier for low-immunity entities, in seconds.")
         .defineInRange("lowImmuneCureDelayModifierMax", 180, 12, 1200);
      BUILDER.pop();

      BUILDER.push("wither_storm");
      PRESERVE_DROPS_FOR_ALL_MOBS = BUILDER
         .comment("Whether item drops from any mob killed by the Wither Storm are preserved in Phlegm clusters. Players are always eligible.")
         .define("preserveDropsForAllMobs", false);
      BUILDER.pop();

      SPEC = BUILDER.build();

      CLIENT_BUILDER.push("audio");
      PLAY_SYMBIONT_THEME = CLIENT_BUILDER
         .comment("Whether the Withered Symbiont's boss theme plays when it is nearby.")
         .define("playSymbiontTheme", true);
      CLIENT_BUILDER.pop();
      CLIENT_SPEC = CLIENT_BUILDER.build();
   }

   private WitherStormModConfig() {
   }
}
