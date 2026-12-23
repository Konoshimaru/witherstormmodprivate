package nonamecrackers2.witherstormmod.common.recipe;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModRecipeSerializers;
import nonamecrackers2.witherstormmod.common.init.WitherStormModRecipeTypes;

public final class BeaconItemRecipe implements Recipe<WitheredBeaconBlockEntity> {
    private final ResourceLocation id;
    private final NonNullList<Ingredient> ingredients;
    private final ItemStack result;
    private final boolean requiresActive;

    public BeaconItemRecipe(ResourceLocation id, NonNullList<Ingredient> ingredients, ItemStack result, boolean requiresActive) {
        this.id = id;
        this.ingredients = ingredients;
        this.result = result.copy();
        this.requiresActive = requiresActive;
    }

    @Override
    public boolean matches(WitheredBeaconBlockEntity beacon, Level level) {
        StackedContents contents = new StackedContents();
        int occupiedSlots = 0;
        for (int slot = 0; slot < beacon.getContainerSize(); slot++) {
            ItemStack stack = beacon.getItem(slot);
            if (!stack.isEmpty()) {
                occupiedSlots++;
                contents.accountStack(stack, 1);
            }
        }
        return occupiedSlots == ingredients.size() && contents.canCraft(this, null);
    }

    public boolean requiresActive() { return requiresActive; }

    public boolean canCraft(WitheredBeaconBlockEntity beacon) {
        return !requiresActive || beacon.isActive();
    }

    @Override public ItemStack assemble(WitheredBeaconBlockEntity beacon, RegistryAccess registryAccess) {
        return result.copy();
    }

    @Override public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override public ItemStack getResultItem(RegistryAccess registryAccess) {
        return result.copy();
    }

    public ItemStack getResult() {
        return result.copy();
    }

    @Override public NonNullList<Ingredient> getIngredients() { return ingredients; }
    @Override public ResourceLocation getId() { return id; }
    @Override public RecipeSerializer<?> getSerializer() { return WitherStormModRecipeSerializers.BEACON_ITEM.get(); }
    @Override public RecipeType<?> getType() { return WitherStormModRecipeTypes.BEACON_ITEM.get(); }
}
