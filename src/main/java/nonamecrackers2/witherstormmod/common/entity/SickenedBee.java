package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.world.entity.MobType;
import nonamecrackers2.witherstormmod.common.world.tainting.BlockTaintingReloadListener;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.BlockPos;
import java.util.function.Predicate;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.entity.animal.Bee;

/**
 * NeoForge entity wrapper for the original SickenedBee variant.
 * It inherits the matching vanilla species model and base behaviour; the original
 * special goals, infection modifiers and species-specific AI remain to be ported.
 */
public class SickenedBee extends Bee implements WitherSickened, Enemy {
   public static final Predicate<BlockState> TAINTABLE =
      state -> state.is(BlockTags.SMALL_FLOWERS)
         && BlockTaintingReloadListener.INSTANCE.canConvertBlock(state);
   private int underWaterTicks;
   public SickenedBee(EntityType<? extends SickenedBee> type, Level level) {
      super(type, level);
   }

   @Override
   public MobType getMobType() {
      return WitherStormModMobTypes.SICKENED;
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
      this.goalSelector.addGoal(7, new TaintFlowerGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
      this.targetSelector.addGoal(3, new nonamecrackers2.witherstormmod.common.entity.goal.SickenedMobsAttackGoal(this));
   }

   /** Original low-frequency, 120-tick flower/block conversion goal. */
   private static final class TaintFlowerGoal extends Goal {
      private final SickenedBee bee;
      private int useTicks;

      private TaintFlowerGoal(SickenedBee bee) {
         this.bee = bee;
      }

      @Override
      public boolean canUse() {
         return !this.bee.isAngry() && this.bee.getRandom().nextFloat() >= 0.3F;
      }

      @Override
      public boolean canContinueToUse() {
         return !this.bee.isAngry() && this.useTicks > 0;
      }

      @Override
      public void start() {
         this.useTicks = 120;
      }

      @Override
      public void tick() {
         --this.useTicks;
         if (this.bee.level().isClientSide || this.bee.getRandom().nextInt(30) != 0) {
            return;
         }

         BlockPos currentPos = this.bee.blockPosition();
         BlockPos savedFlowerPos = this.bee.getSavedFlowerPos();
         if (TAINTABLE.test(this.bee.level().getBlockState(currentPos))) {
            BlockTaintingReloadListener.INSTANCE.convertBlock(currentPos, this.bee.level());
         } else if (savedFlowerPos != null && currentPos.distSqr(savedFlowerPos) <= 1.0D) {
            BlockTaintingReloadListener.INSTANCE.convertBlock(savedFlowerPos, this.bee.level());
         }
      }
   }

   /** The original Sickened Bee cannot breed and remains persistent at a distance. */
   @Override
   public boolean isFood(ItemStack stack) {
      return false;
   }

   @Override
   public Bee getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
      return null;
   }

   @Override
   public boolean removeWhenFarAway(double distance) {
      return false;
   }

   /** Original Sickened Bee voice pitch: 1.15 for babies and 0.65 for adults. */
   @Override
   public float getVoicePitch() {
      float basePitch = this.isBaby() ? 1.15F : 0.65F;
      return (this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 0.2F + basePitch;
   }

   /** Restores the original prolonged-submersion penalty and idle phlegm motes. */
   @Override
   public void aiStep() {
      super.aiStep();

      if (this.isInWater()) {
         this.underWaterTicks++;
      } else {
         this.underWaterTicks = 0;
      }

      if (!this.level().isClientSide && this.underWaterTicks > 200) {
         this.hurt(this.damageSources().drown(), 1.0F);
      }

      if (this.level().isClientSide && this.tickCount % 4 == 0) {
         double x = this.getX() + this.getRandom().nextDouble();
         double y = this.getY() + this.getRandom().nextDouble();
         double z = this.getZ() + this.getRandom().nextDouble();
         this.level().addParticle(WitherStormModParticleTypes.PHLEGM.get(),
            x - 0.5D, y, z - 0.5D, 0.0D, 0.0D, 0.0D);
      }
   }
}
