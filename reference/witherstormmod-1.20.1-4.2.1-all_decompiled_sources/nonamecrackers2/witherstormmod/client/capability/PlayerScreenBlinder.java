/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.capability;

import net.minecraft.util.Mth;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;

public class PlayerScreenBlinder {
    private int duration;
    private int fadeInDuration;
    private int fadeOutDuration;
    private float fade;
    private float fadeO;

    public void tick() {
        this.fadeO = this.fade;
        if (((Boolean)WitherStormModConfig.CLIENT.blindingEffects.get()).booleanValue()) {
            if (this.fadeInDuration > 0) {
                this.fade = this.fade + (1f - this.fade) / (float)this.fadeInDuration;
                this.fadeInDuration = this.fadeInDuration - 1;
            } else {
                if (this.duration > 0) {
                    this.duration = this.duration - 1;
                } else {
                    if (this.fadeOutDuration > 0) {
                        this.fade = this.fade + (0f - this.fade) / (float)this.fadeOutDuration;
                        this.fadeOutDuration = this.fadeOutDuration - 1;
                    }
                }
            }
        }
    }

    public float getFade(float partialTicks) {
        return Mth.m_14179_(partialTicks, this.fadeO, this.fade);
    }

    public void blind(int duration, int fadeInDuration, int fadeOutDuration) {
        if (((Boolean)WitherStormModConfig.CLIENT.cameraShakeEffects.get()).booleanValue()) {
            this.duration = duration;
            this.fadeInDuration = fadeInDuration;
            this.fadeOutDuration = fadeOutDuration;
        }
    }
}
