/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item.crafting;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import nonamecrackers2.witherstormmod.common.init.WitherStormModRecipeSerializers;
import nonamecrackers2.witherstormmod.common.item.AmuletItem;

public class LockAmuletRecipe
extends CustomRecipe {
    public LockAmuletRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    public boolean matches(CraftingContainer container, Level level) {
        boolean flag = true;
        int totalAmulets = 0;
        int i = 0;
        while (true) {
            if (i >= container.m_6643_()) break;
            ItemStack stack = container.m_8020_(i);
            if (stack.m_41720_() instanceof AmuletItem) {
                totalAmulets++;
            }
            if (stack.m_41619_() || stack.m_41720_() instanceof AmuletItem) {
                if (!stack.m_41784_().m_128471_("Locked")) {
                    if (totalAmulets <= 1) {
                        i++;
                        continue;
                    }
                }
            }
            flag = false;
            i++;
        }
        return flag;
    }

    public ItemStack assemble(CraftingContainer container, RegistryAccess access) {
        int i = 0;
        while (true) {
            if (i >= container.m_6643_()) break;
            ItemStack slotItem = container.m_8020_(i);
            if (slotItem.m_41720_() instanceof AmuletItem) {
                ItemStack stack = slotItem.m_41777_();
                stack.m_41784_().m_128379_("Locked", true);
                return stack;
            }
            i++;
        }
        return ItemStack.f_41583_;
    }

    public boolean m_8004_(int width, int height) {
        return width * height >= 1;
    }

    public RecipeSerializer<?> m_7707_() {
        return (RecipeSerializer<?>)(RecipeSerializer)(RecipeSerializer)WitherStormModRecipeSerializers.LOCK_AMULET.get();
    }
}
