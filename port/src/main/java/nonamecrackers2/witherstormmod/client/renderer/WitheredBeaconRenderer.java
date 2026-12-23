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
import net.minecraft.world.phys.AABB;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredBeaconBlockEntity;
import org.joml.Matrix4f;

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
                1.0F, level.getGameTime(), 0, height, new float[] {0.72F, 0.78F, 0.82F}, 0.2F, 0.25F);
        }

        if (beacon.isActive() && beacon.showWorkingArea())
            renderWorkingArea(poseStack, buffers);
        renderCrystal(poseStack, buffers, time, packedLight);
        renderOrbitingItems(beacon, poseStack, buffers, time, packedLight, packedOverlay);
    }

    private void renderCrystal(PoseStack poseStack, MultiBufferSource buffers, float time, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.5D, 1.55D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(time * 2.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(25.0F + (float)Math.sin(time * 0.04F) * 8.0F));
        float scale = 0.34F + (float)Math.sin(time * 0.1F) * 0.025F;
        poseStack.scale(scale, scale, scale);
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS));
        drawCrystalBox(consumer, poseStack, packedLight);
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
        int count = 0;
        for (int slot = 0; slot < beacon.getContainerSize(); slot++)
            if (!beacon.getItem(slot).isEmpty())
                count++;
        if (count == 0)
            return;

        poseStack.pushPose();
        poseStack.translate(0.5D, 1.0D, 0.5D);
        float rotation = time * 0.02F;
        int rendered = 0;
        for (int slot = 0; slot < beacon.getContainerSize(); slot++) {
            ItemStack stack = beacon.getItem(slot);
            if (stack.isEmpty())
                continue;
            float angle = rotation + (float)(Math.PI * 2.0D * rendered / count);
            poseStack.pushPose();
            poseStack.translate(Math.cos(angle) * 1.05D, (float)Math.sin(time * 0.12F + rendered) * 0.06D,
                Math.sin(angle) * 1.05D);
            poseStack.mulPose(Axis.YP.rotation(time * 0.035F + rendered));
            poseStack.scale(0.55F, 0.55F, 0.55F);
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, packedOverlay,
                poseStack, buffers, beacon.getLevel(), (int)beacon.getBlockPos().asLong());
            poseStack.popPose();
            rendered++;
        }
        poseStack.popPose();
    }

    private void renderWorkingArea(PoseStack poseStack, MultiBufferSource buffers) {
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.04D, 0.5D);
        Matrix4f pose = poseStack.last().pose();
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        int segments = 128;
        for (int i = 0; i < segments; i++) {
            double a0 = Math.PI * 2.0D * i / segments;
            double a1 = Math.PI * 2.0D * (i + 1) / segments;
            float x0 = (float)(Math.cos(a0) * WitheredBeaconBlockEntity.EFFECT_RADIUS);
            float z0 = (float)(Math.sin(a0) * WitheredBeaconBlockEntity.EFFECT_RADIUS);
            float x1 = (float)(Math.cos(a1) * WitheredBeaconBlockEntity.EFFECT_RADIUS);
            float z1 = (float)(Math.sin(a1) * WitheredBeaconBlockEntity.EFFECT_RADIUS);
            lines.vertex(pose, x0, 0.0F, z0).color(0.48F, 0.72F, 0.78F, 0.58F).normal(0.0F, 1.0F, 0.0F).endVertex();
            lines.vertex(pose, x1, 0.0F, z1).color(0.48F, 0.72F, 0.78F, 0.58F).normal(0.0F, 1.0F, 0.0F).endVertex();
        }
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(WitheredBeaconBlockEntity beacon) {
        return new AABB(beacon.getBlockPos()).inflate(WitheredBeaconBlockEntity.EFFECT_RADIUS + 1.0D, 3.0D,
            WitheredBeaconBlockEntity.EFFECT_RADIUS + 1.0D);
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
