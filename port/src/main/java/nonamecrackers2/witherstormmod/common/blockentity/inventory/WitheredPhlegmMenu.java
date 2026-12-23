package nonamecrackers2.witherstormmod.common.blockentity.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMenuTypes;

public class WitheredPhlegmMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;

    public WitheredPhlegmMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(25), new SimpleContainerData(2));
    }

    public WitheredPhlegmMenu(int id, Inventory inventory, Container container) {
        this(id, inventory, container, new SimpleContainerData(2));
    }

    public WitheredPhlegmMenu(int id, Inventory inventory, Container container, ContainerData data) {
        super(WitherStormModMenuTypes.WITHERED_PHLEGM.get(), id);
        checkContainerSize(container, 25);
        checkContainerDataCount(data, 2);
        this.container = container;
        this.data = data;
        container.startOpen(inventory.player);
        for (int row = 0; row < 5; row++)
            for (int col = 0; col < 5; col++)
                addSlot(new Slot(container, col + row * 5, 44 + col * 18, 18 + row * 18));
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 125 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inventory, col, 8 + col * 18, 183));
        addDataSlots(data);
    }

    public Container getContainer() { return container; }
    public int getXp() { return (data.get(0) & 0xFFFF) | ((data.get(1) & 0xFFFF) << 16); }
    @Override public boolean stillValid(Player player) { return container.stillValid(player); }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        if (index < 0 || index >= slots.size()) return result;
        Slot slot = slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < 25) {
                if (!moveItemStackTo(stack, 25, slots.size(), true)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, 0, 25, false)) return ItemStack.EMPTY;
            if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        }
        return result;
    }

    @Override public void removed(Player player) {
        super.removed(player);
        container.stopOpen(player);
    }
}