/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.particle;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import nonamecrackers2.witherstormmod.common.particle.TractorBeamParticleOptions;

class TractorBeamParticleOptions$1
implements ParticleOptions.Deserializer<TractorBeamParticleOptions> {
    TractorBeamParticleOptions$1() {
    }

    public TractorBeamParticleOptions fromCommand(ParticleType<TractorBeamParticleOptions> type, StringReader reader) throws CommandSyntaxException {
        return new TractorBeamParticleOptions(reader.readInt(), reader.readInt());
    }

    public TractorBeamParticleOptions fromNetwork(ParticleType<TractorBeamParticleOptions> type, FriendlyByteBuf buffer) {
        return new TractorBeamParticleOptions(buffer.m_130242_(), buffer.m_130242_());
    }
}
