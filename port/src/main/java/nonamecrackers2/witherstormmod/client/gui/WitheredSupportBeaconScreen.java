package nonamecrackers2.witherstormmod.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Inventory;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.WitheredSupportBeaconMenu;

import java.util.List;

public class WitheredSupportBeaconScreen extends AbstractContainerScreen<WitheredSupportBeaconMenu> {
    private final Button[] effectButtons = new Button[3];
    private Button selectButton;
    private Button clearButton;
    private Button areaButton;
    private MobEffect candidate;

    public WitheredSupportBeaconScreen(WitheredSupportBeaconMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 230;
        imageHeight = 157;
        inventoryLabelY = 500;
        candidate = menu.getSelectedEffect();
    }

    @Override protected void init() {
        super.init();
        List<MobEffect> effects = menu.getValidEffects();
        for (int i = 0; i < Math.min(effects.size(), effectButtons.length); i++) {
            final int effectIndex = i;
            effectButtons[i] = addRenderableWidget(Button.builder(effects.get(i).getDisplayName(),
                button -> candidate = effects.get(effectIndex))
                .bounds(leftPos + 120, topPos + 34 + i * 22, 100, 20).build());
        }
        selectButton = addRenderableWidget(Button.builder(Component.translatable("gui.witherstormmod.beacon.select"),
            button -> {
                if (candidate != null) {
                    int index = effects.indexOf(candidate);
                    if (index >= 0) sendButton(5 + index);
                }
            }).bounds(leftPos + 116, topPos + 128, 48, 20).build());
        clearButton = addRenderableWidget(Button.builder(Component.translatable("gui.witherstormmod.beacon.clear_effect"),
            button -> sendButton(3)).bounds(leftPos + 10, topPos + 128, 48, 20).build());
        areaButton = addRenderableWidget(Button.builder(areaLabel(),
            button -> sendButton(4)).bounds(leftPos + 168, topPos + 128, 52, 20).build());
    }

    private Component areaLabel() {
        return Component.translatable("gui.witherstormmod.beacon.working_area_state",
            menu.isShowingWorkingArea() ? Component.translatable("options.on") : Component.translatable("options.off"));
    }

    private void sendButton(int id) {
        if (minecraft != null && minecraft.gameMode != null)
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }

    @Override protected void containerTick() {
        super.containerTick();
        MobEffect selected = menu.getSelectedEffect();
        if (selectButton != null)
            selectButton.active = candidate != null && candidate != selected && menu.getCooldown() <= 0;
        if (clearButton != null)
            clearButton.active = selected != null;
        if (areaButton != null)
            areaButton.setMessage(areaLabel());
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFFC6C6C6);
        graphics.fill(x, y, x + imageWidth, y + 1, 0xFF404040);
        graphics.fill(x, y, x + 1, y + imageHeight, 0xFF404040);
        graphics.fill(x + imageWidth - 1, y, x + imageWidth, y + imageHeight, 0xFFFFFFFF);
        graphics.fill(x, y + imageHeight - 1, x + imageWidth, y + imageHeight, 0xFFFFFFFF);
        graphics.fill(x + 8, y + 27, x + 112, y + 123, 0xFF777777);
        graphics.fill(x + 9, y + 28, x + 111, y + 122, 0xFFB0B0B0);
        graphics.fill(x + 117, y + 27, x + 222, y + 123, 0xFF777777);
        graphics.fill(x + 118, y + 28, x + 221, y + 122, 0xFFB0B0B0);
    }

    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 10, 7, 0x404040, false);
        graphics.drawString(font, Component.translatable("gui.witherstormmod.support_beacon.color",
            colorName(menu.getColor())), 18, 30, 0x303030, false);
        graphics.drawString(font, Component.translatable("gui.witherstormmod.support_beacon.tier",
            menu.getBeaconLevel()), 18, 45, 0x303030, false);
        MobEffect selected = menu.getSelectedEffect();
        Component selectedName = selected == null
            ? Component.translatable("gui.witherstormmod.beacon.no_effect") : selected.getDisplayName();
        graphics.drawWordWrap(font, selectedName, 18, 66, 84, 0x202020);
        graphics.drawString(font, Component.translatable("container.witherstormmod.withered_beacon.available_effects"),
            125, 18, 0x404040, false);
        if (menu.getCooldown() > 0)
            graphics.drawString(font, Component.translatable("gui.witherstormmod.support_beacon.cooldown",
                menu.getCooldown() / 20 + 1), 120, 115, 0x8A3030, false);
    }

    private Component colorName(int color) {
        String[] names = {"aqua", "green", "gray", "red"};
        return color >= 0 && color < names.length
            ? Component.translatable("gui.witherstormmod.support_beacon.color." + names[color])
            : Component.translatable("gui.witherstormmod.support_beacon.color.none");
    }
}