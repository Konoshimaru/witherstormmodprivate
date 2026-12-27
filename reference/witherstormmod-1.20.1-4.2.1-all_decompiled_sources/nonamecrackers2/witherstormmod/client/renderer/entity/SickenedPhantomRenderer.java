/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.PhantomModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.init.WitherStormModRenderers;
import nonamecrackers2.witherstormmod.common.entity.SickenedPhantom;
import org.joml.Quaternionf;

public class SickenedPhantomRenderer
extends MobRenderer<SickenedPhantom, PhantomModel<SickenedPhantom>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_phantom.png");
    private static final ResourceLocation TEXTURE_EMISSIVE = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_phantom_emissive.png");

    public SickenedPhantomRenderer(EntityRendererProvider.Context context) {
        super(context, new PhantomModel(context.m_174023_(WitherStormModRenderers.SICKENED_PHANTOM)), 0.75f);
        this.m_115326_(new SickenedPhantomRenderer.1(this, this));
    }

    public ResourceLocation getTextureLocation(SickenedPhantom phantom) {
        return TEXTURE;
    }

    protected void scale(SickenedPhantom phantom, PoseStack stack, float partialTicks) {
        int i = phantom.m_33172_();
        float f = 1f + 0.15f * (float)i;
        stack.m_85841_(f, f, f);
        stack.m_252880_(0f, 1.3125f, 0.1875f);
    }

    protected void setupRotations(SickenedPhantom phantom, PoseStack stack, float p_115687_, float p_115688_, float p_115689_) {
        super.m_7523_(phantom, stack, p_115687_, p_115688_, p_115689_);
        stack.m_252781_((Quaternionf)Axis.f_252529_.m_252977_(phantom.m_146909_()));
    }
}
