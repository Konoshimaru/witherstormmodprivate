/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.model.GoatModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.init.WitherStormModRenderers;
import nonamecrackers2.witherstormmod.common.entity.SickenedGoat;

public class SickenedGoatRenderer
extends MobRenderer<SickenedGoat, GoatModel<SickenedGoat>> {
    private static final ResourceLocation GOAT_LOCATION = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_snow_golem.png");
    private static final ResourceLocation GOAT_EMISSIVE_LOCATION = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_snow_golem_emissive.png");

    public SickenedGoatRenderer(EntityRendererProvider.Context context) {
        super(context, new GoatModel(context.m_174023_(WitherStormModRenderers.SICKENED_GOAT)), 0.5f);
        this.m_115326_(new SickenedGoatRenderer.1(this, this));
    }

    public ResourceLocation getTextureLocation(SickenedGoat entity) {
        return GOAT_LOCATION;
    }
}
