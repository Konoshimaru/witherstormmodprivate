package nonamecrackers2.witherstormmod.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LivingEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherSicknessTracker;
import nonamecrackers2.witherstormmod.common.init.WitherStormModDamageTypes;

public final class WitherSicknessEffect extends MobEffect {
   private static final ResourceLocation MAX_HEALTH_MODIFIER =
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_sickness_max_health");
   public WitherSicknessEffect(MobEffectCategory category, int color) {
      super(category, color);
      this.addAttributeModifier(Attributes.MAX_HEALTH, MAX_HEALTH_MODIFIER, 0.0D, AttributeModifier.Operation.ADD_VALUE);
   }

   @Override
   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level().isClientSide && !WitherSicknessTracker.isBeingCured(entity)
            && !WitherSicknessTracker.isImmune(entity)) {
         float damage = entity.getType().is(nonamecrackers2.witherstormmod.common.tags.WitherStormModEntityTags.HIGH_IMMUNITY)
            ? 1.0F : 2.0F;
         entity.hurt(WitherStormModDamageTypes.source(entity.level().registryAccess(),
            WitherStormModDamageTypes.WITHER_SICKNESS), damage);
         this.reduceMaximumHealth(entity);
      }
      return true;
   }

   private void reduceMaximumHealth(LivingEntity entity) {
      AttributeInstance maximumHealth = entity.getAttributes().getInstance(Attributes.MAX_HEALTH);
      if (maximumHealth == null) {
         return;
      }

      AttributeModifier modifier = maximumHealth.getModifier(MAX_HEALTH_MODIFIER);
      if (modifier == null) {
         return;
      }

      double minimumModifier = -entity.getAttributeBaseValue(Attributes.MAX_HEALTH) + 1.0D;
      double reducedAmount = Math.max(minimumModifier, modifier.amount() - 0.5D);
      if (reducedAmount >= modifier.amount()) {
         return;
      }

      maximumHealth.removeModifier(MAX_HEALTH_MODIFIER);
      maximumHealth.addPermanentModifier(
         new AttributeModifier(MAX_HEALTH_MODIFIER, reducedAmount, modifier.operation()));
   }

   /**
    * The original effect's curative-item list is empty; do not let milk or other
    * default NeoForge cures remove Wither Sickness.
    */
   @Override
   public void fillEffectCures(java.util.Set<net.neoforged.neoforge.common.EffectCure> cures,
         net.minecraft.world.effect.MobEffectInstance effectInstance) {
      cures.clear();
   }

   @Override
   public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
      int interval = 7_200 >> Math.min(amplifier, 12);
      return duration % Math.max(1, interval) == 0;
   }
}
