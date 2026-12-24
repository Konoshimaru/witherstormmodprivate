
package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.common.recipe.LockAmuletRecipe;

public final class WitherStormModRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
        DeferredRegister.create(Registries.RECIPE_SERIALIZER, "witherstormmod");

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<LockAmuletRecipe>> LOCK_AMULET =
        SERIALIZERS.register("lock_amulet",
            () -> new SimpleCraftingRecipeSerializer<>(LockAmuletRecipe::new));

    private WitherStormModRecipeSerializers() {
    }
}
