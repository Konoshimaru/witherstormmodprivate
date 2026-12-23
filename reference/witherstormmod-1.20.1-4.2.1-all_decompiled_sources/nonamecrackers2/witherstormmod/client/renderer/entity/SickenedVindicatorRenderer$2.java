/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import nonamecrackers2.witherstormmod.client.renderer.entity.SickenedVindicatorRenderer;
import nonamecrackers2.witherstormmod.common.entity.SickenedVindicator;
import org.jetbrains.annotations.NotNull;

class SickenedVindicatorRenderer$2
extends EyesLayer<SickenedVindicator, IllagerModel<SickenedVindicator>> {
    SickenedVindicatorRenderer$2(RenderLayerParent p_116981_) {
        super(p_116981_);
    }

    @NotNull
    public @NotNull RenderType m_5708_() {
        return RenderType.m_110488_(SickenedVindicatorRenderer.EMISSIVE);
    }
}
