/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.gui.menu;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.item.ItemStack;
import nonamecrackers2.witherstormmod.client.gui.menu.SuperBeaconScreen;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.AbstractSuperBeaconMenu;

class SuperBeaconScreen$1
implements ContainerListener {
    final /* synthetic */ AbstractSuperBeaconMenu val$menu;

    SuperBeaconScreen$1() {
        /* bytecode field initialization before constructor call normalized for Java source */
        this.val$menu = abstractSuperBeaconMenu;
    }

    public void m_7934_(AbstractContainerMenu container, int slot, ItemStack stack) {
    }

    public void m_142153_(AbstractContainerMenu container, int slot, int value) {
        SuperBeaconScreen.this.primary = this.val$menu.getPrimaryEffect();
        SuperBeaconScreen.this.level = this.val$menu.getLevel();
        SuperBeaconScreen.this.shouldShowArea = this.val$menu.shouldShowArea();
        SuperBeaconScreen.this.setEffectCooldown = this.val$menu.getCooldown();
    }
}
