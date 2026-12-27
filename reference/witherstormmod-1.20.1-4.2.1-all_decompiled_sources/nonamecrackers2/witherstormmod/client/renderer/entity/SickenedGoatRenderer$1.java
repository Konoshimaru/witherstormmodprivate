/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.model.GoatModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import nonamecrackers2.witherstormmod.client.renderer.entity.SickenedGoatRenderer;
import nonamecrackers2.witherstormmod.common.entity.SickenedGoat;

class SickenedGoatRenderer$1
extends EyesLayer<SickenedGoat, GoatModel<SickenedGoat>> {
    SickenedGoatRenderer$1(RenderLayerParent p_116981_) {
        super(p_116981_);
    }

    public RenderType m_5708_() {
        return RenderType.m_110488_(SickenedGoatRenderer.GOAT_EMISSIVE_LOCATION);
    }
}
