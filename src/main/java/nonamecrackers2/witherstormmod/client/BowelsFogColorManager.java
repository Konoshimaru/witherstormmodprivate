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

   private volatile Optional<Vec3> bowelsFogColor = Optional.empty();

   private BowelsFogColorManager() {
      super(GSON, "config");
   }

   @Override
   protected void apply(Map<ResourceLocation, JsonElement> resources,
         ResourceManager resourceManager, ProfilerFiller profiler) {
      Optional<Vec3> loadedColor = Optional.empty();

      for (Map.Entry<ResourceLocation, JsonElement> entry : resources.entrySet()) {
         if (!"colors".equals(entry.getKey().getPath())) {
            continue;
         }

         try {
            JsonObject root = entry.getValue().getAsJsonObject();
            if (!root.has("bowels_fog")) {
               continue;
            }

            JsonObject color = root.getAsJsonObject("bowels_fog");
            int red = channel(color, "red");
            int green = channel(color, "green");
            int blue = channel(color, "blue");
            loadedColor = Optional.of(new Vec3(
               red / 255.0D,
               green / 255.0D,
               blue / 255.0D));
            LOGGER.info("Loaded custom Bowels fog color from {}", entry.getKey());
            break;
         } catch (RuntimeException exception) {
            LOGGER.warn("Invalid bowels_fog color in resource config {}", entry.getKey(), exception);
         }
      }

      this.bowelsFogColor = loadedColor;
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
}
