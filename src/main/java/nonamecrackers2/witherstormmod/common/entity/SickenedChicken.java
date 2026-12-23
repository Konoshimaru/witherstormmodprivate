package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class SickenedChicken extends Monster implements WitherSickened {
   public SickenedChicken(EntityType<? extends SickenedChicken> type, Level level) {
      super(type, level);
   }

   public static AttributeSupplier.Builder createSickenedAttributes() {
      // Attack damage is not in the original attribute list; 3.0 is a stand-in.
      return Monster.createMonsterAttributes().add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.MAX_HEALTH, 16.0)
         .add(Attributes.FOLLOW_RANGE, 24.0);
   }

   @Override
   protected void registerGoals() {
      goalSelector.addGoal(0, new FloatGoal(this));
      goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, false));
      goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
      goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
      targetSelector.addGoal(1, new HurtByTargetGoal(this));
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

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.CHICKEN_AMBIENT;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.CHICKEN_HURT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.CHICKEN_DEATH;
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (!onGround() && getDeltaMovement().y < 0.0) {
         setDeltaMovement(getDeltaMovement().multiply(1.0, 0.6, 1.0));
      }
   }

   @Override
   public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
      return false;
   }
}
