package nonamecrackers2.witherstormmod.common.blockentity.inventory;

import net.minecraft.util.Mth;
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

   public WitheredPhlegmMenu(int id, Inventory playerInventory, Container container, ContainerData data) {
      super(WitherStormModMenuTypes.WITHERED_PHLEGM.get(), id);
      checkContainerSize(container, 25);
      checkContainerDataCount(data, 2);
      this.container = container;
      this.data = data;
      container.startOpen(playerInventory.player);

      int columns = Mth.ceil(Math.sqrt(container.getContainerSize()));
      int slotIndex = 0;
      for (int row = 0; row < columns; row++) {
         for (int column = 0; column < columns; column++) {
            if (slotIndex >= container.getContainerSize()) {
               break;
            }
            this.addSlot(new Slot(container, slotIndex++, 44 + column * 18, 18 + row * 18));
         }
      }

      int playerInventoryYOffset = 22;
      for (int row = 0; row < 3; row++) {
         for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(playerInventory, column + row * 9 + 9,
               8 + column * 18, 103 + row * 18 + playerInventoryYOffset));
         }
      }
      for (int column = 0; column < 9; column++) {
         this.addSlot(new Slot(playerInventory, column,
            8 + column * 18, 161 + playerInventoryYOffset));
      }

      this.addDataSlots(data);
   }

   public Container getContainer() {
      return this.container;
   }

   @Override
   public boolean stillValid(Player player) {
      return this.container.stillValid(player);
   }

   @Override
   public void removed(Player player) {
      super.removed(player);
      this.container.stopOpen(player);
   }

   @Override
   public ItemStack quickMoveStack(Player player, int slotId) {
      if (slotId < 0 || slotId >= this.slots.size()) {
         return ItemStack.EMPTY;
      }

      Slot slot = this.slots.get(slotId);
      if (slot == null || !slot.hasItem()) {
         return ItemStack.EMPTY;
      }

      ItemStack slotStack = slot.getItem();
      ItemStack original = slotStack.copy();
      int containerSlots = this.container.getContainerSize();
      boolean moved;

      if (slotId < containerSlots) {
         moved = this.moveItemStackTo(slotStack, containerSlots, this.slots.size(), true);
      } else {
         moved = this.moveItemStackTo(slotStack, 0, containerSlots, false);
      }

      if (!moved) {
         return ItemStack.EMPTY;
      }
      if (slotStack.isEmpty()) {
         slot.setByPlayer(ItemStack.EMPTY);
      } else {
         slot.setChanged();
      }
      if (slotStack.getCount() == original.getCount()) {
         return ItemStack.EMPTY;
      }

      slot.onTake(player, slotStack);
      return original;
   }

   public int getXp() {
      return (this.data.get(0) & 0xFFFF) | ((this.data.get(1) & 0xFFFF) << 16);
   }
}
