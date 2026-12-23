package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Sickened Goat using the original species attributes and non-breeding persistence. */
public class SickenedGoat extends Goat implements WitherSickened, Enemy {
   public SickenedGoat(EntityType<? extends SickenedGoat> type, Level level) {
      super(type, level);
   }

   public static AttributeSupplier.Builder createSickenedAttributes() {
      return Mob.createMobAttributes()
         .add(Attributes.MAX_HEALTH, 20.0D)
         .add(Attributes.MOVEMENT_SPEED, 0.2D)
         .add(Attributes.ATTACK_DAMAGE, 2.0D)
         .add(Attributes.FOLLOW_RANGE, 24.0D);
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, false));
      this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
      this.targetSelector.addGoal(3, new nonamecrackers2.witherstormmod.common.entity.goal.SickenedMobsAttackGoal(this));
   }

   @Override
   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   @Override
   public boolean isFood(ItemStack stack) {
      return false;
   }

   @Override
   public Goat getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
      return null;
   }
   @Override
   public boolean canAttack(net.minecraft.world.entity.LivingEntity target) {
      return super.canAttack(target) && this.sickenedCanAttack(target);
   }

   @Override
   public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
      return this.sickenedCanBeHurt(source, amount) && super.hurt(source, amount);
   }

   @Override
   public net.minecraft.world.entity.MobType getMobType() {
      return nonamecrackers2.witherstormmod.common.init.WitherStormModMobTypes.SICKENED;
   }

}
