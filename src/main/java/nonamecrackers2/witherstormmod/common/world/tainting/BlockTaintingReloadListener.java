package nonamecrackers2.witherstormmod.common.world.tainting;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Loads the original data-driven block-tainting rules from data/<namespace>/tainting/block. */
public final class BlockTaintingReloadListener extends SimpleJsonResourceReloadListener {
   private static final Logger LOGGER = LoggerFactory.getLogger(BlockTaintingReloadListener.class);
   private static final Gson GSON = new GsonBuilder().create();

   public static final BlockTaintingReloadListener INSTANCE = new BlockTaintingReloadListener();

   private volatile List<Rule> rules = List.of();

   private BlockTaintingReloadListener() {
      super(GSON, "tainting/block");
   }

   @Override
   protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
      List<Rule> loaded = new ArrayList<>();
      for (Map.Entry<ResourceLocation, JsonElement> entry : files.entrySet()) {
         ResourceLocation id = entry.getKey();
         try {
            JsonObject json = entry.getValue().getAsJsonObject();
            String blockId = json.get("block").getAsString();
            Block block = null;
            TagKey<Block> tag = null;

            if (blockId.startsWith("#")) {
               ResourceLocation tagId = ResourceLocation.tryParse(blockId.substring(1));
               if (tagId == null) {
                  throw new IllegalArgumentException("Invalid block tag: " + blockId);
               }
               tag = TagKey.create(Registries.BLOCK, tagId);
            } else {
               ResourceLocation idOfBlock = ResourceLocation.tryParse(blockId);
               if (idOfBlock == null) {
                  throw new IllegalArgumentException("Invalid block id: " + blockId);
               }
               block = BuiltInRegistries.BLOCK.getOptional(idOfBlock)
                  .orElseThrow(() -> new IllegalArgumentException("Unknown block: " + blockId));
            }

            BlockState replacement = BlockState.CODEC.parse(JsonOps.INSTANCE, json.get("replacement"))
               .resultOrPartial(message -> LOGGER.warn("Invalid replacement in block-taint rule {}: {}", id, message))
               .orElseThrow(() -> new IllegalArgumentException("Invalid replacement block state"));

            List<Property<?>> copyProperties = new ArrayList<>();
            if (json.has("properties_to_copy")) {
               for (JsonElement propertyJson : json.getAsJsonArray("properties_to_copy")) {
                  String propertyName = propertyJson.getAsString();
                  Property<?> property = replacement.getBlock().getStateDefinition().getProperty(propertyName);
                  if (property == null) {
                     throw new IllegalArgumentException("Unknown replacement property: " + propertyName);
                  }
                  if (copyProperties.contains(property)) {
                     throw new IllegalArgumentException("Duplicate property: " + propertyName);
                  }
                  copyProperties.add(property);
               }
            }

            ResourceLocation potionEffect = null;
            if (json.has("potion_effect")) {
               potionEffect = ResourceLocation.tryParse(json.get("potion_effect").getAsString());
               if (potionEffect == null || BuiltInRegistries.MOB_EFFECT.getOptional(potionEffect).isEmpty()) {
                  throw new IllegalArgumentException("Unknown potion effect: " + json.get("potion_effect"));
               }
            }

            loaded.add(new Rule(id, block, tag, replacement, List.copyOf(copyProperties), potionEffect));
         } catch (RuntimeException exception) {
            LOGGER.warn("Failed to load block-taint rule {}", id, exception);
         }
      }

      loaded.sort(Comparator.comparing(Rule::isTag).reversed());
      this.rules = List.copyOf(loaded);
      LOGGER.info("Loaded {} block-tainting rules", this.rules.size());
   }

   /** Whether any loaded block-tainting rule accepts this state. */
   public boolean canConvertBlock(BlockState state) {
      if (state == null) {
         return false;
      }
      for (Rule rule : this.rules) {
         if (rule.matches(state)) {
            return true;
         }
      }
      return false;
   }

   /**
    * Applies the first matching block-tainting rule at one position, independent
    * of potion filters. This is used by non-potion systems such as the Sickened Bee.
    */
   public boolean convertBlock(BlockPos pos, Level level) {
      if (level.isClientSide || !level.isLoaded(pos) || this.rules.isEmpty()) {
         return false;
      }

      BlockState original = level.getBlockState(pos);
      for (Rule rule : this.rules) {
         if (!rule.matches(original)) {
            continue;
         }

         BlockState replacement = rule.replacement();
         for (Property<?> property : rule.copyProperties()) {
            replacement = copyProperty(original, replacement, property);
         }
         return !replacement.equals(original) && level.setBlock(pos, replacement, 3);
      }
      return false;
   }

   /** Applies rules whose potion-effect filter is present and matches the thrown potion. */
   public int convertBlocks(BoundingBox bounds, Level level, PotionContents potionContents) {
      if (level.isClientSide || potionContents == null || this.rules.isEmpty()) {
         return 0;
      }

      int[] changed = {0};
      BlockPos.betweenClosedStream(bounds).forEach(pos -> {
         if (!level.isLoaded(pos)) {
            return;
         }

         BlockState original = level.getBlockState(pos);
         for (Rule rule : this.rules) {
            if (rule.potionEffect() == null || !rule.matches(original)
                  || !rule.matchesPotion(potionContents)) {
               continue;
            }

            BlockState replacement = rule.replacement();
            for (Property<?> property : rule.copyProperties()) {
               replacement = copyProperty(original, replacement, property);
            }
            if (!replacement.equals(original) && level.setBlock(pos, replacement, 3)) {
               changed[0]++;
            }
            break;
         }
      });
      return changed[0];
   }

   @SuppressWarnings({"rawtypes", "unchecked"})
   private static BlockState copyProperty(BlockState source, BlockState replacement, Property<?> property) {
      if (!source.hasProperty(property) || !replacement.hasProperty(property)) {
         return replacement;
      }
      Property rawProperty = property;
      return replacement.setValue(rawProperty, source.getValue(rawProperty));
   }

   private record Rule(ResourceLocation id, Block block, TagKey<Block> tag, BlockState replacement,
         List<Property<?>> copyProperties, ResourceLocation potionEffect) {
      private boolean isTag() {
         return this.tag != null;
      }

      private boolean matches(BlockState state) {
         return this.block != null ? state.is(this.block) : this.tag != null && state.is(this.tag);
      }

      private boolean matchesPotion(PotionContents contents) {
         for (MobEffectInstance instance : contents.getAllEffects()) {
            ResourceLocation effectId = BuiltInRegistries.MOB_EFFECT.getKey(instance.getEffect().value());
            if (this.potionEffect.equals(effectId)) {
               return true;
            }
         }
         return false;
      }
   }
}
