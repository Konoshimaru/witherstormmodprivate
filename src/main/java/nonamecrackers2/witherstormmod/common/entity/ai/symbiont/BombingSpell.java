package nonamecrackers2.witherstormmod.common.entity.ai.symbiont;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SymbiontSpell;
import nonamecrackers2.witherstormmod.common.entity.SickenedCreeper;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;

public final class BombingSpell extends SymbiontSpell {
   public BombingSpell(WitheredSymbiontEntity entity, SpellType type) { super(entity, type); }

   @Override public void start(LivingEntity target) {
      RandomSource random = entity.getRandom();
      SickenedCreeper creeper = WitherStormModEntityTypes.SICKENED_CREEPER.get().create(entity.level());
      if (creeper == null) return;
      creeper.setNoGravity(true);
      creeper.setPos(entity.getX() + random.nextGaussian(), entity.getEyeY() + 1.0, entity.getZ() + random.nextGaussian());
      creeper.setDeltaMovement(0.0, random.nextDouble() * 0.07, 0.0);
      entity.level().addFreshEntity(creeper);
      projectiles.add(creeper);
      creeper.setTarget(target);
      entity.playSound(SoundEvents.CREEPER_HURT, 4.0F, 0.75F);
   }

   @Override public void cast(LivingEntity target) {
      for (Entity projectile : projectiles) {
         SickenedCreeper creeper = (SickenedCreeper) projectile;
         LivingEntity next = entity.getRandomNearbyTargetOrFallback(target, WitheredSymbiontEntity.TARGET_PREDICATE);
         double x = next.getX() - creeper.getX();
         double y = entity.getRandom().nextGaussian() * 4.0 + next.getY(0.34) - creeper.getY();
         double z = next.getZ() - creeper.getZ();
         double distance = Math.max(0.1, Math.sqrt(x * x + y * y + z * z));
         creeper.setDeltaMovement(x / (distance * 0.3), y / (distance * 0.25) + 1.0, z / (distance * 0.3));
         creeper.setNoGravity(false);
         creeper.setTarget(next);
         creeper.ignite();
      }
      entity.playSound(SoundEvents.CREEPER_PRIMED, 4.0F, 1.0F);
   }

   @Override public void doCasting(LivingEntity target) {
      if (!(entity.level() instanceof ServerLevel level)) return;
      for (Entity creeper : projectiles) {
         if (!creeper.isAlive()) continue;
         SpellEffects.puff(level, creeper, WitherStormModParticleTypes.COMMAND_BLOCK.get(), 1.0, entity.getRandom());
         level.sendParticles(ParticleTypes.LARGE_SMOKE, creeper.getX(), creeper.getY(), creeper.getZ(), 1, 0.1, 0.1, 0.1, 0.01);
      }
   }

   @Override public void finish() {
      if (entity.getTarget() == null) projectiles.forEach(Entity::discard);
      projectiles.clear();
   }

   @Override public int getDelay(RandomSource random, float modifier) {
      return Math.max(360, random.nextInt(600)) - Mth.floor(modifier) * 10;
   }
}
