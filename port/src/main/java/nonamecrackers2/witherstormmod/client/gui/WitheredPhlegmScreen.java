package nonamecrackers2.witherstormmod.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.WitherStormMod;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.WitheredPhlegmMenu;

public class WitheredPhlegmScreen extends AbstractContainerScreen<WitheredPhlegmMenu> {
    public WitheredPhlegmScreen(WitheredPhlegmMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 207;
        this.inventoryLabelY = 114;
    }
    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int left = (width - imageWidth) / 2;
        int top = (height - imageHeight) / 2;
        graphics.blit(new ResourceLocation(WitherStormMod.MODID, "textures/gui/container/withered_phlegm.png"), left, top, 0, 0, imageWidth, imageHeight);
    }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        int xp = menu.getXp();
        if (xp > 0) {
            int x = leftPos + 8;
            int y = topPos + imageHeight - inventoryLabelY - 20;
            graphics.drawString(font, "XP:", x, y - 11, 0x404040, false);
            String value = Integer.toString(xp);
            graphics.drawString(font, value, x + 1, y, 0x000000, false);
            graphics.drawString(font, value, x - 1, y, 0x000000, false);
            graphics.drawString(font, value, x, y + 1, 0x000000, false);
            graphics.drawString(font, value, x, y - 1, 0x000000, false);
            graphics.drawString(font, value, x, y, 0x80F0A0, false);
        }
        renderTooltip(graphics, mouseX, mouseY);
    }
}