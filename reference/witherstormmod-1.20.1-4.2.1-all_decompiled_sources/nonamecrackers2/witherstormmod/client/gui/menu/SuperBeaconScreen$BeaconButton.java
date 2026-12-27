/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.gui.menu;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import nonamecrackers2.witherstormmod.client.gui.menu.SuperBeaconScreen;

class SuperBeaconScreen$BeaconButton
extends Button {
    public int overlayTexY;

    public SuperBeaconScreen$BeaconButton(Button.Builder builder, int overlayTexY) {
        super(builder);
        this.overlayTexY = overlayTexY;
    }

    public void m_87963_(GuiGraphics stack, int mouseX, int mouseY, float partialTikcs) {
        int i = 0;
        if (this.m_198029_()) {
            i += 22;
        }
        if (!this.m_142518_()) {
            i = 44;
        }
        RenderSystem.enableDepthTest();
        stack.m_280163_(SuperBeaconScreen.BUTTONS, this.m_252754_(), this.m_252907_(), 0f, (float)i, this.f_93618_, this.f_93619_, 255, 255);
        stack.m_280163_(SuperBeaconScreen.BUTTONS, this.m_252754_(), this.m_252907_(), 0f, (float)this.overlayTexY, this.f_93618_, this.f_93619_, 255, 255);
    }
}
