/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.model.BeeModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import nonamecrackers2.witherstormmod.client.renderer.entity.SickenedBeeRenderer;
import nonamecrackers2.witherstormmod.common.entity.SickenedBee;

class SickenedBeeRenderer$1
extends EyesLayer<SickenedBee, BeeModel<SickenedBee>> {
    SickenedBeeRenderer$1(RenderLayerParent p_116981_) {
        super(p_116981_);
    }

    public RenderType m_5708_() {
        return RenderType.m_110488_(SickenedBeeRenderer.EMISSIVE);
    }
}
