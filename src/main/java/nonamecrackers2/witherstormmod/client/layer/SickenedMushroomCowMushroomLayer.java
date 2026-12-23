package nonamecrackers2.witherstormmod.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.state.BlockState;
import nonamecrackers2.witherstormmod.common.entity.SickenedMushroomCow;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;

/** Renders the original three tainted mushrooms on the Sickened Mushroom Cow model. */
public final class SickenedMushroomCowMushroomLayer
      extends RenderLayer<SickenedMushroomCow, CowModel<SickenedMushroomCow>> {
   private final BlockRenderDispatcher blockRenderer;
   private final BlockState mushroom = WitherStormModBlocks.TAINTED_MUSHROOM.get().defaultBlockState();

   public SickenedMushroomCowMushroomLayer(
         RenderLayerParent<SickenedMushroomCow, CowModel<SickenedMushroomCow>> parent,
         BlockRenderDispatcher blockRenderer) {
      super(parent);
      this.blockRenderer = blockRenderer;
   }

   @Override
   public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
         SickenedMushroomCow entity, float limbSwing, float limbSwingAmount, float partialTick,
         float ageInTicks, float netHeadYaw, float headPitch) {
      if (entity.isInvisible()) {
         return;
      }

      CowModel<SickenedMushroomCow> model = this.getParentModel();
      this.renderOnPart(poseStack, buffer, packedLight, model.root().getChild("body"), 0.18D, -0.32D, 0.38D, 0.5F);
      this.renderOnPart(poseStack, buffer, packedLight, model.root().getChild("body"), 0.18D, -0.32D, -0.38D, 0.5F);
      this.renderOnPart(poseStack, buffer, packedLight, model.root().getChild("head"), 0.0D, -0.58D, -0.18D, 0.45F);
   }

   private void renderOnPart(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
         net.minecraft.client.model.geom.ModelPart part, double x, double y, double z, float scale) {
      poseStack.pushPose();
      part.translateAndRotate(poseStack);
      poseStack.translate(x, y, z);
      poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
      poseStack.scale(scale, -scale, scale);
      this.blockRenderer.renderSingleBlock(this.mushroom, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
      poseStack.popPose();
   }
}
