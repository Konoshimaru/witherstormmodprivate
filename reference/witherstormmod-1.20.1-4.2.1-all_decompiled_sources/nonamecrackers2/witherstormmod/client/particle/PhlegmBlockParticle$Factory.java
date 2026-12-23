/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import nonamecrackers2.witherstormmod.client.particle.PhlegmBlockParticle;

public class PhlegmBlockParticle$Factory
implements ParticleProvider<SimpleParticleType> {
    private final SpriteSet sprites;

    public PhlegmBlockParticle$Factory(SpriteSet sprites) {
        this.sprites = sprites;
    }

    public Particle createParticle(SimpleParticleType type, ClientLevel world, double x, double y, double z, double dX, double dY, double dZ) {
        PhlegmBlockParticle particle = new PhlegmBlockParticle(world, x, y, z, dX, dY, dZ, this.sprites);
        particle.m_108335_(this.sprites);
        return particle;
    }
}
