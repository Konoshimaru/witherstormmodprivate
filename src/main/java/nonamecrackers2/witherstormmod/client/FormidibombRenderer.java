package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.TntMinecartRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import nonamecrackers2.witherstormmod.common.entity.FormidibombEntity;
import org.joml.Matrix4f;

/** The bomb block, bursting with light near the end of its fuse and swelling in the last second. */
public class FormidibombRenderer extends EntityRenderer<FormidibombEntity> {
   private final BlockRenderDispatcher blocks;

   public FormidibombRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.blocks = context.getBlockRenderDispatcher();
      this.shadowRadius = 0.5F;
   }

   @Override
   public void render(FormidibombEntity entity, float yaw, float pt, PoseStack stack, MultiBufferSource buffer, int light) {
      float fuse = entity.getFuse() - pt;
      stack.pushPose();
      stack.translate(0.0, 0.5, 0.0);
      if (fuse + 1.0F < 20.0F) {
         float f = Mth.clamp(1.0F - (fuse + 1.0F) / 20.0F, 0.0F, 1.0F);
         float scale = 1.0F + f * f * f * f * 20.0F;
         stack.scale(scale, scale, scale);
      }
      if (fuse < 240.0F) {
         float ticks = (240.0F - fuse) / 150.0F;
         RandomSource random = RandomSource.create(289L);
         VertexConsumer consumer = buffer.getBuffer(RenderType.lightning());
         stack.pushPose();
         for (int i = 0; i < (ticks + ticks * ticks) / 2.0F * 10.0F; i++) {
            stack.mulPose(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F));
            stack.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
            stack.mulPose(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F + ticks * 90.0F));
            float length = random.nextFloat() * 0.2F + ticks * Math.max(1.0F, (40.0F - fuse) / 6.0F);
            float width = random.nextFloat() * 0.025F + ticks;
            Matrix4f m = stack.last().pose();
            float side = (float) (Math.sqrt(3.0) / 2.0) * width;
            float[][] ends = {{-side, length, -0.5F * width}, {side, length, -0.5F * width}, {0.0F, length, width}};
            for (int e = 0; e < 3; e++) {
               float[] a = ends[e];
               float[] b = ends[(e + 1) % 3];
               consumer.addVertex(m, 0, 0, 0).setColor(255, 255, 255, 255);
               consumer.addVertex(m, 0, 0, 0).setColor(255, 255, 255, 255);
               consumer.addVertex(m, a[0], a[1], a[2]).setColor(255, 0, 255, 0);
               consumer.addVertex(m, b[0], b[1], b[2]).setColor(255, 0, 255, 0);
            }
         }
         stack.popPose();
      }
      stack.mulPose(Axis.YP.rotationDegrees(-90.0F));
      stack.translate(-0.5, -0.5, 0.5);
      stack.mulPose(Axis.YP.rotationDegrees(90.0F));
      TntMinecartRenderer.renderWhiteSolidBlock(blocks, entity.getBlockState(), stack, buffer, light, (int) fuse / 5 % 2 == 0);
      stack.popPose();
      super.render(entity, yaw, pt, stack, buffer, light);
   }

   @Override
   public ResourceLocation getTextureLocation(FormidibombEntity entity) {
      return TextureAtlas.LOCATION_BLOCKS;
   }
}
