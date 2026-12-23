/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import nonamecrackers2.witherstormmod.client.init.WitherStormModRenderers;
import nonamecrackers2.witherstormmod.common.entity.SickenedSkeleton;

public class SickenedSkeletonRenderer
extends SkeletonRenderer {
    private static final ResourceLocation SICKENED_SKELETON_LOCATION = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_skeleton.png");
    private static final ResourceLocation SICKENED_SKELETON_EMISSIVE_LOCATION = new ResourceLocation("witherstormmod", "textures/entity/sickened/sickened_skeleton_emissive.png");

    public SickenedSkeletonRenderer(EntityRendererProvider.Context context) {
        super(context, WitherStormModRenderers.SICKENED_SKELETON, WitherStormModRenderers.SICKENED_SKELETON_INNER_ARMOR, WitherStormModRenderers.SICKENED_SKELETON_OUTER_ARMOR);
        this.m_115326_(new SickenedSkeletonRenderer.1(this, this));
    }

    public ResourceLocation m_5478_(AbstractSkeleton entity) {
        return SICKENED_SKELETON_LOCATION;
    }

    protected boolean m_5936_(AbstractSkeleton entity) {
        return (super.m_5936_(entity)) || (!(!((SickenedSkeleton)entity).isConverting()));
    }
}
