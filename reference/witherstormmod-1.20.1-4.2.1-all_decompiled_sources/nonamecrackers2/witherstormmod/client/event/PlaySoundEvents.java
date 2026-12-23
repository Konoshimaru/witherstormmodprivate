/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.event;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraftforge.event.PlayLevelSoundEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.util.WorldUtil;

public class PlaySoundEvents {
    @SubscribeEvent
    public static void onPlaySound(PlayLevelSoundEvent event) {
        if (event.getLevel().f_46443_) {
            if (((Boolean)WitherStormModConfig.SERVER.occludeSoundsUnderground.get()).booleanValue()) {
                Holder<SoundEvent> sound = (Holder<SoundEvent>)(Holder)event.getSound();
                LocalPlayer player = Minecraft.m_91087_().f_91074_;
                if (!WorldUtil.isInAnOpenArea(player)) {
                    float original = event.getOriginalVolume();
                    float volume = original * ((20f - Mth.m_14036_((float)-player.m_20186_() + 40f, 0f, 20f)) / 20f) * 0.5f;
                    if (WitherStormEntity.isOccludedSound((SoundEvent)sound.get())) {
                        event.setNewVolume(volume);
                    }
                }
            }
        }
    }
}
