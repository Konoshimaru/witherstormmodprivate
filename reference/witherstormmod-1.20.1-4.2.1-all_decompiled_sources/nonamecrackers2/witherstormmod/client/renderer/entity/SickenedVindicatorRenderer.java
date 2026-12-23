/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.init.WitherStormModRenderers;
import nonamecrackers2.witherstormmod.common.entity.SickenedVindicator;
import org.jetbrains.annotations.NotNull;

public class SickenedVindicatorRenderer
extends IllagerRenderer<SickenedVindicator> {
    public static final ResourceLocation TEXTURE = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_vindicator.png");
    public static final ResourceLocation EMISSIVE = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_vindicator_emissive.png");

    public SickenedVindicatorRenderer(EntityRendererProvider.Context context) {
        super(context, new IllagerModel(context.m_174023_(WitherStormModRenderers.SICKENED_VINDICATOR)), 0.5f);
        this.m_115326_(new SickenedVindicatorRenderer.1(this, this, context.m_234598_()));
        this.m_115326_(new SickenedVindicatorRenderer.2(this, this));
    }

    @NotNull
    public @NotNull ResourceLocation getTextureLocation(@NotNull SickenedVindicator sickenedVindicator) {
        return TEXTURE;
    }

    protected boolean isShaking(SickenedVindicator entity) {
        return (super.m_5936_(entity)) || (!(!entity.isConverting()));
    }
}
