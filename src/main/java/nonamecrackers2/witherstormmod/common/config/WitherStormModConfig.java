package nonamecrackers2.witherstormmod.common.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Server-side settings for Wither Sickness and Wither Storm utility behaviour. */
public final class WitherStormModConfig {
   private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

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
   public static final ModConfigSpec.BooleanValue AUTO_SPAWN_WITHER_STORM;
   public static final ModConfigSpec.IntValue AUTO_SPAWN_TIME;
   public static final ModConfigSpec.DoubleValue EVOLUTION_MODIFIER;
   public static final ModConfigSpec.DoubleValue ROTATION_SPEED;
   public static final ModConfigSpec.BooleanValue AMULET_OVERRIDE;
   public static final ModConfigSpec.BooleanValue FORMIDIBOMB_FUSE_ENABLED;
   public static final ModConfigSpec.BooleanValue FORMIDIBOMB_DROPS;
   public static final ModConfigSpec.IntValue FORMIDIBOMB_DROP_INTERVAL;
   public static final ModConfigSpec.IntValue CRAFT_FUSE_TICKS;
   public static final ModConfigSpec.IntValue CATCH_FIRE_FUSE_TICKS;
   public static final ModConfigSpec.BooleanValue PHASE_FIVE_END_ONLY;
   public static final ModConfigSpec.BooleanValue LOWER_BLOCK_RESISTANCE;
   public static final ModConfigSpec.BooleanValue SHOULD_SHOW_HOLE;
   public static final ModConfigSpec.BooleanValue RANDOM_BOWELS_ENTRANCE;
   public static final ModConfigSpec.BooleanValue BOWELS_FALL_RESISTANCE;
   public static final ModConfigSpec.BooleanValue REVIVAL_TIMER;
   public static final ModConfigSpec.IntValue REVIVAL_TIME_MINUTES;
   public static final ModConfigSpec.IntValue REVIVAL_PLAYER_PROTECTION;
   public static final ModConfigSpec.IntValue TARGET_FARTHEST_MINUTES;
   public static final ModConfigSpec.IntValue TARGET_RANDOMIZED_MINUTES;
   public static final ModConfigSpec.IntValue TARGET_STROLL_RADIUS;
   public static final ModConfigSpec.IntValue TARGET_CHUNK_RADIUS;
   public static final ModConfigSpec.IntValue TARGET_STATIONARY_MINUTES;
   public static final ModConfigSpec.IntValue TARGET_RUNAWAY_MINUTES;
   public static final ModConfigSpec.IntValue TARGET_RUNAWAY_ATTEMPT_MINUTES;
   public static final ModConfigSpec.IntValue TARGET_RUNAWAY_ATTEMPTS_REQUIRED;
   public static final ModConfigSpec.IntValue TARGET_RUNAWAY_DIMINISH_MINUTES;
   public static final ModConfigSpec.IntValue DISTRACTION_MINUTES;
   public static final ModConfigSpec.IntValue DISTRACTION_MAX_DISTANCE;
   public static final ModConfigSpec.IntValue DISTRACTION_MIN_DISTANCE;
   public static final ModConfigSpec.IntValue DISTRACTION_WAIT_MINUTES;
   public static final ModConfigSpec.IntValue BOATING_SECONDS;
   public static final ModConfigSpec.BooleanValue AMULET_OVERRIDE;
   public static final ModConfigSpec.BooleanValue FOLLOW_BIGGER_STORMS;
   public static final ModConfigSpec.BooleanValue IGNORE_HIDDEN_TARGET;
   public static final ModConfigSpec.BooleanValue PHASE_DISTANCE_MULTIPLIER;
   public static final ModConfigSpec.BooleanValue TARGET_RUNAWAY_ATTEMPTS;
   public static final ModConfigSpec.BooleanValue DISTRACTIONS;
   public static final ModConfigSpec.BooleanValue RANDOM_DISTRACTIONS;
   public static final ModConfigSpec.BooleanValue BOATING_DISTRACTIONS;
   public static final ModConfigSpec.BooleanValue STROLL_WHEN_HIDDEN;
   public static final ModConfigSpec.BooleanValue RANDOM_SPEED_UP;
   public static final ModConfigSpec.EnumValue<nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.TargetingType> TARGETING_TYPE;
   public static final ModConfigSpec.DoubleValue DISTANCE_MULTIPLIER;
   public static final ModConfigSpec SPEC;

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

      BUILDER.push("auto_spawn");
      AUTO_SPAWN_WITHER_STORM = BUILDER.comment("Spawn a Wither Storm at the spawn platform once per world.")
         .define("autoSpawnWitherStorm", false);
      AUTO_SPAWN_TIME = BUILDER.comment("Minutes before it spawns.").defineInRange("autoSpawnTime", 1, 0, 120);
      BUILDER.pop();

      BUILDER.push("storm_behaviour");
      EVOLUTION_MODIFIER = BUILDER.comment("Higher values make evolving take longer. 0.01 is 100 times faster, 0.001 is 1000 times faster.")
         .defineInRange("evolutionAttributeModifier", 1.0, 0.0001, 32.0);
      ROTATION_SPEED = BUILDER.comment("Body turn speed from phase 4, in degrees per tick.")
         .defineInRange("rotationSpeed", 0.1, 0.1, 1.0);
      AMULET_OVERRIDE = BUILDER.comment("Allow bound Amulets to override the Wither Storm's target.")
         .define("amuletOverride", true);
      BUILDER.pop();

