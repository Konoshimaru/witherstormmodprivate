package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.common.recipe.BeaconItemRecipe;

import java.util.function.Supplier;

public final class WitherStormModRecipeTypes {
    public static final DeferredRegister<RecipeType<?>> TYPES =
        DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.RECIPE_TYPE, WitherStormMod.MODID);

    public static final Supplier<RecipeType<BeaconItemRecipe>> BEACON_ITEM =
        TYPES.register("super_beacon_item", () -> new RecipeType<>() {
            @Override public String toString() { return WitherStormMod.MODID + ":super_beacon_item"; }
        });

    private WitherStormModRecipeTypes() {}
}
