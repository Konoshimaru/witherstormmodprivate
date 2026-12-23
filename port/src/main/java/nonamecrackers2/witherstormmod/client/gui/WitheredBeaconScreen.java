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
    private final Button[] effectButtons = new Button[8];
    private Button selectButton;
    private Button clearButton;
    private Button areaButton;
    private MobEffect candidate;

    public WitheredBeaconScreen(WitheredBeaconMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 230;
        imageHeight = 157;
        inventoryLabelY = 500;
        candidate = menu.getSelectedEffectId() < 0 ? null : BuiltInRegistries.MOB_EFFECT.byId(menu.getSelectedEffectId());
    }

    @Override protected void init() {
        super.init();
        MobEffect[] effects = WitheredBeaconBlockEntity.getValidEffects();
        for (int i = 0; i < effects.length; i++) {
            final int effectIndex = i;
            effectButtons[i] = addRenderableWidget(Button.builder(effects[i].getDisplayName(),
                button -> candidate = effects[effectIndex])
                .bounds(leftPos + 120, topPos + 30 + i * 12, 100, 12).build());
        }
        selectButton = addRenderableWidget(Button.builder(Component.translatable("gui.witherstormmod.beacon.select"),
            button -> { if (candidate != null) sendButton(8 + effectIndex(candidate)); })
            .bounds(leftPos + 116, topPos + 128, 48, 20).build());
        clearButton = addRenderableWidget(Button.builder(Component.translatable("gui.witherstormmod.beacon.clear_effect"),
            button -> sendButton(16)).bounds(leftPos + 10, topPos + 128, 48, 20).build());
        areaButton = addRenderableWidget(Button.builder(areaLabel(),
            button -> sendButton(17)).bounds(leftPos + 168, topPos + 128, 52, 20).build());
    }

    private int effectIndex(MobEffect effect) {
        MobEffect[] effects = WitheredBeaconBlockEntity.getValidEffects();
        for (int i = 0; i < effects.length; i++) if (effects[i] == effect) return i;
        return -1;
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
        int selected = menu.getSelectedEffectId();
        int candidateId = candidate == null ? -1 : BuiltInRegistries.MOB_EFFECT.getId(candidate);
        if (selectButton != null)
            selectButton.active = candidate != null && candidateId != selected && menu.getEffectCooldown() <= 0;
        if (clearButton != null)
            clearButton.active = selected >= 0;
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
        graphics.drawString(font, Component.translatable("container.witherstormmod.withered_beacon.selected"),
            24, 20, 0x404040, false);
        graphics.drawString(font, Component.translatable("container.witherstormmod.withered_beacon.available_effects"),
            133, 20, 0x404040, false);
        graphics.drawString(font, Component.translatable("container.witherstormmod.withered_beacon.level",
            menu.getBeaconLevel()), 18, 110, 0x404040, false);
        MobEffect selected = menu.getSelectedEffectId() < 0 ? null : BuiltInRegistries.MOB_EFFECT.byId(menu.getSelectedEffectId());
        Component selectedName = selected == null ? Component.translatable("gui.witherstormmod.beacon.no_effect") : selected.getDisplayName();
        graphics.drawWordWrap(font, selectedName, 18, 58, 84, 0x202020);
        if (candidate != null)
            graphics.drawString(font, Component.translatable("gui.witherstormmod.beacon.candidate", candidate.getDisplayName()),
                120, 118, 0x404040, false);
        if (menu.getEffectCooldown() > 0)
            graphics.drawString(font, Component.translatable("gui.witherstormmod.support_beacon.cooldown",
                menu.getEffectCooldown() / 20 + 1), 120, 150, 0x8A3030, false);
    }
}