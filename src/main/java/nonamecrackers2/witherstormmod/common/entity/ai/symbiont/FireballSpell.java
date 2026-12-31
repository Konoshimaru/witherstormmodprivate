package nonamecrackers2.witherstormmod.common.entity.ai.symbiont;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SymbiontSpell;
import nonamecrackers2.witherstormmod.common.entity.FlamingWitherSkullEntity;
import nonamecrackers2.witherstormmod.common.entity.SymbiontDragonFireball;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

/** A ring of one kind of fireball that circles the Symbiont and is thrown one at a time. */
public final class FireballSpell extends SymbiontSpell {
   private final int kind;
   private final int count;

   public FireballSpell(WitheredSymbiontEntity entity, SpellType type) {
      super(entity, type);
      this.kind = entity.getRandom().nextInt(7);
      this.count = switch (kind) {
         case 0 -> 16;
         case 1 -> 6;
         case 2 -> 4;
         default -> 8;
      };
   }

   private AbstractHurtingProjectile make() {
      return switch (kind) {
         case 0 -> new SmallFireball(entity.level(), entity, Vec3.ZERO);
         case 1 -> new SymbiontDragonFireball(entity.level(), entity, Vec3.ZERO);
         case 2 -> new FlamingWitherSkullEntity(entity.level(), entity, 0.0, 0.0, 0.0);
         default -> new LargeFireball(entity.level(), entity, Vec3.ZERO, 1);
      };
   }

   @Override public void start(LivingEntity target) {
      projectiles.clear();
      for (int i = 0; i < count; i++) {
         float angle = Mth.TWO_PI / count * i;
         AbstractHurtingProjectile projectile = make();
         projectile.setPos(entity.getX() + 7.0 * Mth.cos(angle), entity.getEyeY() + 4.0, entity.getZ() + 7.0 * Mth.sin(angle));
         projectile.accelerationPower = 0.0;
         // The reference disables gravity only; launched projectiles must still collide.
         projectile.setNoGravity(true);
         entity.level().addFreshEntity(projectile);
         projectiles.add(projectile);
      }
   }

   @Override public void cast(LivingEntity target) { }

   @Override public void doCasting(LivingEntity target) {
      int size = projectiles.size();
      int elapsed = type.spellTime() - entity.getSpellCastingTime();
      int interval = Math.max(1, type.spellTime() / count);
      for (int i = size - 1; i >= 0; i--) {
         Entity projectile = projectiles.get(i);
         if (!(projectile instanceof AbstractHurtingProjectile ball) || !ball.isAlive()) {
            projectiles.remove(i);
            continue;
         }
         float angle = Mth.TWO_PI / size * i + elapsed * 0.08F;
         Vec3 wanted = new Vec3(entity.getX() + 7.0 * Mth.cos(angle), entity.getEyeY() + 4.0, entity.getZ() + 7.0 * Mth.sin(angle));
         if (elapsed % interval == 0 && i == 0) {
            Vec3 aim = entity.getRandomNearbyTargetOrFallback(target, WitheredSymbiontEntity.TARGET_PREDICATE)
               .getEyePosition().subtract(ball.position()).normalize().scale(0.1);
            ball.playSound(ball instanceof FlamingWitherSkullEntity
               ? WitherStormModSoundEvents.WITHER_STORM_SHOOT.get() : SoundEvents.BLAZE_SHOOT, 4.0F, 1.0F);
            projectiles.remove(i);
            ball.setDeltaMovement(aim);
            ball.accelerationPower = 0.1;
         } else {
            ball.setDeltaMovement(wanted.subtract(ball.position()).normalize().scale(Math.min(1.0, ball.position().distanceTo(wanted))));
         }
         ball.hasImpulse = true;
         ball.hurtMarked = true;
      }
   }

   @Override public void finish() {
      projectiles.forEach(Entity::discard);
      projectiles.clear();
   }

   @Override public int getDelay(RandomSource random, float modifier) {
      return Math.max(400, random.nextInt(520)) - Mth.floor(modifier) * 10;
   }
}
