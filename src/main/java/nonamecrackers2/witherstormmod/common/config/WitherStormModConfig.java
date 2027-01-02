package nonamecrackers2.witherstormmod.common.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Server-side settings for Wither Sickness and Wither Storm utility behaviour. */
public final class WitherStormModConfig {
   private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

   public static final ModConfigSpec.BooleanValue WITHER_SICKNESS_ENABLED;
   public static final ModConfigSpec.BooleanValue INCREASE_AMPLIFIER;
   public static final ModConfigSpec.BooleanValue KEEP_SICKNESS_AFTER_RESPAWN;
   public static final ModConfigSpec.BooleanValue PRESERVE_DROPS_FOR_ALL_MOBS;
   public static final ModConfigSpec.EnumValue<nonamecrackers2.witherstormmod.common.util.ItemPreservationCondition> ITEM_PRESERVATION;
   public static final ModConfigSpec.BooleanValue WITHER_STORM_INVULNERABILITY;
   public static final ModConfigSpec.BooleanValue HEAL_FROM_CHOMP;
   public static final ModConfigSpec.BooleanValue CAN_PICKUP_MOB_CLUSTERS;
   public static final ModConfigSpec.BooleanValue REMOVE_NEARBY_JUNK;
   public static final ModConfigSpec.DoubleValue TRACTOR_PULL_SPEED;
   public static final ModConfigSpec.BooleanValue SHOULD_PICKUP_VEHICLES;
   public static final ModConfigSpec.DoubleValue BLOCK_CLUSTER_PULL_SPEED_MODIFIER;
   public static final ModConfigSpec.DoubleValue TRACTOR_BEAM_CLUSTER_SPEED_MODIFIER;
   public static final ModConfigSpec.IntValue CLUSTER_PICKUP_INTERVAL;
   public static final ModConfigSpec.IntValue DEVOURER_CLUSTER_PICKUP_INTERVAL;
   public static final ModConfigSpec.IntValue CLUSTER_SIZE_MODIFIER;
   public static final ModConfigSpec.BooleanValue CONSTANT_BLACKHOLE;
   public static final ModConfigSpec.BooleanValue CONVERT_FALLING_BLOCKS;
   public static final ModConfigSpec.BooleanValue CAN_CLUSTERS_SPIRAL_COUNTER_CLOCKWISE;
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
   public static final ModConfigSpec.BooleanValue CAN_ATTACK_HEADS;
   public static final ModConfigSpec.IntValue CHUNK_LOADING_RADIUS;
   public static final ModConfigSpec.BooleanValue CAVE_RUMBLES;
   public static final ModConfigSpec.DoubleValue CAVE_RUMBLE_INTENSITY;
   public static final ModConfigSpec.BooleanValue EXTENDED_CAVE_RUMBLES;
   public static final ModConfigSpec.IntValue CAVE_RUMBLE_INTERVAL_MIN;
   public static final ModConfigSpec.IntValue CAVE_RUMBLE_INTERVAL_MAX;
   public static final ModConfigSpec.BooleanValue CAVE_RUMBLES_MESS_WITH_REDSTONE;
   public static final ModConfigSpec.BooleanValue INJECT_CUSTOM_AI;
   public static final ModConfigSpec.BooleanValue PHANTOMS_ORBIT_WITHER_STORM;
   public static final ModConfigSpec.BooleanValue MOBS_RUN_INTO_PORTALS;
   public static final ModConfigSpec.ConfigValue<java.util.List<? extends String>> INJECT_AI_MOB_BLACKLIST;
   public static final ModConfigSpec.BooleanValue AUTO_SPAWN_WITHER_STORM;
   public static final ModConfigSpec.IntValue AUTO_SPAWN_TIME;
   public static final ModConfigSpec.DoubleValue EVOLUTION_MODIFIER;
   public static final ModConfigSpec.DoubleValue ROTATION_SPEED;
   public static final ModConfigSpec.IntValue FLYING_HEIGHT;
   public static final ModConfigSpec.BooleanValue DYNAMIC_FLYING_HEIGHT;
   public static final ModConfigSpec.IntValue DYNAMIC_FLYING_HEIGHT_TIME;
   public static final ModConfigSpec.DoubleValue FLAMING_SKULL_SPEED_MODIFIER;
   public static final ModConfigSpec.IntValue MINIMUM_ROAR_INTERVAL;
   public static final ModConfigSpec.IntValue MAXIMUM_ROAR_INTERVAL;
   public static final ModConfigSpec.BooleanValue AMULET_OVERRIDE;
   public static final ModConfigSpec.BooleanValue FORMIDIBOMB_FUSE_ENABLED;
   public static final ModConfigSpec.BooleanValue FORMIDIBOMB_DROPS;
   public static final ModConfigSpec.IntValue FORMIDIBOMB_DROP_INTERVAL;
   public static final ModConfigSpec.IntValue CRAFT_FUSE_TICKS;
   public static final ModConfigSpec.IntValue CATCH_FIRE_FUSE_TICKS;
   public static final ModConfigSpec.BooleanValue PHASE_FIVE_END_ONLY;
   public static final ModConfigSpec.BooleanValue CAN_SUMMON_SYMBIONT;
   public static final ModConfigSpec.IntValue RESUMMONED_PHASE;
   public static final ModConfigSpec.BooleanValue SHOULD_SYMBIONT_ATTACK_MOBS;
   public static final ModConfigSpec.BooleanValue ATTACKABLE_WHEN_NOT_VULNERABLE;
   public static final ModConfigSpec.BooleanValue BOOK_DROPS_IN_INVENTORY;
   public static final ModConfigSpec.IntValue SYMBIONT_CHECK_SECONDS;
   public static final ModConfigSpec.IntValue STORM_SUMMONING_MINUTES;
   public static final ModConfigSpec.IntValue PLAYER_SUMMONING_MINUTES;
   public static final ModConfigSpec.IntValue PLAYER_SUMMONING_MINUTES_ON_KILL;
   public static final ModConfigSpec.IntValue PLAYER_INVULNERABLE_TIME;
   public static final ModConfigSpec.DoubleValue HEALTH_SCALE_PER_PLAYER;
   public static final ModConfigSpec.BooleanValue LOWER_BLOCK_RESISTANCE;
   public static final ModConfigSpec.BooleanValue SHOULD_SHOW_HOLE;
   public static final ModConfigSpec.IntValue TILL_SHOULD_SHOW_HOLE;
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
   public static final ModConfigSpec.BooleanValue FOLLOW_BIGGER_STORMS;
   public static final ModConfigSpec.BooleanValue IGNORE_HIDDEN_TARGET;
   public static final ModConfigSpec.BooleanValue PHASE_DISTANCE_MULTIPLIER;
   public static final ModConfigSpec.BooleanValue TARGET_RUNAWAY_ATTEMPTS;
   public static final ModConfigSpec.BooleanValue DISTRACTIONS;
   public static final ModConfigSpec.BooleanValue BLOCK_CLUSTERS_DROP_ITEMS;
   public static final ModConfigSpec.BooleanValue CLUSTERS_REMOVE_ITEMS;
   public static final ModConfigSpec.BooleanValue RANDOM_DISTRACTIONS;
   public static final ModConfigSpec.BooleanValue BOATING_DISTRACTIONS;
   public static final ModConfigSpec.BooleanValue STROLL_WHEN_HIDDEN;
   public static final ModConfigSpec.BooleanValue RANDOM_SPEED_UP;
   public static final ModConfigSpec.BooleanValue SHOULD_CHASE_WHEN_TARGET_STOPPED;
   public static final ModConfigSpec.EnumValue<nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.TargetingType> TARGETING_TYPE;
   public static final ModConfigSpec.DoubleValue DISTANCE_MULTIPLIER;
   public static final ModConfigSpec.DoubleValue CHASING_FLYING_SPEED;
   public static final ModConfigSpec.DoubleValue NORMAL_FLYING_SPEED;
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
      ITEM_PRESERVATION = BUILDER
         .comment("Determines when player drops are preserved in a Phlegm gravestone and where the cluster is placed.")
         .defineEnum("itemPreservation", nonamecrackers2.witherstormmod.common.util.ItemPreservationCondition.CHOMPED_OR_KILLED_NEAR_HEAD);
      PRESERVE_DROPS_FOR_ALL_MOBS = BUILDER
         .comment("Whether item drops from any mob killed by the Wither Storm are preserved in Phlegm clusters. Players are always eligible.")
         .define("preserveDropsForAllMobs", false);
      WITHER_STORM_INVULNERABILITY = BUILDER
         .comment("Whether the Wither Storm regenerates 10 health every second.")
         .define("witherStormInvulnerability", true);
      HEAL_FROM_CHOMP = BUILDER
         .comment("Whether the Wither Storm heals for half of a consumed mob maximum health when it successfully eats that mob.")
         .define("healFromChomp", false);
      CAN_PICKUP_MOB_CLUSTERS = BUILDER
         .comment("Whether active tractor beams can pull and track multiple eligible entities intersecting the beam.")
         .define("canPickupMobClusters", true);
      REMOVE_NEARBY_JUNK = BUILDER
         .comment("Whether junk item entities near the Wither Storm are immediately removed when no player is touching them.")
         .define("removeNearbyJunk", true);
      BLOCK_CLUSTER_PULL_SPEED_MODIFIER = BUILDER
         .comment("Multiplier applied to the original block-cluster pull speed.")
         .defineInRange("blockClusterPullSpeedModifier", 1.0, 0.1, 10.0);
      TRACTOR_BEAM_CLUSTER_SPEED_MODIFIER = BUILDER
         .comment("Multiplier applied to the pull speed of clusters created by a head tractor beam.")
         .defineInRange("tractorBeamClusterSpeedModifier", 1.0, 0.1, 10.0);
      CLUSTER_PICKUP_INTERVAL = BUILDER
         .comment("Default cluster pickup interval for phases 4 and 5, in ticks.")
         .defineInRange("clusterPickupInterval", 40, 10, 80);
      DEVOURER_CLUSTER_PICKUP_INTERVAL = BUILDER
         .comment("Default cluster pickup interval for phases 6 and 7, in ticks.")
         .defineInRange("devourerClusterPickupInterval", 40, 10, 80);
      CLUSTER_SIZE_MODIFIER = BUILDER
         .comment("Additional radius applied to default block clusters.")
         .defineInRange("clusterSizeModifier", 0, 0, 16);
      CONSTANT_BLACKHOLE = BUILDER
         .comment("Removes the normal Hunchback, Nature and Small source pickup delays.")
         .define("constantBlackhole", false);
      CONVERT_FALLING_BLOCKS = BUILDER
         .comment("Converts visible, nearby falling blocks into tracked Storm clusters.")
         .define("convertFallingBlocks", false);
      CAN_CLUSTERS_SPIRAL_COUNTER_CLOCKWISE = BUILDER
         .comment("Allows clusters tagged for reverse rotation to spiral counter-clockwise.")
         .define("canClustersSpiralCounterClockwise", false);
      BUILDER.pop();

