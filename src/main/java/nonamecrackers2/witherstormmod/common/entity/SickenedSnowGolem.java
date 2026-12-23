package nonamecrackers2.witherstormmod.common.entity;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.animal.SnowGolem;
import net.neoforged.neoforge.common.IShearable;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMobTypes;

public class SickenedSnowGolem extends SnowGolem implements WitherSickened, Enemy, IShearable {
   public SickenedSnowGolem(EntityType<? extends SickenedSnowGolem> type, Level level) {
      super(type, level);
   }

   public static AttributeSupplier.Builder createSickenedAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 8.0D)
         .add(Attributes.MOVEMENT_SPEED, 0.24D);
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
      this.targetSelector.addGoal(3, new nonamecrackers2.witherstormmod.common.entity.goal.SickenedMobsAttackGoal(this));
   }

   @Override
   public net.minecraft.world.entity.MobType getMobType() {
      return WitherStormModMobTypes.SICKENED;
   }


   @Override
   public boolean isShearable(Player player, ItemStack item, Level level, BlockPos pos) {
      return this.isAlive() && this.hasPumpkin();
   }

   @Override
   public List<ItemStack> onSheared(Player player, ItemStack item, Level level, BlockPos pos) {
      if (level.isClientSide) {
         return List.of();
      }
      SoundSource source = player == null ? SoundSource.BLOCKS : SoundSource.PLAYERS;
      level.playSound(null, this.blockPosition(), SoundEvents.SNOW_GOLEM_SHEAR, source, 1.0F, 1.0F);
      this.setPumpkin(false);
      return List.of(new ItemStack(WitherStormModBlocks.TAINTED_CARVED_PUMPKIN.get().asItem()));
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
      return this.sickenedCanBeHurt(source, amount) && super.hurt(source, amount);
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.SNOW_GOLEM_AMBIENT;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.SNOW_GOLEM_HURT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.SNOW_GOLEM_DEATH;
   }
}
