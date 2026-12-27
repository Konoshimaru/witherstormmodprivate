/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.mixin;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.MusicManager;
import nonamecrackers2.witherstormmod.client.audio.bosstheme.BossThemeManager;
import nonamecrackers2.witherstormmod.client.init.WitherStormModClientCapabilities;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={MusicManager.class})
public abstract class MixinMusicManager {
    @Final
    @Shadow
    private Minecraft f_120178_;
    @Shadow
    @Nullable
    private SoundInstance f_120179_;

    @Inject(method={"tick"}, at={@At(value="HEAD")}, cancellable=true)
    public void witherstormmod$stopCurrentMusicIfBossMusicPlaying_tick(CallbackInfo ci) {
        if (WitherStormModConfig.CLIENT_SPEC.isLoaded()) {
            if (!((Boolean)WitherStormModConfig.CLIENT.playMinecraftMusic.get()).booleanValue()) {
                if (this.f_120179_ != null) {
                    this.m_120186_();
                }
                ci.cancel();
            }
        }
        ClientLevel level = this.f_120178_.f_91073_;
        if (level != null) {
            BossThemeManager manager = (BossThemeManager)level.getCapability(WitherStormModClientCapabilities.BOSS_THEME_MANAGER).orElse(null);
            if (manager != null) {
                if (manager.isPlaying()) {
                    if (this.f_120179_ != null) {
                        this.m_120186_();
                    }
                    ci.cancel();
                }
            }
        }
    }

    @Shadow
    public abstract void m_120186_();
}