      BUILDER.push("wither_storm_general");
      CAN_ATTACK_HEADS = BUILDER.comment("Specifies if the Wither Storm's heads can be attacked.")
         .define("canAttackHeads", true);
      CHUNK_LOADING_RADIUS = BUILDER.comment("Chunk loading radius for the Wither Storm.")
         .defineInRange("chunkLoadingRadius", 12, 6, 32);
      BUILDER.pop();

      BUILDER.push("cave_rumbles");
      CAVE_RUMBLES = BUILDER.comment("Shake and cave in the ground around players hiding underground near the Storm.")
         .define("caveRumbles", true);
      CAVE_RUMBLE_INTENSITY = BUILDER.comment("Higher values make cave rumbles more intense.")
         .defineInRange("caveRumbleIntensity", 0.25, 0.0, 1.0);
      EXTENDED_CAVE_RUMBLES = BUILDER.comment("Allow a random chance of rumbles following each other closely.")
         .define("chanceForExtendedRumbles", true);
      CAVE_RUMBLE_INTERVAL_MIN = BUILDER.comment("Minimum seconds between cave rumbles.")
         .defineInRange("caveRumbleIntervalMin", 60, 5, 1800);
      CAVE_RUMBLE_INTERVAL_MAX = BUILDER.comment("Maximum seconds between cave rumbles.")
         .defineInRange("caveRumbleIntervalMax", 180, 5, 1800);
      CAVE_RUMBLES_MESS_WITH_REDSTONE = BUILDER.comment("Whether rumbles set off redstone components.")
         .define("caveRumblesMessWithRedstone", true);
      BUILDER.pop();

