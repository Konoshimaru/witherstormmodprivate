package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;

public class CommandBlockRenderer extends EntityRenderer<CommandBlockEntity> {
   private final BlockRenderDispatcher blocks;

   public CommandBlockRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.blocks = context.getBlockRenderDispatcher();
   }

   @Override
   public void render(CommandBlockEntity entity, float yaw, float pt, PoseStack stack, MultiBufferSource buffer, int light) {
      stack.pushPose();
      stack.translate(-0.5, 0.0, -0.5);
      blocks.renderSingleBlock(Blocks.COMMAND_BLOCK.defaultBlockState(), stack, buffer, light, OverlayTexture.NO_OVERLAY);
      stack.popPose();
      super.render(entity, yaw, pt, stack, buffer, light);
   }

   @Override
   public ResourceLocation getTextureLocation(CommandBlockEntity entity) {
      return TextureAtlas.LOCATION_BLOCKS;
   }
}
