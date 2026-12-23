package nonamecrackers2.witherstormmod.common.blockentity.inventory;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMenuTypes;
public class WitheredBeaconMenu extends AbstractContainerMenu {
 private final Container container;
 public WitheredBeaconMenu(int id,Inventory inventory){this(id,inventory,new SimpleContainer(16));}
 public WitheredBeaconMenu(int id,Inventory inventory,Container container){
  super(WitherStormModMenuTypes.SUPER_BEACON.get(),id);checkContainerSize(container,16);this.container=container;container.startOpen(inventory.player);
  for(int row=0;row<4;row++)for(int col=0;col<4;col++)addSlot(new Slot(container,col+row*4,44+col*18,18+row*18));
  for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(inventory,col+row*9+9,8+col*18,104+row*18));
  for(int col=0;col<9;col++)addSlot(new Slot(inventory,col,8+col*18,162));
 }
 @Override public boolean stillValid(Player player){return container.stillValid(player);}
 @Override public ItemStack quickMoveStack(Player player,int index){
  ItemStack result=ItemStack.EMPTY;if(index<0||index>=slots.size())return result;Slot slot=slots.get(index);
  if(slot!=null&&slot.hasItem()){ItemStack stack=slot.getItem();result=stack.copy();if(index<16){if(!moveItemStackTo(stack,16,slots.size(),true))return ItemStack.EMPTY;}else if(!moveItemStackTo(stack,0,16,false))return ItemStack.EMPTY;
   if(stack.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();}
  return result;
 }
 @Override public void removed(Player player){super.removed(player);container.stopOpen(player);}
}
