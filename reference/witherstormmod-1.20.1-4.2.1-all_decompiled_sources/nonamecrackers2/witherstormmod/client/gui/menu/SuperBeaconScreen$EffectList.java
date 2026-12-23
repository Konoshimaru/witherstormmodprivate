/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.gui.menu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.world.effect.MobEffect;
import nonamecrackers2.witherstormmod.client.gui.menu.SuperBeaconScreen;

public class SuperBeaconScreen$EffectList
extends ObjectSelectionList<SuperBeaconScreen.EffectList.Entry> {
    public SuperBeaconScreen$EffectList(Minecraft mc, int width, int height, int top, int bottom) {
        super(mc, width, height, top, bottom, 20);
        this.m_93488_(false);
        this.m_93496_(false);
    }

    public void addEffect(MobEffect effect) {
        this.m_7085_(this.new Entry(effect));
    }

    public int m_5759_() {
        return this.getWidth();
    }

    protected int m_5756_() {
        return this.f_93393_ + this.getWidth() - 7;
    }

    public void clear() {
        this.m_93516_();
    }
}
