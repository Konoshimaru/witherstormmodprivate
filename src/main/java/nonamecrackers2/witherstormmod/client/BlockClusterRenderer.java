package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;

public class BlockClusterRenderer extends EntityRenderer<BlockClusterEntity> {
   public BlockClusterRenderer(EntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public boolean shouldRender(BlockClusterEntity entity, net.minecraft.client.renderer.culling.Frustum frustum, double x, double y, double z) {
      // Beam clusters can be much larger than the normal ground clusters and rotate around
      // their centre. Keep the complete rotated payload inside the frustum test.
      return frustum.isVisible(entity.getBoundingBox().inflate(16.0));
   }

   @Override
   public void render(BlockClusterEntity entity, float yaw, float partialTicks, PoseStack stack, MultiBufferSource buffer, int packedLight) {
      float time = entity.tickCount + partialTicks;
      int seed = entity.getId();
      stack.pushPose();
      // The original renderer rotates the cluster around the centre of its sized bounds,
      // then offsets each stored block by half the entity height. Without this, larger
      // clusters pivot around their feet and their lower blocks remain visually embedded.
      float shakeX = entity.getShakeX(partialTicks);
      float shakeZ = entity.getShakeZ(partialTicks);
      stack.translate(0.0, 0.5, 0.0);
      if (entity.hasRotationDelta()) {
         stack.mulPose(Axis.YP.rotationDegrees(-entity.getSpinY(partialTicks) - shakeX * 50.0F));
         stack.mulPose(Axis.XP.rotationDegrees(entity.getSpinX(partialTicks) - shakeZ * 30.0F));
      } else {
         stack.mulPose(Axis.XP.rotationDegrees(time * (1.0F + seed % 5 * 0.6F)));
         stack.mulPose(Axis.YP.rotationDegrees(time * (1.5F + seed % 7 * 0.4F)));
         stack.mulPose(Axis.ZP.rotationDegrees(time * (0.8F + seed % 3 * 0.5F)));
      }
      // Beacon clusters shrink away as they reach the fade point.
      float fade = entity.getFadeAmount(partialTicks);
      stack.scale(fade, fade, fade);
      stack.translate(0.0, -0.5, 0.0);

      double xOffset = -0.5 + (Math.round(entity.getBoundingBox().getXsize()) % 2L == 0L ? -0.5 : 0.0);
      double yOffset = -0.5 + (Math.round(entity.getBoundingBox().getYsize()) % 2L == 0L ? -0.5 : 0.0);
      double zOffset = -0.5 + (Math.round(entity.getBoundingBox().getZsize()) % 2L == 0L ? -0.5 : 0.0);
      stack.translate(xOffset + shakeX, yOffset, zOffset);

      for (Map.Entry<BlockPos, BlockState> entry : entity.getBlocks().entrySet()) {
         BlockPos pos = entry.getKey();
         stack.pushPose();
         stack.translate(pos.getX(), pos.getY() + entity.getBbHeight() / 2.0, pos.getZ());
         Minecraft.getInstance().getBlockRenderer().renderSingleBlock(entry.getValue(), stack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
         stack.popPose();
      }
      stack.popPose();
   }

   @Override
   public ResourceLocation getTextureLocation(BlockClusterEntity entity) {
      return TextureAtlas.LOCATION_BLOCKS;
   }
}
