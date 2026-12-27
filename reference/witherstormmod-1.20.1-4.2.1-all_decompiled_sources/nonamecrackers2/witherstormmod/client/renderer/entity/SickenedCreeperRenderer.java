/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import nonamecrackers2.witherstormmod.client.init.WitherStormModRenderers;
import nonamecrackers2.witherstormmod.common.entity.SickenedCreeper;

public class SickenedCreeperRenderer
extends MobRenderer<SickenedCreeper, CreeperModel<SickenedCreeper>> {
    private static final ResourceLocation SICKENED_CREEPER_LOCATION = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_creeper.png");
    private static final ResourceLocation SICKENED_CREEPER_EMISSIVE_LOCATION = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_creeper_emissive.png");

    public SickenedCreeperRenderer(EntityRendererProvider.Context context) {
        super(context, new CreeperModel(context.m_174023_(WitherStormModRenderers.SICKENED_CREEPER)), 0.5f);
        this.m_115326_(new ChargeLayer(this, context.m_174027_()));
        this.m_115326_(new SickenedCreeperRenderer.1(this, this));
    }

    protected void scale(SickenedCreeper entity, PoseStack stack, float partialTicks) {
        float f = entity.m_32320_(partialTicks);
        float f1 = 1f + Mth.m_14031_(f * 100f) * f * 0.01f;
        f = f * f;
        f = f * f;
        float f2 = (1f + f * 0.4f) * f1;
        float f3 = (1f + f * 0.1f) / f1;
        stack.m_85841_(f2, f3, f2);
    }

    protected float getWhiteOverlayProgress(SickenedCreeper entity, float partialTicks) {
        float f = entity.m_32320_(partialTicks);
        return (int)(f * 10f) % 2 == 0 ? 0f : Mth.m_14036_(f, 0.5f, 1f);
    }

    public ResourceLocation getTextureLocation(SickenedCreeper creeper) {
        return SICKENED_CREEPER_LOCATION;
    }

    protected boolean isShaking(SickenedCreeper entity) {
        return (super.m_5936_(entity)) || (!(!entity.isConverting()));
    }
}
