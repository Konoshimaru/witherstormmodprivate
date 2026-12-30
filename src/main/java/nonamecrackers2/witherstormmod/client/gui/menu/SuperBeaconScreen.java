package nonamecrackers2.witherstormmod.client.gui.menu;

import java.util.List;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.util.FormattedCharSequence;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.SuperBeaconMenu;

/**
 * Two-panel Withered Beacon controls based on the original 4.2.1 screen:
 * selected-effect preview on the left and selectable effect list on the right.
 */
public final class SuperBeaconScreen extends AbstractContainerScreen<SuperBeaconMenu> {
   private static final ResourceLocation BORDER =
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/gui/container/super_beacon.png");
   private static final ResourceLocation WINDOW =
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/gui/container/super_beacon_window.png");
   private static final ResourceLocation BUTTONS =
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/gui/container/super_beacon_buttons.png");

   private static final int EFFECT_LIST_X = 116;
   private static final int EFFECT_LIST_Y = 33;
   private static final int EFFECT_ROW_HEIGHT = 20;
   private static final int EFFECT_LIST_WIDTH = 104;
   private static final int EFFECT_LIST_HEIGHT = 88;
   private int effectScrollOffset;

   private BeaconButton selectEffectButton;
   private BeaconButton clearEffectButton;
   private Button infoButton;
   private Button closeInfoButton;
   private BeaconButton workingAreaButton;
   private int highlightedEffectIndex = -1;
   private boolean showingInfo;

   public SuperBeaconScreen(SuperBeaconMenu menu, Inventory inventory, Component title) {
      super(menu, inventory, title);
      this.imageWidth = 230;
      this.imageHeight = 157;
      this.titleLabelX = 1000;
      this.inventoryLabelY = 1000;
   }

   @Override
   protected void init() {
      super.init();

      this.infoButton = this.addRenderableWidget(
         Button.builder(Component.literal("i"), button -> this.showingInfo = true)
            .bounds(this.leftPos + 10, this.topPos + 130, 20, 20).build());

      this.selectEffectButton = this.addRenderableWidget(
         new BeaconButton(Button.builder(Component.empty(), button -> this.applyHighlightedEffect())
            .bounds(this.leftPos + 91, this.topPos + 130, 22, 22), 22 * 3));

      this.clearEffectButton = this.addRenderableWidget(
         new BeaconButton(Button.builder(Component.empty(), button -> this.sendMenuButton(30))
            .bounds(this.leftPos + 117, this.topPos + 130, 22, 22), 22 * 4));

      this.workingAreaButton = this.addRenderableWidget(
         new BeaconButton(Button.builder(Component.empty(), button -> this.sendMenuButton(31))
            .tooltip(Tooltip.create(Component.translatable("gui.witherstormmod.button.showArea.description")))
            .bounds(this.leftPos + 198, this.topPos + 130, 22, 22),
            this.menu.isShowingWorkingArea() ? 22 * 6 : 22 * 7));

      this.closeInfoButton = this.addRenderableWidget(
         Button.builder(Component.literal("X"), button -> this.showingInfo = false)
            .bounds(this.leftPos - 20, this.topPos - 30, 20, 20).build());
   }

   private void sendMenuButton(int buttonId) {
      if (this.minecraft != null && this.minecraft.gameMode != null) {
         this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
      }
   }

   private Component getWorkingAreaLabel() {
      return Component.empty();
   }

   private void applyHighlightedEffect() {
      if (this.highlightedEffectIndex >= 0
            && this.highlightedEffectIndex < this.menu.getValidEffects().size()
            && this.highlightedEffectIndex != this.menu.getSelectedEffectIndex()
            && this.menu.getEffectSetCooldown() <= 0) {
         this.sendMenuButton(2 + this.highlightedEffectIndex);
      }
   }

