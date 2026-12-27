/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.gui.menu;

import java.util.Objects;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.MobEffectTextureManager;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import nonamecrackers2.witherstormmod.client.gui.menu.SuperBeaconScreen;

public class SuperBeaconScreen$EffectList$Entry
extends ObjectSelectionList.Entry<SuperBeaconScreen.EffectList.Entry> {
    private final MobEffect effect;
    private final Component name;

    private SuperBeaconScreen$EffectList$Entry(MobEffect effect) {
        this.effect = effect;
        this.name = effect.m_19482_().m_6881_();
    }

    public Component m_142172_() {
        return this.name;
    }

    public void m_6311_(GuiGraphics stack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean selected, float partialTicks) {
        MobEffectTextureManager textureManager = SuperBeaconScreen.EffectList.access$000(EffectList.this).m_91306_();
        TextureAtlasSprite sprite = textureManager.m_118732_(this.effect);
        stack.m_280246_(1f, 1f, 1f, 1f);
        stack.m_280159_(left, top + height / 2 - 9, 0, 18, 18, sprite);
        Objects.requireNonNull(SuperBeaconScreen.EffectList.access$200(EffectList.this).f_91062_);
        stack.m_280430_(SuperBeaconScreen.EffectList.access$100(EffectList.this).f_91062_, this.name, left + 28, top + height / 2 - 9 / 2, -1);
    }

    public MobEffect getEffect() {
        return this.effect;
    }

    public boolean m_6375_(double x, double y, int clickType) {
        if (clickType == 0) {
            EffectList.this.m_6987_(this);
            return true;
        }
        return false;
    }
}
