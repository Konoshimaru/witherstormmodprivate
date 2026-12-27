package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Projectile;

/** Shared behavior contract for every original Sickened mob species. */
public interface WitherSickened {
   String CURE_TIMER_KEY = "witherstormmod_cure_time";

   /** Sickened mobs remain persistent while the Golden Apple Stew cure is active. */
   default boolean sickenedRemoveWhenFarAway(double distance) {
      return !((Mob)this).getPersistentData().contains(CURE_TIMER_KEY);
   }

   default boolean sickenedCanAttack(LivingEntity target) {
      return !(target instanceof WitherSickened)
         && !(target instanceof WitherStormEntity)
         && !(target instanceof WitheredSymbiontEntity);
   }

   default boolean sickenedCanBeHurt(DamageSource source, float amount) {
      Entity direct = source.getDirectEntity();
      if ((direct instanceof AbstractHurtingProjectile || direct instanceof AbstractArrow)
            && direct instanceof Projectile projectile
            && projectile.getOwner() instanceof WitherSickened) {
         return false;
      }
      return true;
   }

   default boolean sickenedAddEffect(MobEffectInstance effect, Entity source) {
      return !effect.is(MobEffects.WITHER);
   }

   default void addWitherToTarget(Entity target) {
      Mob mob = (Mob)this;
      if (mob.getMainHandItem().isEmpty() && target instanceof LivingEntity living) {
         int duration = 120 * (int)mob.level().getCurrentDifficultyAt(mob.blockPosition()).getEffectiveDifficulty();
         if (duration > 0) {
            living.addEffect(new MobEffectInstance(MobEffects.WITHER, duration), mob);
         }
      }
   }
}
