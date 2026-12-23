package nonamecrackers2.witherstormmod.client.gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.WitheredBeaconMenu;
public class WitheredBeaconScreen extends AbstractContainerScreen<WitheredBeaconMenu>{
 public WitheredBeaconScreen(WitheredBeaconMenu menu,Inventory inventory,Component title){super(menu,inventory,title);imageWidth=176;imageHeight=184;inventoryLabelY=92;}
 @Override protected void renderBg(GuiGraphics g,float partialTick,int mouseX,int mouseY){
  int x=leftPos,y=topPos;g.fill(x,y,x+imageWidth,y+imageHeight,0xFFC6C6C6);g.fill(x,y,x+imageWidth,y+1,0xFF404040);g.fill(x,y,x+1,y+imageHeight,0xFF404040);g.fill(x+imageWidth-1,y,x+imageWidth,y+imageHeight,0xFFFFFFFF);g.fill(x,y+imageHeight-1,x+imageWidth,y+imageHeight,0xFFFFFFFF);
  for(int row=0;row<4;row++)for(int col=0;col<4;col++)slot(g,x+44+col*18,y+18+row*18);
  for(int row=0;row<3;row++)for(int col=0;col<9;col++)slot(g,x+8+col*18,y+104+row*18);
  for(int col=0;col<9;col++)slot(g,x+8+col*18,y+162);
 }
 private void slot(GuiGraphics g,int x,int y){g.fill(x-1,y-1,x+17,y+17,0xFF555555);g.fill(x,y,x+16,y+16,0xFF8B8B8B);g.fill(x+1,y+1,x+15,y+15,0xFF373737);}
}
