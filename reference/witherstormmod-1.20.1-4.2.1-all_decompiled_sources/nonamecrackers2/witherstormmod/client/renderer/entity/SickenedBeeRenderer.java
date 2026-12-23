/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.model.BeeModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.init.WitherStormModRenderers;
import nonamecrackers2.witherstormmod.common.entity.SickenedBee;

public class SickenedBeeRenderer
extends MobRenderer<SickenedBee, BeeModel<SickenedBee>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_bee.png");
    private static final ResourceLocation EMISSIVE = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_bee_emissive.png");

    public SickenedBeeRenderer(EntityRendererProvider.Context context) {
        super(context, new BeeModel(context.m_174023_(WitherStormModRenderers.SICKENED_BEE)), 0.4f);
        this.m_115326_(new SickenedBeeRenderer.1(this, this));
    }

    public ResourceLocation getTextureLocation(SickenedBee bee) {
        return TEXTURE;
    }

    protected boolean isShaking(SickenedBee entity) {
        return (super.m_5936_(entity)) || (!(!entity.isConverting()));
    }
}
