/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.model.WolfModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.world.entity.animal.Wolf;
import nonamecrackers2.witherstormmod.client.renderer.entity.SickenedWolfRenderer;

class SickenedWolfRenderer$1
extends EyesLayer<Wolf, WolfModel<Wolf>> {
    SickenedWolfRenderer$1(RenderLayerParent p_116981_) {
        super(p_116981_);
    }

    public RenderType m_5708_() {
        return RenderType.m_110488_(SickenedWolfRenderer.EMISSIVE);
    }
}
