/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import nonamecrackers2.witherstormmod.client.particle.TractorBeamParticle;
import nonamecrackers2.witherstormmod.common.particle.TractorBeamParticleOptions;

public class TractorBeamParticle$Factory
implements ParticleProvider<TractorBeamParticleOptions> {
    private final SpriteSet sprites;

    public TractorBeamParticle$Factory(SpriteSet sprites) {
        this.sprites = sprites;
    }

    public Particle createParticle(TractorBeamParticleOptions options, ClientLevel world, double x, double y, double z, double dX, double dY, double dZ) {
        TractorBeamParticle particle = new TractorBeamParticle(options.storm(), options.head(), world, x, y, z, dX, dY, dZ, this.sprites);
        particle.m_108335_(this.sprites);
        return particle;
    }
}
