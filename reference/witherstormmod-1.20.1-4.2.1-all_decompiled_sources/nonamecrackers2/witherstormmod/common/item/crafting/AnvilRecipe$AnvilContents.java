/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item.crafting;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class AnvilRecipe$AnvilContents
implements Container {
    private final ItemStack left;
    private final ItemStack right;

    public AnvilRecipe$AnvilContents(ItemStack left, ItemStack right) {
        this.left = left;
        this.right = right;
    }

    public void m_6211_() {
    }

    public int m_6643_() {
        return 2;
    }

    public boolean m_7983_() {
        return !(!this.left.m_41619_()) && (!(!this.right.m_41619_()));
    }

    public ItemStack m_8020_(int slot) {
        switch (slot) {
            case 0:
                return this.left;
            case 1:
                return this.right;
            default:
                return ItemStack.f_41583_;
        }
    }

    public ItemStack m_7407_(int slot, int amount) {
        return ItemStack.f_41583_;
    }

    public ItemStack m_8016_(int slot) {
        return ItemStack.f_41583_;
    }

    public void m_6836_(int slot, ItemStack stack) {
    }

    public void m_6596_() {
    }

    public boolean m_6542_(Player player) {
        return false;
    }
}
