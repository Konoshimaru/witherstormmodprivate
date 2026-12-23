package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMobTypes;

public class SickenedIronGolem extends AbstractGolem implements WitherSickened, Enemy {
   private int attackAnimationTick;

   public SickenedIronGolem(EntityType<? extends SickenedIronGolem> type, Level level) {
      super(type, level);
      this.setMaxUpStep(1.0F);
   }

   public static AttributeSupplier.Builder createSickenedAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 60.0D)
         .add(Attributes.FOLLOW_RANGE, 48.0D)
         .add(Attributes.MOVEMENT_SPEED, 0.25D)
         .add(Attributes.ATTACK_DAMAGE, 10.0D)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new MeleeAttackGoal(this, 1.1D, true));
      this.goalSelector.addGoal(1, new MoveTowardsTargetGoal(this, 1.0D, 32.0F));
      this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.0D));
      this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(0, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
      this.targetSelector.addGoal(2, new nonamecrackers2.witherstormmod.common.entity.goal.SickenedMobsAttackGoal(this));
   }

   @Override
   public MobType getMobType() {
      return WitherStormModMobTypes.SICKENED;
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.attackAnimationTick > 0) {
         this.attackAnimationTick--;
      }
      if (this.getDeltaMovement().lengthSqr() > 2.5E-7D && this.random.nextInt(5) == 0) {
         BlockPos pos = BlockPos.containing(this.getX(), this.getY() - 0.2D, this.getZ());
         BlockState state = this.level().getBlockState(pos);
         if (!state.isAir()) {
            this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, state),
               this.getX() + (this.random.nextDouble() - 0.5D) * this.getBbWidth(),
               this.getY() + 0.1D,
               this.getZ() + (this.random.nextDouble() - 0.5D) * this.getBbWidth(),
               (this.random.nextDouble() - 0.5D) * 4.0D, 0.5D,
               (this.random.nextDouble() - 0.5D) * 4.0D);
         }
      }
   }

   @Override
   public boolean doHurtTarget(Entity target) {
      this.attackAnimationTick = 10;
      this.level().broadcastEntityEvent(this, (byte)4);
      return super.doHurtTarget(target);
   }

   @Override
   public void handleEntityEvent(byte id) {
      if (id == 4) {
         this.attackAnimationTick = 10;
         this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0F, 1.0F);
      } else {
         super.handleEntityEvent(id);
      }
   }

   @Override
   public int getInfectedHealAmount() {
      return 6;
   }

   public int getAttackAnimationTick() {
      return this.attackAnimationTick;
   }

   public IronGolem.Crackiness getCrackiness() {
      float healthFraction = this.getHealth() / Math.max(1.0F, this.getMaxHealth());
      if (healthFraction < 0.25F) return IronGolem.Crackiness.HIGH;
      if (healthFraction < 0.5F) return IronGolem.Crackiness.MEDIUM;
      if (healthFraction < 0.75F) return IronGolem.Crackiness.LOW;
      return IronGolem.Crackiness.NONE;
   }


   @Override
   public boolean removeWhenFarAway(double distance) {
      return false;
   }

   @Override
   public boolean canAttack(net.minecraft.world.entity.LivingEntity target) {
      return super.canAttack(target) && this.sickenedCanAttack(target);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.sickenedCanBeHurt(source, amount)) {
         return false;
      }
      IronGolem.Crackiness before = this.getCrackiness();
      boolean hurt = super.hurt(source, amount);
      if (hurt && before != this.getCrackiness()) {
         this.playSound(SoundEvents.IRON_GOLEM_DAMAGE, 1.0F, 1.0F);
      }
      return hurt;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.IRON_GOLEM_HURT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.IRON_GOLEM_DEATH;
   }

   @Override
   protected void playStepSound(BlockPos pos, BlockState state) {
      this.playSound(SoundEvents.IRON_GOLEM_STEP, 1.0F, 1.0F);
   }
}
