/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.gui.menu;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.MobEffectTextureManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Inventory;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.AbstractSuperBeaconMenu;

public class SuperBeaconScreen
extends AbstractContainerScreen<AbstractSuperBeaconMenu> {
    private static final ResourceLocation BORDER = new ResourceLocation("witherstormmod", "textures/gui/container/super_beacon.png");
    private static final ResourceLocation WINDOW = new ResourceLocation("witherstormmod", "textures/gui/container/super_beacon_window.png");
    private static final ResourceLocation BUTTONS = new ResourceLocation("witherstormmod", "textures/gui/container/super_beacon_buttons.png");
    private static final Component SELECTED_EFFECT = Component.m_237115_("container.witherstormmod.withered_beacon.selected");
    private static final Component AVAILABLE_EFFECTS = Component.m_237115_("container.witherstormmod.withered_beacon.available_effects");
    private static final Component INFO = Component.m_237115_("withered_beacon.info");
    private static final int WINDOW_X = 10;
    private static final int WINDOW_Y = 9;
    private static final int WINDOW_WIDTH = 210;
    private static final int WINDOW_HEIGHT = 116;
    private static final int DIVIDED_WINDOW_WIDTH = 105;
    private static final int BUTTON_WIDTH = 22;
    private static final int BOTTOM_BAR_HEIGHT = 32;
    @Nullable
    private MobEffect primary;
    private int level;
    private final EffectList effectList;
    @Nullable
    private BeaconButton select;
    @Nullable
    private BeaconButton unselect;
    @Nullable
    private Button info;
    @Nullable
    private Button exitInfo;
    @Nullable
    private BeaconButton showArea;
    private boolean shouldRenderInfo;
    private boolean shouldShowArea;
    private int setEffectCooldown;

    public SuperBeaconScreen(AbstractSuperBeaconMenu menu, Inventory inventory, Component name) {
        super(menu, inventory, name);
        this.f_97726_ = 230;
        this.f_97727_ = 157;
        this.effectList = new EffectList(Minecraft.m_91087_(), 105, 116, 9, 125);
        this.effectList.m_93507_(115);
        menu.m_38893_(new SuperBeaconScreen.1(this, menu));
    }

    protected void m_7856_() {
        super.m_7856_();
        int width = (this.f_96543_ - this.f_97726_) / 2;
        int height = (this.f_96544_ - this.f_97727_) / 2;
        this.effectList.m_93437_(105, 116, height + 9 + 24, height + 9 + 116 - 4);
        this.effectList.m_93507_(width + 10 + 105 + 1);
        this.m_142416_(this.effectList);
        int buttonY = 125 + height + 16 - 11;
        int buttonMiddle = 115 + width;
        this.select = (BeaconButton)Button.m_253074_(Component.m_237119_(), this::lambda$init$0).m_252794_(buttonMiddle - 2 - 22, buttonY).m_253046_(22, 22).build(SuperBeaconScreen::lambda$init$1);
        this.unselect = (BeaconButton)Button.m_253074_(Component.m_237119_(), this::lambda$init$2).m_252794_(buttonMiddle + 2, buttonY).m_253046_(22, 22).build(SuperBeaconScreen::lambda$init$3);
        this.info = Button.m_253074_(Component.m_237113_("i"), this::lambda$init$4).m_252794_(width + 10, buttonY).m_253046_(20, 20).m_253136_();
        this.exitInfo = Button.m_253074_(Component.m_237113_("X").m_130940_(ChatFormatting.RED), this::lambda$init$5).m_252794_(width - 20, height - 30).m_253046_(20, 20).m_253136_();
        this.showArea = (BeaconButton)Button.m_253074_(Component.m_237119_(), this::lambda$init$6).m_252794_(width + this.f_97726_ - 10 - 22, buttonY).m_253046_(22, 22).m_257505_(Tooltip.m_257550_(Component.m_237115_("gui.witherstormmod.button.showArea.description"))).build(SuperBeaconScreen::lambda$init$7);
        if (this.shouldRenderInfo) {
            this.m_7787_(this.exitInfo);
        }
        this.exitInfo.setFGColor(16711680);
        this.m_7787_(this.select);
        this.m_7787_(this.unselect);
        this.m_7787_(this.info);
        this.m_7787_(this.showArea);
    }

    public void m_88315_(GuiGraphics stack, int mouseX, int mouseY, float partialTicks) {
        this.m_280273_(stack);
        super.m_88315_(stack, mouseX, mouseY, partialTicks);
        MobEffect effect = this.getSelectedEffect();
        if (this.setEffectCooldown > 0) {
            this.select.m_257544_((Tooltip)Tooltip.m_257550_(Component.m_237115_("gui.witherstormmod.button.select.cooldown.description")));
        } else {
            this.select.m_257544_(null);
        }
        this.select.f_93623_ = !this.shouldRenderInfo && effect != null && effect != this.primary && this.setEffectCooldown == 0;
        this.unselect.f_93623_ = !this.shouldRenderInfo && this.primary != null;
        this.info.f_93623_ = !this.shouldRenderInfo;
        this.showArea.f_93623_ = !this.shouldRenderInfo;
        this.showArea.overlayTexY = 22 * (this.shouldShowArea ? 6 : 7);
        this.showArea.m_88315_(stack, mouseX, mouseY, partialTicks);
        this.select.m_88315_(stack, mouseX, mouseY, partialTicks);
        this.unselect.m_88315_(stack, mouseX, mouseY, partialTicks);
        this.info.m_88315_(stack, mouseX, mouseY, partialTicks);
        if (this.shouldRenderInfo) {
            stack.m_280168_().m_85836_();
            stack.m_280168_().m_85837_(0.0, 0.0, 1.0);
            this.m_280273_(stack);
            this.exitInfo.m_88315_(stack, mouseX, mouseY, partialTicks);
            int textX = (this.f_96543_ - this.f_97726_) / 2 - 20;
            int textWidth = this.f_97726_ + 40;
            int textHeight = this.f_96547_.m_92920_((String)INFO.getString(), textWidth);
            int textY = (this.f_96544_ - this.f_97727_) / 2 + this.f_97727_ / 2 - textHeight / 2;
            stack.m_280168_().m_85837_(0.0, 0.0, 1.0);
            List<FormattedCharSequence> text = (List<FormattedCharSequence>)(List)this.f_96547_.m_92923_(INFO, textWidth);
            int i = 0;
            while (true) {
                if (i >= text.size()) break;
                Objects.requireNonNull(this.f_96547_);
                stack.m_280648_(this.f_96547_, (FormattedCharSequence)text.get(i), textX, i * 9 + textY, -1);
                i++;
            }
            stack.m_280168_().m_85849_();
        }
    }

    protected void m_7286_(GuiGraphics stack, float partialTicks, int mouseX, int mouseY) {
        this.drawMenu(stack, WINDOW);
    }

    protected void m_280003_(GuiGraphics stack, int mouseX, int mouseY) {
        stack.m_280218_(BORDER, 0, 0, 0, 0, this.f_97726_, this.f_97727_);
        stack.m_280218_(BORDER, 116, 13, 0, this.f_97727_, 105, 20);
        stack.m_280653_(this.f_96547_, SELECTED_EFFECT, 62, 19, -1);
        stack.m_280653_(this.f_96547_, AVAILABLE_EFFECTS, 167, 19, -1);
        Object[] tmp0 = new Object[1];
        tmp0[0] = this.level > 0 ? Component.m_237115_("enchantment.level." + this.level) : "";
        Objects.requireNonNull(this.f_96547_);
        stack.m_280430_(this.f_96547_, (Component)Component.m_237110_("container.witherstormmod.withered_beacon.level", tmp0), 20, 115 - 9, -1);
        if (this.primary != null) {
            MobEffectTextureManager textureManager = this.f_96541_.m_91306_();
            TextureAtlasSprite sprite = textureManager.m_118732_(this.primary);
            int x = 62 - (int)((float)sprite.m_245424_().m_246492_() * 1.5f);
            int y = 67 - (int)((float)sprite.m_245424_().m_245330_() * 1.5f) - 8;
            stack.m_280159_(x, y, 0, 54, 54, sprite);
            stack.m_280653_(this.f_96547_, (Component)this.primary.m_19482_(), 62, y + sprite.m_245424_().m_246492_() * 3, -1);
        }
    }

    private void drawMenu(GuiGraphics stack, ResourceLocation tex) {
        stack.m_280246_(1f, 1f, 1f, 1f);
        int width = (this.f_96543_ - this.f_97726_) / 2;
        int height = (this.f_96544_ - this.f_97727_) / 2;
        stack.m_280218_(tex, width, height, 0, 0, this.f_97726_, this.f_97727_);
    }

    private @Nullable MobEffect getSelectedEffect() {
        EffectList.Entry entry = (EffectList.Entry)this.effectList.m_93511_();
        if (entry != null) {
            return entry.getEffect();
        }
        return null;
    }

    public void setValidEffects(Set<MobEffect> effects) {
        this.effectList.clear();
        Iterator var2 = effects.iterator();
        while (true) {
            if (!var2.hasNext()) break;
            MobEffect effect = (MobEffect)var2.next();
            this.effectList.addEffect(effect);
        }
    }
}
