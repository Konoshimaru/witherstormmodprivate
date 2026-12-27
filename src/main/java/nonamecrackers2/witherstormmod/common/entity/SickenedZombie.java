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
import net.minecraft.world.entity.monster.Zombie;

public class SickenedZombie extends Zombie implements WitherSickened {
   public SickenedZombie(EntityType<? extends SickenedZombie> type, Level level) {
      super(type, level);
   }

   @Override
   public MobType getMobType() {
      return WitherStormModMobTypes.SICKENED;
   }

   public static AttributeSupplier.Builder createSickenedAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 24.0)
         .add(Attributes.FOLLOW_RANGE, 48.0)
         .add(Attributes.MOVEMENT_SPEED, 0.28)
         .add(Attributes.ATTACK_DAMAGE, 3.5)
         .add(Attributes.ARMOR, 2.2)
         .add(Attributes.SPAWN_REINFORCEMENTS_CHANCE);
   }

   @Override
   public boolean isSunSensitive() {
      return false;
   }

   @Override
   public boolean convertsInWater() {
      return false;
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
