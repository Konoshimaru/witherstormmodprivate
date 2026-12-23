/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={RenderSystem.class})
public interface MixinRenderSystemAccessor {
    @Accessor(value="shaderLightDirections")
    public static Vector3f[] witherstormmod$getShaderLightDirections() {
        throw new UnsupportedOperationException();
    }
}
