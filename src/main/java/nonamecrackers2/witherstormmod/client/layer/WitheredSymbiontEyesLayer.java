package nonamecrackers2.witherstormmod.client.layer;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.model.WitheredSymbiontModel;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;

public final class WitheredSymbiontEyesLayer
      extends EyesLayer<WitheredSymbiontEntity, WitheredSymbiontModel> {
   private static final RenderType EYES = RenderType.eyes(
      ResourceLocation.fromNamespaceAndPath("witherstormmod",
         "textures/entity/withered_symbiont/withered_symbiont_emissive.png"));

   public WitheredSymbiontEyesLayer(
         RenderLayerParent<WitheredSymbiontEntity, WitheredSymbiontModel> parent) {
      super(parent);
   }

   @Override
   public RenderType renderType() {
      return EYES;
   }
}