      BUILDER.push("mob_ai");
      INJECT_CUSTOM_AI = BUILDER.comment("Mobs flee from, fight back against and react to the Wither Storm.")
         .define("injectCustomAiBehavior", true);
      PHANTOMS_ORBIT_WITHER_STORM = BUILDER.comment("Phantoms circle above a nearby Wither Storm.")
         .define("phantomsOrbitWitherStorm", true);
      MOBS_RUN_INTO_PORTALS = BUILDER.comment("Fleeing mobs head for a nearby nether portal.")
         .define("mobsRunIntoPortals", false);
      INJECT_AI_MOB_BLACKLIST = BUILDER.comment("Mobs that never get the custom AI.")
         .defineListAllowEmpty("injectAiMobBlacklist", java.util.List.of(), () -> "minecraft:pig", value -> value instanceof String);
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
      BUILDER.push("flying_height");
      FLYING_HEIGHT = BUILDER
         .comment("Fixed high-phase flight offset above the highest nearby surface.")
         .defineInRange("flyingHeight", 75, 10, 150);
      DYNAMIC_FLYING_HEIGHT = BUILDER
         .comment("Randomly changes the high-phase flight offset between 40 and 80 blocks.")
         .define("dynamicFlyingHeight", false);
      DYNAMIC_FLYING_HEIGHT_TIME = BUILDER
         .comment("Seconds between randomized high-phase flight-height changes.")
         .defineInRange("dynamicFlyingHeightTime", 60, 15, 1200);
      BUILDER.pop();
      BUILDER.push("flaming_skulls");
      FLAMING_SKULL_SPEED_MODIFIER = BUILDER
         .comment("Speed modifier for flaming Wither Storm skulls.")
         .defineInRange("flamingSkullSpeedModifier", 1.0, 0.5, 8.0);
      BUILDER.pop();
      BUILDER.push("roaring");
      MINIMUM_ROAR_INTERVAL = BUILDER
         .comment("Minimum interval, in seconds, between head roars and flaming skull shots.")
         .defineInRange("minimumRoarInterval", 20, 1, 100);
      MAXIMUM_ROAR_INTERVAL = BUILDER
         .comment("Maximum interval, in seconds, between head roars and flaming skull shots.")
         .defineInRange("maximumRoarInterval", 50, 1, 100);
      BUILDER.pop();
      SHOULD_PICKUP_VEHICLES = BUILDER
         .comment("Whether a tractor beam pulls a living target's vehicle together with the target.")
         .define("shouldPickUpVehicles", true);
      AMULET_OVERRIDE = BUILDER.comment("Allow bound Amulets to override the Wither Storm's target.")
         .define("amuletOverride", true);
      BUILDER.pop();

