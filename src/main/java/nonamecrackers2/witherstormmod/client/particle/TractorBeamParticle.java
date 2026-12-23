package nonamecrackers2.witherstormmod.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;

/** Translucent tractor-beam mote using the original beam particle sprite. */
public final class TractorBeamParticle extends SimpleAnimatedParticle {
   public TractorBeamParticle(ClientLevel level, double x, double y, double z,
         double dx, double dy, double dz, SpriteSet sprites) {
      super(level, x, y, z, sprites, 0.0F);
      this.xd = dx;
      this.yd = dy;
      this.zd = dz;
      this.lifetime = 10 + this.random.nextInt(7);
      this.quadSize = 0.12F + this.random.nextFloat() * 0.1F;
      this.hasPhysics = false;
      this.friction = 0.98F;
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   public static final class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      @Override
      public Particle createParticle(SimpleParticleType type, ClientLevel level,
            double x, double y, double z, double dx, double dy, double dz) {
         TractorBeamParticle particle = new TractorBeamParticle(level, x, y, z, dx, dy, dz, this.sprites);
         particle.pickSprite(this.sprites);
         return particle;
      }
   }
}
