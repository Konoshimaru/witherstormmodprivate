package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.MobType;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMobTypes;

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
import net.minecraft.world.entity.animal.Parrot;

/**
 * NeoForge entity wrapper for the original SickenedParrot variant.
 * It inherits the matching vanilla species model and base behaviour; the original
 * special goals, infection modifiers and species-specific AI remain to be ported.
 */
public class SickenedParrot extends Parrot implements WitherSickened, Enemy {
   public SickenedParrot(EntityType<? extends SickenedParrot> type, Level level) {
      super(type, level);
   }

   @Override
   public MobType getMobType() {
      return WitherStormModMobTypes.SICKENED;
   }

   public static AttributeSupplier.Builder createSickenedAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MOVEMENT_SPEED, 0.4)
         .add(Attributes.MAX_HEALTH, 16.0)
         .add(Attributes.FLYING_SPEED, 0.9)
         .add(Attributes.FOLLOW_RANGE, 24.0);
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15D, false));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
      this.targetSelector.addGoal(3, new nonamecrackers2.witherstormmod.common.entity.goal.SickenedMobsAttackGoal(this));
   }

   /** Original animal/humanoid Sickened pitch: 1.15 for babies and 0.65 for adults. */
   @Override
   public float getVoicePitch() {
      float basePitch = this.isBaby() ? 1.15F : 0.65F;
      return (this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 0.2F + basePitch;
   }

   @Override
   public boolean isFood(ItemStack stack) {
      return false;
   }

   @Override
   public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
      return null;
   }

   @Override
   public boolean removeWhenFarAway(double distance) {
      return false;
   }
}
