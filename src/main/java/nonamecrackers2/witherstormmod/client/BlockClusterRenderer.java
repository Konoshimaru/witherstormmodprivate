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
      return true;
   }

   @Override
   public void render(BlockClusterEntity entity, float yaw, float partialTicks, PoseStack stack, MultiBufferSource buffer, int packedLight) {
      float time = entity.tickCount + partialTicks;
      int seed = entity.getId();
      stack.pushPose();
      stack.mulPose(Axis.XP.rotationDegrees(time * (1.0F + seed % 5 * 0.6F)));
      stack.mulPose(Axis.YP.rotationDegrees(time * (1.5F + seed % 7 * 0.4F)));
      stack.mulPose(Axis.ZP.rotationDegrees(time * (0.8F + seed % 3 * 0.5F)));
      for (Map.Entry<BlockPos, BlockState> entry : entity.getBlocks().entrySet()) {
         BlockPos pos = entry.getKey();
         stack.pushPose();
         stack.translate(pos.getX() - 0.5, pos.getY() - 0.5, pos.getZ() - 0.5);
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
