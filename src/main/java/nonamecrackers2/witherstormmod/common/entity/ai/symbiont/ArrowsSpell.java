package nonamecrackers2.witherstormmod.common.entity.ai.symbiont;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SymbiontSpell;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;

public final class ArrowsSpell extends SymbiontSpell {
   public ArrowsSpell(WitheredSymbiontEntity entity, SpellType type) { super(entity, type); }

   @Override public void start(LivingEntity target) {
      projectiles.forEach(Entity::discard);
      projectiles.clear();
   }

   @Override public void cast(LivingEntity target) { }

   @Override public void doCasting(LivingEntity target) {
      if (!(entity.level() instanceof ServerLevel level)) return;
      RandomSource random = entity.getRandom();
      int count = entity.shouldIncreaseDifficulty() ? 6 : 3;
      int timer = entity.shouldIncreaseDifficulty() ? 10 : 20;
      if (entity.tickCount % 4 == 0) {
         for (int i = 0; i < count; i++) {
            Arrow arrow = new Arrow(level, entity, new ItemStack(Items.ARROW), null);
            arrow.setNoGravity(true);
            arrow.setDeltaMovement(random.nextGaussian() * 0.55, random.nextDouble() * 0.75, random.nextGaussian() * 0.55);
            level.addFreshEntity(arrow);
            projectiles.add(arrow);
         }
         entity.playSound(SoundEvents.DISPENSER_DISPENSE, 4.0F, 0.5F + (random.nextFloat() - 0.5F) * 0.1F);
      }
      for (Entity projectile : projectiles) {
         Arrow arrow = (Arrow) projectile;
         if (!arrow.isAlive()) continue;
         if (arrow.tickCount == timer) {
            LivingEntity next = entity.getRandomNearbyTargetOrFallback(target, WitheredSymbiontEntity.TARGET_PREDICATE);
            double x = next.getX() + random.nextGaussian() * 2.0 - arrow.getX();
            double y = next.getY(0.3333) + random.nextGaussian() * 0.5 - arrow.getY();
            double z = next.getZ() + random.nextGaussian() * 2.0 - arrow.getZ();
            arrow.shoot(x, y + Math.sqrt(x * x + z * z) * 0.2, z, 2.5F, 14 - level.getDifficulty().getId() * 4);
            arrow.setNoGravity(false);
            arrow.playSound(SoundEvents.ARROW_SHOOT, 2.0F, 1.0F);
         } else if (arrow.tickCount < timer) {
            SpellEffects.puff(level, arrow, WitherStormModParticleTypes.COMMAND_BLOCK.get(), 0.5, random);
         }
      }
   }

   @Override public void finish() {
      if (entity.level() instanceof ServerLevel level) {
         for (Entity projectile : projectiles) {
            SpellEffects.puff(level, projectile, ParticleTypes.LARGE_SMOKE, 0.5, entity.getRandom());
            projectile.discard();
         }
      }
      projectiles.clear();
   }

   @Override public int getDelay(RandomSource random, float modifier) {
      return Math.max(160, random.nextInt(200)) - Mth.floor(modifier) * 10;
   }
}
