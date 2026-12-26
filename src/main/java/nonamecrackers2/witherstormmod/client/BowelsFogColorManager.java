package nonamecrackers2.witherstormmod.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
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
 * Loads the optional bowels_fog entry from client resource-pack config/colors.json.
 * When absent, BowelsDimensionEffects uses the normal Nether fog colour.
 */
public final class BowelsFogColorManager extends SimpleJsonResourceReloadListener {
   private static final Logger LOGGER = LoggerFactory.getLogger(BowelsFogColorManager.class);
   private static final Gson GSON = new GsonBuilder().create();

   public static final BowelsFogColorManager INSTANCE = new BowelsFogColorManager();

   public record StormFogColors(Vec3 day, Vec3 night) {
   }

   private static final Vec3 DEFAULT_STORM_FOG =
      new Vec3(133.0D / 255.0D, 69.0D / 255.0D, 62.0D / 255.0D);
   private static final StormFogColors DEFAULT_STORM_FOG_COLORS =
      new StormFogColors(DEFAULT_STORM_FOG, null);

   private volatile Optional<Vec3> bowelsFogColor = Optional.empty();
   private volatile Map<Integer, StormFogColors> stormFogColors = defaultStormFogColors();

   private BowelsFogColorManager() {
      super(GSON, "config");
   }

   @Override
   protected void apply(Map<ResourceLocation, JsonElement> resources,
         ResourceManager resourceManager, ProfilerFiller profiler) {
      Optional<Vec3> loadedBowelsColor = Optional.empty();
      Map<Integer, StormFogColors> loadedStormColors = defaultStormFogColors();

      for (Map.Entry<ResourceLocation, JsonElement> entry : resources.entrySet()) {
         if (!"colors".equals(entry.getKey().getPath())) {
            continue;
         }

         try {
            JsonObject root = entry.getValue().getAsJsonObject();
            if (root.has("bowels_fog")) {
               JsonObject color = root.getAsJsonObject("bowels_fog");
               loadedBowelsColor = Optional.of(readRgb(color));
            }

            StormFogColors defaultPhaseColors = readStormFogColors(root, DEFAULT_STORM_FOG_COLORS);
            for (int phase = 0; phase <= 7; phase++) {
               loadedStormColors.put(phase, defaultPhaseColors);
            }

            int formatVersion = root.has("format_version")
               ? root.get("format_version").getAsInt() : 1;

            // Legacy colors.json files used sky_colors for phases 5–7.
            if (root.has("sky_colors") && formatVersion < 2) {
               JsonObject legacy = root.getAsJsonObject("sky_colors");
               for (int phase = 5; phase <= 7; phase++) {
                  String key = Integer.toString(phase);
                  if (legacy.has(key)) {
                     loadedStormColors.put(phase,
                        readStormFogColors(legacy.getAsJsonObject(key), defaultPhaseColors));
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
                        readStormFogColors(phaseEntry.getValue().getAsJsonObject(), defaultPhaseColors));
                  } catch (NumberFormatException exception) {
                     LOGGER.warn("Ignoring invalid Storm color phase key '{}' in {}", phaseEntry.getKey(), entry.getKey());
                  }
               }
            }

            LOGGER.info("Loaded Storm fog colors from {}", entry.getKey());
            break;
         } catch (RuntimeException exception) {
            LOGGER.warn("Invalid color configuration {}", entry.getKey(), exception);
         }
      }

      this.bowelsFogColor = loadedBowelsColor;
      this.stormFogColors = Map.copyOf(loadedStormColors);
   }

   private static Map<Integer, StormFogColors> defaultStormFogColors() {
      Map<Integer, StormFogColors> defaults = new java.util.HashMap<>();
      for (int phase = 0; phase <= 7; phase++) {
         defaults.put(phase, DEFAULT_STORM_FOG_COLORS);
      }
      return Map.copyOf(defaults);
   }

   private static StormFogColors readStormFogColors(JsonObject object, StormFogColors fallback) {
      if (object.has("day") || object.has("night")) {
         Vec3 day = fallback.day();
         Vec3 night = null;

         if (object.has("day")) {
            JsonObject dayObject = object.getAsJsonObject("day");
            if (dayObject.has("sky_darken_fog")) {
               day = readRgb(dayObject.getAsJsonObject("sky_darken_fog"));
            }
         }
         if (object.has("night")) {
            JsonObject nightObject = object.getAsJsonObject("night");
            if (nightObject.has("sky_darken_fog")) {
               night = readRgb(nightObject.getAsJsonObject("sky_darken_fog"));
            }
         }
         return new StormFogColors(day, night);
      }

      if (object.has("sky_darken_fog")) {
         return new StormFogColors(readRgb(object.getAsJsonObject("sky_darken_fog")), null);
      }
      return fallback;
   }

   private static Vec3 readRgb(JsonObject color) {
      return new Vec3(
         channel(color, "red") / 255.0D,
         channel(color, "green") / 255.0D,
         channel(color, "blue") / 255.0D);
   }

   private static int channel(JsonObject color, String name) {
      int value = color.get(name).getAsInt();
      if (value < 0 || value > 255) {
         throw new IllegalArgumentException("Bowels fog " + name + " channel must be between 0 and 255");
      }
      return value;
   }

   public static Optional<Vec3> getBowelsFogColor() {
      return INSTANCE.bowelsFogColor;
   }

   public static StormFogColors getStormFogColors(int phase) {
      return INSTANCE.stormFogColors.getOrDefault(
         net.minecraft.util.Mth.clamp(phase, 0, 7), DEFAULT_STORM_FOG_COLORS);
   }
}
