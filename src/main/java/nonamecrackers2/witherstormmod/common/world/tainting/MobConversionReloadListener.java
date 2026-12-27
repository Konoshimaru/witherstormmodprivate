package nonamecrackers2.witherstormmod.common.world.tainting;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Loads the original data-driven vanilla-to-Sickened entity conversion rules. */
public final class MobConversionReloadListener extends SimpleJsonResourceReloadListener {
   private static final Logger LOGGER = LoggerFactory.getLogger(MobConversionReloadListener.class);
   private static final Gson GSON = new GsonBuilder().create();

   public static final MobConversionReloadListener INSTANCE = new MobConversionReloadListener();

   private volatile Map<EntityType<?>, Conversion> conversions = Map.of();

   private MobConversionReloadListener() {
      super(GSON, "tainting/entity");
   }

   @Override
   protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
      Map<EntityType<?>, Conversion> loaded = new LinkedHashMap<>();
      for (Map.Entry<ResourceLocation, JsonElement> entry : files.entrySet()) {
         try {
            JsonObject json = entry.getValue().getAsJsonObject();
            ResourceLocation fromId = ResourceLocation.tryParse(json.get("from").getAsString());
            ResourceLocation toId = ResourceLocation.tryParse(json.get("to").getAsString());
            if (fromId == null || toId == null) {
               throw new IllegalArgumentException("Invalid entity type identifier");
            }

            EntityType<?> from = BuiltInRegistries.ENTITY_TYPE.getOptional(fromId)
               .orElseThrow(() -> new IllegalArgumentException("Unknown source entity: " + fromId));
            EntityType<?> to = BuiltInRegistries.ENTITY_TYPE.getOptional(toId)
               .orElseThrow(() -> new IllegalArgumentException("Unknown Sickened entity: " + toId));
            boolean fromSickness = json.has("convert_from_sickness")
               && json.get("convert_from_sickness").getAsBoolean();

            if (loaded.putIfAbsent(from, new Conversion(to, fromSickness)) != null) {
               LOGGER.warn("Duplicate mob conversion rule for {}; keeping the first entry", fromId);
            }
         } catch (RuntimeException exception) {
            LOGGER.warn("Failed to load mob-conversion rule {}", entry.getKey(), exception);
         }
      }

      this.conversions = Map.copyOf(loaded);
      LOGGER.info("Loaded {} original mob-conversion rules", this.conversions.size());
   }

   public EntityType<?> getConvertedType(EntityType<?> from) {
      Conversion conversion = this.conversions.get(from);
      return conversion == null ? null : conversion.to();
   }

   /**
    * Resolves a persisted source type only when the active data-driven rule
    * actually maps it to this Sickened type. This prevents stale or malformed
    * entity data from curing into an unrelated entity type.
    */
   public EntityType<?> getOriginalType(EntityType<?> converted, ResourceLocation originalId) {
      EntityType<?> original = BuiltInRegistries.ENTITY_TYPE.getOptional(originalId).orElse(null);
      if (original == null) {
         return null;
      }

      Conversion conversion = this.conversions.get(original);
      return conversion != null && conversion.to() == converted ? original : null;
   }

   public boolean canConvertFromWitherSickness(EntityType<?> from) {
      Conversion conversion = this.conversions.get(from);
      return conversion != null && conversion.convertFromWitherSickness();
   }

   public int getLoadedRuleCount() {
      return this.conversions.size();
   }

   private record Conversion(EntityType<?> to, boolean convertFromWitherSickness) {
   }
}