      BUILDER.push("formidibomb");
      LOWER_BLOCK_RESISTANCE = BUILDER.comment("Lowers the resistance of blocks in the path of the Formidibomb, allowing it to destroy stronger blocks.").
         define("lowerBlockResistance", true);
      FORMIDIBOMB_FUSE_ENABLED = BUILDER.comment("Specifies if a Formidibomb's automatic detonation fuse should be enabled.").
         define("formidibombFuseEnabled", true);
      FORMIDIBOMB_DROPS = BUILDER.comment("Specifies if a Formidibomb item should drop out of the inventory holding it after the configured interval.").
         define("shouldDropFromInventory", true);
      FORMIDIBOMB_DROP_INTERVAL = BUILDER.comment("Interval divisor used to calculate when a Formidibomb drops from an inventory.").
         defineInRange("dropInterval", 4, 1, 8);
      CRAFT_FUSE_TICKS = BUILDER.comment("Fuse duration, in ticks, assigned when the Formidibomb is crafted.").
         defineInRange("craftFuseTicks", 12000, 1, 12000);
      CATCH_FIRE_FUSE_TICKS = BUILDER.comment("Fuse duration, in ticks, used when a Formidibomb is manually set on fire.").
         defineInRange("catchFireFuseTicks", 1200, 1, 12000);
      PHASE_FIVE_END_ONLY = BUILDER.comment("Restricts Formidibomb use to the end of phase five.").
         define("endOfPhaseFiveBombableExclusively", false);
      BUILDER.pop();

