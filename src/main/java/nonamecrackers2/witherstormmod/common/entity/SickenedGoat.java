package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.level.Level;

/**
 * NeoForge entity wrapper for the Sickened Goat variant.
 * It keeps the vanilla goat movement and AI until the original species-specific
 * behaviour has been ported.
 */
public class SickenedGoat extends Goat implements WitherSickened {
   public SickenedGoat(EntityType<? extends SickenedGoat> type, Level level) {
      super(type, level);
   }

   public static AttributeSupplier.Builder createSickenedAttributes() {
      return Mob.createMobAttributes()
         .add(Attributes.MAX_HEALTH, 28.0)
         .add(Attributes.MOVEMENT_SPEED, 0.28)
         .add(Attributes.FOLLOW_RANGE, 32.0);
   }
}
