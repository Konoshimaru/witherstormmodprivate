package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.Mth;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

/** Withered Symbiont used as the Bowels encounter's protected miniboss. */
public class WitheredSymbiontEntity extends Monster {
   private final ServerBossEvent bossInfo = new ServerBossEvent(
      this.getDisplayName(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
   private float tearAlpha;
   private float oldTearAlpha;
   private boolean tearsVisible;

   public WitheredSymbiontEntity(EntityType<? extends WitheredSymbiontEntity> type, Level level) {
      super(type, level);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 60.0D)
         .add(Attributes.MOVEMENT_SPEED, 0.15D)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
         .add(Attributes.ATTACK_DAMAGE, 16.0D)
         .add(Attributes.FOLLOW_RANGE, 45.0D);
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1D, true));
      this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7D));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
         player -> player.isAlive() && !player.isCreative() && !player.isSpectator()));
   }

   @Override
   public void tick() {
      super.tick();
      this.oldTearAlpha = this.tearAlpha;
      float targetAlpha = this.tearsVisible ? 1.0F : 0.0F;
      if (this.tearAlpha < targetAlpha) {
         this.tearAlpha = Math.min(this.tearAlpha + 0.05F, targetAlpha);
      } else if (this.tearAlpha > targetAlpha) {
         this.tearAlpha = Math.max(this.tearAlpha - 0.05F, targetAlpha);
      }
      if (!this.level().isClientSide) {
         this.bossInfo.setName(this.getDisplayName());
         this.bossInfo.setProgress(this.getMaxHealth() <= 0.0F ? 0.0F : this.getHealth() / this.getMaxHealth());
      }
   }

   /** Used by the later boss-stage controller to reveal or hide the tear layer. */
   public void setTearsVisible(boolean visible) {
      this.tearsVisible = visible;
   }

   public float getTearAlpha(float partialTick) {
      return Mth.lerp(partialTick, this.oldTearAlpha, this.tearAlpha);
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return WitherStormModSoundEvents.WITHERED_SYMBIONT_AMBIENT.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return WitherStormModSoundEvents.WITHERED_SYMBIONT_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return WitherStormModSoundEvents.WITHERED_SYMBIONT_DEATH.get();
   }

   @Override
   protected void playStepSound(BlockPos pos, BlockState state) {
      this.playSound(WitherStormModSoundEvents.WITHERED_SYMBIONT_STEP.get(), 0.3F, 1.0F);
   }

   @Override
   public void startSeenByPlayer(ServerPlayer player) {
      super.startSeenByPlayer(player);
      this.bossInfo.addPlayer(player);
   }

   @Override
   public void stopSeenByPlayer(ServerPlayer player) {
      super.stopSeenByPlayer(player);
      this.bossInfo.removePlayer(player);
   }
}