      BUILDER.push("bowels");
      SHOULD_SHOW_HOLE = BUILDER.comment("The bowels entrance hole at the end of phase 7.").define("shouldShowHole", true);
      TILL_SHOULD_SHOW_HOLE = BUILDER
         .comment("Minutes before the phase-7 Bowels hole appears after a player carries a Command Block tool.")
         .defineInRange("tillShouldShowHole", 6, 1, 30);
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

      BUILDER.push("speed");
      CHASING_FLYING_SPEED = BUILDER
         .comment("Additional segment speed when the Storm is chasing a stationary target.")
         .defineInRange("chasingFlyingSpeed", 0.4, 0.01, 1.0);
      NORMAL_FLYING_SPEED = BUILDER
         .comment("Additional segment speed when the Storm is not chasing a stationary target.")
         .defineInRange("normalFlyingSpeed", 0.02, 0.01, 1.0);
      BUILDER.pop();

      BUILDER.push("targeting");
      TARGETING_TYPE = BUILDER.comment("Determines the Wither Storm's ultimate target selection mode.").
         defineEnum("ultimateTargetingType", nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.TargetingType.NEAREST);
      DISTANCE_MULTIPLIER = BUILDER.comment("Multiplier applied to the distance used by the Wither Storm's targeting behaviour.").
         defineInRange("distanceMultiplier", 1.0, 0.1, 24.0);
      TRACTOR_PULL_SPEED = BUILDER
         .comment("Default speed modifier used when tractor beams pull entities.")
         .defineInRange("tractorPullSpeedModifier", 0.2, 0.1, 1.0);
      TARGET_FARTHEST_MINUTES = BUILDER.comment("Time, in minutes, between farthest-target selection updates.").
         defineInRange("farthestTargetingTime", 15, 1, 60);
      TARGET_RANDOMIZED_MINUTES = BUILDER.comment("Time, in minutes, between randomized target selection updates.").
         defineInRange("randomizedTargetingTime", 15, 1, 60);
      TARGET_STROLL_RADIUS = BUILDER.comment("Maximum radius used when selecting a random strolling target.").
         defineInRange("maxRandomStrollTargetingTypeRadius", 500, 200, 5000);
      TARGET_CHUNK_RADIUS = BUILDER.comment("Chunk radius used when searching for a target while the Storm is stationary.").
         defineInRange("targetStationaryChunkRadius", 8, 0, 16);
      TARGET_STATIONARY_MINUTES = BUILDER.comment("Duration, in minutes, for which the Storm remains in its stationary targeting behaviour.").
         defineInRange("targetStationaryMinutes", 30, 1, 120);
      TARGET_RUNAWAY_MINUTES = BUILDER.comment("Duration, in minutes, of the target runaway behaviour.").
         defineInRange("targetRunawayMinutes", 10, 1, 90);
      TARGET_RUNAWAY_ATTEMPT_MINUTES = BUILDER.comment("Interval, in minutes, between runaway attempts.").
         defineInRange("targetRunawayAttemptMinutes", 2, 1, 20);
      TARGET_RUNAWAY_ATTEMPTS_REQUIRED = BUILDER.comment("Number of runaway attempts required.").
         defineInRange("targetRunawayAttemptsRequired", 5, 1, 32);
      TARGET_RUNAWAY_DIMINISH_MINUTES = BUILDER.comment("Time, in minutes, before runaway attempts begin to diminish.").
         defineInRange("minutesTillRunawayAttemptDiminish", 16, 1, 48);
      DISTRACTION_MINUTES = BUILDER.comment("Duration, in minutes, for which a distraction target is pursued.").
         defineInRange("distractionTimeMinutes", 25, 1, 60);
      DISTRACTION_MAX_DISTANCE = BUILDER.comment("Maximum distance at which a distraction can be considered.").
         defineInRange("maximumDistractionDistance", 1000, 100, 3000);
      DISTRACTION_MIN_DISTANCE = BUILDER.comment("Minimum distance at which a distraction can be considered.").
         defineInRange("minimumDistractionDistance", 50, 0, 500);
      DISTRACTION_WAIT_MINUTES = BUILDER.comment("Wait time, in minutes, before another distraction is considered.").
         defineInRange("distractionWaitTime", 2, 1, 20);
      BOATING_SECONDS = BUILDER.comment("Time, in seconds, a target may remain boating before the Storm considers it a distraction.").
         defineInRange("boatingForTooLongSeconds", 60, 30, 300);
      FOLLOW_BIGGER_STORMS = BUILDER.comment("Allows smaller Wither Storms to follow larger Wither Storms.").
         define("witherStormsFollowBiggerStorms", true);
      IGNORE_HIDDEN_TARGET = BUILDER.comment("Prevents the Storm from pursuing its ultimate target while that target is hidden.").
         define("ignoreUltimateTargetIfHidden", true);
      PHASE_DISTANCE_MULTIPLIER = BUILDER.comment("Uses the current phase as part of the targeting distance multiplier.").
         define("usePhaseAsDistanceMultiplier", true);
      TARGET_RUNAWAY_ATTEMPTS = BUILDER.comment("Enables runaway attempts during target selection.").
         define("targetRunawayAttempts", true);
      DISTRACTIONS = BUILDER.comment("Enables distraction-based target selection.").
         define("targettingDistractionsEnabled", true);
      RANDOM_DISTRACTIONS = BUILDER.comment("Enables randomized chances for distraction behaviour.").
         define("randomDistractionChances", true);
      BOATING_DISTRACTIONS = BUILDER.comment("Enables distractions for targets that remain boating too long.").
         define("boatingForTooLongDistractions", true);
      STROLL_WHEN_HIDDEN = BUILDER.comment("Allows the Storm to stroll randomly while its target is hidden.").
         define("randomStrollingWhenTargetHidden", true);
      RANDOM_SPEED_UP = BUILDER.comment("Allows the Storm to randomly speed up when its target changes.").
         define("randomlySpeedUpWithTargetChange", false);
      SHOULD_CHASE_WHEN_TARGET_STOPPED = BUILDER.comment("Allows the Storm to accelerate towards a stationary ultimate target once it is sufficiently far away.").
         define("shouldChaseWhenTargetStopped", true);
      BUILDER.pop();

