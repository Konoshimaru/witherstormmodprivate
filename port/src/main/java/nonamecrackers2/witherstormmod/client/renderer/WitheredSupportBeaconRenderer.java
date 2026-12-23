package nonamecrackers2.witherstormmod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredSupportBeaconBlockEntity;

public class WitheredSupportBeaconRenderer implements BlockEntityRenderer<WitheredSupportBeaconBlockEntity> {
    private static final ResourceLocation BEAM_TEXTURE = new ResourceLocation("textures/entity/beacon_beam.png");
    private static final float[][] COLORS = {
        {0.30F, 0.78F, 0.92F},
        {0.62F, 0.64F, 0.67F},
        {0.34F, 0.82F, 0.38F},
        {0.90F, 0.24F, 0.25F}
    };

    public WitheredSupportBeaconRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(WitheredSupportBeaconBlockEntity beacon, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (!beacon.isActive() || beacon.getLevel() == null || beacon.getColor() < 0 || beacon.getColor() >= COLORS.length)
            return;

        int height = Math.max(1, beacon.getLevel().getMaxBuildHeight() - beacon.getBlockPos().getY());
        BeaconRenderer.renderBeaconBeam(poseStack, buffers, BEAM_TEXTURE, partialTick,
            1.0F, beacon.getLevel().getGameTime(), 0, height, COLORS[beacon.getColor()], 0.12F, 0.18F);
    }
}
