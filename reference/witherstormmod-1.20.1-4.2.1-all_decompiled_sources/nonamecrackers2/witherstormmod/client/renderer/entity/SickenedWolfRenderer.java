/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Wolf;
import nonamecrackers2.witherstormmod.common.entity.WitherSickened;

public class SickenedWolfRenderer
extends WolfRenderer {
    public static final ResourceLocation TEXTURE = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_wolf.png");
    public static final ResourceLocation EMISSIVE = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_wolf_emissive.png");

    public SickenedWolfRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.m_115326_(new SickenedWolfRenderer.1(this, this));
    }

    public ResourceLocation m_5478_(Wolf wolf) {
        return TEXTURE;
    }

    protected boolean isShaking(Wolf entity) {
        return (super.m_5936_(entity)) || (!(!((WitherSickened)entity).isConverting()));
    }
}
