package nonamecrackers2.witherstormmod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredPhlegmBlockEntity;

public final class WitheredPhlegmRenderer implements BlockEntityRenderer<WitheredPhlegmBlockEntity> {
    private final ItemRenderer itemRenderer;

    public WitheredPhlegmRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(WitheredPhlegmBlockEntity entity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (entity.getLevel() == null)
            return;

        int size = entity.getContainerSize();
        int occupied = 0;
        for (int slot = 0; slot < size; slot++) {
            if (!entity.getItem(slot).isEmpty())
                occupied++;
        }
        if (occupied == 0)
            return;

        float fillRatio = (float) occupied / (float) size;
        float scale = 0.5F + (1.0F - fillRatio) / 2.0F;
        long seed = entity.getBlockPos().asLong();
        RandomSource random = RandomSource.create(seed);

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.scale(scale, scale, scale);

        for (int slot = 0; slot < size; slot++) {
            ItemStack stack = entity.getItem(slot);
            if (stack.isEmpty())
                continue;

            poseStack.pushPose();
            poseStack.translate(random.nextDouble() - 0.5D,
                random.nextDouble() - 0.5D, random.nextDouble() - 0.5D);
            poseStack.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F));
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, packedOverlay,
                poseStack, buffers, entity.getLevel(), (int) seed);
            poseStack.popPose();
        }

        poseStack.popPose();
    }

    @Override
    public int getViewDistance() {
        return 32;
    }
}
