package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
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
      this.addLayer(new net.minecraft.client.renderer.entity.layers.ItemInHandLayer<>(this, context.getItemInHandRenderer()));
      this.addLayer(new net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer<>(this,
         new net.minecraft.client.model.HumanoidModel<WitheredSymbiontEntity>(context.bakeLayer(ClientEvents.SYMBIONT_INNER_ARMOR)),
         new net.minecraft.client.model.HumanoidModel<WitheredSymbiontEntity>(context.bakeLayer(ClientEvents.SYMBIONT_OUTER_ARMOR)),
         context.getModelManager()));
   }

   @Override
   public ResourceLocation getTextureLocation(WitheredSymbiontEntity entity) {
      if (entity.hasCustomName() && "nonamecrackers2".equals(entity.getCustomName().getString())) {
         return EGG_TEXTURE;
      }
      return TEXTURE;
   }

   /** The lurching side-to-side roll while walking. */
   @Override
   protected void setupRotations(WitheredSymbiontEntity entity, PoseStack poseStack, float bob,
         float bodyYaw, float partialTick, float scale) {
      super.setupRotations(entity, poseStack, bob, bodyYaw, partialTick, scale);
      if (entity.walkAnimation.speed() >= 0.01F) {
         float position = entity.walkAnimation.position(partialTick) + 6.0F;
         float roll = (Math.abs(position % 13.0F - 6.5F) - 3.25F) / 3.25F;
         poseStack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(6.5F * roll));
      }
   }

   @Override
   protected void scale(WitheredSymbiontEntity entity, PoseStack poseStack, float partialTick) {
      poseStack.scale(1.8F, 1.8F, 1.8F);
   }
}
