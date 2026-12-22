package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.common.effect.WitherSicknessEffect;

public final class WitherStormModEffects {
   public static final DeferredRegister<MobEffect> EFFECTS =
      DeferredRegister.create(Registries.MOB_EFFECT, "witherstormmod");

   public static final DeferredHolder<MobEffect, WitherSicknessEffect> WITHER_SICKNESS =
      EFFECTS.register("wither_sickness",
         () -> new WitherSicknessEffect(MobEffectCategory.HARMFUL, 0x5B3B62));

   private WitherStormModEffects() {
   }
}
