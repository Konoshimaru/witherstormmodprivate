/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.renderer.entity.CatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Cat;
import nonamecrackers2.witherstormmod.common.entity.WitherSickened;

public class SickenedCatRenderer
extends CatRenderer {
    public static final ResourceLocation TEXTURE = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_cat.png");
    public static final ResourceLocation EMISSIVE = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_cat_emissive.png");

    public SickenedCatRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.m_115326_(new SickenedCatRenderer.1(this, this));
    }

    public ResourceLocation m_5478_(Cat cat) {
        return TEXTURE;
    }

    protected boolean isShaking(Cat entity) {
        return (super.m_5936_(entity)) || (!(!((WitherSickened)entity).isConverting()));
    }
}
