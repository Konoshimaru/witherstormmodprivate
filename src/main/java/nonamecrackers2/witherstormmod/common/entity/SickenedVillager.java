package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.MobType;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMobTypes;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.Level;

/**
 * NeoForge entity wrapper for the Sickened Villager variant.
 * It retains vanilla villager AI until the original species-specific behaviour
 * is ported.
 */
public class SickenedVillager extends Villager implements WitherSickened {
   public SickenedVillager(EntityType<? extends SickenedVillager> type, Level level) {
      super(type, level);
   }

   @Override
   public MobType getMobType() {
      return WitherStormModMobTypes.SICKENED;
   }

   public static AttributeSupplier.Builder createSickenedAttributes() {
      return Villager.createAttributes();
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.ZOMBIE_VILLAGER_AMBIENT;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.ZOMBIE_VILLAGER_HURT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.ZOMBIE_VILLAGER_DEATH;
   }

   @Override
   protected SoundEvent getStepSound() {
      return SoundEvents.ZOMBIE_VILLAGER_STEP;
   }

   /** Matches the original Sickened zombie-family baby/adult vocal pitch range. */
   @Override
   public float getVoicePitch() {
      float basePitch = this.isBaby() ? 1.15F : 0.65F;
      return (this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 0.2F + basePitch;
   }

   /**
    * The original Sickened Villager is not a trader. Golden Apple Stew is
    * handled by SickenedEvents before this normal mob interaction is reached.
    */
   @Override
   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      return InteractionResult.FAIL;
   }

   /** The cure timer is stored server-side by SickenedEvents. */
   public boolean isConverting() {
      return this.getPersistentData().contains("witherstormmod_cure_time");
   }

   /** XP-bearing Sickened Villagers persist; active cures cannot despawn. */
   @Override
   public boolean removeWhenFarAway(double distance) {
      return !this.isConverting() && this.getVillagerXp() == 0;
   }
}
