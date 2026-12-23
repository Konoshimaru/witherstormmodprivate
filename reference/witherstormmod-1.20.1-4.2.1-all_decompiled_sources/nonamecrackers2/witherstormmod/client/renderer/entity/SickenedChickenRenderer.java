/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.model.ChickenModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import nonamecrackers2.witherstormmod.client.init.WitherStormModRenderers;
import nonamecrackers2.witherstormmod.common.entity.SickenedChicken;

public class SickenedChickenRenderer
extends MobRenderer<SickenedChicken, ChickenModel<SickenedChicken>> {
    public static final ResourceLocation TEXTURE = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_chicken.png");
    public static final ResourceLocation EMISSIVE = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_chicken_emissive.png");

    public SickenedChickenRenderer(EntityRendererProvider.Context context) {
        super(context, new ChickenModel(context.m_174023_(WitherStormModRenderers.SICKENED_CHICKEN)), 0.3f);
        this.m_115326_(new SickenedChickenRenderer.1(this, this));
    }

    public ResourceLocation getTextureLocation(SickenedChicken chicken) {
        return TEXTURE;
    }

    protected float getBob(SickenedChicken chicken, float partialTicks) {
        float f = Mth.m_14179_(partialTicks, chicken.f_28229_, chicken.f_28226_);
        float f1 = Mth.m_14179_(partialTicks, chicken.f_28228_, chicken.f_28227_);
        return (Mth.m_14031_(f) + 1f) * f1;
    }
}
