/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item.crafting.builder;

import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;

public class AnvilRecipeBuilder
implements RecipeBuilder {
    private final Ingredient left;
    private final Ingredient right;
    private final Item result;
    private final int xpCost;
    @Nullable
    private String group;

    public AnvilRecipeBuilder(Ingredient left, Ingredient right, ItemLike result, int xpCost) {
        this.left = left;
        this.right = right;
        this.result = result.m_5456_();
        this.xpCost = xpCost;
    }

    public static AnvilRecipeBuilder commandBlockTool(ItemLike requirement, ItemLike result) {
        ItemLike[] tmp0 = new ItemLike[1];
        tmp0[0] = requirement;
        ItemLike[] tmp1 = new ItemLike[1];
        tmp1[0] = (ItemLike)WitherStormModItems.COMMAND_BLOCK_BOOK.get();
        return new AnvilRecipeBuilder(Ingredient.m_43929_(tmp0), Ingredient.m_43929_(tmp1), result, 1);
    }

    public RecipeBuilder m_126132_(String str, CriterionTriggerInstance instance) {
        return this;
    }

    public RecipeBuilder m_126145_(String group) {
        this.group = group;
        return this;
    }

    public Item m_142372_() {
        return this.result;
    }

    public void m_126140_(Consumer<FinishedRecipe> consumer, ResourceLocation id) {
        consumer.accept(new Result(id, this.group == null ? "" : this.group, this.left, this.right, this.result, this.xpCost));
    }
}
