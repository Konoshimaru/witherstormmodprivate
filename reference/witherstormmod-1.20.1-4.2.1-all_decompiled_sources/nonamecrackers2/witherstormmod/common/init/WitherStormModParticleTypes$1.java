/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.init;

import com.mojang.serialization.Codec;
import java.util.function.Function;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;

class WitherStormModParticleTypes$1
extends ParticleType<T> {
    final /* synthetic */ Function val$codecGetter;

    WitherStormModParticleTypes$1(boolean p_123740_, ParticleOptions.Deserializer p_123741_, Function function) {
        super(p_123740_, p_123741_);
        /* bytecode field initialization before constructor call normalized for Java source */
        this.val$codecGetter = function;
    }

    public Codec<T> m_7652_() {
        return (Codec<T>)(Codec)(Codec)this.val$codecGetter.apply(this);
    }
}
