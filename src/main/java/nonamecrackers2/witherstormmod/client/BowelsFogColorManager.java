package nonamecrackers2.witherstormmod.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Loads the optional Bowels fog override and the original phase-based sky,
 * cloud and fog palette from client resource-pack config/colors.json.
 */
public final class BowelsFogColorManager extends SimpleJsonResourceReloadListener {
   private static final Logger LOGGER = LoggerFactory.getLogger(BowelsFogColorManager.class);
   private static final Gson GSON = new GsonBuilder().create();

   public record StormColors(
         Vec3 daySky,
         Vec3 dayClouds,
         Vec3 dayFog,
         Vec3 nightSky,
         Vec3 nightClouds,
         Vec3 nightFog,
         Color nightShine) {
      public Vec3 sky(float nightLerp) {
         return blendDayNight(this.daySky, this.nightSky, nightLerp);
      }

      public Vec3 clouds(float nightLerp) {
         return blendDayNight(this.dayClouds, this.nightClouds, nightLerp);
      }

      public Vec3 fog(float nightLerp) {
         return blendDayNight(this.dayFog, this.nightFog, nightLerp);
      }

      private static Vec3 blendDayNight(Vec3 day, Vec3 night, float nightLerp) {
         return night == null ? day : day.lerp(night, nightLerp);
      }
   }

   private static final Vec3 DEFAULT_SKY =
      new Vec3(20.0D / 255.0D, 0.0D, 19.0D / 255.0D);
   private static final Vec3 DEFAULT_CLOUDS =
      new Vec3(28.0D / 255.0D, 10.0D / 255.0D, 27.0D / 255.0D);
   private static final Vec3 DEFAULT_FOG =
      new Vec3(133.0D / 255.0D, 69.0D / 255.0D, 62.0D / 255.0D);
   private static final Color DEFAULT_NIGHT_SHINE = new Color(150, 59, 255, 75);
   private static final Color DEFAULT_TRACTOR_BEAM = new Color(128, 77, 204);
   public record StormTextures(ResourceLocation invulnerable, ResourceLocation main,
         ResourceLocation emissiveDecal, ResourceLocation debrisRing) {
   }

