/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.model.ChickenModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import nonamecrackers2.witherstormmod.client.renderer.entity.SickenedChickenRenderer;
import nonamecrackers2.witherstormmod.common.entity.SickenedChicken;

class SickenedChickenRenderer$1
extends EyesLayer<SickenedChicken, ChickenModel<SickenedChicken>> {
    SickenedChickenRenderer$1(RenderLayerParent p_116981_) {
        super(p_116981_);
    }

    public RenderType m_5708_() {
        return RenderType.m_110488_(SickenedChickenRenderer.EMISSIVE);
    }
}
