/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.model.CowModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.init.WitherStormModRenderers;
import nonamecrackers2.witherstormmod.client.renderer.entity.layer.SickenedMushroomCowMushroomLayer;
import nonamecrackers2.witherstormmod.common.entity.SickenedMushroomCow;

public class SickenedMushroomCowRenderer
extends MobRenderer<SickenedMushroomCow, CowModel<SickenedMushroomCow>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_mushroom_cow.png");
    private static final ResourceLocation EMISSIVE = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_mushroom_cow_emissive.png");

    public SickenedMushroomCowRenderer(EntityRendererProvider.Context context) {
        super(context, new CowModel(context.m_174023_(WitherStormModRenderers.SICKENED_MUSHROOM_COW)), 0.7f);
        this.m_115326_(new SickenedMushroomCowRenderer.1(this, this));
        this.m_115326_(new SickenedMushroomCowMushroomLayer(this, context.m_234597_()));
    }

    public ResourceLocation getTextureLocation(SickenedMushroomCow cow) {
        return TEXTURE;
    }
}
