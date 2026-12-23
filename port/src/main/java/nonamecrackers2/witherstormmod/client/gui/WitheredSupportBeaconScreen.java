package nonamecrackers2.witherstormmod.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.WitheredSupportBeaconMenu;

public class WitheredSupportBeaconScreen extends AbstractContainerScreen<WitheredSupportBeaconMenu> {
    private Button cycleEffectButton;

    public WitheredSupportBeaconScreen(WitheredSupportBeaconMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 220;
        imageHeight = 142;
        inventoryLabelY = 500;
    }

    @Override protected void init() {
        super.init();
        cycleEffectButton = addRenderableWidget(Button.builder(Component.translatable("gui.witherstormmod.support_beacon.cycle_effect"),
            button -> {
                if (minecraft != null && minecraft.gameMode != null)
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
            }).bounds(leftPos + 10, topPos + 100, 98, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.witherstormmod.support_beacon.working_area"),
            button -> {
                if (minecraft != null && minecraft.gameMode != null)
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 1);
            }).bounds(leftPos + 112, topPos + 100, 98, 20).build());
    }

    @Override protected void containerTick() {
        super.containerTick();
        if (cycleEffectButton != null)
            cycleEffectButton.active = menu.getCooldown() <= 0;
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFFC6C6C6);
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + 1, 0xFF404040);
        graphics.fill(leftPos, topPos, leftPos + 1, topPos + imageHeight, 0xFF404040);
        graphics.fill(leftPos + imageWidth - 1, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFFFFFFFF);
        graphics.fill(leftPos, topPos + imageHeight - 1, leftPos + imageWidth, topPos + imageHeight, 0xFFFFFFFF);
    }

    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 10, 10, 0x404040, false);
        graphics.drawString(font, Component.translatable("gui.witherstormmod.support_beacon.color",
            colorName(menu.getColor())), 10, 30, 0x303030, false);
        graphics.drawString(font, Component.translatable("gui.witherstormmod.support_beacon.tier",
            menu.getBeaconLevel()), 10, 45, 0x303030, false);
        MobEffect effect = menu.getSelectedEffect();
        Component effectName = effect == null
            ? Component.translatable("gui.witherstormmod.beacon.no_effect") : effect.getDisplayName();
        graphics.drawString(font, Component.translatable("gui.witherstormmod.beacon.effect", effectName),
            10, 60, 0x202020, false);
        if (menu.getCooldown() > 0)
            graphics.drawString(font, Component.translatable("gui.witherstormmod.support_beacon.cooldown",
                menu.getCooldown() / 20 + 1), 10, 90, 0x8A3030, false);
        graphics.drawString(font, Component.translatable("gui.witherstormmod.support_beacon.working_area_state",
            menu.isShowingWorkingArea() ? Component.translatable("options.on") : Component.translatable("options.off")),
            10, 76, 0x303030, false);
    }

    private Component colorName(int color) {
        String[] names = {"aqua", "green", "gray", "red"};
        return color >= 0 && color < names.length
            ? Component.translatable("gui.witherstormmod.support_beacon.color." + names[color])
            : Component.translatable("gui.witherstormmod.support_beacon.color.none");
    }
}
