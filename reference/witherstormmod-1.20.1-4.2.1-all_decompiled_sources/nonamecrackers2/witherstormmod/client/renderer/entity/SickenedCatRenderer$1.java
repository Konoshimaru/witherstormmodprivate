/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.model.CatModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.world.entity.animal.Cat;
import nonamecrackers2.witherstormmod.client.renderer.entity.SickenedCatRenderer;

class SickenedCatRenderer$1
extends EyesLayer<Cat, CatModel<Cat>> {
    SickenedCatRenderer$1(RenderLayerParent p_116981_) {
        super(p_116981_);
    }

    public RenderType m_5708_() {
        return RenderType.m_110488_(SickenedCatRenderer.EMISSIVE);
    }
}
