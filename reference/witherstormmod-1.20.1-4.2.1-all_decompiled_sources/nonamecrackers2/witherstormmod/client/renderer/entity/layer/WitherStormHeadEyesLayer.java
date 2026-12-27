/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import nonamecrackers2.witherstormmod.client.renderer.entity.WitherStormHeadRenderer;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.WitherStormHeadModel;
import nonamecrackers2.witherstormmod.common.entity.WitherStormHeadEntity;

public class WitherStormHeadEyesLayer
extends EyesLayer<WitherStormHeadEntity, WitherStormHeadModel> {
    private static final RenderType EYES = RenderType.m_110488_(WitherStormHeadRenderer.EMISSIVE);
    private static final RenderType EYES_HURT = RenderType.m_110488_(WitherStormHeadRenderer.EMISSIVE_HURT);
    private static final RenderType ENTITY_CUTOUT = RenderType.m_110452_(WitherStormHeadRenderer.EMISSIVE);

    public WitherStormHeadEyesLayer(RenderLayerParent<WitherStormHeadEntity, WitherStormHeadModel> renderer) {
        super(renderer);
    }

    public void render(PoseStack stack, MultiBufferSource buffer, int packedLight, WitherStormHeadEntity entity, float p_225628_5_, float p_225628_6_, float p_225628_7_, float p_225628_8_, float p_225628_9_, float p_225628_10_) {
        VertexConsumer builder = null;
        if (entity.isPlayingDead()) {
            builder = buffer.m_6299_(ENTITY_CUTOUT);
        } else {
            if (entity.isHurt()) {
                builder = buffer.m_6299_(EYES_HURT);
            } else {
                builder = buffer.m_6299_(EYES);
            }
        }
        ((WitherStormHeadModel)this.m_117386_()).m_7695_(stack, builder, 15728640, OverlayTexture.f_118083_, 1f, 1f, 1f, 1f);
    }

    public RenderType m_5708_() {
        return EYES;
    }
}
