package nonamecrackers2.witherstormmod.common.entity;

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

   public static AttributeSupplier.Builder createSickenedAttributes() {
      return Villager.createAttributes();
   }
   @Override
   public net.minecraft.world.entity.MobType getMobType() {
      return nonamecrackers2.witherstormmod.common.init.WitherStormModMobTypes.SICKENED;
   }

}
