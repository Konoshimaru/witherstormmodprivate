package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class WitherStormModPotions {
   public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(Registries.POTION, "witherstormmod");

   public static final DeferredHolder<Potion, Potion> WITHER =
      POTIONS.register("wither", () -> new Potion(new MobEffectInstance(MobEffects.WITHER, 900)));
   public static final DeferredHolder<Potion, Potion> LONG_WITHER =
      POTIONS.register("long_wither", () -> new Potion(new MobEffectInstance(MobEffects.WITHER, 1800)));
   public static final DeferredHolder<Potion, Potion> STRONG_WITHER =
      POTIONS.register("strong_wither", () -> new Potion(new MobEffectInstance(MobEffects.WITHER, 432, 1)));

   private WitherStormModPotions() {
   }
}
