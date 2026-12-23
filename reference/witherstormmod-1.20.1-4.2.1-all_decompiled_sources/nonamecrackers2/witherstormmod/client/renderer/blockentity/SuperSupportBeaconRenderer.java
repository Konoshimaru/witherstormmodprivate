/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.blockentity;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.client.renderer.blockentity.AbstractSuperBeaconRenderer;
import nonamecrackers2.witherstormmod.common.blockentity.AbstractSuperBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.SuperSupportBeaconBlockEntity;
import org.joml.Quaternionf;

public class SuperSupportBeaconRenderer
extends AbstractSuperBeaconRenderer<SuperSupportBeaconBlockEntity> {
    private static final float[] UVS = new float[]{0.375f, 0.375f, 0.625f, 0.625f};
    private static final ResourceLocation DIAMOND = new ResourceLocation("witherstormmod", "textures/block/support_beacon_diamond.png");
    private static final ResourceLocation EMERALD = new ResourceLocation("witherstormmod", "textures/block/support_beacon_emerald.png");
    private static final ResourceLocation IRON = new ResourceLocation("witherstormmod", "textures/block/support_beacon_iron.png");
    private static final ResourceLocation REDSTONE = new ResourceLocation("witherstormmod", "textures/block/support_beacon_redstone.png");
    private static final Map<AbstractSuperBeaconBlockEntity.Color, ResourceLocation> TEX_BY_COLOR = (Map<AbstractSuperBeaconBlockEntity.Color, ResourceLocation>)(Map)ImmutableMap.of(AbstractSuperBeaconBlockEntity.Color.AQUA, DIAMOND, AbstractSuperBeaconBlockEntity.Color.GREEN, EMERALD, AbstractSuperBeaconBlockEntity.Color.GRAY, IRON, AbstractSuperBeaconBlockEntity.Color.RED, REDSTONE);

    public SuperSupportBeaconRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    public void render(SuperSupportBeaconBlockEntity entity, float partialTicks, PoseStack stack, MultiBufferSource buffer, int packedLight, int overlayTexture) {
        super.render(entity, partialTicks, stack, buffer, packedLight, overlayTexture);
        BlockPos pos = entity.getBeamPos();
        if (pos != null) {
            stack.m_85836_();
            stack.m_85837_(0.5, 0.6, 0.5);
            Minecraft mc = Minecraft.m_91087_();
            VertexConsumer consumer = buffer.m_6299_(RenderType.m_110473_(BEAM));
            int[] color = entity.getBeamColor();
            float anim = entity.getActivateAnimation(partialTicks);
            float r = Mth.m_14179_(anim, 0.5f, (float)color[0] / 255f);
            float g = Mth.m_14179_(anim, 0.5f, (float)color[1] / 255f);
            float b = Mth.m_14179_(anim, 0.5f, (float)color[2] / 255f);
            float pulse = this.getCrsytalScale((SuperSupportBeaconBlockEntity)entity, partialTicks);
            if (anim > 0.01f) {
                SuperSupportBeaconRenderer.renderConnectBeam(consumer, stack, (Camera)mc.f_91063_.m_109153_(), pulse, (Vec3)Vec3.m_82512_(entity.m_58899_()), (Vec3)Vec3.m_82512_(pos).m_82520_(0.0, -0.1, 0.0), r, g, b, anim);
            }
            stack.m_85849_();
        }
    }

    protected float[] getUVS() {
        return UVS;
    }

    protected RenderType getRenderType(SuperSupportBeaconBlockEntity entity) {
        return RenderType.m_110458_(entity.getColor() == null ? IRON : (ResourceLocation)TEX_BY_COLOR.get(entity.getColor()));
    }

    protected float getCrsytalScale(SuperSupportBeaconBlockEntity entity, float partialTicks) {
        return Mth.m_14179_(entity.getActivateAnimation(partialTicks), 0.2f, (Mth.m_14031_(((float)entity.getTicks() + partialTicks) * 0.1f) + 10f) * 0.035f);
    }

    protected void transformCrystal(SuperSupportBeaconBlockEntity entity, float partialTicks, PoseStack stack) {
        stack.m_85837_(0.0, 0.1, 0.0);
        float speed = Mth.m_14179_(entity.getActivateAnimation(partialTicks), 0.2f, 1f);
        stack.m_252781_((Quaternionf)Axis.f_252529_.m_252977_(Mth.m_14177_((float)entity.getTicks() + partialTicks) * 4f * speed));
        stack.m_252781_((Quaternionf)Axis.f_252392_.m_252977_(Mth.m_14177_((float)entity.getTicks() + partialTicks) * 8f * speed));
    }
}
