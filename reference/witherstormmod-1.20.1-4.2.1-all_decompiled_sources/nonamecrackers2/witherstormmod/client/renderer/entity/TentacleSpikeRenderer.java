/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.init.WitherStormModRenderers;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.TentacleSpikeModel;
import nonamecrackers2.witherstormmod.common.entity.TentacleSpike;
import org.joml.Quaternionf;

public class TentacleSpikeRenderer
extends EntityRenderer<TentacleSpike> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("witherstormmod", "textures/entity/tentacle_spike/tentacle_spike.png");
    private static final ResourceLocation EMISSIVE = new ResourceLocation("witherstormmod", "textures/entity/tentacle_spike/tentacle_spike_emissive.png");
    private final TentacleSpikeModel<TentacleSpike> model;

    public TentacleSpikeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new TentacleSpikeModel(context.m_174023_(WitherStormModRenderers.TENTACLE_SPIKE));
    }

    public void render(TentacleSpike fang, float p_114486_, float partialTicks, PoseStack stack, MultiBufferSource buffers, int packedLight) {
        float animProg = fang.getAnimationProgress(partialTicks);
        if (animProg != 0f) {
            float vertScale = 1f;
            float horzScale = 1f;
            if (animProg > 0.9f) {
                horzScale = horzScale * ((1f - animProg) / 0.1f);
            }
            if (animProg > 0.9f) {
                vertScale = vertScale * ((1f - animProg) / 0.1f);
            } else {
                if (animProg < 0.08f) {
                    vertScale = vertScale * (animProg / 0.08f);
                }
            }
            stack.m_85836_();
            stack.m_252781_((Quaternionf)Axis.f_252436_.m_252977_(90f - fang.m_146908_()));
            stack.m_85841_(-horzScale, -vertScale, horzScale);
            this.model.setupAnim(fang, animProg, 0f, 0f, fang.m_146908_(), fang.m_146909_());
            VertexConsumer consumer = buffers.m_6299_(this.model.m_103119_(this.getTextureLocation(fang)));
            this.model.m_7695_(stack, consumer, packedLight, OverlayTexture.f_118083_, 1f, 1f, 1f, 1f);
            VertexConsumer emissive = buffers.m_6299_(RenderType.m_110488_(EMISSIVE));
            this.model.m_7695_(stack, emissive, packedLight, OverlayTexture.f_118083_, 1f, 1f, 1f, 1f);
            stack.m_85849_();
            super.m_7392_(fang, p_114486_, partialTicks, stack, buffers, packedLight);
        }
    }

    public ResourceLocation getTextureLocation(TentacleSpike fang) {
        return TEXTURE;
    }
}
