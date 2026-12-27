package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.world.entity.MobType;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;
import net.neoforged.neoforge.common.IShearable;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import java.util.List;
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
import net.minecraft.world.entity.animal.SnowGolem;

/**
 * NeoForge entity wrapper for the original SickenedSnowGolem variant.
 * It inherits the matching vanilla species model and base behaviour; the original
 * special goals, infection modifiers and species-specific AI remain to be ported.
 */
public class SickenedSnowGolem extends SnowGolem implements WitherSickened, Enemy, IShearable {
   public SickenedSnowGolem(EntityType<? extends SickenedSnowGolem> type, Level level) {
      super(type, level);
   }

   @Override
   public MobType getMobType() {
      return WitherStormModMobTypes.SICKENED;
   }

   public static AttributeSupplier.Builder createSickenedAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 8.0)
         .add(Attributes.MOVEMENT_SPEED, 0.24);
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15D, false));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
      this.targetSelector.addGoal(3, new nonamecrackers2.witherstormmod.common.entity.goal.SickenedMobsAttackGoal(this));
   }

   /** Original default Sickened pitch: 1.35 for babies and 0.85 for adults. */
   @Override
   public float getVoicePitch() {
      float basePitch = this.isBaby() ? 1.35F : 0.85F;
      return (this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 0.2F + basePitch;
   }

   @Override
   public boolean removeWhenFarAway(double distance) {
      return false;
   }

   /** Sickened Snow Golems keep the original immunity to water damage. */
   @Override
   public boolean isSensitiveToWater() {
      return false;
   }

   /** Preserve the original dispenser/legacy shearing path and tainted pumpkin drop. */
   @Override
   @SuppressWarnings("removal")
   public void shear(SoundSource source) {
      this.level().playSound(null, this, SoundEvents.SNOW_GOLEM_SHEAR, source, 1.0F, 1.0F);
      if (!this.level().isClientSide) {
         this.setPumpkin(false);
         this.spawnAtLocation(new ItemStack(WitherStormModItems.TAINTED_CARVED_PUMPKIN.get()), 1.7F);
      }
   }

   /** NeoForge's current shear hook returns the tainted pumpkin instead of vanilla's. */
   @Override
   public boolean isShearable(Player player, ItemStack item, Level level, BlockPos pos) {
      return this.hasPumpkin();
   }

   @Override
   public List<ItemStack> onSheared(Player player, ItemStack item, Level level, BlockPos pos) {
      level.playSound(null, this, SoundEvents.SNOW_GOLEM_SHEAR,
         player == null ? SoundSource.BLOCKS : SoundSource.PLAYERS, 1.0F, 1.0F);
      this.gameEvent(GameEvent.SHEAR, player);
      if (!level.isClientSide) {
         this.setPumpkin(false);
         return List.of(new ItemStack(WitherStormModItems.TAINTED_CARVED_PUMPKIN.get()));
      }
      return List.of();
   }
}
