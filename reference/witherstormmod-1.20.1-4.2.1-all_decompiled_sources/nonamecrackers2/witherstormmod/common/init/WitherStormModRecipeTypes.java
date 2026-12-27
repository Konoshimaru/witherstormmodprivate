/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import nonamecrackers2.witherstormmod.common.item.crafting.AnvilRecipe;
import nonamecrackers2.witherstormmod.common.item.crafting.ItemCraftSuperBeaconRecipe;
import nonamecrackers2.witherstormmod.common.item.crafting.ResummonSuperBeaconRecipe;

public class WitherStormModRecipeTypes {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = (DeferredRegister<RecipeType<?>>)(DeferredRegister)DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, "witherstormmod");
    public static final RegistryObject<RecipeType<ResummonSuperBeaconRecipe>> SUPER_BEACON_RESUMMON = (RegistryObject<RecipeType<ResummonSuperBeaconRecipe>>)(RegistryObject)WitherStormModRecipeTypes.register("super_beacon_resummon");
    public static final RegistryObject<RecipeType<ItemCraftSuperBeaconRecipe>> SUPER_BEACON_ITEM = (RegistryObject<RecipeType<ItemCraftSuperBeaconRecipe>>)(RegistryObject)WitherStormModRecipeTypes.register("super_beacon_item");
    public static final RegistryObject<RecipeType<AnvilRecipe>> ANVIL = (RegistryObject<RecipeType<AnvilRecipe>>)(RegistryObject)WitherStormModRecipeTypes.register("anvil");

    private static <T extends Recipe<?>> RegistryObject<RecipeType<T>> register(String id) {
        return (RegistryObject<RecipeType<T>>)(RegistryObject)RECIPE_TYPES.register(id, WitherStormModRecipeTypes::lambda$register$0 /* captured: id */);
    }
}
