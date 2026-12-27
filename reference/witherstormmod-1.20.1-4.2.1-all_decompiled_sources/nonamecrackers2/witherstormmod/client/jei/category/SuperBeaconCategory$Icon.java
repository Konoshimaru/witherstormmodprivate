/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.jei.category;

import mezz.jei.api.gui.drawable.IDrawable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public class SuperBeaconCategory$Icon
implements IDrawable {
    private final IDrawable wrapped;
    private final ResourceLocation iconTexture;

    public SuperBeaconCategory$Icon(IDrawable wrapped, ResourceLocation iconTexture) {
        this.wrapped = wrapped;
        this.iconTexture = iconTexture;
    }

    public int getWidth() {
        return this.wrapped.getWidth();
    }

    public int getHeight() {
        return this.wrapped.getHeight();
    }

    public void draw(GuiGraphics stack, int xOffset, int yOffset) {
        this.wrapped.draw(stack, xOffset, yOffset);
        stack.m_280398_(this.iconTexture, xOffset + 8, yOffset + 8, 0, 0f, 0f, 8, 8, 8, 8);
    }
}
