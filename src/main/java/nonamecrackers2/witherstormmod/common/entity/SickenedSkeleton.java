package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.world.entity.MobType;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMobTypes;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.monster.AbstractSkeleton;

public class SickenedSkeleton extends AbstractSkeleton implements WitherSickened {
   public SickenedSkeleton(EntityType<? extends SickenedSkeleton> type, Level level) {
      super(type, level);
   }

   @Override
   public MobType getMobType() {
      return WitherStormModMobTypes.SICKENED;
   }

   public static AttributeSupplier.Builder createSickenedAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 24.0).add(Attributes.MOVEMENT_SPEED, 0.28);
   }

   @Override
   public boolean isSunBurnTick() {
      return false;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.SKELETON_AMBIENT;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.SKELETON_HURT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.SKELETON_DEATH;
   }

   @Override
   protected SoundEvent getStepSound() {
      return SoundEvents.SKELETON_STEP;
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
      this.targetSelector.addGoal(3, new nonamecrackers2.witherstormmod.common.entity.goal.SickenedMobsAttackGoal(this));
   }

   @Override
   public boolean doHurtTarget(Entity target) {
      boolean hit = super.doHurtTarget(target);
      if (hit && getMainHandItem().isEmpty() && target instanceof LivingEntity living) {
         living.addEffect(new MobEffectInstance(MobEffects.WITHER, 120 * (int) level().getCurrentDifficultyAt(blockPosition()).getEffectiveDifficulty()), this);
      }
      return hit;
   }
   /** Original default Sickened pitch: 1.35 for babies and 0.85 for adults. */
   @Override
   public float getVoicePitch() {
      float basePitch = this.isBaby() ? 1.35F : 0.85F;
      return (this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 0.2F + basePitch;
   }
   /** Preserve the original despawn rule while a cure is active. */
   @Override
   public boolean removeWhenFarAway(double distance) {
      return this.sickenedRemoveWhenFarAway(distance);
   }
}
