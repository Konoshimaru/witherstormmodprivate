/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.init.WitherStormModRenderers;
import nonamecrackers2.witherstormmod.common.entity.SickenedSpider;

public class SickenedSpiderRenderer
extends SpiderRenderer<SickenedSpider> {
    private static final ResourceLocation SICKENED_SPIDER_LOCATION = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_spider.png");
    private static final ResourceLocation SICKENED_SPIDER_EMISSIVE_LOCATION = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_spider_emissive.png");

    public SickenedSpiderRenderer(EntityRendererProvider.Context context) {
        super(context, WitherStormModRenderers.SICKENED_SPIDER);
        this.f_115291_.removeIf(SickenedSpiderRenderer::lambda$new$0);
        this.m_115326_(new SickenedSpiderRenderer.1(this, this));
    }

    protected void scale(SickenedSpider entity, PoseStack stack, float p_225620_3_) {
        stack.m_85841_(1.2f, 1.2f, 1.2f);
    }

    protected boolean isShaking(SickenedSpider entity) {
        return (super.m_5936_(entity)) || (!(!entity.isConverting()));
    }

    public ResourceLocation getTextureLocation(SickenedSpider entity) {
        return SICKENED_SPIDER_LOCATION;
    }
}
