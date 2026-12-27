/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.util;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;
import nonamecrackers2.witherstormmod.common.item.AmuletItem;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class AmuletAnimationHelper {
    public static final ResourceLocation GLARE = new ResourceLocation("witherstormmod", "textures/misc/glare.png");
    private static final Map<InteractionHand, AnimationHolder> ANIMATIONS = (Map<InteractionHand, AnimationHolder>)(Map)ImmutableMap.of(InteractionHand.MAIN_HAND, new AnimationHolder(), InteractionHand.OFF_HAND, new AnimationHolder());

    public static void onRenderItemInHand(ItemStack item, PoseStack stack, InteractionHand hand, float partialTicks, MultiBufferSource buffer) {
        if (item.m_41720_() instanceof AmuletItem) {
            AnimationHolder holder = (AnimationHolder)ANIMATIONS.get(hand);
            VertexConsumer consumer = buffer.m_6299_(RenderType.m_110473_(GLARE));
            stack.m_85837_(0.0, 0.2, 0.07);
            stack.m_252781_((Quaternionf)Axis.f_252529_.m_252977_(Mth.m_14179_(partialTicks, holder.animO, holder.anim)));
            AmuletAnimationHelper.drawGlare(stack, hand, 1f, -0.53, 0.089, -0.53, 0f, 0.24705882f, 1f, 0f, holder.tickCount + 360, partialTicks, consumer, Mth.m_14179_(partialTicks, holder.pulseIntensityO[0], holder.pulseIntensity[0]));
            AmuletAnimationHelper.drawGlare(stack, hand, 0.4f, -0.2, 0.09, -0.02, 0.007843138f, 0.8980392f, 0.7019608f, 0f, holder.tickCount, partialTicks, consumer, Mth.m_14179_(partialTicks, holder.pulseIntensityO[1], holder.pulseIntensity[1]));
            AmuletAnimationHelper.drawGlare(stack, hand, 0.4f, -0.2, 0.09, -0.02, 0.9411765f, 0.15294118f, 0.02745098f, hand == InteractionHand.MAIN_HAND ? 270f : 90f, holder.tickCount, partialTicks, consumer, Mth.m_14179_(partialTicks, holder.pulseIntensityO[4], holder.pulseIntensity[4]));
            AmuletAnimationHelper.drawGlare(stack, hand, 0.4f, -0.2, 0.09, -0.02, 0.85882354f, 0.85882354f, 0.85882354f, 180f, holder.tickCount, partialTicks, consumer, Mth.m_14179_(partialTicks, holder.pulseIntensityO[3], holder.pulseIntensity[3]));
            AmuletAnimationHelper.drawGlare(stack, hand, 0.4f, -0.2, 0.09, -0.02, 0.25882354f, 0.8666667f, 0.023529412f, hand == InteractionHand.MAIN_HAND ? 90f : 270f, holder.tickCount, partialTicks, consumer, Mth.m_14179_(partialTicks, holder.pulseIntensityO[2], holder.pulseIntensity[2]));
            stack.m_85837_(0.0, -0.2, -0.07);
        }
    }

    public static void drawGlare(PoseStack stack, InteractionHand hand, float scale, double xOffset, double zOffset, double radius, float r, float g, float b, float degreeOffset, int ticks, float partialTicks, VertexConsumer consumer, float pulseIntensity) {
        stack.m_85836_();
        stack.m_252781_((Quaternionf)Axis.f_252529_.m_252977_(degreeOffset - 30f));
        stack.m_252781_((Quaternionf)Axis.f_252392_.m_252977_(90f));
        Minecraft mc = Minecraft.m_91087_();
        HumanoidArm arm = (HumanoidArm)mc.f_91066_.m_232107_().m_231551_();
        boolean swap = arm == HumanoidArm.RIGHT ? hand == InteractionHand.MAIN_HAND : hand == InteractionHand.OFF_HAND;
        stack.m_85837_(xOffset, radius, swap ? -zOffset : zOffset);
        stack.m_85841_(scale, scale, scale);
        Matrix4f matrix = stack.m_85850_().m_252922_();
        float alpha = Mth.m_14036_(Mth.m_14089_(((float)ticks + degreeOffset + partialTicks) * 0.2f) * pulseIntensity, 0f, 1f);
        if (alpha > 0f) {
            consumer.m_252986_(matrix, 0f, 0f, 0f).m_85950_(r, g, b, alpha).m_7421_(0f, 0f).m_86008_(OverlayTexture.f_118083_).m_85969_(15728880).m_5601_(0f, 1f, 0f).m_5752_();
            consumer.m_252986_(matrix, 0f, 1f, 0f).m_85950_(r, g, b, alpha).m_7421_(0f, 1f).m_86008_(OverlayTexture.f_118083_).m_85969_(15728880).m_5601_(0f, 1f, 0f).m_5752_();
            consumer.m_252986_(matrix, 1f, 1f, 0f).m_85950_(r, g, b, alpha).m_7421_(1f, 1f).m_86008_(OverlayTexture.f_118083_).m_85969_(15728880).m_5601_(0f, 1f, 0f).m_5752_();
            consumer.m_252986_(matrix, 1f, 0f, 0f).m_85950_(r, g, b, alpha).m_7421_(1f, 0f).m_86008_(OverlayTexture.f_118083_).m_85969_(15728880).m_5601_(0f, 1f, 0f).m_5752_();
        }
        stack.m_85849_();
    }

    public static float getPulseIntensity(AbstractClientPlayer player, ClientLevel level, ItemStack stack, String id, int distance) {
        CompoundTag tag = stack.m_41784_();
        if (tag.m_128441_(id + "Pos")) {
            BlockPos pos = NbtUtils.m_129239_(tag.m_128469_(id + "Pos"));
            float angle = (float)(Mth.m_14136_((double)pos.m_123341_() - player.m_20185_(), (double)pos.m_123343_() - player.m_20189_()) * 57.29577951308232);
            float angleDiff = (Mth.m_14177_(-player.f_20885_) - angle + 180f + 360f) % 360f - 180f;
            float value = 1f - Mth.m_14036_(Mth.m_14154_(angleDiff * 0.03f), 0f, 0.8f);
            int dist = tag.m_128451_(id + "Dist");
            if (dist >= 0) {
                return value * Mth.m_14036_(((float)distance - (float)dist) * 0.05f, 0f, 1f);
            }
            return 0f;
        }
        return 0f;
    }

    public static void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.m_91087_();
        if (!mc.m_91104_()) {
            if (mc.f_91074_ != null) {
                InteractionHand[] var2 = InteractionHand.values();
                int var3 = var2.length;
                int var4 = 0;
                while (var4 < var3) {
                    InteractionHand hand = var2[var4];
                    ItemStack item = mc.f_91074_.m_21120_(hand);
                    if (!item.m_150930_((Item)WitherStormModItems.AMULET.get())) {
                        var4++;
                        continue;
                    }
                    AnimationHolder holder = (AnimationHolder)ANIMATIONS.get(hand);
                    if (holder == null) {
                        var4++;
                        continue;
                    }
                    holder.tickCount = holder.tickCount + 1;
                    CompoundTag tag = item.m_41784_();
                    int index = tag.m_128451_("SelectedIndex");
                    float target = AmuletAnimationHelper.getSwapDegrees(hand, index);
                    if (target != holder.targetO) {
                        holder.steps = 16;
                    }
                    holder.animO = holder.anim;
                    if (holder.steps > 0) {
                        holder.anim = holder.anim + Mth.m_14177_(target - holder.anim) / (float)holder.steps;
                        holder.steps = holder.steps - 1;
                    }
                    holder.targetO = target;
                    for (int i = 0; i < holder.pulseIntensity.length; i++) {
                        holder.pulseIntensityO[i] = holder.pulseIntensity[i];
                        holder.pulseIntensity[i] = AmuletAnimationHelper.getPulseIntensity(mc.f_91074_, mc.f_91073_, item, AmuletItem.TRACKING[i], 1000);
                    }
                    var4++;
                }
            }
        }
    }

    public static float getSwapDegrees(InteractionHand hand, int index) {
        if (hand == InteractionHand.OFF_HAND) {
            switch (index) {
                case 1:
                    return 0f;
                case 2:
                    return 90f;
                case 3:
                    return 180f;
                case 4:
                    return 270f;
                default:
                    return 0f;
            }
        }
        if (hand == InteractionHand.MAIN_HAND) {
            switch (index) {
                case 1:
                    return 0f;
                case 2:
                    return 270f;
                case 3:
                    return 180f;
                case 4:
                    return 90f;
                default:
                    return 0f;
            }
        }
        return 0f;
    }
}
