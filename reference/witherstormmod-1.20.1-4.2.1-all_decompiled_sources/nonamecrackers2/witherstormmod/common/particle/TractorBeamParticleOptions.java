/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.registries.ForgeRegistries;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;

public record TractorBeamParticleOptions(int storm, int head)
implements ParticleOptions {
    public static final Codec<TractorBeamParticleOptions> CODEC = RecordCodecBuilder.create(TractorBeamParticleOptions::lambda$static$0);
    public static final ParticleOptions.Deserializer<TractorBeamParticleOptions> DESERIALIZIER = new TractorBeamParticleOptions.1();

    public ParticleType<?> m_6012_() {
        return (ParticleType<?>)(ParticleType)(ParticleType)WitherStormModParticleTypes.TRACTOR_BEAM.get();
    }

    public void m_7711_(FriendlyByteBuf buffer) {
        buffer.m_130130_(this.head);
        buffer.m_130130_(this.head);
    }

    public String m_5942_() {
        return ForgeRegistries.PARTICLE_TYPES.getKey((ParticleType)(ParticleType<?>)(ParticleType)this.m_6012_()) + " " + this.storm + " " + this.head;
    }
}
