package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredPhlegmBlockEntity;

/** Renders the stored gravestone items using the original seeded, randomized pile. */
public final class WitheredPhlegmRenderer implements BlockEntityRenderer<WitheredPhlegmBlockEntity> {
   private final ItemRenderer itemRenderer;

   public WitheredPhlegmRenderer(BlockEntityRendererProvider.Context context) {
      this.itemRenderer = context.getItemRenderer();
   }

   @Override
   public void render(WitheredPhlegmBlockEntity entity, float partialTick, PoseStack poseStack,
         MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
      Level level = entity.getLevel();
      if (level == null) {
         return;
      }

      poseStack.pushPose();
      poseStack.translate(0.5D, 0.5D, 0.5D);

      long seed = entity.getBlockPos().asLong();
      RandomSource random = RandomSource.create(seed);
      int totalItems = 0;
      for (int slot = 0; slot < entity.getContainerSize(); slot++) {
         if (!entity.getItem(slot).isEmpty()) {
            totalItems++;
         }
      }

      float ratio = (float) totalItems / (float) entity.getContainerSize();
      for (int slot = 0; slot < entity.getContainerSize(); slot++) {
         ItemStack item = entity.getItem(slot);
         if (item.isEmpty()) {
            continue;
         }

         poseStack.pushPose();
         float scale = 0.5F + (1.0F - ratio) / 2.0F;
         poseStack.scale(scale, scale, scale);
         poseStack.translate(
            random.nextDouble() - 0.5D,
            random.nextDouble() - 0.5D,
            random.nextDouble() - 0.5D
         );
         // Preserve the reference's random draw and transform order: X first, then Y.
         poseStack.mulPose(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F));
         poseStack.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
         this.itemRenderer.renderStatic(item, ItemDisplayContext.FIXED, packedLight, packedOverlay,
            poseStack, bufferSource, level, (int) seed);
         poseStack.popPose();
      }

      poseStack.popPose();
   }

   @Override
   public int getViewDistance() {
      return 32;
   }
}
