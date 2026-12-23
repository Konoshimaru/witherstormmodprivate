/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import nonamecrackers2.witherstormmod.common.entity.SickenedVindicator;
import org.jetbrains.annotations.NotNull;

class SickenedVindicatorRenderer$1
extends ItemInHandLayer<SickenedVindicator, IllagerModel<SickenedVindicator>> {
    SickenedVindicatorRenderer$1(RenderLayerParent p_234846_, ItemInHandRenderer p_234847_) {
        super(p_234846_, p_234847_);
    }

    public void render(@NotNull PoseStack stack, @NotNull MultiBufferSource source, int i, @NotNull SickenedVindicator sickenedVindicator, float f1, float f2, float f3, float f4, float f5, float f6) {
        if (sickenedVindicator.m_5912_()) {
            super.m_6494_(stack, source, i, sickenedVindicator, f1, f2, f3, f4, f5, f6);
        }
    }
}
