package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.animal.Bee;

/**
 * NeoForge entity wrapper for the original SickenedBee variant.
 * It inherits the matching vanilla species model and base behaviour; the original
 * special goals, infection modifiers and species-specific AI remain to be ported.
 */
public class SickenedBee extends Bee implements WitherSickened, Enemy {
   public SickenedBee(EntityType<? extends SickenedBee> type, Level level) {
      super(type, level);
   }

   public static AttributeSupplier.Builder createSickenedAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MOVEMENT_SPEED, 0.3)
         .add(Attributes.MAX_HEALTH, 15.0)
         .add(Attributes.FLYING_SPEED, 1.2)
         .add(Attributes.ATTACK_DAMAGE, 2.0)
         .add(Attributes.FOLLOW_RANGE, 48.0);
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15D, false));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
      this.targetSelector.addGoal(3, new nonamecrackers2.witherstormmod.common.entity.goal.SickenedMobsAttackGoal(this));
   }

   @Override
   public boolean removeWhenFarAway(double distance) {
      return false;
   }

   @Override
   public boolean isFood(net.minecraft.world.item.ItemStack stack) {
      return false;
   }

   @Override
   public Bee getBreedOffspring(net.minecraft.server.level.ServerLevel level,
         net.minecraft.world.entity.AgeableMob otherParent) {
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
