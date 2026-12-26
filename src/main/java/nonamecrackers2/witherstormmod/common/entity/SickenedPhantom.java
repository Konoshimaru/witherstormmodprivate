package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.world.entity.MobType;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMobTypes;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Phantom;

/**
 * NeoForge entity wrapper for the original SickenedPhantom variant.
 * It inherits the matching vanilla species model and base behaviour; the original
 * special goals, infection modifiers and species-specific AI remain to be ported.
 */
public class SickenedPhantom extends Phantom implements WitherSickened {
   public SickenedPhantom(EntityType<? extends SickenedPhantom> type, Level level) {
      super(type, level);
   }

   @Override
   public MobType getMobType() {
      return WitherStormModMobTypes.SICKENED;
   }

   public static AttributeSupplier.Builder createSickenedAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.ATTACK_DAMAGE, 3.0);
   }


   /** Original animal/humanoid Sickened pitch: 1.15 for babies and 0.65 for adults. */
   @Override
   public float getVoicePitch() {
      float basePitch = this.isBaby() ? 1.15F : 0.65F;
      return (this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 0.2F + basePitch;
   }
}
