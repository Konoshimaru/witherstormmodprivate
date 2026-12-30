package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.TentacleModel;
import nonamecrackers2.witherstormmod.common.entity.TentacleEntity;

public class CommandTentacleRenderer extends EntityRenderer<TentacleEntity> {
   private static final ResourceLocation TEXTURE =
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/tentacle/tentacle.png");
   private final TentacleModel model;

   public CommandTentacleRenderer(EntityRendererProvider.Context context) {
      super(context);
      MeshDefinition mesh = new MeshDefinition();
      TentacleModel.populateDefinition(mesh.getRoot(), new int[] {24, 32, 32, 32, 34, 34}, PartPose.ZERO);
      this.model = new TentacleModel(LayerDefinition.create(mesh, 128, 128).bakeRoot(), 2.0F);
   }

   @Override
   public void render(TentacleEntity entity, float yaw, float pt, PoseStack stack, MultiBufferSource buffer, int light) {
      stack.pushPose();
      stack.scale(-1.0F, -1.0F, 1.0F);
      stack.scale(2.0F, 2.0F, 2.0F);
      // AnimationOffset is the original server-selected [0, 34] * 10000 phase,
      // scaled to the units consumed by this model's animation equation.
      model.animationOffset = entity.getAnimationOffset() / 100.0F;
      model.animationSpeed = entity.isAwakening() ? 6.0F : entity.isDormant() ? 0.3F : 1.0F;
      model.reach = entity.isAwakening() ? 4.0F : 1.0F;
      model.yRotationalOffset = (entity.getBaseYaw() - 90.0F) * Mth.DEG_TO_RAD;
      model.xRotationalOffset = entity.getBaseXRot() * Mth.DEG_TO_RAD;
      model.xAngularOffset = -(entity.getBaseXCurl() + entity.getCurl()) * 3.0F;
      model.yAngularOffset = entity.getBaseYCurl();
      model.setupAnimations(entity.tickCount + pt, pt);
      model.tentacle.render(stack, buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light,
         LivingEntityRenderer.getOverlayCoords(entity, 0.0F));
      stack.popPose();
      super.render(entity, yaw, pt, stack, buffer, light);
   }

   @Override
   public ResourceLocation getTextureLocation(TentacleEntity entity) {
      return TEXTURE;
   }
}