      BUILDER.push("formidibomb");
      LOWER_BLOCK_RESISTANCE = BUILDER.define("lowerBlockResistance", true);
      FORMIDIBOMB_FUSE_ENABLED = BUILDER.define("formidibombFuseEnabled", true);
      FORMIDIBOMB_DROPS = BUILDER.define("shouldDropFromInventory", true);
      FORMIDIBOMB_DROP_INTERVAL = BUILDER.defineInRange("dropInterval", 4, 1, 8);
      CRAFT_FUSE_TICKS = BUILDER.defineInRange("craftFuseTicks", 12000, 1, 12000);
      CATCH_FIRE_FUSE_TICKS = BUILDER.defineInRange("catchFireFuseTicks", 1200, 1, 12000);
      PHASE_FIVE_END_ONLY = BUILDER.define("endOfPhaseFiveBombableExclusively", false);
      BUILDER.pop();

      BUILDER.push("bowels");
      SHOULD_SHOW_HOLE = BUILDER.comment("The bowels entrance hole at the end of phase 7.").define("shouldShowHole", true);
      RANDOM_BOWELS_ENTRANCE = BUILDER
         .comment("Choose a random underground entrance position when entering the Bowels dimension; falls back to the fixed entrance when no suitable position is found.")
         .define("randomBowelsEntrance", true);
      BOWELS_FALL_RESISTANCE = BUILDER
         .comment("Give players maximum-strength damage resistance when they fall out of the Bowels dimension.")
         .define("bowelsFallResistance", true);
      BUILDER.pop();

      BUILDER.push("revival");
      REVIVAL_TIMER = BUILDER.comment("Whether a Wither Storm playing dead revives by itself after a while.")
         .define("revivalTimer", true);
      REVIVAL_TIME_MINUTES = BUILDER.comment("Minutes before it revives.").defineInRange("revivalTimeMinutes", 60, 1, 120);
      REVIVAL_PLAYER_PROTECTION = BUILDER.comment("Minutes after reviving during which players are ignored.")
         .defineInRange("revivalPlayerProtection", 3, 1, 40);
      BUILDER.pop();

      BUILDER.push("targeting");
      TARGETING_TYPE = BUILDER.defineEnum("ultimateTargetingType", nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.TargetingType.NEAREST);
      DISTANCE_MULTIPLIER = BUILDER.defineInRange("distanceMultiplier", 1.0, 0.1, 24.0);
      TARGET_FARTHEST_MINUTES = BUILDER.defineInRange("farthestTargetingTime", 15, 1, 60);
      TARGET_RANDOMIZED_MINUTES = BUILDER.defineInRange("randomizedTargetingTime", 15, 1, 60);
      TARGET_STROLL_RADIUS = BUILDER.defineInRange("maxRandomStrollTargetingTypeRadius", 500, 200, 5000);
      TARGET_CHUNK_RADIUS = BUILDER.defineInRange("targetStationaryChunkRadius", 8, 0, 16);
      TARGET_STATIONARY_MINUTES = BUILDER.defineInRange("targetStationaryMinutes", 30, 1, 120);
      TARGET_RUNAWAY_MINUTES = BUILDER.defineInRange("targetRunawayMinutes", 10, 1, 90);
      TARGET_RUNAWAY_ATTEMPT_MINUTES = BUILDER.defineInRange("targetRunawayAttemptMinutes", 2, 1, 20);
      TARGET_RUNAWAY_ATTEMPTS_REQUIRED = BUILDER.defineInRange("targetRunawayAttemptsRequired", 5, 1, 32);
      TARGET_RUNAWAY_DIMINISH_MINUTES = BUILDER.defineInRange("minutesTillRunawayAttemptDiminish", 16, 1, 48);
      DISTRACTION_MINUTES = BUILDER.defineInRange("distractionTimeMinutes", 25, 1, 60);
      DISTRACTION_MAX_DISTANCE = BUILDER.defineInRange("maximumDistractionDistance", 1000, 100, 3000);
      DISTRACTION_MIN_DISTANCE = BUILDER.defineInRange("minimumDistractionDistance", 50, 0, 500);
      DISTRACTION_WAIT_MINUTES = BUILDER.defineInRange("distractionWaitTime", 2, 1, 20);
      BOATING_SECONDS = BUILDER.defineInRange("boatingForTooLongSeconds", 60, 30, 300);
      AMULET_OVERRIDE = BUILDER.define("amuletOverride", true);
      FOLLOW_BIGGER_STORMS = BUILDER.define("witherStormsFollowBiggerStorms", true);
      IGNORE_HIDDEN_TARGET = BUILDER.define("ignoreUltimateTargetIfHidden", true);
      PHASE_DISTANCE_MULTIPLIER = BUILDER.define("usePhaseAsDistanceMultiplier", true);
      TARGET_RUNAWAY_ATTEMPTS = BUILDER.define("targetRunawayAttempts", true);
      DISTRACTIONS = BUILDER.define("targettingDistractionsEnabled", true);
      RANDOM_DISTRACTIONS = BUILDER.define("randomDistractionChances", true);
      BOATING_DISTRACTIONS = BUILDER.define("boatingForTooLongDistractions", true);
      STROLL_WHEN_HIDDEN = BUILDER.define("randomStrollingWhenTargetHidden", true);
      RANDOM_SPEED_UP = BUILDER.define("randomlySpeedUpWithTargetChange", false);
      BUILDER.pop();

      SPEC = BUILDER.build();
   }

   private WitherStormModConfig() {
   }
}