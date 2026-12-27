
package nonamecrackers2.witherstormmod.common.recipe;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import nonamecrackers2.witherstormmod.common.init.WitherStormModRecipeSerializers;
import nonamecrackers2.witherstormmod.common.item.AmuletItem;

public final class LockAmuletRecipe extends CustomRecipe {
    public LockAmuletRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        int amuletCount = 0;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);

            if (stack.isEmpty()) {
                continue;
            }

            if (!(stack.getItem() instanceof AmuletItem)
                    || AmuletItem.isLocked(stack)) {
                return false;
            }

            if (++amuletCount > 1) {
                return false;
            }
        }

        return amuletCount == 1;
    }

    @Override
    public ItemStack assemble(CraftingInput input,
            HolderLookup.Provider registries) {
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);

            if (stack.getItem() instanceof AmuletItem) {
                ItemStack result = stack.copy();
                AmuletItem.setLocked(result);
                return result;
            }
        }

        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 1;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return WitherStormModRecipeSerializers.LOCK_AMULET.get();
    }
}
