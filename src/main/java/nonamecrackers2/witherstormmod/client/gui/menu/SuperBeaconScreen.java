package nonamecrackers2.witherstormmod.client.gui.menu;

import java.util.List;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ObjectSelectionList;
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
   private static final int EFFECT_LIST_WIDTH = 105;
   private static final int EFFECT_LIST_HEIGHT = 92;

   private EffectList effectList;
   private List<Holder<MobEffect>> displayedEffects = List.of();
   private BeaconButton selectEffectButton;
   private BeaconButton clearEffectButton;
   private Button infoButton;
   private Button closeInfoButton;
   private BeaconButton workingAreaButton;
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

      this.effectList = new EffectList(Minecraft.getInstance(), EFFECT_LIST_WIDTH,
         EFFECT_LIST_HEIGHT, this.topPos + EFFECT_LIST_Y, EFFECT_ROW_HEIGHT, this);
      this.effectList.setPosition(this.leftPos + EFFECT_LIST_X, this.topPos + EFFECT_LIST_Y);
      this.refreshEffectList();
      this.addRenderableWidget(this.effectList);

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
         Button.builder(Component.literal("X").withStyle(net.minecraft.ChatFormatting.RED),
            button -> this.showingInfo = false)
            .bounds(this.leftPos - 20, this.topPos - 30, 20, 20).build());
   }

   /**
    * The client menu is initially created without its block entity. Its data
    * slots arrive from the server after the screen has been constructed, so a
    * support beacon can initially look like a regular beacon. Mirror the
    * reference screen's ContainerListener by rebuilding the list when the
    * synchronized beacon kind or support colour changes.
    */
   private void refreshEffectList() {
      if (this.effectList == null) return;
      List<Holder<MobEffect>> validEffects = this.menu.getValidEffects();
      if (validEffects.equals(this.displayedEffects)) return;

      Holder<MobEffect> previousSelection = this.effectList.getSelected() == null
         ? null : this.effectList.getSelected().getEffect();
      this.effectList.clearEffects();
      for (Holder<MobEffect> effect : validEffects) {
         EffectEntry entry = this.effectList.addEffect(effect);
         if (previousSelection != null && previousSelection.value() == effect.value()) {
            this.effectList.setSelected(entry);
         }
      }
      this.displayedEffects = List.copyOf(validEffects);
   }

   private void sendMenuButton(int buttonId) {
      if (this.minecraft != null && this.minecraft.gameMode != null) {
         this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
      }
   }

   private int getHighlightedEffectIndex() {
      if (this.effectList == null || this.effectList.getSelected() == null) {
         return -1;
      }
      Holder<MobEffect> selected = this.effectList.getSelected().getEffect();
      List<Holder<MobEffect>> effects = this.menu.getValidEffects();
      for (int i = 0; i < effects.size(); i++) {
         if (effects.get(i).value() == selected.value()) {
            return i;
         }
      }
      return -1;
   }

   private void applyHighlightedEffect() {
      int selectedIndex = this.getHighlightedEffectIndex();
      if (selectedIndex >= 0
            && selectedIndex != this.menu.getSelectedEffectIndex()
            && this.menu.getEffectSetCooldown() <= 0) {
         this.sendMenuButton(2 + selectedIndex);
      }
   }

   @Override
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      this.refreshEffectList();
      int highlightedEffectIndex = this.getHighlightedEffectIndex();
      if (this.effectList != null) {
         this.effectList.visible = !this.showingInfo;
         this.effectList.active = !this.showingInfo;
      }
      if (this.selectEffectButton != null) {
         boolean canSelect = !this.showingInfo
            && highlightedEffectIndex >= 0
            && highlightedEffectIndex < this.menu.getValidEffects().size()
            && highlightedEffectIndex != this.menu.getSelectedEffectIndex()
            && this.menu.getEffectSetCooldown() <= 0;
         this.selectEffectButton.active = canSelect;
         this.selectEffectButton.visible = true;
         this.selectEffectButton.setTooltip(this.menu.getEffectSetCooldown() > 0
            ? Tooltip.create(Component.translatable("gui.witherstormmod.button.select.cooldown.description"))
            : null);
      }
      if (this.clearEffectButton != null) {
         this.clearEffectButton.active = !this.showingInfo && this.menu.getSelectedEffectIndex() >= 0;
         this.clearEffectButton.visible = true;
      }
      if (this.infoButton != null) {
         this.infoButton.active = !this.showingInfo;
         this.infoButton.visible = true;
      }
      if (this.closeInfoButton != null) {
         this.closeInfoButton.visible = this.showingInfo;
      }
      if (this.workingAreaButton != null) {
         this.workingAreaButton.active = !this.showingInfo;
         this.workingAreaButton.setOverlayTexY(this.menu.isShowingWorkingArea() ? 22 * 6 : 22 * 7);
         this.workingAreaButton.visible = true;
      }

      this.renderBackground(graphics, mouseX, mouseY, partialTick);
      super.render(graphics, mouseX, mouseY, partialTick);
      if (this.showingInfo) {
         this.renderInfoOverlay(graphics, mouseX, mouseY, partialTick);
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

      Holder<MobEffect> selected = this.getAppliedEffect();
      if (selected != null && this.minecraft != null) {
         TextureAtlasSprite sprite = this.minecraft.getMobEffectTextures().get(selected);
         // Match the reference's position calculation from the actual sprite dimensions.
         int spriteWidth = sprite.contents().width();
         int spriteHeight = sprite.contents().height();
         int iconX = 62 - (int)((float)spriteWidth * 1.5F);
         int iconY = 67 - (int)((float)spriteHeight * 1.5F) - 8;
         graphics.blit(iconX, iconY, 0, 54, 54, sprite);
         graphics.drawCenteredString(this.font, this.menu.getSelectedEffectName(),
            62, iconY + spriteWidth * 3, 0xFFFFFF);
      }

      Component level = this.menu.getBeaconLevel() > 0
         ? Component.translatable("enchantment.level." + this.menu.getBeaconLevel())
         : Component.empty();
      graphics.drawString(this.font,
         Component.translatable("container.witherstormmod.withered_beacon.level", level), 20, 106, 0xFFFFFF, false);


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

   private void renderInfoOverlay(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      // The reference redraws the blank Beacon window over the controls before
      // showing its information text, then renders the exit button above it.
      graphics.blit(WINDOW, this.leftPos, this.topPos, 0, 0,
         this.imageWidth, this.imageHeight, 256, 256);
      if (this.closeInfoButton != null) {
         this.closeInfoButton.render(graphics, mouseX, mouseY, partialTick);
      }

      int textX = this.leftPos - 20;
      int textWidth = this.imageWidth + 40;
      List<FormattedCharSequence> lines = this.font.split(
         Component.translatable("withered_beacon.info"), textWidth);
      int textY = this.topPos + this.imageHeight / 2 - lines.size() * 9 / 2;
      for (int i = 0; i < lines.size(); i++) {
         graphics.drawString(this.font, lines.get(i), textX, textY + i * 9, 0xFFFFFF, false);
      }
   }


   /**
    * The original Beacon screen uses ObjectSelectionList for row selection,
    * wheel scrolling and scrollbar dragging. Keep that widget rather than
    * approximating it with a clipped, manually-indexed list.
    */
   private static final class EffectList extends ObjectSelectionList<EffectEntry> {
      private final SuperBeaconScreen screen;

      private EffectList(Minecraft minecraft, int width, int height, int top, int rowHeight,
            SuperBeaconScreen screen) {
         super(minecraft, width, height, top, rowHeight);
         this.screen = screen;
         this.setRenderHeader(false, 0);
      }

      private EffectEntry addEffect(Holder<MobEffect> effect) {
         EffectEntry entry = new EffectEntry(this.screen, effect);
         this.addEntry(entry);
         return entry;
      }

      private void clearEffects() {
         this.clearEntries();
      }

      @Override
      public int getRowWidth() {
         return this.getWidth();
      }

      @Override
      protected int getScrollbarPosition() {
         return this.getX() + this.getWidth() - 7;
      }

      @Override
      protected void renderListBackground(GuiGraphics graphics) {
         // The Beacon supplies its own panel texture behind the effect rows.
      }

      @Override
      protected void renderListSeparators(GuiGraphics graphics) {
         // The reference list has no top/bottom separator lines.
      }
   }

   private static final class EffectEntry extends ObjectSelectionList.Entry<EffectEntry> {
      private final SuperBeaconScreen screen;
      private final Holder<MobEffect> effect;
      private final Component name;

      private EffectEntry(SuperBeaconScreen screen, Holder<MobEffect> effect) {
         this.screen = screen;
         this.effect = effect;
         this.name = screen.menu.getEffectName(effect);
      }

      private Holder<MobEffect> getEffect() {
         return this.effect;
      }

      @Override
      public Component getNarration() {
         return this.name;
      }

      @Override
      public void render(GuiGraphics graphics, int index, int top, int left, int width, int height,
            int mouseX, int mouseY, boolean hovered, float partialTick) {
         TextureAtlasSprite sprite = this.screen.minecraft.getMobEffectTextures().get(this.effect);
         graphics.blit(left, top + height / 2 - 9, 0, 18, 18, sprite);
         graphics.drawString(this.screen.font, this.name, left + 28,
            top + height / 2 - 9 / 2, 0xFFFFFF, false);
      }

      @Override
      public boolean mouseClicked(double mouseX, double mouseY, int button) {
         if (button == 0) {
            ((EffectList)this.screen.effectList).setSelected(this);
            return true;
         }
         return false;
      }
   }

}
