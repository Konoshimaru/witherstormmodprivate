package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.Mth;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

/** Non-combat Withered Symbiont body, sound, boss-bar and vulnerability presentation. */
public class WitheredSymbiontEntity extends Monster {
   private static final EntityDataAccessor<Boolean> TEARS_VISIBLE =
      SynchedEntityData.defineId(WitheredSymbiontEntity.class, EntityDataSerializers.BOOLEAN);

   private final ServerBossEvent bossInfo = new ServerBossEvent(
      this.getDisplayName(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
   private float tearAlpha;
   private float oldTearAlpha;
   private float vulnerableAnim;
   private float oldVulnerableAnim;
   private boolean nonBossMode;

   public WitheredSymbiontEntity(EntityType<? extends WitheredSymbiontEntity> type, Level level) {
      super(type, level);
      this.setMaxUpStep(1.0F);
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
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(TEARS_VISIBLE, false);
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7D));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, net.minecraft.world.entity.player.Player.class, 6.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
   }

   @Override
   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
         MobSpawnType reason, SpawnGroupData spawnData) {
      SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, spawnData);
      this.playSound(WitherStormModSoundEvents.WITHERED_SYMBIONT_SPAWN.get(), 4.0F, 1.0F);
      return result;
   }

   @Override
   public void tick() {
      super.tick();
      this.oldTearAlpha = this.tearAlpha;
      this.oldVulnerableAnim = this.vulnerableAnim;

      float targetAlpha = this.isVulnerable() ? 1.0F : 0.0F;
      if (this.tearAlpha < targetAlpha) {
         this.tearAlpha = Math.min(this.tearAlpha + 0.05F, targetAlpha);
      } else if (this.tearAlpha > targetAlpha) {
         this.tearAlpha = Math.max(this.tearAlpha - 0.05F, targetAlpha);
      }

      float targetCrouch = this.isVulnerable() ? 0.6F : 0.0F;
      if (this.vulnerableAnim < targetCrouch) {
         this.vulnerableAnim = Math.min(this.vulnerableAnim + 0.12F, targetCrouch);
      } else if (this.vulnerableAnim > targetCrouch) {
         this.vulnerableAnim = Math.max(this.vulnerableAnim - 0.16F, targetCrouch);
      }

      if (!this.level().isClientSide) {
         this.bossInfo.setName(this.getDisplayName());
         this.bossInfo.setProgress(this.getMaxHealth() <= 0.0F ? 0.0F : this.getHealth() / this.getMaxHealth());
      }
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("NonBossMode", this.nonBossMode);
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.nonBossMode = tag.getBoolean("NonBossMode");
   }

   public boolean isVulnerable() {
      return this.entityData.get(TEARS_VISIBLE);
   }

   /** Stage-controller hook for synchronized tear and vulnerable-state presentation. */
   public void setTearsVisible(boolean visible) {
      this.entityData.set(TEARS_VISIBLE, visible);
   }

   public float getTearAlpha(float partialTick) {
      return Mth.lerp(partialTick, this.oldTearAlpha, this.tearAlpha);
   }

   public float getVulnerableAnim(float partialTick) {
      return Mth.lerp(partialTick, this.oldVulnerableAnim, this.vulnerableAnim);
   }

   public boolean isNonBossMode() {
      return this.nonBossMode;
   }

   public void setNonBossMode(boolean nonBossMode) {
      this.nonBossMode = nonBossMode;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.isVulnerable() ? null : WitherStormModSoundEvents.WITHERED_SYMBIONT_AMBIENT.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return WitherStormModSoundEvents.WITHERED_SYMBIONT_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return (this.nonBossMode
         ? WitherStormModSoundEvents.WITHERED_SYMBIONT_NORMAL_DEATH
         : WitherStormModSoundEvents.WITHERED_SYMBIONT_DEATH).get();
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
