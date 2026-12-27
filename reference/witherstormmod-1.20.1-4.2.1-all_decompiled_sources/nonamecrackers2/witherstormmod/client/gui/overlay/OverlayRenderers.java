/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.gui.overlay;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;

public class OverlayRenderers {
    private static final ResourceLocation TRACTOR_BEAM_OUTLINE = new ResourceLocation("witherstormmod", "textures/misc/tractor_beam_outline.png");

    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("tractor_beam", OverlayRenderers::lambda$registerOverlays$1);
        event.registerBelow((ResourceLocation)VanillaGuiOverlay.HOTBAR.id(), "blinding", OverlayRenderers::lambda$registerOverlays$3);
        event.registerAboveAll("bosstheme_watermark", OverlayRenderers::lambda$registerOverlays$5);
    }

    private static void renderTextureOverlay(GuiGraphics graphics, ResourceLocation location, float alpha, int width, int height) {
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        graphics.m_280246_(1f, 1f, 1f, alpha);
        graphics.m_280398_(location, 0, 0, -90, 0f, 0f, width, height, width, height);
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        graphics.m_280246_(1f, 1f, 1f, 1f);
    }

    private static void renderSolidOverlay(float r, float g, float b, float alpha, int width, int height) {
        Tesselator tesselator = Tesselator.m_85913_();
        BufferBuilder builder = tesselator.m_85915_();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::m_172811_);
        builder.m_166779_(VertexFormat.Mode.QUADS, DefaultVertexFormat.f_85815_);
        builder.m_5483_(0.0, (double)height, 0.0).m_85950_(r, g, b, alpha).m_5752_();
        builder.m_5483_((double)width, (double)height, 0.0).m_85950_(r, g, b, alpha).m_5752_();
        builder.m_5483_((double)width, 0.0, 0.0).m_85950_(r, g, b, alpha).m_5752_();
        builder.m_5483_(0.0, 0.0, 0.0).m_85950_(r, g, b, alpha).m_5752_();
        tesselator.m_85914_();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
    }
}
