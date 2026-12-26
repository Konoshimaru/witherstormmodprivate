package nonamecrackers2.witherstormmod.common.entity.ai.symbiont;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.entity.projectile.SpectralArrow;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SymbiontSpell;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;

public final class ThrowingSpell extends SymbiontSpell {
   public ThrowingSpell(WitheredSymbiontEntity entity, SpellType type) { super(entity, type); }

   @Override public void start(LivingEntity target) { projectiles.clear(); }

   @Override public void cast(LivingEntity target) { }

   @Override public void doCasting(LivingEntity target) {
      if (!(entity.level() instanceof ServerLevel level)) return;
      RandomSource random = entity.getRandom();
      int bound = 24 / Math.max(1, level.getDifficulty().getId());
      if (entity.tickCount % Math.max(2, random.nextInt(bound)) == 0) {
         Projectile projectile = randomProjectile(random.nextInt(5));
         int effect = random.nextInt(8);
         if (projectile instanceof ThrownPotion potion) {
            ItemStack stack = new ItemStack(Items.SPLASH_POTION);
            MobEffectInstance instance = potionEffect(effect);
            stack.set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.of(Potions.WATER), Optional.empty(),
               instance == null ? List.of() : List.of(instance)));
            potion.setItem(stack);
         }
         if (projectile instanceof Arrow arrow && random.nextInt(12) < 6) arrow.addEffect(arrowTip(effect));
         projectile.setNoGravity(true);
         projectile.setPos(entity.getX() + random.nextGaussian() * 5.0, entity.getEyeY() + random.nextDouble() * 10.0 + 2.0,
            entity.getZ() + random.nextGaussian() * 5.0);
         level.addFreshEntity(projectile);
         projectiles.add(projectile);
      }
      for (Entity thrown : projectiles) {
         if (!(thrown instanceof Projectile projectile) || !projectile.isAlive()) continue;
         SpellEffects.puff(level, projectile, WitherStormModParticleTypes.COMMAND_BLOCK.get(), 0.5, random);
         LivingEntity next = entity.getRandomNearbyTargetOrFallback(target, WitheredSymbiontEntity.TARGET_PREDICATE);
         if (projectile.isNoGravity() && projectile instanceof AbstractArrow) {
            projectile.setDeltaMovement(next.position().subtract(projectile.position()).normalize().scale(0.005));
         }
         if (projectile.tickCount == 40) {
            double x = next.getX() - projectile.getX();
            double y = next.getY(0.3333) - projectile.getY();
            double z = next.getZ() - projectile.getZ();
            double distance = Math.sqrt(x * x + z * z);
            boolean potion = projectile instanceof ThrownPotion;
            projectile.setDeltaMovement(Vec3.ZERO);
            projectile.setNoGravity(false);
            projectile.playSound(SoundEvents.ARROW_SHOOT, 4.0F, 1.0F);
            projectile.shoot(x, y + distance * 0.2, z, (float) ((potion ? 0.75 : 1.6) + distance * 0.02),
               potion ? 8.0F : 14 - level.getDifficulty().getId() * 4);
         }
      }
   }

   private Projectile randomProjectile(int kind) {
      return switch (kind) {
         case 0 -> new ThrownPotion(entity.level(), entity);
         case 1 -> new Snowball(entity.level(), entity);
         case 2 -> new Arrow(entity.level(), entity, new ItemStack(Items.ARROW), null);
         case 3 -> new SpectralArrow(entity.level(), entity, new ItemStack(Items.SPECTRAL_ARROW), null);
         default -> new ThrownTrident(entity.level(), entity, new ItemStack(Items.TRIDENT));
      };
   }

   private static MobEffectInstance potionEffect(int kind) {
      return switch (kind) {
         case 0 -> new MobEffectInstance(MobEffects.WITHER, 60, 2);
         case 1 -> new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 400, 2);
         case 2 -> new MobEffectInstance(MobEffects.HUNGER, 100, 1);
         case 3 -> new MobEffectInstance(MobEffects.UNLUCK, 800, 2);
         case 4 -> new MobEffectInstance(MobEffects.WEAKNESS, 100, 1);
         case 5 -> new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1);
         case 6 -> new MobEffectInstance(MobEffects.BLINDNESS, 60);
         default -> null;
      };
   }

   private static MobEffectInstance arrowTip(int kind) {
      return switch (kind) {
         case 0 -> new MobEffectInstance(MobEffects.BLINDNESS, 10, 5);
         case 1 -> new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 8);
         case 2 -> new MobEffectInstance(MobEffects.WEAKNESS, 10, 1);
         case 3 -> new MobEffectInstance(MobEffects.HUNGER, 10, 2);
         case 4 -> new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 10, 3);
         default -> new MobEffectInstance(MobEffects.CONFUSION, 10);
      };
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
      return Math.max(360, random.nextInt(480)) - Mth.floor(modifier) * 10;
   }
}
