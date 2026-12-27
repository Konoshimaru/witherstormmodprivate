/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.blockentity.inventory;

import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMenuTypes;

public class WitheredPhlegmMenu
extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;

    public WitheredPhlegmMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(25), new SimpleContainerData(1));
    }

    public Container getContainer() {
        return this.container;
    }

    public WitheredPhlegmMenu(int id, Inventory playerInventory, Container container, ContainerData data) {
        super((MenuType)WitherStormModMenuTypes.WITHERED_PHLEGM.get(), id);
        this.container = container;
        this.data = data;
        container.m_5856_(playerInventory.f_35978_);
        int rowsColumns = Mth.m_14165_(Math.sqrt((double)container.m_6643_()));
        int totalSlots = 0;
        int y = 0;
        loop56: while (true) {
            if (y >= rowsColumns) break;
            int x = 0;
            while (true) {
                block127: {
                    if (x >= rowsColumns) break block127;
                    if (totalSlots >= container.m_6643_()) break;
                    this.m_38897_(new Slot(container, totalSlots, 44 + x * 18, 18 + y * 18));
                    totalSlots++;
                    x++;
                    continue;
                }
                y++;
                continue loop56;
            }
            break;
        }
        int yOffset = 22;
        int l = 0;
        while (true) {
            if (l >= 3) break;
            int j1 = 0;
            while (true) {
                if (j1 >= 9) break;
                this.m_38897_(new Slot(playerInventory, j1 + l * 9 + 9, 8 + j1 * 18, 103 + l * 18 + yOffset));
                j1++;
                continue;
            }
            l++;
            continue;
        }
        int i1 = 0;
        while (true) {
            if (i1 >= 9) break;
            this.m_38897_(new Slot(playerInventory, i1, 8 + i1 * 18, 161 + yOffset));
            i1++;
            continue;
        }
        this.m_38884_(data);
    }

    public boolean m_6875_(Player player) {
        return this.container.m_6542_(player);
    }

    public void m_6877_(Player player) {
        super.m_6877_(player);
        this.container.m_5785_(player);
    }

    public ItemStack m_7648_(Player player, int slotId) {
        ItemStack stack = ItemStack.f_41583_;
        Slot slot = (Slot)this.f_38839_.get(slotId);
        if (slot != null) {
            if (slot.m_6657_()) {
                ItemStack inSlot = slot.m_7993_();
                stack = inSlot.m_41777_();
                if (slotId < this.container.m_6643_()) {
                    if (!this.m_38903_(inSlot, this.container.m_6643_(), this.f_38839_.size(), true)) {
                        return ItemStack.f_41583_;
                    }
                }
                if (!this.m_38903_(inSlot, 0, this.container.m_6643_(), false)) {
                    return ItemStack.f_41583_;
                }
                if (inSlot.m_41619_()) {
                    slot.m_269060_(ItemStack.f_41583_);
                } else {
                    slot.m_6654_();
                }
            }
        }
        return stack;
    }

    public int getXp() {
        return this.data.m_6413_(0);
    }
}
