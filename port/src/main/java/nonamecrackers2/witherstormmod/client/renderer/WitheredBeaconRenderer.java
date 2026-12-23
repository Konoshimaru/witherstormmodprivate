package nonamecrackers2.witherstormmod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredBeaconBlockEntity;
import org.joml.Matrix4f;
import java.util.Map;
import net.minecraft.core.BlockPos;

/**
 * Main Withered Beacon visuals: vertical power beam, animated crystal and
 * the contents of its sixteen-slot inventory orbiting the beacon.
 */
public class WitheredBeaconRenderer implements BlockEntityRenderer<WitheredBeaconBlockEntity> {
    private static final ResourceLocation BEAM_TEXTURE = new ResourceLocation("textures/entity/beacon_beam.png");
    private static final ResourceLocation CRYSTAL_TEXTURE = new ResourceLocation("witherstormmod", "block/tainted_dust_block");
    private final net.minecraft.client.renderer.entity.ItemRenderer itemRenderer;
    private final TextureAtlasSprite crystalSprite;

    public WitheredBeaconRenderer(BlockEntityRendererProvider.Context context) {
        Minecraft minecraft = Minecraft.getInstance();
        this.itemRenderer = minecraft.getItemRenderer();
        this.crystalSprite = minecraft.getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(CRYSTAL_TEXTURE);
    }

    @Override
    public void render(WitheredBeaconBlockEntity beacon, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        Level level = beacon.getLevel();
        if (level == null)
            return;

        float time = level.getGameTime() + partialTick;
        if (beacon.isActive()) {
            int height = Math.max(1, level.getMaxBuildHeight() - beacon.getBlockPos().getY());
            BeaconRenderer.renderBeaconBeam(poseStack, buffers, BEAM_TEXTURE, partialTick,
                1.0F, level.getGameTime(), 0, Math.min(height, Math.max(1, beacon.getBeamHeight())),
                new float[] {0.72F, 0.78F, 0.82F}, 0.2F, 0.25F);
        }

        if (beacon.isActive() && beacon.showWorkingArea())
            renderWorkingArea(beacon, poseStack, buffers);
        renderCrystal(beacon, poseStack, buffers, time, partialTick, packedLight);
        renderOrbitingItems(beacon, poseStack, buffers, time, packedLight, packedOverlay);
    }

