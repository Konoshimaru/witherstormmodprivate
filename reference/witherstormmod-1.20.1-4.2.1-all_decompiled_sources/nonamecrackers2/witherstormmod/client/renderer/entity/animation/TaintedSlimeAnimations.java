/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity.animation;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public class TaintedSlimeAnimations {
    public static final AnimationDefinition MODEL_IDLE;

    static {
        Keyframe[] tmp0 = new Keyframe[5];
        tmp0[0] = new Keyframe(0f, KeyframeAnimations.m_253186_(0f, 0f, 0f), AnimationChannel.Interpolations.f_232230_);
        tmp0[1] = new Keyframe(2f, KeyframeAnimations.m_253186_(15f, 90f, 0f), AnimationChannel.Interpolations.f_232230_);
        tmp0[2] = new Keyframe(4f, KeyframeAnimations.m_253186_(30f, 180f, 30f), AnimationChannel.Interpolations.f_232230_);
        tmp0[3] = new Keyframe(6f, KeyframeAnimations.m_253186_(0f, 270f, 15f), AnimationChannel.Interpolations.f_232230_);
        tmp0[4] = new Keyframe(8f, KeyframeAnimations.m_253186_(0f, 360f, 0f), AnimationChannel.Interpolations.f_232230_);
        Keyframe[] tmp1 = new Keyframe[3];
        tmp1[0] = new Keyframe(2f, KeyframeAnimations.m_253004_(0.949999988079071, 0.949999988079071, 0.949999988079071), AnimationChannel.Interpolations.f_232230_);
        tmp1[1] = new Keyframe(4f, KeyframeAnimations.m_253004_(0.8500000238418579, 0.8500000238418579, 0.8500000238418579), AnimationChannel.Interpolations.f_232230_);
        tmp1[2] = new Keyframe(6f, KeyframeAnimations.m_253004_(0.949999988079071, 0.949999988079071, 0.949999988079071), AnimationChannel.Interpolations.f_232230_);
        MODEL_IDLE = AnimationDefinition.Builder.m_232275_(8.125f).m_232274_().m_232279_("bone", new AnimationChannel(AnimationChannel.Targets.f_232251_, tmp0)).m_232279_("bone", new AnimationChannel(AnimationChannel.Targets.f_232252_, tmp1)).m_232282_();
    }
}
