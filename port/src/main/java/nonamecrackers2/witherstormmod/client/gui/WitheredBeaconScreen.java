package nonamecrackers2.witherstormmod.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Inventory;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.WitheredBeaconMenu;

public class WitheredBeaconScreen extends AbstractContainerScreen<WitheredBeaconMenu> {
    private final Button[] effectButtons = new Button[6];

    public WitheredBeaconScreen(WitheredBeaconMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 230;
        imageHeight = 157;
        inventoryLabelY = 500;
    }

    @Override protected void init() {
        super.init();
        MobEffect[] effects = WitheredBeaconBlockEntity.getValidEffects();
        for (int i = 0; i < effects.length; i++) {
            final int effectIndex = i;
            int column = i / 3;
            int row = i % 3;
            effectButtons[i] = addRenderableWidget(Button.builder(effects[i].getDisplayName(),
                button -> sendButton(effectIndex))
                .bounds(leftPos + 10 + column * 106, topPos + 43 + row * 22, 102, 20).build());
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.witherstormmod.beacon.clear_effect"),
            button -> sendButton(6)).bounds(leftPos + 10, topPos + 112, 102, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.witherstormmod.beacon.working_area"),
            button -> sendButton(7)).bounds(leftPos + 116, topPos + 112, 104, 20).build());
    }

    private void sendButton(int id) {
        if (minecraft != null && minecraft.gameMode != null)
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }

    @Override protected void containerTick() {
        super.containerTick();
        boolean canSelect = menu.getEffectCooldown() <= 0;
        for (Button button : effectButtons)
            if (button != null) button.active = canSelect;
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFFC6C6C6);
        graphics.fill(x, y, x + imageWidth, y + 1, 0xFF404040);
        graphics.fill(x, y, x + 1, y + imageHeight, 0xFF404040);
        graphics.fill(x + imageWidth - 1, y, x + imageWidth, y + imageHeight, 0xFFFFFFFF);
        graphics.fill(x, y + imageHeight - 1, x + imageWidth, y + imageHeight, 0xFFFFFFFF);
        graphics.fill(x + 8, y + 34, x + 222, y + 110, 0xFF777777);
        graphics.fill(x + 9, y + 35, x + 221, y + 109, 0xFFB0B0B0);
    }

    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 10, 8, 0x404040, false);
        graphics.drawString(font, Component.translatable("gui.witherstormmod.beacon.tier", menu.getBeaconLevel()),
            10, 22, 0x404040, false);
        MobEffect effect = menu.getSelectedEffectId() < 0 ? null : BuiltInRegistries.MOB_EFFECT.byId(menu.getSelectedEffectId());
        Component selected = effect == null ? Component.translatable("gui.witherstormmod.beacon.no_effect") : effect.getDisplayName();
        graphics.drawString(font, Component.translatable("gui.witherstormmod.beacon.effect", selected),
            116, 22, 0x202020, false);
        if (menu.getEffectCooldown() > 0)
            graphics.drawString(font, Component.translatable("gui.witherstormmod.support_beacon.cooldown",
                menu.getEffectCooldown() / 20 + 1), 116, 132, 0x8A3030, false);
    }
}