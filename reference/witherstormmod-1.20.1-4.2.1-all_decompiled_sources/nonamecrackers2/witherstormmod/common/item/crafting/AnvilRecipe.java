/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item.crafting;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import nonamecrackers2.witherstormmod.common.init.WitherStormModRecipeSerializers;
import nonamecrackers2.witherstormmod.common.init.WitherStormModRecipeTypes;

public class AnvilRecipe
implements Recipe<AnvilRecipe.AnvilContents> {
    private final ResourceLocation id;
    private final Ingredient left;
    private final Ingredient right;
    private final ItemStack result;
    private final int cost;

    public AnvilRecipe(ResourceLocation id, Ingredient left, Ingredient right, ItemStack result, int cost) {
        this.id = id;
        this.left = left;
        this.right = right;
        this.result = result;
        this.cost = cost;
    }

    public boolean matches(AnvilContents contents, Level level) {
        return !(!this.left.test(contents.left)) && (!(!this.right.test(contents.right)));
    }

    public ItemStack assemble(AnvilContents contents, RegistryAccess access) {
        return this.m_8043_(access).m_41777_();
    }

    public boolean m_8004_(int width, int height) {
        return !(width != 1) && (!(width != 2));
    }

    public ResourceLocation m_6423_() {
        return this.id;
    }

    public ItemStack m_8043_(RegistryAccess access) {
        return this.result;
    }

    public RecipeSerializer<?> m_7707_() {
        return (RecipeSerializer<?>)(RecipeSerializer)(RecipeSerializer)WitherStormModRecipeSerializers.ANVIL_RECIPE.get();
    }

    public RecipeType<?> m_6671_() {
        return (RecipeType<?>)(RecipeType)(RecipeType)WitherStormModRecipeTypes.ANVIL.get();
    }

    public int getCost() {
        return this.cost;
    }

    public Ingredient getLeft() {
        return this.left;
    }

    public Ingredient getRight() {
        return this.right;
    }

    public ItemStack getOutputRaw() {
        return this.result;
    }
}