      BUILDER.push("common");
      BLOCK_CLUSTERS_DROP_ITEMS = BUILDER
         .comment("Whether unplaceable blocks from a Block Cluster should drop as items. Disabled by default to avoid extra item entities.")
         .define("blockClustersDropItems", false);
      CLUSTERS_REMOVE_ITEMS = BUILDER
         .comment("Whether multi-block clusters remove unowned loose item entities inside their bounds.")
         .define("clustersRemoveItems", true);
      BUILDER.pop();

      RESUMMONED_PHASE = BUILDER.comment("Phase of a Wither Storm resummoned by the Super Beacon")
         .defineInRange("resummonedPhase", 4, 0, 7);
      BUILDER.push("withered_symbiont");
      CAN_SUMMON_SYMBIONT = BUILDER.define("canSummonSymbiont", true);
      SHOULD_SYMBIONT_ATTACK_MOBS = BUILDER.define("shouldSymbiontAttackMobs", false);
      ATTACKABLE_WHEN_NOT_VULNERABLE = BUILDER.define("attackableWhenNotVulnerable", false);
      BOOK_DROPS_IN_INVENTORY = BUILDER.define("bookDropsInInventory", true);
      SYMBIONT_CHECK_SECONDS = BUILDER.defineInRange("minimumSpawnCheckInterval", 60, 1, 240);
      STORM_SUMMONING_MINUTES = BUILDER.defineInRange("witherStormSummoningDelay", 10, 1, 20);
      PLAYER_SUMMONING_MINUTES = BUILDER.defineInRange("playerSummoningDelay", 10, 1, 60);
      PLAYER_SUMMONING_MINUTES_ON_KILL = BUILDER.defineInRange("playerSummoningDelayOnKill", 40, 1, 60);
      PLAYER_INVULNERABLE_TIME = BUILDER.defineInRange("playerInvulnerableTime", 5, 1, 10);
      HEALTH_SCALE_PER_PLAYER = BUILDER.defineInRange("healthScalePerPlayer", 20.0, 0.0, 100.0);
      BUILDER.pop();

      SPEC = BUILDER.build();
   }

   private WitherStormModConfig() {
   }
}