   @Override
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      if (this.selectEffectButton != null) {
         this.selectEffectButton.active = !this.showingInfo
            && this.highlightedEffectIndex >= 0
            && this.highlightedEffectIndex < this.menu.getValidEffects().size()
            && this.highlightedEffectIndex != this.menu.getSelectedEffectIndex()
            && this.menu.getEffectSetCooldown() <= 0;
         this.selectEffectButton.visible = !this.showingInfo
            && this.highlightedEffectIndex >= 0
            && this.highlightedEffectIndex < this.menu.getValidEffects().size()
            && this.highlightedEffectIndex != this.menu.getSelectedEffectIndex()
            && this.menu.getEffectSetCooldown() <= 0;
      }
      if (this.clearEffectButton != null) {
         this.clearEffectButton.active = !this.showingInfo && this.menu.getSelectedEffectIndex() >= 0;
         this.clearEffectButton.visible = !this.showingInfo && this.menu.getSelectedEffectIndex() >= 0;
      }
      if (this.infoButton != null) {
         this.infoButton.visible = !this.showingInfo;
      }
      if (this.closeInfoButton != null) {
         this.closeInfoButton.visible = this.showingInfo;
      }
      if (this.workingAreaButton != null) {
         this.workingAreaButton.setOverlayTexY(this.menu.isShowingWorkingArea() ? 22 * 6 : 22 * 7);
         this.workingAreaButton.visible = !this.showingInfo;
      }

