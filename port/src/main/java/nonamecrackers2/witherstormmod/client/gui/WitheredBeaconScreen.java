package nonamecrackers2.witherstormmod.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.core.registries.BuiltInRegistries;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.WitheredBeaconMenu;

public class WitheredBeaconScreen extends AbstractContainerScreen<WitheredBeaconMenu> {
    public WitheredBeaconScreen(WitheredBeaconMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 240;
        imageHeight = 184;
        inventoryLabelY = 92;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(Button.builder(Component.translatable("gui.witherstormmod.beacon.cycle_effect"),
            button -> {
                if (minecraft != null && minecraft.gameMode != null)
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
            }).bounds(leftPos + 130, topPos + 66, 102, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.witherstormmod.beacon.working_area"),
            button -> {
                if (minecraft != null && minecraft.gameMode != null)
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 1);
            }).bounds(leftPos + 130, topPos + 88, 102, 14).build());
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFFC6C6C6);
        g.fill(x, y, x + imageWidth, y + 1, 0xFF404040);
        g.fill(x, y, x + 1, y + imageHeight, 0xFF404040);
        g.fill(x + imageWidth - 1, y, x + imageWidth, y + imageHeight, 0xFFFFFFFF);
        g.fill(x, y + imageHeight - 1, x + imageWidth, y + imageHeight, 0xFFFFFFFF);
        g.fill(x + 126, y + 16, x + 234, y + 106, 0xFF777777);
        g.fill(x + 127, y + 17, x + 233, y + 105, 0xFFB0B0B0);
        for (int row = 0; row < 4; row++)
            for (int col = 0; col < 4; col++) slot(g, x + 44 + col * 18, y + 18 + row * 18);
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++) slot(g, x + 8 + col * 18, y + 104 + row * 18);
        for (int col = 0; col < 9; col++) slot(g, x + 8 + col * 18, y + 162);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        g.drawString(font, Component.translatable("gui.witherstormmod.beacon.tier", menu.getBeaconLevel()),
            132, 25, 0x404040, false);
        MobEffect effect = BuiltInRegistries.MOB_EFFECT.byId(menu.getSelectedEffectId());
        Component name = effect == null ? Component.translatable("gui.witherstormmod.beacon.no_effect") : effect.getDisplayName();
        g.drawString(font, Component.translatable("gui.witherstormmod.beacon.effect", name),
            132, 43, 0x202020, false);
    }

    private void slot(GuiGraphics g, int x, int y) {
        g.fill(x - 1, y - 1, x + 17, y + 17, 0xFF555555);
        g.fill(x, y, x + 16, y + 16, 0xFF8B8B8B);
        g.fill(x + 1, y + 1, x + 15, y + 15, 0xFF373737);
    }
}
