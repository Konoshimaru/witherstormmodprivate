package nonamecrackers2.witherstormmod.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherSicknessTracker;
import nonamecrackers2.witherstormmod.common.init.WitherStormModDamageTypes;

public final class WitherSicknessEffect extends MobEffect {
   public WitherSicknessEffect(MobEffectCategory category, int color) {
      super(category, color);
   }

   @Override
   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level().isClientSide && !WitherSicknessTracker.isBeingCured(entity)
            && !WitherSicknessTracker.isImmune(entity)) {
         float damage = entity.getType().is(nonamecrackers2.witherstormmod.common.tags.WitherStormModEntityTags.HIGH_IMMUNITY)
            ? 1.0F : 2.0F;
         entity.hurt(WitherStormModDamageTypes.source(entity.level().registryAccess(),
            WitherStormModDamageTypes.WITHER_SICKNESS), damage);
      }
      return true;
   }

   @Override
   public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
      int interval = 7_200 >> Math.min(amplifier, 12);
      return duration % Math.max(1, interval) == 0;
   }
}
