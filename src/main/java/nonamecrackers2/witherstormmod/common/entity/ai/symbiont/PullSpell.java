package nonamecrackers2.witherstormmod.common.entity.ai.symbiont;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SymbiontSpell;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;

public final class PullSpell extends SymbiontSpell {
   public PullSpell(WitheredSymbiontEntity entity, SpellType type) { super(entity, type); }
   @Override public void cast(LivingEntity target) { }
   @Override public void doCasting(LivingEntity target) {
      if (!(entity.level() instanceof ServerLevel level)) return;
      for (LivingEntity nearby : entity.getNearbyTargets(WitheredSymbiontEntity.MOB_TARGET_PREDICATE).toList()) {
         if (!nearby.isAlive() || nearby == entity) continue;
         Vec3 delta = entity.position().subtract(nearby.position()).normalize().scale(0.1D);
         if (nearby.distanceTo(entity) < 3.0F) {
            entity.breakSpell();
            return;
         }
         Vec3 motion = new Vec3(delta.x, nearby.getDeltaMovement().y, delta.z);
         nearby.setDeltaMovement(motion);
         nearby.hurtMarked = true;
         double x = nearby.getX() + entity.getRandom().nextGaussian() * nearby.getBbWidth() * 0.4D;
         double y = nearby.getY() + nearby.getBbHeight() * 0.5D + entity.getRandom().nextGaussian() * nearby.getBbHeight() * 0.4D;
         double z = nearby.getZ() + entity.getRandom().nextGaussian() * nearby.getBbWidth() * 0.4D;
         Vec3 particle = entity.position().subtract(x, y, z).normalize().scale(0.1D);
         level.sendParticles(WitherStormModParticleTypes.COMMAND_BLOCK.get(), x, y, z, 0,
            particle.x, particle.y, particle.z, 1.0D);
      }
   }
   @Override public int getDelay(RandomSource random, float modifier) {
      return Math.max(340, random.nextInt(420)) - Mth.floor(modifier) * 10;
   }
}
