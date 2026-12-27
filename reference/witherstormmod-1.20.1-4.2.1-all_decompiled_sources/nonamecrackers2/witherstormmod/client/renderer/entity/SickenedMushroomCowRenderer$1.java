/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.model.CowModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import nonamecrackers2.witherstormmod.client.renderer.entity.SickenedMushroomCowRenderer;
import nonamecrackers2.witherstormmod.common.entity.SickenedMushroomCow;

class SickenedMushroomCowRenderer$1
extends EyesLayer<SickenedMushroomCow, CowModel<SickenedMushroomCow>> {
    SickenedMushroomCowRenderer$1(RenderLayerParent p_116981_) {
        super(p_116981_);
    }

    public RenderType m_5708_() {
        return RenderType.m_110488_(SickenedMushroomCowRenderer.EMISSIVE);
    }
}