      this.renderBackground(graphics, mouseX, mouseY, partialTick);
      super.render(graphics, mouseX, mouseY, partialTick);
      if (this.showingInfo) {
         this.renderInfoOverlay(graphics);
      }
   }

   @Override
   protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      graphics.blit(WINDOW, this.leftPos, this.topPos, 0, 0,
         this.imageWidth, this.imageHeight, 256, 256);
   }

   @Override
   protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
      // The first texture draws the panel frame; the second draws the divider
      // cap used by the original screen's right-hand effect list.
      graphics.blit(BORDER, 0, 0, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
      graphics.blit(BORDER, EFFECT_LIST_X, 13, 0, this.imageHeight, 105, 20, 256, 256);

      graphics.drawCenteredString(this.font,
         Component.translatable("container.witherstormmod.withered_beacon.selected"), 62, 18, 0xFFFFFF);
      graphics.drawCenteredString(this.font,
         Component.translatable("container.witherstormmod.withered_beacon.available_effects"), 167, 18, 0xFFFFFF);

      Component status = Component.translatable(this.menu.isActive()
         ? "gui.witherstormmod.super_beacon.status_active"
         : "gui.witherstormmod.super_beacon.status_inactive");
      graphics.drawCenteredString(this.font, status, 62, 31, 0xE0E0E0);

      Holder<MobEffect> selected = this.getAppliedEffect();
      if (selected != null && this.minecraft != null) {
         TextureAtlasSprite sprite = this.minecraft.getMobEffectTextures().get(selected);
         graphics.blit(35, 42, 0, 54, 54, sprite);
         graphics.drawCenteredString(this.font, this.menu.getSelectedEffectName(), 62, 99, 0xFFFFFF);
      } else {
         graphics.drawCenteredString(this.font,
            Component.translatable("gui.witherstormmod.super_beacon.effect_none"), 62, 67, 0xA0A0A0);
      }

      Component level = this.menu.getBeaconLevel() > 0
         ? Component.translatable("enchantment.level." + this.menu.getBeaconLevel())
         : Component.empty();
      graphics.drawCenteredString(this.font,
         Component.translatable("container.witherstormmod.withered_beacon.level", level), 62, 113, 0xFFFFFF);

      if (this.menu.isSupportBeacon()) {
         graphics.drawCenteredString(this.font,
            Component.translatable("gui.witherstormmod.super_beacon.support_color", this.menu.getSupportColorName()),
            62, 123, 0xD0D0D0);
      }

      List<Holder<MobEffect>> effects = this.menu.getValidEffects();
      this.effectScrollOffset = Math.max(0, Math.min(this.effectScrollOffset, Math.max(0, effects.size() - 5)));
      if (effects.isEmpty()) {
         graphics.drawString(this.font,
            Component.translatable("gui.witherstormmod.super_beacon.no_effects"),
            EFFECT_LIST_X + 5, EFFECT_LIST_Y + 5, 0xA0A0A0, false);
         return;
      }

      int selectedIndex = this.highlightedEffectIndex;
      int end = Math.min(effects.size(), this.effectScrollOffset + 5);
      graphics.enableScissor(this.leftPos + EFFECT_LIST_X, this.topPos + EFFECT_LIST_Y,
         this.leftPos + EFFECT_LIST_X + EFFECT_LIST_WIDTH, this.topPos + EFFECT_LIST_Y + EFFECT_LIST_HEIGHT);
      try {
         for (int i = this.effectScrollOffset; i < end; i++) {
            int rowY = EFFECT_LIST_Y + (i - this.effectScrollOffset) * EFFECT_ROW_HEIGHT;
            if (i == selectedIndex) {
               graphics.fill(EFFECT_LIST_X, rowY,
                  EFFECT_LIST_X + EFFECT_LIST_WIDTH, rowY + EFFECT_ROW_HEIGHT, 0x805A5144);
            }
            if (this.minecraft != null) {
               TextureAtlasSprite icon = this.minecraft.getMobEffectTextures().get(effects.get(i));
               graphics.blit(EFFECT_LIST_X + 2, rowY + 1, 0, 18, 18, icon);
            }
            graphics.drawString(this.font, this.menu.getEffectName(effects.get(i)),
               EFFECT_LIST_X + 28, rowY + 6, 0xFFFFFF, false);
         }
      } finally {
         graphics.disableScissor();
      }
   }

   private Holder<MobEffect> getAppliedEffect() {
      int selectedIndex = this.menu.getSelectedEffectIndex();
      List<Holder<MobEffect>> effects = this.menu.getValidEffects();
      return selectedIndex >= 0 && selectedIndex < effects.size() ? effects.get(selectedIndex) : null;
   }


   /** Texture-backed 22x22 button used by the original Withered Beacon screen. */
   private static final class BeaconButton extends Button {
      private int overlayTexY;

      private BeaconButton(Button.Builder builder, int overlayTexY) {
         super(builder);
         this.overlayTexY = overlayTexY;
      }

      private void setOverlayTexY(int overlayTexY) {
         this.overlayTexY = overlayTexY;
      }

      @Override
      protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
         int backgroundY = this.isHoveredOrFocused() ? 22 : 0;
         if (!this.active) {
            backgroundY = 44;
         }
         RenderSystem.enableDepthTest();
         graphics.blit(BUTTONS, this.getX(), this.getY(), 0.0F, (float) backgroundY,
            this.width, this.height, 256, 256);
         graphics.blit(BUTTONS, this.getX(), this.getY(), 0.0F, (float) this.overlayTexY,
            this.width, this.height, 256, 256);
      }
   }

   private void renderInfoOverlay(GuiGraphics graphics) {
      int overlayWidth = 280;
      int x = this.leftPos + (this.imageWidth - overlayWidth) / 2;
      int y = this.topPos + 8;
      graphics.fill(x, y, x + overlayWidth, y + this.imageHeight - 16, 0xF0101010);
      List<FormattedCharSequence> lines = this.font.split(
         Component.translatable("withered_beacon.info"), overlayWidth - 18);
      int textY = y + Math.max(8, (this.imageHeight - 16 - lines.size() * 9) / 2);
      for (int i = 0; i < lines.size(); i++) {
         graphics.drawString(this.font, lines.get(i), x + 9, textY + i * 9, 0xFFFFFF, false);
      }
      graphics.drawCenteredString(this.font,
         Component.translatable("gui.witherstormmod.super_beacon.info_close"),
         x + overlayWidth - 28, y + 4, 0xFFFF8080);
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 0 && !this.showingInfo) {
         double relativeX = mouseX - this.leftPos;
         double relativeY = mouseY - this.topPos;
         if (relativeX >= EFFECT_LIST_X && relativeX < EFFECT_LIST_X + EFFECT_LIST_WIDTH
               && relativeY >= EFFECT_LIST_Y && relativeY < EFFECT_LIST_Y + EFFECT_LIST_HEIGHT) {
            int index = this.effectScrollOffset + (int) ((relativeY - EFFECT_LIST_Y) / EFFECT_ROW_HEIGHT);
            if (index >= 0 && index < this.menu.getValidEffects().size()) {
               this.highlightedEffectIndex = index;
               return true;
            }
         }
      }
      return super.mouseClicked(mouseX, mouseY, button);
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      double relativeX = mouseX - this.leftPos;
      double relativeY = mouseY - this.topPos;
      if (relativeX >= EFFECT_LIST_X && relativeX < EFFECT_LIST_X + EFFECT_LIST_WIDTH
            && relativeY >= EFFECT_LIST_Y && relativeY < EFFECT_LIST_Y + EFFECT_LIST_HEIGHT) {
         int maxOffset = Math.max(0, this.menu.getValidEffects().size() - 5);
         this.effectScrollOffset = Math.max(0, Math.min(maxOffset,
            this.effectScrollOffset - (int) Math.signum(scrollY)));
         return true;
      }
      return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
   }
}
