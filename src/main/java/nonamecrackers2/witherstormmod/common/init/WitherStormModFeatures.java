package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.common.world.gen.feature.BowelsPodiumFeature;

public final class WitherStormModFeatures {
   public static final DeferredRegister<Feature<?>> FEATURES =
      DeferredRegister.create(Registries.FEATURE, "witherstormmod");

   public static final net.neoforged.neoforge.registries.DeferredHolder<Feature<?>, BowelsPodiumFeature> BOWELS_PODIUM =
      FEATURES.register("bowels_podium", BowelsPodiumFeature::new);

   private WitherStormModFeatures() {
   }
}
