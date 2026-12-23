package nonamecrackers2.witherstormmod.common.init;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.common.recipe.BeaconItemRecipe;

import java.util.function.Supplier;

public final class WitherStormModRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
        DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, WitherStormMod.MODID);

    public static final Supplier<RecipeSerializer<BeaconItemRecipe>> BEACON_ITEM =
        SERIALIZERS.register("item_craft_super_beacon", BeaconItemRecipeSerializer::new);

    private WitherStormModRecipeSerializers() {}

    private static final class BeaconItemRecipeSerializer implements RecipeSerializer<BeaconItemRecipe> {
        @Override
        public BeaconItemRecipe fromJson(ResourceLocation id, JsonObject json) {
            JsonArray ingredientJson = GsonHelper.getAsJsonArray(json, "ingredients");
            NonNullList<Ingredient> ingredients = NonNullList.create();
            for (int i = 0; i < ingredientJson.size(); i++) {
                ingredients.add(Ingredient.fromJson(ingredientJson.get(i)));
            }
            if (ingredients.isEmpty()) {
                throw new JsonSyntaxException("A Withered Beacon recipe must contain at least one ingredient");
            }
            JsonObject resultJson = GsonHelper.getAsJsonObject(json, "result");
            String itemName = GsonHelper.getAsString(resultJson, "item");
            ResourceLocation itemId = ResourceLocation.tryParse(itemName);
            Item item = itemId == null ? Items.AIR : BuiltInRegistries.ITEM.get(itemId);
            if (item == Items.AIR) {
                throw new JsonSyntaxException("Unknown Withered Beacon recipe result item: " + itemName);
            }
            int count = GsonHelper.getAsInt(resultJson, "count", 1);
            if (count < 1 || count > item.getMaxStackSize()) {
                throw new JsonSyntaxException("Invalid result count " + count + " for " + itemName);
            }
            ItemStack result = new ItemStack(item, count);
            String condition = GsonHelper.getAsString(json, "condition", "none");
            boolean requiresActive = switch (condition) {
                case "none" -> false;
                case "main_activated" -> true;
                default -> throw new JsonSyntaxException("Unsupported Withered Beacon recipe condition: " + condition);
            };
            return new BeaconItemRecipe(id, ingredients, result, requiresActive);
        }

        @Override
        public BeaconItemRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            int size = buffer.readVarInt();
            if (size < 1 || size > 16) {
                throw new IllegalArgumentException("Invalid Withered Beacon ingredient count: " + size);
            }
            NonNullList<Ingredient> ingredients = NonNullList.create();
            for (int i = 0; i < size; i++) ingredients.add(Ingredient.fromNetwork(buffer));
            ItemStack result = buffer.readItem();
            boolean requiresActive = buffer.readBoolean();
            return new BeaconItemRecipe(id, ingredients, result, requiresActive);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, BeaconItemRecipe recipe) {
            buffer.writeVarInt(recipe.getIngredients().size());
            for (Ingredient ingredient : recipe.getIngredients()) ingredient.toNetwork(buffer);
            buffer.writeItem(recipe.getResult());
            buffer.writeBoolean(recipe.requiresActive());
        }
    }
}
