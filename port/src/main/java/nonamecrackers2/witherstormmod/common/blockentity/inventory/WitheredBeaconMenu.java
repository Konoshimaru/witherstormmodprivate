package nonamecrackers2.witherstormmod.common.blockentity.inventory;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredBeaconBlockEntity;
import net.minecraft.world.item.ItemStack;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMenuTypes;
public class WitheredBeaconMenu extends AbstractContainerMenu {
 private final Container container;
 private final ContainerData data;
 public WitheredBeaconMenu(int id,Inventory inventory){this(id,inventory,new SimpleContainer(16),new SimpleContainerData(3));}
 public WitheredBeaconMenu(int id,Inventory inventory,Container container){this(id,inventory,container,container instanceof WitheredBeaconBlockEntity beacon?beacon.getMenuData():new SimpleContainerData(3));}
 public WitheredBeaconMenu(int id,Inventory inventory,Container container,ContainerData data){
  super(WitherStormModMenuTypes.SUPER_BEACON.get(),id);checkContainerSize(container,16);this.container=container;this.data=data;container.startOpen(inventory.player);addDataSlots(data);
  for(int row=0;row<4;row++)for(int col=0;col<4;col++)addSlot(new Slot(container,col+row*4,44+col*18,18+row*18));
  for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(inventory,col+row*9+9,8+col*18,104+row*18));
  for(int col=0;col<9;col++)addSlot(new Slot(inventory,col,8+col*18,162));
 }
 @Override public boolean stillValid(Player player){return container.stillValid(player);}
 @Override public boolean clickMenuButton(Player player,int id){if(container instanceof WitheredBeaconBlockEntity beacon){if(!player.level().isClientSide){if(id==0)beacon.cycleEffect();else if(id==1)beacon.toggleWorkingArea();}return id==0||id==1;}return false;}
 public int getBeaconLevel(){return data.get(0);}
 public int getSelectedEffectId(){return data.get(1);}
 public boolean isShowingWorkingArea(){return data.get(2)!=0;}
 @Override public ItemStack quickMoveStack(Player player,int index){
  ItemStack result=ItemStack.EMPTY;if(index<0||index>=slots.size())return result;Slot slot=slots.get(index);
  if(slot!=null&&slot.hasItem()){ItemStack stack=slot.getItem();result=stack.copy();if(index<16){if(!moveItemStackTo(stack,16,slots.size(),true))return ItemStack.EMPTY;}else if(!moveItemStackTo(stack,0,16,false))return ItemStack.EMPTY;
   if(stack.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();}
  return result;
 }
 @Override public void removed(Player player){super.removed(player);container.stopOpen(player);}
}
