/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.init.WitherStormModRenderers;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.TentacleModel;
import nonamecrackers2.witherstormmod.common.entity.TentacleEntity;

public class TentacleRenderer
extends EntityRenderer<TentacleEntity> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("witherstormmod", "textures/entity/tentacle/tentacle.png");
    private final TentacleModel model;

    public TentacleRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new TentacleModel(context.m_174023_(WitherStormModRenderers.TENTACLE));
        this.f_114477_ = 0.5f;
    }

    public void render(TentacleEntity entity, float p_225623_2_, float partialTicks, PoseStack stack, MultiBufferSource buffer, int packedLight) {
        super.m_7392_(entity, p_225623_2_, partialTicks, stack, buffer, packedLight);
        stack.m_85836_();
        stack.m_85841_(-1f, -1f, 1f);
        stack.m_85841_(2f, 2f, 2f);
        VertexConsumer builder = buffer.m_6299_(this.model.m_103119_(this.getTextureLocation(entity)));
        this.model.setupAnim(entity, partialTicks, 0f, 0f, entity.m_146908_(), entity.m_146909_());
        int i = LivingEntityRenderer.m_115338_(entity, 0f);
        this.model.m_7695_(stack, builder, packedLight, i, 1f, 1f, 1f, 1f);
        stack.m_85849_();
    }

    public ResourceLocation getTextureLocation(TentacleEntity entity) {
        return TEXTURE;
    }
}
