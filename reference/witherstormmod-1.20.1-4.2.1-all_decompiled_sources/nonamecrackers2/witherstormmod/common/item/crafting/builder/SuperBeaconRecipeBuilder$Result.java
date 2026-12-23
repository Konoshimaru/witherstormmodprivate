/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item.crafting.builder;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Iterator;
import java.util.List;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import nonamecrackers2.witherstormmod.common.item.crafting.SuperBeaconRecipe;

public abstract class SuperBeaconRecipeBuilder$Result
implements FinishedRecipe {
    private final ResourceLocation id;
    private final SuperBeaconRecipe.Condition condition;
    private final String group;
    private final List<Ingredient> ingredients;

    public SuperBeaconRecipeBuilder$Result(ResourceLocation id, SuperBeaconRecipe.Condition condition, String group, List<Ingredient> ingredients) {
        this.id = id;
        this.condition = condition;
        this.group = group;
        this.ingredients = ingredients;
    }

    public void m_7917_(JsonObject object) {
        object.addProperty("condition", (String)this.condition.m_7912_());
        if (!this.group.isEmpty()) {
            object.addProperty("group", this.group);
        }
        JsonArray array = new JsonArray();
        Iterator var3 = this.ingredients.iterator();
        while (true) {
            if (!var3.hasNext()) break;
            Ingredient ingredient = (Ingredient)var3.next();
            array.add((JsonElement)ingredient.m_43942_());
        }
        object.add("ingredients", array);
    }

    public ResourceLocation m_6445_() {
        return this.id;
    }

    public JsonObject m_5860_() {
        return null;
    }

    public ResourceLocation m_6448_() {
        return null;
    }
}
