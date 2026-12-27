/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import nonamecrackers2.witherstormmod.common.entity.SuperTNTEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;
import org.joml.Quaternionf;

public class SuperTNTRenderer
extends EntityRenderer<SuperTNTEntity> {
    public SuperTNTRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.f_114477_ = 0.5f;
    }

    public void render(SuperTNTEntity entity, float p_225623_2_, float partialTicks, PoseStack stack, MultiBufferSource buffer, int p_225623_6_) {
        stack.m_85836_();
        stack.m_85837_(0.0, 0.5, 0.0);
        if ((float)entity.m_32100_() - partialTicks + 1f < 10f) {
            float f = 1f - ((float)entity.m_32100_() - partialTicks + 1f) / 10f;
            f = Mth.m_14036_(f, 0f, 1f);
            f = f * f;
            f = f * f;
            float f1 = 1f + f * 5f;
            stack.m_85841_(f1, f1, f1);
        }
        stack.m_252781_((Quaternionf)Axis.f_252436_.m_252977_(-90f));
        stack.m_85837_(-0.5, -0.5, 0.5);
        stack.m_252781_((Quaternionf)Axis.f_252436_.m_252977_(90f));
        SuperTNTRenderer.renderWhiteSolidBlock((BlockState)((Block)WitherStormModBlocks.SUPER_TNT.get()).m_49966_(), stack, buffer, p_225623_6_, entity.m_32100_() / 5 % 2 == 0);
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

    public ResourceLocation getTextureLocation(SuperTNTEntity entity) {
        return InventoryMenu.f_39692_;
    }
}
