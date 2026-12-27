/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.init.WitherStormModRenderers;
import nonamecrackers2.witherstormmod.common.entity.SickenedPillager;

public class SickenedPillagerRenderer
extends IllagerRenderer<SickenedPillager> {
    public static final ResourceLocation TEXTURE = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_pillager.png");
    public static final ResourceLocation EMISSIVE = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_pillager_emissive.png");

    public SickenedPillagerRenderer(EntityRendererProvider.Context context) {
        super(context, new IllagerModel(context.m_174023_(WitherStormModRenderers.SICKENED_PILLAGER)), 0.5f);
        this.m_115326_(new ItemInHandLayer(this, context.m_234598_()));
        this.m_115326_(new SickenedPillagerRenderer.1(this, this));
    }

    public ResourceLocation getTextureLocation(SickenedPillager pillager) {
        return TEXTURE;
    }
}
