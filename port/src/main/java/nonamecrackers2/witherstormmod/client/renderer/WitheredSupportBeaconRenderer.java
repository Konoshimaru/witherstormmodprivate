package nonamecrackers2.witherstormmod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredSupportBeaconBlockEntity;
import org.joml.Matrix4f;

/**
 * Renders the support beacon's colored link to its main beacon.
 * The link is intentionally directional; support beacons do not emit a
 * second vertical beacon beam in the original visual design.
 */
public class WitheredSupportBeaconRenderer implements BlockEntityRenderer<WitheredSupportBeaconBlockEntity> {
    private static final ResourceLocation BEAM_TEXTURE = new ResourceLocation("textures/entity/beacon_beam.png");
    // AQUA, GREEN, GRAY, RED — same order as the support-base tags.
    private static final float[][] COLORS = {
        {5.0F / 255.0F, 1.0F, 1.0F},
        {26.0F / 255.0F, 1.0F, 0.0F},
        {1.0F, 1.0F, 1.0F},
        {240.0F / 255.0F, 39.0F / 255.0F, 7.0F / 255.0F}
    };

    public WitheredSupportBeaconRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(WitheredSupportBeaconBlockEntity beacon, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (!beacon.isActive() || beacon.getLevel() == null
                || beacon.getColor() < 0 || beacon.getColor() >= COLORS.length
                || beacon.getConnectedBeacon() == null)
            return;

        Vec3 start = Vec3.atCenterOf(beacon.getBlockPos()).add(0.0D, 0.1D, 0.0D);
        Vec3 end = Vec3.atCenterOf(beacon.getConnectedBeacon()).add(0.0D, -0.1D, 0.0D);
        Vec3 delta = end.subtract(start);
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        if (delta.lengthSqr() < 1.0E-6D)
            return;

        float animation = beacon.getActivateAnimation(partialTick);
        if (animation <= 0.01F)
            return;
        float pulse = (float)(0.2F + (Math.sin((beacon.getTicks() + partialTick) * 0.1F) + 10.0F) * 0.035F);
        float[] targetColor = COLORS[beacon.getColor()];
        float[] color = {
            0.5F + (targetColor[0] - 0.5F) * animation,
            0.5F + (targetColor[1] - 0.5F) * animation,
            0.5F + (targetColor[2] - 0.5F) * animation
        };
        pulse *= animation;
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.6D, 0.5D);
        float yaw = (float)Math.atan2(delta.z, delta.x) - (float)Math.PI / 2.0F;
        float pitch = (float)Math.atan2(horizontal, delta.y) + (float)Math.PI;
        poseStack.mulPose(Axis.YP.rotation(yaw));
        poseStack.mulPose(Axis.XP.rotation(pitch));

        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(BEAM_TEXTURE));
        renderLink(consumer, poseStack, (float)delta.length(), pulse, color, packedOverlay);
        poseStack.popPose();
    }

    private static void renderLink(VertexConsumer consumer, PoseStack poseStack, float length,
                                   float width, float[] color, int overlay) {
        Matrix4f pose = poseStack.last().pose();
        float r = color[0];
        float g = color[1];
        float b = color[2];
        vertex(consumer, pose, -width, 0.0F, 0.0F, 0.0F, 0.0F, r, g, b, overlay);
        vertex(consumer, pose, width, 0.0F, 0.0F, 1.0F, 0.0F, r, g, b, overlay);
        vertex(consumer, pose, width, length, 0.0F, 1.0F, 1.0F, r, g, b, overlay);
        vertex(consumer, pose, -width, length, 0.0F, 0.0F, 1.0F, r, g, b, overlay);

        vertex(consumer, pose, 0.0F, 0.0F, -width, 0.0F, 0.0F, r, g, b, overlay);
        vertex(consumer, pose, 0.0F, 0.0F, width, 1.0F, 0.0F, r, g, b, overlay);
        vertex(consumer, pose, 0.0F, length, width, 1.0F, 1.0F, r, g, b, overlay);
        vertex(consumer, pose, 0.0F, length, -width, 0.0F, 1.0F, r, g, b, overlay);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f pose, float x, float y, float z,
                               float u, float v, float r, float g, float b, int overlay) {
        consumer.vertex(pose, x, y, z)
            .color(r, g, b, 0.88F)
            .uv(u, v)
            .overlayCoords(overlay == 0 ? OverlayTexture.NO_OVERLAY : overlay)
            .uv2(15728880)
            .normal(0.0F, 1.0F, 0.0F)
            .endVertex();
    }

    @Override
    public int getViewDistance() {
        return 256;
    }

    @Override
    public boolean shouldRenderOffScreen(WitheredSupportBeaconBlockEntity beacon) {
        return true;
    }
}
