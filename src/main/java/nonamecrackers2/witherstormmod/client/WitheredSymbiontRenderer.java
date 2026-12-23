package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.layer.WitheredSymbiontEyesLayer;
import nonamecrackers2.witherstormmod.client.layer.WitheredSymbiontTearLayer;
import nonamecrackers2.witherstormmod.client.model.WitheredSymbiontModel;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;

public final class WitheredSymbiontRenderer
      extends MobRenderer<WitheredSymbiontEntity, WitheredSymbiontModel> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/withered_symbiont/withered_symbiont.png");
   private static final ResourceLocation EGG_TEXTURE = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/misc/crackers.png");

   public WitheredSymbiontRenderer(EntityRendererProvider.Context context) {
      super(context, new WitheredSymbiontModel(context.bakeLayer(ClientEvents.WITHERED_SYMBIONT)), 0.8F);
      this.addLayer(new WitheredSymbiontEyesLayer(this));
      this.addLayer(new WitheredSymbiontTearLayer(this));
   }

   @Override
   public ResourceLocation getTextureLocation(WitheredSymbiontEntity entity) {
      if (entity.hasCustomName() && "nonamecrackers2".equals(entity.getCustomName().getString())) {
         return EGG_TEXTURE;
      }
      return TEXTURE;
   }

   @Override
   protected void scale(WitheredSymbiontEntity entity, PoseStack poseStack, float partialTick) {
      poseStack.scale(1.8F, 1.8F, 1.8F);
   }
}
