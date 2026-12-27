/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import nonamecrackers2.witherstormmod.common.entity.FormidibombEntity;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class FormidibombRenderer
extends EntityRenderer<FormidibombEntity> {
    public FormidibombRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.f_114477_ = 0.5f;
    }

    public void render(FormidibombEntity entity, float p_225623_2_, float partialTicks, PoseStack stack, MultiBufferSource buffer, int p_225623_6_) {
        stack.m_85836_();
        stack.m_85837_(0.0, 0.5, 0.0);
        if ((float)entity.getFuseLife() - partialTicks + 1f < 20f) {
            float f = 1f - ((float)entity.getFuseLife() - partialTicks + 1f) / 20f;
            f = Mth.m_14036_(f, 0f, 1f);
            f = f * f;
            f = f * f;
            float f1 = 1f + f * 20f;
            stack.m_85841_(f1, f1, f1);
        }
        if ((float)entity.getFuseLife() - partialTicks < 240f) {
            float ticks = (240f - (float)entity.getFuseLife() + partialTicks) / 150f;
            Random random = new Random(289L);
            VertexConsumer builder = buffer.m_6299_(RenderType.m_110502_());
            stack.m_85836_();
            for (int i = 0; (float)i < (ticks + ticks * ticks) / 2f * 10f; i++) {
                stack.m_252781_((Quaternionf)Axis.f_252529_.m_252977_(random.nextFloat() * 360f));
                stack.m_252781_((Quaternionf)Axis.f_252436_.m_252977_(random.nextFloat() * 360f));
                stack.m_252781_((Quaternionf)Axis.f_252403_.m_252977_(random.nextFloat() * 360f));
                stack.m_252781_((Quaternionf)Axis.f_252529_.m_252977_(random.nextFloat() * 360f));
                stack.m_252781_((Quaternionf)Axis.f_252436_.m_252977_(random.nextFloat() * 360f));
                stack.m_252781_((Quaternionf)Axis.f_252403_.m_252977_(random.nextFloat() * 360f + ticks * 90f));
                float f3 = random.nextFloat() * (float)entity.m_20191_().m_82309_() * 0.2f + ticks * (float)Math.max(1.0, (double)((40f - (float)entity.getFuseLife() + partialTicks) / 6f));
                float f4 = random.nextFloat() * 0.025f + ticks;
                Matrix4f matrix4f = stack.m_85850_().m_252922_();
                int k = 255;
                builder.m_252986_(matrix4f, 0f, 0f, 0f).m_6122_(255, 255, 255, k).m_5752_();
                builder.m_252986_(matrix4f, 0f, 0f, 0f).m_6122_(255, 255, 255, k).m_5752_();
                builder.m_252986_(matrix4f, -(float)(Math.sqrt(3.0) / 2.0) * f4, f3, -0.5f * f4).m_6122_(255, 0, 255, 0).m_5752_();
                builder.m_252986_(matrix4f, (float)(Math.sqrt(3.0) / 2.0) * f4, f3, -0.5f * f4).m_6122_(255, 0, 255, 0).m_5752_();
                builder.m_252986_(matrix4f, 0f, 0f, 0f).m_6122_(255, 255, 255, k).m_5752_();
                builder.m_252986_(matrix4f, 0f, 0f, 0f).m_6122_(255, 255, 255, k).m_5752_();
                builder.m_252986_(matrix4f, (float)(Math.sqrt(3.0) / 2.0) * f4, f3, -0.5f * f4).m_6122_(255, 0, 255, 0).m_5752_();
                builder.m_252986_(matrix4f, 0f, f3, 1f * f4).m_6122_(255, 0, 255, 0).m_5752_();
                builder.m_252986_(matrix4f, 0f, 0f, 0f).m_6122_(255, 255, 255, k).m_5752_();
                builder.m_252986_(matrix4f, 0f, 0f, 0f).m_6122_(255, 255, 255, k).m_5752_();
                builder.m_252986_(matrix4f, 0f, f3, 1f * f4).m_6122_(255, 0, 255, 0).m_5752_();
                builder.m_252986_(matrix4f, -(float)(Math.sqrt(3.0) / 2.0) * f4, f3, -0.5f * f4).m_6122_(255, 0, 255, 0).m_5752_();
            }
            stack.m_85849_();
        }
        stack.m_252781_((Quaternionf)Axis.f_252436_.m_252977_(-90f));
        stack.m_85837_(-0.5, -0.5, 0.5);
        stack.m_252781_((Quaternionf)Axis.f_252436_.m_252977_(90f));
        float ticks = (float)entity.getAirTime() + partialTicks;
        if (!entity.m_20096_()) {
            stack.m_85837_(0.5, 0.5, 0.5);
            stack.m_252781_((Quaternionf)Axis.f_252436_.m_252977_(ticks));
            stack.m_252781_((Quaternionf)Axis.f_252529_.m_252977_(ticks * 0.5f));
            stack.m_85837_(-0.5, -0.5, -0.5);
        }
        BlockState state = entity.getBlockState();
        int fuse = entity.getStartFuse() > 0 && entity.getFuseLife() > 0 ? entity.getStartFuse() / entity.getFuseLife() : 0;
        FormidibombRenderer.renderWhiteSolidBlock(state, stack, buffer, p_225623_6_, fuse % 2 == 0);
        stack.m_85849_();
        super.m_7392_(entity, p_225623_2_, partialTicks, stack, buffer, p_225623_6_);
    }

    private static void renderWhiteSolidBlock(BlockState state, PoseStack stack, MultiBufferSource buffer, int packedLight, boolean flash) {
        int i;
        if (flash) {
            i = OverlayTexture.m_118093_(OverlayTexture.m_118088_(1f), 10);
        } else {
            i = OverlayTexture.f_118083_;
        }
        Minecraft mc = Minecraft.m_91087_();
        mc.m_91289_().renderSingleBlock(state, stack, buffer, packedLight, i, ModelData.EMPTY, (RenderType)ItemBlockRenderTypes.m_109284_(state, false));
    }

    public ResourceLocation getTextureLocation(FormidibombEntity entity) {
        return InventoryMenu.f_39692_;
    }
}