    private void renderCrystal(WitheredBeaconBlockEntity beacon, PoseStack poseStack, MultiBufferSource buffers, float time, float partialTick, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.5D, 1.55D, 0.5D);
        float activation = beacon.getActivateAnimation(partialTick);
        poseStack.mulPose(Axis.YP.rotationDegrees(time * 5.0F * (0.1F + 0.9F * activation)));
        poseStack.mulPose(Axis.ZP.rotationDegrees(time * 12.0F * (0.1F + 0.9F * activation)));
        float scale = (activation * 0.4F + (1.0F - activation) * ((float)Math.sin(time * 0.1F) + 10.0F) * 0.05F) * 0.5F;
        poseStack.scale(scale, scale, scale);
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS));
        poseStack.pushPose(); poseStack.mulPose(Axis.YP.rotationDegrees(45.0F)); drawCrystalBox(consumer, poseStack, packedLight); poseStack.popPose();
        poseStack.pushPose(); poseStack.mulPose(Axis.XP.rotationDegrees(45.0F)); drawCrystalBox(consumer, poseStack, packedLight); poseStack.popPose();
        poseStack.pushPose(); poseStack.mulPose(Axis.ZP.rotationDegrees(45.0F)); drawCrystalBox(consumer, poseStack, packedLight); poseStack.popPose();
        poseStack.popPose();
    }

    private void drawCrystalBox(VertexConsumer consumer, PoseStack poseStack, int packedLight) {
        Matrix4f pose = poseStack.last().pose();
        float u0 = crystalSprite.getU0();
        float u1 = crystalSprite.getU1();
        float v0 = crystalSprite.getV0();
        float v1 = crystalSprite.getV1();
        float[][] vertices = {
            {-1,-1,-1,u0,v1}, {-1,1,-1,u0,v0}, {1,1,-1,u1,v0}, {1,-1,-1,u1,v1},
            {-1,-1,1,u0,v1}, {-1,1,1,u0,v0}, {1,1,1,u1,v0}, {1,-1,1,u1,v1}
        };
        int[][] faces = {
            {0,1,2,3}, {4,7,6,5}, {0,4,5,1},
            {3,2,6,7}, {1,5,6,2}, {0,3,7,4}
        };
        for (int[] face : faces) {
            for (int index : face) {
                float[] v = vertices[index];
                consumer.vertex(pose, v[0], v[1], v[2]).color(1.0F, 1.0F, 1.0F, 0.96F)
                    .uv(v[3], v[4]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight)
                    .normal(0.0F, 1.0F, 0.0F).endVertex();
            }
        }
    }

    private void renderOrbitingItems(WitheredBeaconBlockEntity beacon, PoseStack poseStack,
                                     MultiBufferSource buffers, float time, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5D, 1.0D, 0.5D);
        float baseRotation = time * 0.02F;
        // Fixed angular positions preserve each of the 16 source inventory slots.
        for (int slot = 0; slot < beacon.getContainerSize(); slot++) {
            ItemStack stack = beacon.getItem(slot);
            if (stack.isEmpty())
                continue;
            float angle = (float)(Math.PI * 2.0D * slot / beacon.getContainerSize()) + baseRotation;
            poseStack.pushPose();
            poseStack.translate(Math.sin(angle), (float)Math.sin((time + slot * 16.0F) * 0.2F) * 0.05F,
                Math.cos(angle));
            poseStack.mulPose(Axis.YP.rotationDegrees(time + slot * 100.0F));
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, packedOverlay,
                poseStack, buffers, beacon.getLevel(), (int)beacon.getBlockPos().asLong());
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private void renderWorkingArea(WitheredBeaconBlockEntity beacon, PoseStack poseStack, MultiBufferSource buffers) {
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.04D, 0.5D);
        Matrix4f pose = poseStack.last().pose();
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        final float[][] colors = {
            {5.0F / 255.0F, 1.0F, 1.0F}, {26.0F / 255.0F, 1.0F, 0.0F},
            {1.0F, 1.0F, 1.0F}, {240.0F / 255.0F, 39.0F / 255.0F, 7.0F / 255.0F}
        };
        for (Map.Entry<Integer, BlockPos> entry : beacon.getConnectedSupportBeacons().entrySet()) {
            int colorIndex = entry.getKey();
            if (colorIndex < 0 || colorIndex >= colors.length) continue;
            BlockPos support = entry.getValue();
            double axis = Math.atan2(support.getX() - beacon.getBlockPos().getX(),
                support.getZ() - beacon.getBlockPos().getZ());
            float[] color = colors[colorIndex];
            for (int side : new int[] {-1, 1}) {
                double angle = axis + side * Math.PI / 4.0D;
                float dx = (float)Math.sin(angle), dz = (float)Math.cos(angle);
                drawSectorDash(lines, pose, dx, dz, 0.0F, 10.0F, color);
                drawSectorDash(lines, pose, dx, dz, 11.0F, 1.0F, color);
                drawSectorDash(lines, pose, dx, dz, 13.0F, 1.0F, color);
                drawSectorDash(lines, pose, dx, dz, 15.0F, 0.5F, color);
            }
        }
        poseStack.popPose();
    }

    private static void drawSectorDash(VertexConsumer lines, Matrix4f pose, float dx, float dz,
                                       float start, float length, float[] color) {
        lines.vertex(pose, dx * start, 0.0F, dz * start).color(color[0], color[1], color[2], 1.0F)
            .normal(0.0F, 1.0F, 0.0F).endVertex();
        lines.vertex(pose, dx * (start + length), 0.0F, dz * (start + length))
            .color(color[0], color[1], color[2], 1.0F).normal(0.0F, 1.0F, 0.0F).endVertex();
    }

    @Override
    public int getViewDistance() {
        return 256;
    }

    @Override
    public boolean shouldRenderOffScreen(WitheredBeaconBlockEntity beacon) {
        return true;
    }
}
