package nonamecrackers2.witherstormmod.client.gui.menu;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.SuperBeaconMenu;

/** Minimal Withered Beacon controls using the bundled beacon window texture. */
public final class SuperBeaconScreen extends AbstractContainerScreen<SuperBeaconMenu> {
   private static final ResourceLocation BACKGROUND =
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/gui/container/super_beacon_window.png");

   public SuperBeaconScreen(SuperBeaconMenu menu, Inventory inventory, Component title) {
      super(menu, inventory, title);
      this.imageWidth = 176;
      this.imageHeight = 166;
      this.titleLabelX = 8;
      this.titleLabelY = 7;
      this.inventoryLabelY = 100;
   }

   @Override
   protected void init() {
      super.init();
      this.addRenderableWidget(Button.builder(Component.translatable("gui.witherstormmod.super_beacon.next_effect"),
         button -> {
            if (this.minecraft != null && this.minecraft.gameMode != null) {
               this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0);
            }
         }).bounds(this.leftPos + 8, this.topPos + 122, 78, 18).build());
      Button powerUp = Button.builder(Component.translatable("gui.witherstormmod.super_beacon.power_up"),
         button -> {
            if (this.minecraft != null && this.minecraft.gameMode != null) {
               this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 1);
            }
         }).bounds(this.leftPos + 90, this.topPos + 122, 78, 18).build();
      powerUp.active = this.menu.isActive() && !this.menu.isPoweringUp();
      this.addRenderableWidget(powerUp);
   }

   @Override
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      this.renderBackground(graphics, mouseX, mouseY, partialTick);
      super.render(graphics, mouseX, mouseY, partialTick);

      int x = this.leftPos + 12;
      int y = this.topPos + 28;
      graphics.drawString(this.font, Component.translatable(
         this.menu.isActive() ? "gui.witherstormmod.super_beacon.status_active"
            : "gui.witherstormmod.super_beacon.status_inactive"), x, y, 0x404040, false);
      graphics.drawString(this.font, Component.translatable(
         "gui.witherstormmod.super_beacon.level", this.menu.getBeaconLevel()), x, y + 14, 0x404040, false);
      graphics.drawString(this.font, Component.translatable(
         "gui.witherstormmod.super_beacon.effect", this.menu.getSelectedEffectName()), x, y + 28, 0x404040, false);
      if (this.menu.isSupportBeacon()) {
         graphics.drawString(this.font, Component.translatable(
            "gui.witherstormmod.super_beacon.support_color", this.menu.getSupportColorName()),
            x, y + 42, 0x404040, false);
      }
      this.renderTooltip(graphics, mouseX, mouseY);
   }

   @Override
   protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      int x = (this.width - this.imageWidth) / 2;
      int y = (this.height - this.imageHeight) / 2;
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      graphics.blit(BACKGROUND, x, y, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
   }
}
