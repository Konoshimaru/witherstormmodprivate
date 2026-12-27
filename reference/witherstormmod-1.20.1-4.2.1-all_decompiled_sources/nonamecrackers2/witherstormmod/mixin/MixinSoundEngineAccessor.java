/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.mixin;

import java.util.List;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={SoundEngine.class})
public interface MixinSoundEngineAccessor {
    @Accessor(value="queuedTickableSounds")
    public List<TickableSoundInstance> witherstormmod$getQueuedTickableSounds();
}
