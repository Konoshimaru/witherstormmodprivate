/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item.crafting.builder;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.ForgeRegistries;
import nonamecrackers2.witherstormmod.common.init.WitherStormModRecipeSerializers;

public record AnvilRecipeBuilder$Result(ResourceLocation id, String group, Ingredient left, Ingredient right, Item result, int xpCost)
implements FinishedRecipe {
    public void m_7917_(JsonObject object) {
        if (!this.group.isEmpty()) {
            object.addProperty("group", this.group);
        }
        object.add("left", (JsonElement)this.left.m_43942_());
        object.add("right", (JsonElement)this.right.m_43942_());
        object.addProperty("cost", Integer.valueOf(this.xpCost));
        object.addProperty("result", (String)ForgeRegistries.ITEMS.getKey(this.result).toString());
    }

    public ResourceLocation m_6445_() {
        return this.id;
    }

    public RecipeSerializer<?> m_6637_() {
        return (RecipeSerializer<?>)(RecipeSerializer)(RecipeSerializer)WitherStormModRecipeSerializers.ANVIL_RECIPE.get();
    }

    public JsonObject m_5860_() {
        return null;
    }

    public ResourceLocation m_6448_() {
        return null;
    }
}
