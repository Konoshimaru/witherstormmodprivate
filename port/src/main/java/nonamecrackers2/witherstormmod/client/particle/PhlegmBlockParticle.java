package nonamecrackers2.witherstormmod.client.particle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
public class PhlegmBlockParticle extends SimpleAnimatedParticle {
 protected PhlegmBlockParticle(ClientLevel level,double x,double y,double z,double dx,double dy,double dz,SpriteSet sprites) {
  super(level,x,y,z,sprites,0.0F); this.xd=dx; this.yd=dy; this.zd=dz; this.lifetime=45; this.quadSize=0.1F*this.random.nextFloat(); this.hasPhysics=false; this.setSpriteFromAge(sprites);
 }
 @Override public ParticleRenderType getRenderType(){ return ParticleRenderType.PARTICLE_SHEET_OPAQUE; }
 public static class Provider implements ParticleProvider<SimpleParticleType> {
  private final SpriteSet sprites; public Provider(SpriteSet sprites){this.sprites=sprites;}
  @Override public Particle createParticle(SimpleParticleType type,ClientLevel level,double x,double y,double z,double dx,double dy,double dz){
   PhlegmBlockParticle p=new PhlegmBlockParticle(level,x,y,z,dx,dy,dz,sprites); p.pickSprite(sprites); return p;
  }
 }
}