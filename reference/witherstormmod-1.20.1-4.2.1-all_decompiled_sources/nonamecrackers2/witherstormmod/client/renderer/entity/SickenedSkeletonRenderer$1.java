/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import nonamecrackers2.witherstormmod.client.renderer.entity.SickenedSkeletonRenderer;

class SickenedSkeletonRenderer$1
extends EyesLayer<AbstractSkeleton, SkeletonModel<AbstractSkeleton>> {
    SickenedSkeletonRenderer$1(RenderLayerParent p_116981_) {
        super(p_116981_);
    }

    public RenderType m_5708_() {
        return RenderType.m_110488_(SickenedSkeletonRenderer.SICKENED_SKELETON_EMISSIVE_LOCATION);
    }
}