   private static final StormTextures DEFAULT_STORM_TEXTURES = new StormTextures(
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/wither_storm/wither_storm_invulnerable.png"),
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/wither_storm/wither_storm.png"),
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/wither_storm/wither_storm_emissive_decal.png"),
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/wither_storm/debris.png"));
   private static final StormColors DEFAULT_STORM_COLORS =
      new StormColors(DEFAULT_SKY, DEFAULT_CLOUDS, DEFAULT_FOG, null, null, null, DEFAULT_NIGHT_SHINE);

   public static final BowelsFogColorManager INSTANCE = new BowelsFogColorManager();

   private volatile Optional<Vec3> bowelsFogColor = Optional.empty();
   private volatile Color tractorBeamColor = DEFAULT_TRACTOR_BEAM;
   private volatile Color tractorBeamNightColor = DEFAULT_TRACTOR_BEAM;
   private volatile Map<Integer, StormColors> stormColors = defaultStormColors();
   private volatile Map<Integer, StormTextures> stormTextures = defaultStormTextures();

   private BowelsFogColorManager() {
      super(GSON, "config");
   }

   @Override
   protected void apply(Map<ResourceLocation, JsonElement> resources,
         ResourceManager resourceManager, ProfilerFiller profiler) {
      Optional<Vec3> loadedBowelsColor = Optional.empty();
      Color loadedTractorBeamColor = DEFAULT_TRACTOR_BEAM;
      Color loadedTractorBeamNightColor = DEFAULT_TRACTOR_BEAM;
      Map<Integer, StormColors> loadedStormColors = new java.util.HashMap<>(defaultStormColors());
      Map<Integer, StormTextures> loadedStormTextures = new java.util.HashMap<>(defaultStormTextures());

      for (Map.Entry<ResourceLocation, JsonElement> entry : resources.entrySet()) {
         String file = entry.getKey().getPath();
         try {
            JsonObject root = entry.getValue().getAsJsonObject();
            if ("colors".equals(file)) {
               if (root.has("bowels_fog")) {
                  loadedBowelsColor = Optional.of(readRgb(root.getAsJsonObject("bowels_fog")));
               }
               if (root.has("tractor_beams")) {
                  loadedTractorBeamColor = readColorRgb(root.getAsJsonObject("tractor_beams"));
                  // The reference uses the day colour for night too unless explicitly overridden.
                  loadedTractorBeamNightColor = loadedTractorBeamColor;
               }
               if (root.has("tractor_beams_night")) {
                  loadedTractorBeamNightColor = readColorRgb(root.getAsJsonObject("tractor_beams_night"));
               }

               StormColors defaultPhaseColors = readStormColors(root, DEFAULT_STORM_COLORS);
               for (int phase = 0; phase <= 7; phase++) {
                  loadedStormColors.put(phase, defaultPhaseColors);
               }

               int formatVersion = root.has("format_version")
                  ? root.get("format_version").getAsInt() : 1;

               // Compatibility with the original pre-v2 colors.json layout.
               if (root.has("sky_colors") && formatVersion < 2) {
                  JsonObject legacy = root.getAsJsonObject("sky_colors");
                  for (int phase = 5; phase <= 7; phase++) {
                     String key = Integer.toString(phase);
                     if (legacy.has(key) && legacy.get(key).isJsonObject()) {
                        loadedStormColors.put(phase,
                           readPhaseSkyColors(legacy.getAsJsonObject(key), defaultPhaseColors));
                     }
                  }
               } else if (root.has("by_phase")) {
                  JsonObject byPhase = root.getAsJsonObject("by_phase");
                  for (Map.Entry<String, JsonElement> phaseEntry : byPhase.entrySet()) {
                     try {
                        int phase = Integer.parseInt(phaseEntry.getKey());
                        if (phase < 0 || phase > 7 || !phaseEntry.getValue().isJsonObject()) {
                           continue;
                        }
                        loadedStormColors.put(phase,
                           readPhaseSkyColors(phaseEntry.getValue().getAsJsonObject(), defaultPhaseColors));
                     } catch (NumberFormatException exception) {
                        LOGGER.warn("Ignoring invalid Storm color phase key '{}' in {}",
                           phaseEntry.getKey(), entry.getKey());
                     }
                  }
               }

               LOGGER.info("Loaded Storm color settings from {}", entry.getKey());
            } else if ("textures".equals(file)) {
               for (int phase = 0; phase <= 7; phase++) {
                  String key = Integer.toString(phase);
                  StormTextures textures = root.has(key) && root.get(key).isJsonObject()
                     ? readStormTextures(root.getAsJsonObject(key), DEFAULT_STORM_TEXTURES)
                     : DEFAULT_STORM_TEXTURES;
                  loadedStormTextures.put(phase, textures);
               }
               LOGGER.info("Loaded Storm debris-ring textures from {}", entry.getKey());
            }
         } catch (RuntimeException exception) {
            LOGGER.warn("Invalid Storm resource configuration {}", entry.getKey(), exception);
         }
      }

      this.bowelsFogColor = loadedBowelsColor;
      this.tractorBeamColor = loadedTractorBeamColor;
      this.tractorBeamNightColor = loadedTractorBeamNightColor;
      this.stormColors = Map.copyOf(loadedStormColors);
      this.stormTextures = Map.copyOf(loadedStormTextures);
   }

   private static Map<Integer, StormTextures> defaultStormTextures() {
      Map<Integer, StormTextures> defaults = new java.util.HashMap<>();
      for (int phase = 0; phase <= 7; phase++) {
         defaults.put(phase, DEFAULT_STORM_TEXTURES);
      }
      return Map.copyOf(defaults);
   }

   private static StormTextures readStormTextures(JsonObject object, StormTextures fallback) {
      return new StormTextures(
         readResourceLocation(object, "invulnerable", fallback.invulnerable()),
         readResourceLocation(object, "main", fallback.main()),
         readResourceLocation(object, "emissive_decal", fallback.emissiveDecal()),
         readResourceLocation(object, "debris_ring", fallback.debrisRing()));
   }

   private static ResourceLocation readResourceLocation(JsonObject object, String name, ResourceLocation fallback) {
      if (!object.has(name)) {
         return fallback;
      }
      String raw = object.get(name).getAsString();
      ResourceLocation parsed = ResourceLocation.tryParse(raw);
      if (parsed == null) {
         throw new IllegalArgumentException("Invalid texture resource location for " + name + ": " + raw);
      }
      return parsed;
   }

   private static Map<Integer, StormColors> defaultStormColors() {
      Map<Integer, StormColors> defaults = new java.util.HashMap<>();
      for (int phase = 0; phase <= 7; phase++) {
         defaults.put(phase, DEFAULT_STORM_COLORS);
      }
      return Map.copyOf(defaults);
   }

   private static StormColors readStormColors(JsonObject object, StormColors fallback) {
      if (object.has("day") || object.has("night")) {
         if (!object.has("day") || !object.has("night")) {
            throw new IllegalArgumentException("A day/night color set must contain both entries");
         }

         JsonObject day = object.getAsJsonObject("day");
         JsonObject night = object.getAsJsonObject("night");
         return new StormColors(
            readRgbOr(day, "sky_darken", fallback.daySky()),
            readRgbOr(day, "sky_darken_clouds", fallback.dayClouds()),
            readRgbOr(day, "sky_darken_fog", fallback.dayFog()),
            readRgbOr(night, "sky_darken", fallback.nightSky()),
            readRgbOr(night, "sky_darken_clouds", fallback.nightClouds()),
            readRgbOr(night, "sky_darken_fog", fallback.nightFog()),
            readColorOr(object, "night_shine", fallback.nightShine()));
      }

      return new StormColors(
         readRgbOr(object, "sky_darken", fallback.daySky()),
         readRgbOr(object, "sky_darken_clouds", fallback.dayClouds()),
         readRgbOr(object, "sky_darken_fog", fallback.dayFog()),
         fallback.nightSky(),
         fallback.nightClouds(),
         fallback.nightFog(),
         readColorOr(object, "night_shine", fallback.nightShine()));
   }

   /** The original by_phase/legacy phase objects replace sky colors only. */
   private static StormColors readPhaseSkyColors(JsonObject object, StormColors fallback) {
      if (object.has("day") || object.has("night")) {
         if (!object.has("day") || !object.has("night")) {
            throw new IllegalArgumentException("A day/night color set must contain both entries");
         }
         JsonObject day = object.getAsJsonObject("day");
         JsonObject night = object.getAsJsonObject("night");
         return new StormColors(
            readRgbOr(day, "sky_darken", fallback.daySky()),
            readRgbOr(day, "sky_darken_clouds", fallback.dayClouds()),
            readRgbOr(day, "sky_darken_fog", fallback.dayFog()),
            readRgbOr(night, "sky_darken", fallback.nightSky()),
            readRgbOr(night, "sky_darken_clouds", fallback.nightClouds()),
            readRgbOr(night, "sky_darken_fog", fallback.nightFog()),
            fallback.nightShine());
      }
      return new StormColors(
         readRgbOr(object, "sky_darken", fallback.daySky()),
         readRgbOr(object, "sky_darken_clouds", fallback.dayClouds()),
         readRgbOr(object, "sky_darken_fog", fallback.dayFog()),
         fallback.nightSky(), fallback.nightClouds(), fallback.nightFog(), fallback.nightShine());
   }
   private static Color readColorOr(JsonObject object, String name, Color fallback) {
      if (!object.has(name)) {
         return fallback;
      }
      JsonObject color = object.getAsJsonObject(name);
      int alpha = color.has("alpha") ? channel(color, "alpha") : 255;
      return new Color(channel(color, "red"), channel(color, "green"), channel(color, "blue"), alpha);
   }

   private static Vec3 readRgbOr(JsonObject object, String name, Vec3 fallback) {
      return object.has(name) ? readRgb(object.getAsJsonObject(name)) : fallback;
   }

   private static Vec3 readRgb(JsonObject color) {
      return new Vec3(
         channel(color, "red") / 255.0D,
         channel(color, "green") / 255.0D,
         channel(color, "blue") / 255.0D);
   }

   private static Color readColorRgb(JsonObject color) {
      return new Color(channel(color, "red"), channel(color, "green"), channel(color, "blue"));
   }

   private static int channel(JsonObject color, String name) {
      int value = color.get(name).getAsInt();
      if (value < 0 || value > 255) {
         throw new IllegalArgumentException("Color " + name + " channel must be between 0 and 255");
      }
      return value;
   }

   public static Optional<Vec3> getBowelsFogColor() {
      return INSTANCE.bowelsFogColor;
   }

   public static Color getTractorBeamColor() {
      return INSTANCE.tractorBeamColor;
   }

   public static Color getTractorBeamNightColor() {
      return INSTANCE.tractorBeamNightColor;
   }

   public static StormColors getStormColors(int phase) {
      return INSTANCE.stormColors.getOrDefault(
         net.minecraft.util.Mth.clamp(phase, 0, 7), DEFAULT_STORM_COLORS);
   }

   public static Color getNightShineColor(int phase) {
      return getStormColors(phase).nightShine();
   }

   public static StormTextures getStormTextures(int phase) {
      return INSTANCE.stormTextures.getOrDefault(
         net.minecraft.util.Mth.clamp(phase, 0, 7), DEFAULT_STORM_TEXTURES);
   }

   public static ResourceLocation getMainStormTexture(int phase) {
      return getStormTextures(phase).main();
   }

   public static ResourceLocation getInvulnerableStormTexture(int phase) {
      return getStormTextures(phase).invulnerable();
   }

   public static ResourceLocation getEmissiveDecalTexture(int phase) {
      return getStormTextures(phase).emissiveDecal();
   }

   public static ResourceLocation getDebrisRingTexture(int phase) {
      return getStormTextures(phase).debrisRing();
   }
}
