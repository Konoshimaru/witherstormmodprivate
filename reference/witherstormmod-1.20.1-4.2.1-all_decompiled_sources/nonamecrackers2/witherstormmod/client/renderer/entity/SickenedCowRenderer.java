/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.model.CowModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.init.WitherStormModRenderers;
import nonamecrackers2.witherstormmod.common.entity.SickenedCow;

public class SickenedCowRenderer
extends MobRenderer<SickenedCow, CowModel<SickenedCow>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_cow.png");
    private static final ResourceLocation EMISSIVE = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_cow_emissive.png");

    public SickenedCowRenderer(EntityRendererProvider.Context context) {
        super(context, new CowModel(context.m_174023_(WitherStormModRenderers.SICKENED_COW)), 0.7f);
        this.m_115326_(new SickenedCowRenderer.1(this, this));
    }

    public ResourceLocation getTextureLocation(SickenedCow cow) {
        return TEXTURE;
    }
}
