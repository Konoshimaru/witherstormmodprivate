/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import nonamecrackers2.witherstormmod.client.util.Contributors;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;
import org.joml.Quaternionf;

public class PlayerCosmeticsEvents {
    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Post event) {
        Player player = event.getEntity();
        if (((Boolean)WitherStormModConfig.CLIENT.patronCosmetic.get()).booleanValue() || player != Minecraft.m_91087_().f_91074_) {
            if (!player.m_20145_()) {
                String name = player.m_36316_().getName();
                BlockState state = null;
                BlockState devState = null;
                BlockState kofiState = null;
                if (Contributors.isDeveloper(name)) {
                    devState = Blocks.f_50272_.m_49966_();
                }
                if (Contributors.isPatron(name)) {
                    state = ((Block)WitherStormModBlocks.FORMIDIBOMB.get()).m_49966_();
                }
                if (Contributors.isKofi(name)) {
                    kofiState = ((Block)WitherStormModBlocks.TAINTED_ZOMBIE_LYING.get()).m_49966_();
                }
                Minecraft mc = Minecraft.m_91087_();
                if (state != null) {
                    PoseStack stack = event.getPoseStack();
                    stack.m_85836_();
                    float tickCount = (float)player.f_19797_ + event.getPartialTick();
                    stack.m_252781_((Quaternionf)Axis.f_252436_.m_252977_(tickCount));
                    stack.m_85837_(0.6, (double)(player.m_20206_() + 0.2f), 0.0);
                    stack.m_85836_();
                    float scale = (Mth.m_14031_(tickCount * 0.1f) + 10f) * 0.025f;
                    stack.m_252781_((Quaternionf)Axis.f_252529_.m_252977_(tickCount));
                    stack.m_252781_((Quaternionf)Axis.f_252393_.m_252977_(tickCount * 4f));
                    stack.m_85841_(scale, scale, scale);
                    stack.m_85837_(-0.5, -0.5, -0.5);
                    int overlay = OverlayTexture.f_118083_;
                    if (player.f_19797_ / 20 % 5 == 0 && Contributors.isPatron(name)) {
                        overlay = OverlayTexture.m_118093_(OverlayTexture.m_118088_(1f), 10);
                    }
                    mc.m_91289_().renderSingleBlock(state, stack, (MultiBufferSource)event.getMultiBufferSource(), 15728880, overlay, ModelData.EMPTY, null);
                    stack.m_85849_();
                    stack.m_85849_();
                }
                if (devState != null) {
                    PoseStack devStack = event.getPoseStack();
                    devStack.m_85836_();
                    float tickCount = (float)player.f_19797_ + event.getPartialTick();
                    devStack.m_252781_((Quaternionf)Axis.f_252436_.m_252977_(tickCount));
                    devStack.m_85837_(-0.6, (double)(player.m_20206_() + 0.2f), 0.0);
                    devStack.m_85836_();
                    float scale = (Mth.m_14031_(tickCount * 0.1f) + 10f) * 0.025f;
                    devStack.m_252781_((Quaternionf)Axis.f_252529_.m_252977_(tickCount));
                    devStack.m_252781_((Quaternionf)Axis.f_252393_.m_252977_(tickCount * 4f));
                    devStack.m_85841_(scale, scale, scale);
                    devStack.m_85837_(-0.5, -0.5, -0.5);
                    int overlay = OverlayTexture.f_118083_;
                    if (player.f_19797_ / 20 % 5 == 0 && Contributors.isPatron(name)) {
                        overlay = OverlayTexture.m_118093_(OverlayTexture.m_118088_(1f), 10);
                    }
                    mc.m_91289_().renderSingleBlock(devState, devStack, (MultiBufferSource)event.getMultiBufferSource(), 15728880, overlay, ModelData.EMPTY, null);
                    devStack.m_85849_();
                    devStack.m_85849_();
                }
                if (kofiState != null) {
                    PoseStack kofiStack = event.getPoseStack();
                    kofiStack.m_85836_();
                    float tickCount = (float)player.f_19797_ + event.getPartialTick();
                    kofiStack.m_252781_((Quaternionf)Axis.f_252436_.m_252977_(-tickCount));
                    kofiStack.m_85837_(-0.6, (double)(player.m_20206_() + 0.2f), 1.0);
                    kofiStack.m_85836_();
                    float scale = 0.2727f;
                    kofiStack.m_252781_((Quaternionf)Axis.f_252529_.m_252977_(-tickCount * 6f));
                    kofiStack.m_252781_((Quaternionf)Axis.f_252393_.m_252977_(-tickCount * 6f));
                    kofiStack.m_85841_(scale, scale, scale);
                    kofiStack.m_85837_(-0.5, -0.5, -0.5);
                    int overlay = OverlayTexture.f_118083_;
                    mc.m_91289_().renderSingleBlock(kofiState, kofiStack, (MultiBufferSource)event.getMultiBufferSource(), 15728880, overlay, ModelData.EMPTY, null);
                    kofiStack.m_85849_();
                    kofiStack.m_85849_();
                }
            }
        }
    }
}
