/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.capability;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;

public class PlayerCameraShaker {
    private final LocalPlayer player;
    private float xShake;
    private float yShake;
    private float xShakeO;
    private float yShakeO;
    private float duration;
    private float initialDuration;
    private float power;

    public PlayerCameraShaker(LocalPlayer player) {
        this.player = player;
    }

    public void tick() {
        this.xShakeO = this.xShake;
        this.yShakeO = this.yShake;
        if (((Boolean)WitherStormModConfig.CLIENT.cameraShakeEffects.get()).booleanValue()) {
            if (this.duration > 0f) {
                float power;
                if (this.player.m_20096_()) {
                    power = this.power;
                } else {
                    power = 0f;
                }
                this.xShake = power * (this.player.m_217043_().m_188501_() * 2f - 1f) * this.getDurationPercentage();
                this.yShake = power * (this.player.m_217043_().m_188501_() * 2f - 1f) * this.getDurationPercentage();
                this.duration = this.duration - 1f;
            }
        }
    }

    public void shake(float duration, float power) {
        if (((Boolean)WitherStormModConfig.CLIENT.cameraShakeEffects.get()).booleanValue()) {
            this.initialDuration = duration;
            this.duration = duration;
            this.power = power;
        }
    }

    public float getXShake(float partialTicks) {
        return Mth.m_14179_(partialTicks, this.xShakeO, this.xShake);
    }

    public float getYShake(float partialTicks) {
        return Mth.m_14179_(partialTicks, this.yShakeO, this.yShake);
    }

    private float getDurationPercentage() {
        return this.duration / this.initialDuration;
    }
}
