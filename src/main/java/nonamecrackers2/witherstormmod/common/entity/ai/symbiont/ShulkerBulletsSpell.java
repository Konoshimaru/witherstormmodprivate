package nonamecrackers2.witherstormmod.common.entity.ai.symbiont;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SymbiontSpell;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;

public final class ShulkerBulletsSpell extends SymbiontSpell {
   public ShulkerBulletsSpell(WitheredSymbiontEntity entity, SpellType type) { super(entity, type); }

   @Override public void start(LivingEntity target) {
      projectiles.clear();
      int amount = entity.shouldIncreaseDifficulty() ? 6 : 5;
      for (int i = 0; i < amount; i++) {
         float angle = Mth.TWO_PI / amount * i;
         ShulkerBullet bullet = new ShulkerBullet(EntityType.SHULKER_BULLET, entity.level());
         bullet.moveTo(entity.getX() + 5.0 * Mth.cos(angle), entity.getEyeY(), entity.getZ() + 5.0 * Mth.sin(angle));
         bullet.setNoGravity(true);
         bullet.setOwner(entity);
         entity.level().addFreshEntity(bullet);
         projectiles.add(bullet);
      }
   }

   /** Vanilla only takes a target in the constructor, so each orbiting bullet is swapped for a homing one. */
   @Override public void cast(LivingEntity target) {
      for (Entity orbiting : projectiles) {
         if (!orbiting.isAlive()) continue;
         LivingEntity next = entity.getRandomNearbyTargetOrFallback(target, WitheredSymbiontEntity.TARGET_PREDICATE);
         ShulkerBullet bullet = new ShulkerBullet(entity.level(), entity, next, Direction.Axis.Y);
         bullet.moveTo(orbiting.getX(), orbiting.getY(), orbiting.getZ());
         orbiting.discard();
         entity.level().addFreshEntity(bullet);
      }
      entity.playSound(SoundEvents.SHULKER_SHOOT, 4.0F, 1.0F);
      projectiles.clear();
   }

   @Override public void doCasting(LivingEntity target) {
      int size = projectiles.size();
      int elapsed = type.spellTime() - entity.getSpellCastingTime();
      for (int i = 0; i < size; i++) {
         Entity bullet = projectiles.get(i);
         if (!bullet.isAlive()) continue;
         float angle = Mth.TWO_PI / size * i + elapsed * 0.1F;
         Vec3 wanted = new Vec3(entity.getX() + 5.0 * Mth.cos(angle), entity.getEyeY(), entity.getZ() + 5.0 * Mth.sin(angle));
         double distance = bullet.position().distanceTo(wanted);
         bullet.setDeltaMovement(wanted.subtract(bullet.position()).normalize().scale(distance));
         BlockPos.betweenClosedStream(bullet.getBoundingBox().inflate(1.0)).forEach(pos -> {
            if (bullet.level().getBlockState(pos).getDestroySpeed(bullet.level(), pos) >= 0) bullet.level().destroyBlock(pos, true);
         });
      }
   }

   @Override public int getDelay(RandomSource random, float modifier) {
      return Math.max(500, random.nextInt(620)) - Mth.floor(modifier) * 10;
   }
}
