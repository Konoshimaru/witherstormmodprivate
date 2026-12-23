/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.mixin;

import net.minecraft.world.entity.monster.Creeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={Creeper.class})
public interface IMixinCreeper {
    @Accessor
    public void setExplosionRadius(int var1);

    @Accessor
    public void setMaxSwell(int var1);
}
