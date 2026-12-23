/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities;

public class WitherSicknessLayer<T extends LivingEntity, M extends EntityModel<T>>
extends RenderLayer<T, M> {
    private static final ResourceLocation WITHER_SICKNESS_LAYER_64 = new ResourceLocation("witherstormmod", "textures/entity/wither_sickness_layer/wither_sickness_layer.png");
    private final M model;

    public WitherSicknessLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
        this.model = (M)renderer.m_7200_();
    }

    public void render(PoseStack stack, MultiBufferSource buffer, int packedLight, T entity, float p_225628_5_, float p_225628_6_, float partialTicks, float p_225628_8_, float p_225628_9_, float p_225628_10_) {
        ResourceLocation location = WITHER_SICKNESS_LAYER_64;
        entity.getCapability(WitherStormModCapabilities.WITHER_SICKNESS_TRACKER).ifPresent(this::lambda$render$0 /* captured: entity, buffer, location, stack, partialTicks, packedLight */);
    }

    public M getModel() {
        return this.model;
    }
}
