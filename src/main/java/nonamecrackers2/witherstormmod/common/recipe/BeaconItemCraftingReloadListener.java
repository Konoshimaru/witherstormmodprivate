package nonamecrackers2.witherstormmod.common.recipe;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import nonamecrackers2.witherstormmod.common.blockentity.SuperBeaconBlockEntity;

/**
 * Loads both original custom beacon recipe families. Ingredients are matched
 * across the 16 hopper-fed slots, independently of slot order.
 */
public final class BeaconItemCraftingReloadListener extends SimpleJsonResourceReloadListener {
   private static final Logger LOGGER = LoggerFactory.getLogger(BeaconItemCraftingReloadListener.class);
   private static final Gson GSON = new GsonBuilder().create();

   public static final BeaconItemCraftingReloadListener INSTANCE = new BeaconItemCraftingReloadListener();

   private volatile List<BeaconItemRecipe> recipes = List.of();
   private volatile List<BeaconEntityRecipe> entityRecipes = List.of();

   private BeaconItemCraftingReloadListener() {
      super(GSON, "recipe");
   }

   @Override
   protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
      List<BeaconItemRecipe> loadedItems = new ArrayList<>();
      List<BeaconEntityRecipe> loadedEntities = new ArrayList<>();
      for (Map.Entry<ResourceLocation, JsonElement> entry : files.entrySet()) {
         try {
            JsonObject json = entry.getValue().getAsJsonObject();
            String type = json.has("type") ? json.get("type").getAsString() : "";
            if ("witherstormmod:item_craft_super_beacon".equals(type)) {
               loadedItems.add(parseItemRecipe(entry.getKey(), json));
            } else if ("witherstormmod:resummon_super_beacon".equals(type)) {
               BeaconEntityRecipe parsed = parseEntityRecipe(entry.getKey(), json);
               if (parsed != null) {
                  loadedEntities.add(parsed);
               }
            }
         } catch (RuntimeException exception) {
            LOGGER.warn("Failed to load Withered Beacon recipe {}", entry.getKey(), exception);
         }
      }

