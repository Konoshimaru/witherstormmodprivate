/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item.crafting;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import nonamecrackers2.witherstormmod.common.init.WitherStormModRecipeSerializers;
import nonamecrackers2.witherstormmod.common.init.WitherStormModRecipeTypes;
import nonamecrackers2.witherstormmod.common.item.crafting.SuperBeaconRecipe;

public class ItemCraftSuperBeaconRecipe
extends SuperBeaconRecipe {
    private final ItemStack result;

    public ItemCraftSuperBeaconRecipe(ResourceLocation id, NonNullList<Ingredient> ingredients, ItemStack result, SuperBeaconRecipe.Condition condition) {
        super(id, ingredients, condition);
        this.result = result;
    }

    public ItemStack m_8043_(RegistryAccess access) {
        return this.result;
    }

    public RecipeType<?> m_6671_() {
        return (RecipeType<?>)(RecipeType)(RecipeType)WitherStormModRecipeTypes.SUPER_BEACON_ITEM.get();
    }

    public boolean isResummonEntity() {
        return false;
    }

    public RecipeSerializer<?> m_7707_() {
        return (RecipeSerializer<?>)(RecipeSerializer)(RecipeSerializer)WitherStormModRecipeSerializers.ITEM_CRAFT_SUPER_BEACON.get();
    }
}
