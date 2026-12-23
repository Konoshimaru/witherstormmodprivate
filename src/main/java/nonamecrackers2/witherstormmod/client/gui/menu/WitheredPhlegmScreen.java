package nonamecrackers2.witherstormmod.client.gui.menu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.WitheredPhlegmMenu;

public class WitheredPhlegmScreen extends AbstractContainerScreen<WitheredPhlegmMenu> {
   private static final ResourceLocation CONTAINER_BACKGROUND =
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/gui/container/withered_phlegm.png");

   public WitheredPhlegmScreen(WitheredPhlegmMenu menu, Inventory inventory, Component title) {
      super(menu, inventory, title);
      this.imageHeight = 207;
      this.inventoryLabelY = 114;
   }

   @Override
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      this.renderBackground(graphics, mouseX, mouseY, partialTick);
      super.render(graphics, mouseX, mouseY, partialTick);

      int xp = this.menu.getXp();
      if (xp > 0) {
         int x = this.leftPos + this.titleLabelX;
         int y = this.topPos + this.inventoryLabelY - 20;
         graphics.drawString(this.font, Component.literal("XP:"), x, y - 11, 0x404040, false);
         String amount = Integer.toString(xp);
         graphics.drawString(this.font, amount, x + 1, y, 0, false);
         graphics.drawString(this.font, amount, x - 1, y, 0, false);
         graphics.drawString(this.font, amount, x, y + 1, 0, false);
         graphics.drawString(this.font, amount, x, y - 1, 0, false);
         graphics.drawString(this.font, amount, x, y, 8453920, false);
      }

      this.renderTooltip(graphics, mouseX, mouseY);
   }

   @Override
   protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      int x = (this.width - this.imageWidth) / 2;
      int y = (this.height - this.imageHeight) / 2;
      graphics.blit(CONTAINER_BACKGROUND, x, y, 0, 0, this.imageWidth, this.imageHeight);
   }
}