      this.recipes = List.copyOf(loadedItems);
      this.entityRecipes = List.copyOf(loadedEntities);
      LOGGER.info("Loaded {} Withered Beacon item recipes and {} entity resummoning recipes",
         this.recipes.size(), this.entityRecipes.size());
   }

   private static BeaconItemRecipe parseItemRecipe(ResourceLocation id, JsonObject json) {
      List<IngredientSpec> ingredients = parseIngredients(json);
      JsonObject resultJson = json.getAsJsonObject("result");
      ResourceLocation resultId = ResourceLocation.tryParse(resultJson.get("item").getAsString());
      if (resultId == null) {
         throw new IllegalArgumentException("Invalid item result id");
      }
      Item resultItem = BuiltInRegistries.ITEM.getOptional(resultId)
         .orElseThrow(() -> new IllegalArgumentException("Unknown item result: " + resultId));
      int count = resultJson.has("count") ? resultJson.get("count").getAsInt() : 1;
      if (count < 1 || count > resultItem.getDefaultMaxStackSize()) {
         throw new IllegalArgumentException("Invalid result stack size: " + count);
      }
      return new BeaconItemRecipe(id, parseCondition(json), ingredients, new ItemStack(resultItem, count));
   }

   private static BeaconEntityRecipe parseEntityRecipe(ResourceLocation id, JsonObject json) {
      ResourceLocation entityId = ResourceLocation.tryParse(json.get("entity").getAsString());
      if (entityId == null) {
         throw new IllegalArgumentException("Invalid entity result id");
      }

      // These recipes are intentionally limited to the supported non-Storm mobs.
      // As in the original, the beacon can also resummon the Symbiont and the Wither Storm.
      boolean symbiont = entityId.equals(ResourceLocation.fromNamespaceAndPath("witherstormmod", "withered_symbiont"));
      boolean vanillaReuben = entityId.equals(ResourceLocation.withDefaultNamespace("pig"));
      boolean sickenedMob = entityId.getNamespace().equals("witherstormmod")
         && entityId.getPath().startsWith("sickened_")
         && !entityId.getPath().equals("sickened_pillager");
      boolean storm = entityId.equals(ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm"));
      if (!vanillaReuben && !sickenedMob && !symbiont && !storm) {
         LOGGER.warn("Ignoring unsupported or restricted Withered Beacon resummoning recipe {} -> {}", id, entityId);
         return null;
      }

      EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getOptional(entityId)
         .orElseThrow(() -> new IllegalArgumentException("Unknown entity result: " + entityId));
      CompoundTag entityData = new CompoundTag();
      if (json.has("nbt")) {
         try {
            entityData = TagParser.parseTag(json.get("nbt").getAsString());
         } catch (CommandSyntaxException exception) {
            throw new IllegalArgumentException("Invalid entity NBT for " + entityId, exception);
         }
      }
      return new BeaconEntityRecipe(id, parseCondition(json), parseIngredients(json), entityType, entityData);
   }

   private static Condition parseCondition(JsonObject json) {
      return Condition.parse(json.has("condition") ? json.get("condition").getAsString() : "none");
   }

   private static List<IngredientSpec> parseIngredients(JsonObject json) {
      JsonArray ingredientJson = json.getAsJsonArray("ingredients");
      if (ingredientJson == null || ingredientJson.isEmpty()) {
         throw new IllegalArgumentException("The beacon recipe has no ingredients");
      }

      List<IngredientSpec> ingredients = new ArrayList<>();
      for (JsonElement element : ingredientJson) {
         ingredients.add(parseIngredient(element));
      }
      if (ingredients.size() > SuperBeaconBlockEntity.INVENTORY_SIZE) {
         throw new IllegalArgumentException("Recipe exceeds the beacon inventory size");
      }
      return List.copyOf(ingredients);
   }

   private static IngredientSpec parseIngredient(JsonElement element) {
      List<Matcher> alternatives = new ArrayList<>();
      if (element.isJsonArray()) {
         for (JsonElement alternative : element.getAsJsonArray()) {
            addMatcher(alternative, alternatives);
         }
      } else {
         addMatcher(element, alternatives);
      }
      if (alternatives.isEmpty()) {
         throw new IllegalArgumentException("An ingredient has no valid alternatives");
      }
      return new IngredientSpec(List.copyOf(alternatives));
   }

   private static void addMatcher(JsonElement element, List<Matcher> output) {
      JsonObject object = element.getAsJsonObject();
      boolean isTag = object.has("tag");
      String rawId;
      if (isTag) {
         rawId = object.get("tag").getAsString();
      } else if (object.has("item")) {
         rawId = object.get("item").getAsString();
      } else {
         throw new IllegalArgumentException("Ingredient needs an item or tag key");
      }

      ResourceLocation id = ResourceLocation.tryParse(rawId);
      if (id == null) {
         throw new IllegalArgumentException("Invalid ingredient id: " + rawId);
      }
      if (!isTag && BuiltInRegistries.ITEM.getOptional(id).isEmpty()) {
         throw new IllegalArgumentException("Unknown ingredient item: " + id);
      }
      output.add(new Matcher(id, isTag));
   }

   /** Returns the first craftable item result, or ItemStack.EMPTY. */
   public ItemStack findCraftResult(SuperBeaconBlockEntity beacon) {
      for (BeaconItemRecipe recipe : this.recipes) {
         if (recipe.condition().matches(beacon) && matchesIngredients(recipe.ingredients(), beacon)) {
            return recipe.result().copy();
         }
      }
      return ItemStack.EMPTY;
   }

   /** Returns the first supported entity result, or null when no recipe matches. */
   public ResummonResult findResummonResult(SuperBeaconBlockEntity beacon) {
      for (BeaconEntityRecipe recipe : this.entityRecipes) {
         if (recipe.condition().matches(beacon) && matchesIngredients(recipe.ingredients(), beacon)) {
            return new ResummonResult(recipe.entityType(), recipe.entityData().copy());
         }
      }
      return null;
   }

   private static boolean matchesIngredients(List<IngredientSpec> ingredients, SuperBeaconBlockEntity beacon) {
      List<ItemStack> occupied = new ArrayList<>();
      for (int slot = 0; slot < beacon.getContainerSize(); slot++) {
         ItemStack stack = beacon.getItem(slot);
         if (!stack.isEmpty()) {
            occupied.add(stack);
         }
      }

      if (occupied.size() != ingredients.size()) {
         return false;
      }

      List<IngredientSpec> ordered = new ArrayList<>(ingredients);
      ordered.sort((first, second) ->
         Integer.compare(candidateCount(first, occupied), candidateCount(second, occupied)));
      for (IngredientSpec ingredient : ordered) {
         if (candidateCount(ingredient, occupied) == 0) {
            return false;
         }
      }
      return assignIngredients(ordered, occupied, new boolean[occupied.size()], 0);
   }

   private static boolean assignIngredients(List<IngredientSpec> ingredients, List<ItemStack> stacks,
         boolean[] used, int index) {
      if (index >= ingredients.size()) {
         return true;
      }

      IngredientSpec ingredient = ingredients.get(index);
      for (int slot = 0; slot < stacks.size(); slot++) {
         if (!used[slot] && ingredient.matches(stacks.get(slot))) {
            used[slot] = true;
            if (assignIngredients(ingredients, stacks, used, index + 1)) {
               return true;
            }
            used[slot] = false;
         }
      }
      return false;
   }

   private static int candidateCount(IngredientSpec ingredient, List<ItemStack> stacks) {
      int count = 0;
      for (ItemStack stack : stacks) {
         if (ingredient.matches(stack)) {
            count++;
         }
      }
      return count;
   }

   public record ResummonResult(EntityType<?> entityType, CompoundTag entityData) {
      public ResummonResult {
         entityData = entityData.copy();
      }
   }

   private enum Condition {
      NONE,
      MAIN_ACTIVATED,
      ALL_SUPPORTS,
      FULLY_COMPLETED;

      private static Condition parse(String value) {
         return switch (value) {
            case "main_activated" -> MAIN_ACTIVATED;
            case "all_supports" -> ALL_SUPPORTS;
            case "fully_completed" -> FULLY_COMPLETED;
            case "none" -> NONE;
            default -> throw new IllegalArgumentException("Unknown beacon recipe condition: " + value);
         };
      }

      private boolean matches(SuperBeaconBlockEntity beacon) {
         return switch (this) {
            case NONE -> true;
            case MAIN_ACTIVATED -> beacon.isActive();
            case ALL_SUPPORTS -> beacon.isActive() && beacon.getConnected().size() == 4;
            case FULLY_COMPLETED -> beacon.isActive() && beacon.getConnected().size() == 4
               && beacon.getBeaconLevel() == 4;
         };
      }
   }

   private record BeaconItemRecipe(ResourceLocation id, Condition condition,
         List<IngredientSpec> ingredients, ItemStack result) {
   }

   private record BeaconEntityRecipe(ResourceLocation id, Condition condition,
         List<IngredientSpec> ingredients, EntityType<?> entityType, CompoundTag entityData) {
   }

   private record IngredientSpec(List<Matcher> alternatives) {
      private boolean matches(ItemStack stack) {
         for (Matcher matcher : this.alternatives) {
            if (matcher.matches(stack)) {
               return true;
            }
         }
         return false;
      }
   }

   private record Matcher(ResourceLocation id, boolean tag) {
      private boolean matches(ItemStack stack) {
         if (this.tag) {
            return stack.is(TagKey.create(Registries.ITEM, this.id));
         }
         return BuiltInRegistries.ITEM.getOptional(this.id).map(stack::is).orElse(false);
      }
   }
}
