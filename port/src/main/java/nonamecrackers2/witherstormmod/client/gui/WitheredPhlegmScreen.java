package nonamecrackers2.witherstormmod.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.WitheredPhlegmMenu;

public class WitheredPhlegmScreen extends AbstractContainerScreen<WitheredPhlegmMenu> {
    public WitheredPhlegmScreen(WitheredPhlegmMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 222;
        this.inventoryLabelY = 128;
    }
    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int left = (width - imageWidth) / 2;
        int top = (height - imageHeight) / 2;
        graphics.fill(left, top, left + imageWidth, top + imageHeight, 0xFF202020);
        graphics.fill(left + 4, top + 4, left + imageWidth - 4, top + 98, 0xFF343434);
        graphics.fill(left + 4, top + 102, left + imageWidth - 4, top + imageHeight - 4, 0xFF282828);
        for (int row = 0; row < 5; row++)
            for (int col = 0; col < 5; col++) {
                int x = left + 43 + col * 18;
                int y = top + 17 + row * 18;
                graphics.fill(x, y, x + 18, y + 18, 0xFF777777);
                graphics.fill(x + 1, y + 1, x + 17, y + 17, 0xFF171717);
            }
    }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}