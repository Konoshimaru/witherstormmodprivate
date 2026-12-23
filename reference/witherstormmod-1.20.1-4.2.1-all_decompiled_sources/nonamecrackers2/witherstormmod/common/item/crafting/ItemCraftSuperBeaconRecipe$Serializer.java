/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item.crafting;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraftforge.registries.ForgeRegistries;
import nonamecrackers2.witherstormmod.common.item.crafting.ItemCraftSuperBeaconRecipe;
import nonamecrackers2.witherstormmod.common.item.crafting.SuperBeaconRecipe;
import org.jetbrains.annotations.Nullable;

public class ItemCraftSuperBeaconRecipe$Serializer
implements RecipeSerializer<ItemCraftSuperBeaconRecipe> {
    public ItemCraftSuperBeaconRecipe fromJson(ResourceLocation id, JsonObject object) {
        JsonArray array = GsonHelper.m_13933_(object, "ingredients");
        NonNullList<Ingredient> ingredients = (NonNullList<Ingredient>)(NonNullList)NonNullList.m_122779_();
        int i = 0;
        while (true) {
            if (i >= array.size()) break;
            ingredients.add(Ingredient.m_43917_(array.get(i)));
            i++;
        }
        if (!object.has("result")) {
            throw new JsonSyntaxException("Missing result, expected to find a string or object");
        }
        ItemStack stack;
        if (object.get("result").isJsonObject()) {
            stack = ShapedRecipe.m_151274_(object.get("result").getAsJsonObject());
        } else {
            String rawId = GsonHelper.m_13906_(object, "result");
            ResourceLocation itemId = new ResourceLocation(rawId);
            Item item = (Item)ForgeRegistries.ITEMS.getValue(itemId);
            if (!(item != null)) {
                throw new JsonSyntaxException("Unknown item '" + rawId + "'");
            }
            stack = new ItemStack(item);
        }
        return new ItemCraftSuperBeaconRecipe(id, ingredients, stack, SuperBeaconRecipe.Condition.fromJson(object, "condition"));
    }

    public @Nullable @Nullable ItemCraftSuperBeaconRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
        NonNullList<Ingredient> ingredients = (NonNullList)buffer.m_236838_(NonNullList::m_182647_, ItemCraftSuperBeaconRecipe.Serializer::lambda$fromNetwork$0);
        ItemStack item = buffer.m_130267_();
        SuperBeaconRecipe.Condition condition = (SuperBeaconRecipe.Condition)buffer.m_130066_(SuperBeaconRecipe.Condition.class);
        return new ItemCraftSuperBeaconRecipe(id, ingredients, item, condition);
    }

    public void toNetwork(FriendlyByteBuf buffer, ItemCraftSuperBeaconRecipe recipe) {
        buffer.m_236828_(recipe.ingredients, ItemCraftSuperBeaconRecipe.Serializer::lambda$toNetwork$1);
        buffer.m_130055_(recipe.result);
        buffer.m_130068_(recipe.getCondition());
    }
}
