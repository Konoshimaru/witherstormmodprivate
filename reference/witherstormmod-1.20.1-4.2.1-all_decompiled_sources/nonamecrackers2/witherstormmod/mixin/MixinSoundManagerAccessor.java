/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.mixin;

import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={SoundManager.class})
public interface MixinSoundManagerAccessor {
    @Accessor(value="soundEngine")
    public SoundEngine witherstormmod$getSoundEngine();
}
