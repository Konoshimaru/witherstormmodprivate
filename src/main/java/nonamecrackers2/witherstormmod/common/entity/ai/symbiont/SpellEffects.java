package nonamecrackers2.witherstormmod.common.entity.ai.symbiont;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SymbiontSpell;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;

/** The puff the original draws around a spell's projectiles. */
final class SpellEffects {
   private SpellEffects() {
   }

   static void puff(ServerLevel level, Entity projectile, ParticleOptions particle, double spread, RandomSource random) {
      Vec3 from = new Vec3(projectile.getX() + random.nextGaussian() * spread, projectile.getEyeY() + random.nextGaussian() * spread,
         projectile.getZ() + random.nextGaussian() * spread);
      Vec3 delta = projectile.getEyePosition().subtract(from).normalize().scale(0.1);
      level.sendParticles(particle, from.x, from.y, from.z, 0, delta.x, delta.y, delta.z, 1.0);
   }
}
