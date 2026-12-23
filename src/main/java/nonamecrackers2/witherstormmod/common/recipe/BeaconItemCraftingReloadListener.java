package nonamecrackers2.witherstormmod.common.recipe;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import nonamecrackers2.witherstormmod.common.blockentity.SuperBeaconBlockEntity;

/**
 * Reads the original item_craft_super_beacon recipe files from the datapack.
 * These are deliberately kept separate from vanilla crafting recipes: the main
 * beacon matches the ingredients across its 16 hopper-fed slots and ejects the
 * result only when the recipe's activation condition is satisfied.
 */
public final class BeaconItemCraftingReloadListener extends SimpleJsonResourceReloadListener {
   private static final Logger LOGGER = LoggerFactory.getLogger(BeaconItemCraftingReloadListener.class);
   private static final Gson GSON = new GsonBuilder().create();

   public static final BeaconItemCraftingReloadListener INSTANCE = new BeaconItemCraftingReloadListener();

   private volatile List<BeaconItemRecipe> recipes = List.of();

   private BeaconItemCraftingReloadListener() {
      super(GSON, "recipe");
   }

   @Override
   protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
      List<BeaconItemRecipe> loaded = new ArrayList<>();
      for (Map.Entry<ResourceLocation, JsonElement> entry : files.entrySet()) {
         try {
            JsonObject json = entry.getValue().getAsJsonObject();
            if (!json.has("type") || !"witherstormmod:item_craft_super_beacon".equals(json.get("type").getAsString())) {
               continue;
            }

            JsonArray ingredientJson = json.getAsJsonArray("ingredients");
            if (ingredientJson.isEmpty()) {
               throw new IllegalArgumentException("The beacon recipe has no ingredients");
            }

            List<IngredientSpec> ingredients = new ArrayList<>();
            for (JsonElement element : ingredientJson) {
               ingredients.add(parseIngredient(element));
            }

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

            Condition condition = Condition.parse(json.has("condition") ? json.get("condition").getAsString() : "none");
            loaded.add(new BeaconItemRecipe(entry.getKey(), condition, List.copyOf(ingredients),
               new ItemStack(resultItem, count)));
         } catch (RuntimeException exception) {
            LOGGER.warn("Failed to load Withered Beacon item recipe {}", entry.getKey(), exception);
         }
      }

      this.recipes = List.copyOf(loaded);
      LOGGER.info("Loaded {} Withered Beacon item-crafting recipes", this.recipes.size());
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

   /** Returns a copy of the first matching output, or ItemStack.EMPTY. */
   public ItemStack findCraftResult(SuperBeaconBlockEntity beacon) {
      for (BeaconItemRecipe recipe : this.recipes) {
         if (recipe.condition().matches(beacon) && recipe.matches(beacon)) {
            return recipe.result().copy();
         }
      }
      return ItemStack.EMPTY;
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
            default -> NONE;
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
      private boolean matches(SuperBeaconBlockEntity beacon) {
         List<ItemStack> occupied = new ArrayList<>();
         for (int slot = 0; slot < beacon.getContainerSize(); slot++) {
            ItemStack stack = beacon.getItem(slot);
            if (!stack.isEmpty()) {
               occupied.add(stack);
            }
         }

         if (occupied.size() != this.ingredients.size()) {
            return false;
         }

         List<IngredientSpec> ordered = new ArrayList<>(this.ingredients);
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
