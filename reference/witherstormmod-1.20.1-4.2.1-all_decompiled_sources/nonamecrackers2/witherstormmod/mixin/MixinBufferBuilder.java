/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.mixin;

import com.mojang.blaze3d.vertex.BufferBuilder;
import java.nio.ByteBuffer;
import javax.annotation.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={BufferBuilder.class})
public interface MixinBufferBuilder {
    @Accessor(value="buffer")
    public ByteBuffer witherstormmod$getBuffer();

    @Accessor(value="buffer")
    public void witherstormmod$setBuffer(@Nullable ByteBuffer var1);
}
