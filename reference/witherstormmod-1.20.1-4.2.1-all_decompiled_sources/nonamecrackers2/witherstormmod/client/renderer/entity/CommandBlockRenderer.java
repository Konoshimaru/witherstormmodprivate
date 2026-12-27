/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import nonamecrackers2.witherstormmod.client.init.WitherStormModRenderers;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.commandblock.RibcageModel;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class CommandBlockRenderer
extends EntityRenderer<CommandBlockEntity> {
    private static final ResourceLocation RIBCAGE_LOCATION = new ResourceLocation("witherstormmod", "textures/entity/command_block/ribcage.png");
    private final RibcageModel ribcage;
    @Nullable
    private EntityModel<CommandBlockEntity> model;

    public CommandBlockRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.ribcage = new RibcageModel(context.m_174023_(WitherStormModRenderers.RIBCAGE));
    }

    protected int getBlockLightLevel(CommandBlockEntity entity, BlockPos pos) {
        return entity.getMode() == CommandBlockEntity.Mode.TENTACLES ? 15 : super.m_6086_(entity, pos);
    }

    public void render(CommandBlockEntity entity, float p_225623_2_, float partialTicks, PoseStack stack, MultiBufferSource buffer, int packedLight) {
        this.model = (EntityModel<CommandBlockEntity>)(EntityModel)this.getModel(entity.getMode());
        if (this.model != null) {
            stack.m_85836_();
            stack.m_85841_(-1f, -1f, 1f);
            stack.m_252781_((Quaternionf)Axis.f_252392_.m_252977_(-Mth.m_14179_(partialTicks, entity.f_20884_, entity.f_20883_) + 90f));
            VertexConsumer builder = buffer.m_6299_(this.model.m_103119_(this.getTextureLocation(entity)));
            this.model.m_6973_(entity, entity.getModeAnim(partialTicks), partialTicks, 0f, entity.m_146908_(), entity.m_146909_());
            this.model.m_7695_(stack, builder, packedLight, OverlayTexture.f_118083_, 1f, 1f, 1f, 1f);
            stack.m_85849_();
        }
        stack.m_85836_();
        stack.m_85837_(-0.5, (double)entity.lerpProtectionYOffset(partialTicks), -0.5);
        Minecraft mc = Minecraft.m_91087_();
        BlockRenderDispatcher blockRenderer = mc.m_91289_();
        BlockState state = entity.getBlockState();
        blockRenderer.renderSingleBlock(state, stack, buffer, packedLight, OverlayTexture.f_118083_, ModelData.EMPTY, (RenderType)ItemBlockRenderTypes.m_109284_(entity.getBlockState(), false));
        int health = Mth.m_14143_((entity.m_21233_() - entity.m_21223_()) / (entity.m_21233_() / 4f));
        PoseStack.Pose entry = stack.m_85850_();
        if (health < 5 && health > 0) {
            RenderType type = (RenderType)ModelBakery.f_119229_.get(health * 2);
            VertexConsumer blockBreakingBuilder = new SheetedDecalTextureGenerator(buffer.m_6299_(type), entry.m_252922_(), entry.m_252943_(), 1f);
            blockRenderer.m_110937_().renderModel(entry, blockBreakingBuilder, state, (BakedModel)blockRenderer.m_110910_(state), 1f, 1f, 1f, packedLight, OverlayTexture.f_118083_, ModelData.EMPTY, type);
        }
        stack.m_85849_();
        if (entity.getSpecialDeathTime() > 0 || entity.getHitGlareTime() > 0) {
            float f1 = 0f;
            float k = 1f;
            if (entity.getSpecialDeathTime() > 0) {
                f1 = ((float)entity.getSpecialDeathTime() + partialTicks) / 20f;
                k = 1f;
            } else {
                if (entity.getHitGlareTime() > 0) {
                    f1 = 2f + ((float)entity.getHitGlareTime() - partialTicks) / 30f;
                    k = ((float)entity.getHitGlareTime() - partialTicks) / 60f;
                }
            }
            Random random = new Random(122L);
            VertexConsumer builder = buffer.m_6299_(RenderType.m_110502_());
            stack.m_85836_();
            stack.m_85837_(0.0, entity.m_20191_().m_82376_() / 2.0, 0.0);
            for (int i = 0; (float)i < (f1 + f1 * f1) / 2f; i++) {
                stack.m_252781_((Quaternionf)Axis.f_252529_.m_252977_(random.nextFloat() * 360f));
                stack.m_252781_((Quaternionf)Axis.f_252436_.m_252977_(random.nextFloat() * 360f));
                stack.m_252781_((Quaternionf)Axis.f_252403_.m_252977_(random.nextFloat() * 360f));
                stack.m_252781_((Quaternionf)Axis.f_252529_.m_252977_(random.nextFloat() * 360f));
                stack.m_252781_((Quaternionf)Axis.f_252436_.m_252977_(random.nextFloat() * 360f));
                stack.m_252781_((Quaternionf)Axis.f_252403_.m_252977_(random.nextFloat() * 360f + f1 * 90f));
                float f3 = random.nextFloat() * 0.2f + f1;
                float f4 = (random.nextFloat() + 0.2f) * 0.05f * f1;
                Matrix4f matrix4f = stack.m_85850_().m_252922_();
                float sqrt = (float)(Math.sqrt(3.0) / 2.0);
                builder.m_252986_(matrix4f, 0f, 0f, 0f).m_85950_(1f, 1f, 1f, k).m_5752_();
                builder.m_252986_(matrix4f, 0f, 0f, 0f).m_85950_(1f, 1f, 1f, k).m_5752_();
                builder.m_252986_(matrix4f, -sqrt * f4, f3, -0.5f * f4).m_6122_(255, 123, 0, 0).m_5752_();
                builder.m_252986_(matrix4f, sqrt * f4, f3, -0.5f * f4).m_6122_(255, 123, 0, 0).m_5752_();
                builder.m_252986_(matrix4f, 0f, 0f, 0f).m_85950_(1f, 1f, 1f, k).m_5752_();
                builder.m_252986_(matrix4f, 0f, 0f, 0f).m_85950_(1f, 1f, 1f, k).m_5752_();
                builder.m_252986_(matrix4f, sqrt * f4, f3, -0.5f * f4).m_6122_(255, 123, 0, 0).m_5752_();
                builder.m_252986_(matrix4f, 0f, f3, 1f * f4).m_6122_(255, 123, 0, 0).m_5752_();
                builder.m_252986_(matrix4f, 0f, 0f, 0f).m_85950_(1f, 1f, 1f, k).m_5752_();
                builder.m_252986_(matrix4f, 0f, 0f, 0f).m_85950_(1f, 1f, 1f, k).m_5752_();
                builder.m_252986_(matrix4f, 0f, f3, 1f * f4).m_6122_(255, 123, 0, 0).m_5752_();
                builder.m_252986_(matrix4f, -sqrt * f4, f3, -0.5f * f4).m_6122_(255, 123, 0, 0).m_5752_();
            }
            stack.m_85849_();
        }
        super.m_7392_(entity, p_225623_2_, partialTicks, stack, buffer, packedLight);
    }

    private EntityModel<CommandBlockEntity> getModel(CommandBlockEntity.Mode mode) {
        return (EntityModel<CommandBlockEntity>)(EntityModel)(mode == CommandBlockEntity.Mode.RIBS ? this.ribcage : null);
    }

    public ResourceLocation getTextureLocation(CommandBlockEntity entity) {
        return entity.getMode() == CommandBlockEntity.Mode.RIBS ? RIBCAGE_LOCATION : InventoryMenu.f_39692_;
    }
}
