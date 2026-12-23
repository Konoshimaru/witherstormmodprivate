/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.model.SnowGolemModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.init.WitherStormModRenderers;
import nonamecrackers2.witherstormmod.client.renderer.entity.layer.SickenedSnowGolemHeadLayer;
import nonamecrackers2.witherstormmod.common.entity.SickenedSnowGolem;

public class SickenedSnowGolemRenderer
extends MobRenderer<SickenedSnowGolem, SnowGolemModel<SickenedSnowGolem>> {
    private static final ResourceLocation SNOW_GOLEM_LOCATION = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_snow_golem.png");
    private static final ResourceLocation SNOW_GOLEM_EMISSIVE_LOCATION = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_snow_golem_emissive.png");

    public SickenedSnowGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new SnowGolemModel(context.m_174023_(WitherStormModRenderers.SICKENED_SNOW_GOLEM)), 0.5f);
        this.m_115326_(new SickenedSnowGolemHeadLayer(this, context.m_234597_(), context.m_174025_()));
        this.m_115326_(new SickenedSnowGolemRenderer.1(this, this));
    }

    public ResourceLocation getTextureLocation(SickenedSnowGolem entity) {
        return SNOW_GOLEM_LOCATION;
    }
}
