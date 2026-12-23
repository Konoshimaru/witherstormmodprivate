package nonamecrackers2.witherstormmod.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;

/** Animated command-block debris/glow particle using the four original sprite variants. */
public final class CommandBlockParticle extends SimpleAnimatedParticle {
   public CommandBlockParticle(ClientLevel level, double x, double y, double z,
         double dx, double dy, double dz, SpriteSet sprites) {
      super(level, x, y, z, sprites, 0.0F);
      this.xd = dx;
      this.yd = dy;
      this.zd = dz;
      this.lifetime = 18 + this.random.nextInt(13);
      this.quadSize = 0.08F + this.random.nextFloat() * 0.12F;
      this.hasPhysics = false;
      this.friction = 0.96F;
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
         CommandBlockParticle particle = new CommandBlockParticle(level, x, y, z, dx, dy, dz, this.sprites);
         particle.pickSprite(this.sprites);
         return particle;
      }
   }
}
