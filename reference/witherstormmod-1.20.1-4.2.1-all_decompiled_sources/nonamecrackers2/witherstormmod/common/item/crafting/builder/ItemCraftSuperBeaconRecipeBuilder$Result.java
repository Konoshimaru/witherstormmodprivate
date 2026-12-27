/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item.crafting.builder;

import com.google.gson.JsonObject;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.ForgeRegistries;
import nonamecrackers2.witherstormmod.common.init.WitherStormModRecipeSerializers;
import nonamecrackers2.witherstormmod.common.item.crafting.SuperBeaconRecipe;
import nonamecrackers2.witherstormmod.common.item.crafting.builder.SuperBeaconRecipeBuilder;

public class ItemCraftSuperBeaconRecipeBuilder$Result
extends SuperBeaconRecipeBuilder.Result {
    private final Item result;
    private final int count;

    public ItemCraftSuperBeaconRecipeBuilder$Result(ResourceLocation id, SuperBeaconRecipe.Condition condition, Item result, int count, String group, List<Ingredient> ingredients) {
        super(id, condition, group, ingredients);
        this.result = result;
        this.count = count;
    }

    public void m_7917_(JsonObject object) {
        super.m_7917_(object);
        JsonObject result = new JsonObject();
        result.addProperty("item", (String)ForgeRegistries.ITEMS.getKey(this.result).toString());
        if (this.count > 1) {
            result.addProperty("count", Integer.valueOf(this.count));
        }
        object.add("result", result);
    }

    public RecipeSerializer<?> m_6637_() {
        return (RecipeSerializer<?>)(RecipeSerializer)(RecipeSerializer)WitherStormModRecipeSerializers.ITEM_CRAFT_SUPER_BEACON.get();
    }
}
