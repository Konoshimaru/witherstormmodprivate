/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item.crafting.builder;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import nonamecrackers2.witherstormmod.common.item.crafting.SuperBeaconRecipe;
import nonamecrackers2.witherstormmod.common.item.crafting.builder.ItemCraftSuperBeaconRecipeBuilder;
import nonamecrackers2.witherstormmod.common.item.crafting.builder.ResummonSuperBeaconRecipeBuilder;

public abstract class SuperBeaconRecipeBuilder
implements RecipeBuilder {
    protected final List<Ingredient> ingredients = (List<Ingredient>)(List)Lists.newArrayList();
    protected final SuperBeaconRecipe.Condition condition;
    @Nullable
    protected String group;

    public SuperBeaconRecipeBuilder(SuperBeaconRecipe.Condition condition) {
        this.condition = condition;
    }

    public static ItemCraftSuperBeaconRecipeBuilder item(SuperBeaconRecipe.Condition condition, RecipeCategory category, ItemLike result, int count) {
        return new ItemCraftSuperBeaconRecipeBuilder(condition, result, count);
    }

    public static ItemCraftSuperBeaconRecipeBuilder item(SuperBeaconRecipe.Condition condition, RecipeCategory category, ItemLike result) {
        return new ItemCraftSuperBeaconRecipeBuilder(condition, result, 1);
    }

    public static ResummonSuperBeaconRecipeBuilder entity(SuperBeaconRecipe.Condition condition, RecipeCategory category, EntityType<?> type, CompoundTag tag) {
        return new ResummonSuperBeaconRecipeBuilder(condition, (EntityType)type, tag);
    }

    public static ResummonSuperBeaconRecipeBuilder entity(SuperBeaconRecipe.Condition condition, RecipeCategory category, EntityType<?> type) {
        return new ResummonSuperBeaconRecipeBuilder(condition, (EntityType)type, new CompoundTag());
    }

    public SuperBeaconRecipeBuilder requires(ItemLike item) {
        return this.requires((ItemLike)item, 1);
    }

    public SuperBeaconRecipeBuilder requires(ItemLike item, int count) {
        for (int i = 0; i < count; i++) {
            ItemLike[] tmp0 = new ItemLike[1];
            tmp0[0] = item;
            this.requires((Ingredient)Ingredient.m_43929_(tmp0));
        }
        return this;
    }

    public SuperBeaconRecipeBuilder requires(Ingredient ingredient) {
        return this.requires((Ingredient)ingredient, 1);
    }

    public SuperBeaconRecipeBuilder requires(Ingredient ingredient, int count) {
        for (int i = 0; i < count; i++) {
            this.ingredients.add(ingredient);
        }
        return this;
    }

    public SuperBeaconRecipeBuilder unlockedBy(String name, CriterionTriggerInstance instance) {
        return this;
    }

    public RecipeBuilder m_126145_(String group) {
        this.group = group;
        return null;
    }
}
