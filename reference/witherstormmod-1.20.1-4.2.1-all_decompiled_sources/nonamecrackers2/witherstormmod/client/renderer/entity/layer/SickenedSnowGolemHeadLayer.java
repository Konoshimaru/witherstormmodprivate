/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.SnowGolemModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import nonamecrackers2.witherstormmod.common.entity.SickenedSnowGolem;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;
import org.joml.Quaternionf;

public class SickenedSnowGolemHeadLayer
extends RenderLayer<SickenedSnowGolem, SnowGolemModel<SickenedSnowGolem>> {
    private final BlockRenderDispatcher blockRenderer;
    private final ItemRenderer itemRenderer;

    public SickenedSnowGolemHeadLayer(RenderLayerParent<SickenedSnowGolem, SnowGolemModel<SickenedSnowGolem>> parent, BlockRenderDispatcher blockRenderDispatcher, ItemRenderer itemRenderer) {
        super(parent);
        this.blockRenderer = blockRenderDispatcher;
        this.itemRenderer = itemRenderer;
    }

    public void render(PoseStack poseStack, MultiBufferSource buffer, int p_117351_, SickenedSnowGolem entity, float p_117353_, float p_117354_, float p_117355_, float p_117356_, float p_117357_, float p_117358_) {
        if (entity.m_29930_()) {
            boolean flag = !(!Minecraft.m_91087_().m_91314_(entity)) && (!(!entity.m_20145_()));
            if (!entity.m_20145_() || flag) {
                poseStack.m_85836_();
                ((SnowGolemModel)this.m_117386_()).m_103851_().m_104299_(poseStack);
                poseStack.m_252880_(0f, -0.34375f, 0f);
                poseStack.m_252781_((Quaternionf)Axis.f_252436_.m_252977_(180f));
                poseStack.m_85841_(0.625f, -0.625f, -0.625f);
                ItemStack itemstack = new ItemStack((ItemLike)WitherStormModBlocks.TAINTED_CARVED_PUMPKIN.get());
                if (flag) {
                    BlockState blockstate = ((Block)WitherStormModBlocks.TAINTED_CARVED_PUMPKIN.get()).m_49966_();
                    BakedModel bakedmodel = this.blockRenderer.m_110910_(blockstate);
                    int i = LivingEntityRenderer.m_115338_(entity, 0f);
                    poseStack.m_252880_(-0.5f, -0.5f, -0.5f);
                    this.blockRenderer.m_110937_().renderModel((PoseStack.Pose)poseStack.m_85850_(), (VertexConsumer)buffer.m_6299_(RenderType.m_110491_(InventoryMenu.f_39692_)), blockstate, bakedmodel, 0f, 0f, 0f, p_117351_, i, ModelData.EMPTY, null);
                } else {
                    this.itemRenderer.m_269491_(entity, itemstack, ItemDisplayContext.HEAD, false, poseStack, buffer, (Level)entity.m_9236_(), p_117351_, LivingEntityRenderer.m_115338_(entity, 0f), entity.m_19879_());
                }
                poseStack.m_85849_();
            }
        }
    }
}
