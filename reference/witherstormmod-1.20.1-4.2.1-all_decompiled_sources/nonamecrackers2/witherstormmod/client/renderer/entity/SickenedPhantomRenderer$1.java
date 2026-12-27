/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.model.PhantomModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import nonamecrackers2.witherstormmod.client.renderer.entity.SickenedPhantomRenderer;
import nonamecrackers2.witherstormmod.common.entity.SickenedPhantom;

class SickenedPhantomRenderer$1
extends EyesLayer<SickenedPhantom, PhantomModel<SickenedPhantom>> {
    SickenedPhantomRenderer$1(RenderLayerParent p_116981_) {
        super(p_116981_);
    }

    public RenderType m_5708_() {
        return RenderType.m_110488_(SickenedPhantomRenderer.TEXTURE_EMISSIVE);
    }
}
