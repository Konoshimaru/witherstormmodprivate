/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.model.data.ModelData;
import nonamecrackers2.witherstormmod.client.renderer.blockentity.AbstractSuperBeaconRenderer;
import nonamecrackers2.witherstormmod.client.util.TextureAtlasAccessor;
import nonamecrackers2.witherstormmod.common.blockentity.AbstractSuperBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.SuperBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.SuperSupportBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class SuperBeaconRenderer
extends AbstractSuperBeaconRenderer<SuperBeaconBlockEntity> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("witherstormmod", "block/tainted_dust_block");
    private final TextureAtlas atlas;
    private final TextureAtlasSprite texture;
    private final ItemRenderer itemRenderer;

    public SuperBeaconRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
        Minecraft mc = Minecraft.m_91087_();
        this.atlas = mc.m_91304_().m_119428_(InventoryMenu.f_39692_);
        this.texture = this.atlas.m_118316_(TEXTURE);
        this.itemRenderer = mc.m_91291_();
    }

    public void render(SuperBeaconBlockEntity entity, float partialTicks, PoseStack stack, MultiBufferSource buffer, int packedLight, int overlayTexture) {
        super.render(entity, partialTicks, stack, buffer, packedLight, overlayTexture);
        Minecraft mc = Minecraft.m_91087_();
        float tickCount = (float)entity.getTicks() + partialTicks;
        float resummonTicks = (float)entity.getResummonTicks() + partialTicks;
        if (entity.getResummonEntity() == WitherStormModEntityTypes.WITHER_STORM.get() && entity.getResummonTicks() > 60) {
            float speed = 200f / (resummonTicks - 400f);
            stack.m_85836_();
            Vec2 shake = entity.getShake(partialTicks);
            stack.m_85837_((double)(shake.f_82470_ * speed), 3.0, (double)(shake.f_82471_ * speed));
            stack.m_85837_(0.5, 0.5, 0.5);
            stack.m_252781_((Quaternionf)Axis.f_252403_.m_252977_(tickCount * speed));
            stack.m_252781_((Quaternionf)Axis.f_252495_.m_252977_(tickCount * speed));
            stack.m_85837_(-0.5, -0.5, -0.5);
            mc.m_91289_().renderSingleBlock((BlockState)Blocks.f_50272_.m_49966_(), stack, buffer, 15728880, OverlayTexture.f_118083_, ModelData.EMPTY, null);
            stack.m_85849_();
        }
        stack.m_85837_(0.5, 0.5, 0.5);
        if (entity.getResummonEntity() == WitherStormModEntityTypes.WITHER_STORM.get()) {
            if (entity.getResummonTicks() > 60) {
                stack.m_85836_();
                VertexConsumer consumer = buffer.m_6299_(RenderType.m_110473_(BEAM));
                int[] color = entity.getBeamColor();
                float anim = entity.getActivateAnimation(partialTicks);
                float r = Mth.m_14179_(anim, 0.5f, (float)color[0] / 255f);
                float g = Mth.m_14179_(anim, 0.5f, (float)color[1] / 255f);
                float b = Mth.m_14179_(anim, 0.5f, (float)color[2] / 255f);
                float pulse = this.getCrsytalScale((SuperBeaconBlockEntity)entity, partialTicks);
                Vec3 pos = Vec3.m_82512_(entity.m_58899_());
                if (anim > 0.01f) {
                    SuperBeaconRenderer.renderConnectBeam(consumer, stack, (Camera)mc.f_91063_.m_109153_(), pulse, pos, (Vec3)pos.m_82520_(0.0, 3.0, 0.0), r, g, b, anim);
                }
                stack.m_85849_();
            }
        }
        stack.m_85836_();
        float scale = 1f;
        float baseRotation;
        if (entity.getResummonTicks() > 0) {
            baseRotation = (tickCount + (float)Math.pow((double)((float)entity.getResummonTicks() + partialTicks), 2.0)) * 0.02f;
            scale = scale - ((float)entity.getResummonTicks() + partialTicks) / 60f;
        } else {
            baseRotation = tickCount * 0.02f;
        }
        stack.m_85841_(scale, scale, scale);
        stack.m_85837_(0.0, 1.0, 0.0);
        int total = entity.m_6643_();
        float angleInterval = 360f / (float)total * 0.017453292f;
        for (int i = 0; i < total; i++) {
            stack.m_85836_();
            float angle = angleInterval * (float)i;
            float x = Mth.m_14031_(angle + baseRotation);
            float z = Mth.m_14089_(angle + baseRotation);
            stack.m_85837_((double)x, 0.0, (double)z);
            Vec2 shake = entity.getShake(partialTicks);
            if (entity.isDoingResummonAnimation()) {
                stack.m_252880_(shake.f_82470_, 0f, shake.f_82471_);
            }
            stack.m_85837_(0.0, (double)(Mth.m_14031_((tickCount + (float)(i * total)) * 0.2f) * 0.05f), 0.0);
            stack.m_252781_((Quaternionf)Axis.f_252392_.m_252977_(tickCount + (float)(i * 100)));
            this.itemRenderer.m_269128_((ItemStack)entity.m_8020_(i), ItemDisplayContext.FIXED, packedLight, overlayTexture, stack, buffer, (Level)entity.m_58904_(), (int)entity.m_58899_().m_121878_());
            stack.m_85849_();
        }
        stack.m_85849_();
        if (entity.showWorkingArea()) {
            Iterator var14 = entity.getConnected().entrySet().iterator();
            while (true) {
                if (!var14.hasNext()) break;
                Map.Entry<AbstractSuperBeaconBlockEntity.Color, BlockPos> entry = (Map.Entry<AbstractSuperBeaconBlockEntity.Color, BlockPos>)(Map.Entry)(Map.Entry)var14.next();
                BlockPos pos = (BlockPos)entry.getValue();
                AbstractSuperBeaconBlockEntity.Color color = (AbstractSuperBeaconBlockEntity.Color)entry.getKey();
                float angle = SuperSupportBeaconBlockEntity.getAngleBetween(pos, (BlockPos)entity.m_58899_());
                float arcHalf = 45f;
                VertexConsumer consumer = buffer.m_6299_(RenderType.m_110504_());
                SuperBeaconRenderer.drawLineSegment(stack, consumer, 0f, 10f, color.getRed(), color.getGreen(), color.getBlue(), angle + arcHalf, -0.05f);
                SuperBeaconRenderer.drawLineSegment(stack, consumer, 11f, 1f, color.getRed(), color.getGreen(), color.getBlue(), angle + arcHalf, -0.05f);
                SuperBeaconRenderer.drawLineSegment(stack, consumer, 13f, 1f, color.getRed(), color.getGreen(), color.getBlue(), angle + arcHalf, -0.05f);
                SuperBeaconRenderer.drawLineSegment(stack, consumer, 15f, 0.5f, color.getRed(), color.getGreen(), color.getBlue(), angle + arcHalf, -0.05f);
                SuperBeaconRenderer.drawLineSegment(stack, consumer, 0f, 10f, color.getRed(), color.getGreen(), color.getBlue(), angle - arcHalf, 0.05f);
                SuperBeaconRenderer.drawLineSegment(stack, consumer, 11f, 1f, color.getRed(), color.getGreen(), color.getBlue(), angle - arcHalf, 0.05f);
                SuperBeaconRenderer.drawLineSegment(stack, consumer, 13f, 1f, color.getRed(), color.getGreen(), color.getBlue(), angle - arcHalf, 0.05f);
                SuperBeaconRenderer.drawLineSegment(stack, consumer, 15f, 0.5f, color.getRed(), color.getGreen(), color.getBlue(), angle - arcHalf, 0.05f);
            }
        }
    }

    private static void drawLineSegment(PoseStack stack, VertexConsumer consumer, float zOffset, float distance, int r, int g, int b, float angle, float xOffset) {
        stack.m_85836_();
        stack.m_252781_((Quaternionf)Axis.f_252436_.m_252977_(angle));
        stack.m_85837_((double)xOffset, 0.0, 0.0);
        Matrix4f pose = stack.m_85850_().m_252922_();
        Matrix3f normal = stack.m_85850_().m_252943_();
        consumer.m_252986_(pose, 0f, 0f, zOffset).m_6122_(r, g, b, 255).m_252939_(normal, 0f, 0f, 1f).m_5752_();
        consumer.m_252986_(pose, 0f, 0f, zOffset + distance).m_6122_(r, g, b, 255).m_252939_(normal, 0f, 0f, 1f).m_5752_();
        stack.m_85849_();
    }

    protected float[] getUVS() {
        TextureAtlasAccessor accessor = (TextureAtlasAccessor)this.atlas;
        float uvSquish = 3f;
        float[] tmp0 = new float[4];
        tmp0[0] = this.texture.m_118409_() + uvSquish / (float)accessor.getWidth();
        tmp0[1] = this.texture.m_118411_() + uvSquish / (float)accessor.getHeight();
        tmp0[2] = this.texture.m_118410_() - uvSquish / (float)accessor.getWidth();
        tmp0[3] = this.texture.m_118412_() - uvSquish / (float)accessor.getHeight();
        return tmp0;
    }

    protected RenderType getRenderType(SuperBeaconBlockEntity entity) {
        return RenderType.m_110473_(InventoryMenu.f_39692_);
    }

    protected float getCrsytalScale(SuperBeaconBlockEntity entity, float partialTicks) {
        return Mth.m_14179_(entity.getActivateAnimation(partialTicks), 0.4f, (Mth.m_14031_(((float)entity.getTicks() + partialTicks) * 0.1f) + 10f) * 0.05f);
    }

    protected void transformCrystal(SuperBeaconBlockEntity entity, float partialTicks, PoseStack stack) {
        float speed = Mth.m_14179_(entity.getActivateAnimation(partialTicks), 0.1f, 1f);
        stack.m_252781_((Quaternionf)Axis.f_252529_.m_252977_(Mth.m_14177_((float)entity.getTicks() + partialTicks) * 5f * speed));
        stack.m_252781_((Quaternionf)Axis.f_252393_.m_252977_(Mth.m_14177_((float)entity.getTicks() + partialTicks) * 12f * speed));
    }
}
