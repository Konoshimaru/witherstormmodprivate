package nonamecrackers2.witherstormmod.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.model.WitheredSymbiontModel;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;

public final class WitheredSymbiontTearLayer
      extends RenderLayer<WitheredSymbiontEntity, WitheredSymbiontModel> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/withered_symbiont/withered_symbiont_tear.png");

   public WitheredSymbiontTearLayer(
         RenderLayerParent<WitheredSymbiontEntity, WitheredSymbiontModel> parent) {
      super(parent);
   }

   @Override
   public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
         WitheredSymbiontEntity entity, float limbSwing, float limbSwingAmount,
         float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
      float alpha = entity.getTearAlpha(partialTick);
      if (alpha <= 0.001F || entity.isInvisible()) {
         return;
      }
      this.getParentModel().renderToBuffer(poseStack,
         buffer.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE)),
         15728880, OverlayTexture.NO_OVERLAY, net.minecraft.util.FastColor.ARGB32.color((int) (alpha * 255.0F), 255, 255, 255));
   }
}
