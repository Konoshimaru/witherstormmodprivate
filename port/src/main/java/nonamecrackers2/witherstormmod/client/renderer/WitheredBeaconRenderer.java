package nonamecrackers2.witherstormmod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredBeaconBlockEntity;

public class WitheredBeaconRenderer implements BlockEntityRenderer<WitheredBeaconBlockEntity> {
    private static final ResourceLocation BEAM_TEXTURE = new ResourceLocation("textures/entity/beacon_beam.png");
    private static final float[] BEAM_COLOR = {0.72F, 0.78F, 0.82F};

    public WitheredBeaconRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(WitheredBeaconBlockEntity beacon, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (!beacon.isActive() || beacon.getLevel() == null)
            return;

        int height = Math.max(1, beacon.getLevel().getMaxBuildHeight() - beacon.getBlockPos().getY());
        BeaconRenderer.renderBeaconBeam(poseStack, buffers, BEAM_TEXTURE, partialTick,
            1.0F, beacon.getLevel().getGameTime(), 0, height, BEAM_COLOR, 0.2F, 0.25F);
    }
}
