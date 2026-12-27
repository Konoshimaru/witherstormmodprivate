package nonamecrackers2.witherstormmod.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.api.common.entity.WitherStormBase;
import nonamecrackers2.witherstormmod.common.particle.TractorBeamParticleOptions;
import nonamecrackers2.witherstormmod.common.util.TractorBeamHelper;

/** A client-only mote attached to one Storm head's active tractor beam. */
public final class TractorBeamParticle extends SimpleAnimatedParticle {
   private final int stormId;
   private final int head;
   private Vec3 currentPosition;

   public TractorBeamParticle(int stormId, int head, ClientLevel level,
         double x, double y, double z, double dx, double dy, double dz, SpriteSet sprites) {
      super(level, x, y, z, sprites, 0.0F);
      this.stormId = stormId;
      this.head = head;
      this.xd = dx;
      this.yd = dy;
      this.zd = dz;
      this.friction = 1.0F;
      this.lifetime = 20 + this.random.nextInt(30);
      this.quadSize = 0.1F;
      this.hasPhysics = false;
      this.currentPosition = new Vec3(x, y, z);
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_LIT;
   }

   @Override
   public void tick() {
      super.tick();
      this.currentPosition = new Vec3(this.x, this.y, this.z);
      if (!this.isInsideOwningBeam()) {
         this.remove();
      }
   }

   private boolean isInsideOwningBeam() {
      Entity entity = this.level.getEntity(this.stormId);
      return entity instanceof WitherStormBase storm
         && TractorBeamHelper.isInsideTractorBeam(this.currentPosition, storm, 4.0D, this.head);
   }

   public static final class Provider implements ParticleProvider<TractorBeamParticleOptions> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      @Override
      public Particle createParticle(TractorBeamParticleOptions options, ClientLevel level,
            double x, double y, double z, double dx, double dy, double dz) {
         TractorBeamParticle particle = new TractorBeamParticle(
            options.storm(), options.head(), level, x, y, z, dx, dy, dz, this.sprites
         );
         particle.pickSprite(this.sprites);
         return particle;
      }
   }
}
