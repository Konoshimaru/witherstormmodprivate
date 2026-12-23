/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.mixin;

import java.util.List;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={AreaEffectCloud.class})
public interface MixinAreaEffectCloud {
    @Accessor(value="effects")
    public List<MobEffectInstance> witherstormmod$getEffects();
}
