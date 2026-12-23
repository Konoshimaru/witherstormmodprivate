package nonamecrackers2.witherstormmod.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.SnowGolemModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import nonamecrackers2.witherstormmod.common.entity.SickenedSnowGolem;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;

/** Renders the original tainted carved-pumpkin head prop on Sickened Snow Golems. */
public final class SickenedSnowGolemHeadLayer
      extends RenderLayer<SickenedSnowGolem, SnowGolemModel<SickenedSnowGolem>> {
   private final BlockRenderDispatcher blockRenderer;
   private final BlockState pumpkin = WitherStormModBlocks.TAINTED_CARVED_PUMPKIN.get().defaultBlockState();

   public SickenedSnowGolemHeadLayer(RenderLayerParent<SickenedSnowGolem, SnowGolemModel<SickenedSnowGolem>> parent,
         BlockRenderDispatcher blockRenderer) {
      super(parent);
      this.blockRenderer = blockRenderer;
   }

   @Override
   public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
         SickenedSnowGolem entity, float limbSwing, float limbSwingAmount, float partialTick,
         float ageInTicks, float netHeadYaw, float headPitch) {
      if (!entity.hasPumpkin() || entity.isInvisible()) {
         return;
      }

      poseStack.pushPose();
      if (entity.isBaby()) {
         poseStack.translate(0.0D, 1.5D, 0.0D);
         poseStack.scale(0.5F, 0.5F, 0.5F);
      }
      this.getParentModel().root().getChild("head").translateAndRotate(poseStack);
      poseStack.translate(0.0D, -0.34375D, 0.0D);
      poseStack.scale(0.625F, -0.625F, -0.625F);
      poseStack.translate(-0.5D, -0.5D, -0.5D);
      this.blockRenderer.renderSingleBlock(this.pumpkin, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
      poseStack.popPose();
   }
}
