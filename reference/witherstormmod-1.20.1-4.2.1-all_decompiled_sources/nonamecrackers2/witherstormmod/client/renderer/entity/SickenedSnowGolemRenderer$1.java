/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.model.SnowGolemModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import nonamecrackers2.witherstormmod.client.renderer.entity.SickenedSnowGolemRenderer;
import nonamecrackers2.witherstormmod.common.entity.SickenedSnowGolem;

class SickenedSnowGolemRenderer$1
extends EyesLayer<SickenedSnowGolem, SnowGolemModel<SickenedSnowGolem>> {
    SickenedSnowGolemRenderer$1(RenderLayerParent p_116981_) {
        super(p_116981_);
    }

    public RenderType m_5708_() {
        return RenderType.m_110488_(SickenedSnowGolemRenderer.SNOW_GOLEM_EMISSIVE_LOCATION);
    }
}
