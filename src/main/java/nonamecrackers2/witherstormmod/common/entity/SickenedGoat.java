package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Sickened Goat using the original species attributes and non-breeding persistence. */
public class SickenedGoat extends Goat implements WitherSickened {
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
}
