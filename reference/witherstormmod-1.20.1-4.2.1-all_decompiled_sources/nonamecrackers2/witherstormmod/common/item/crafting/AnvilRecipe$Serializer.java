/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item.crafting;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraftforge.registries.ForgeRegistries;
import nonamecrackers2.witherstormmod.common.item.crafting.AnvilRecipe;
import org.jetbrains.annotations.Nullable;

public class AnvilRecipe$Serializer
implements RecipeSerializer<AnvilRecipe> {
    public AnvilRecipe fromJson(ResourceLocation id, JsonObject object) {
        Ingredient left = Ingredient.m_43917_(object.get("left"));
        Ingredient right = Ingredient.m_43917_(object.get("right"));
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
        int cost = GsonHelper.m_13927_(object, "cost");
        return new AnvilRecipe(id, left, right, stack, cost);
    }

    public @Nullable @Nullable AnvilRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
        Ingredient left = Ingredient.m_43940_(buffer);
        Ingredient right = Ingredient.m_43940_(buffer);
        ItemStack item = buffer.m_130267_();
        int cost = buffer.m_130242_();
        return new AnvilRecipe(id, left, right, item, cost);
    }

    public void toNetwork(FriendlyByteBuf buffer, AnvilRecipe recipe) {
        recipe.left.m_43923_(buffer);
        recipe.right.m_43923_(buffer);
        buffer.m_130055_(recipe.result);
        buffer.m_130130_(recipe.cost);
    }
}
