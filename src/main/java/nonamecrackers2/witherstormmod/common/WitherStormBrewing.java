package nonamecrackers2.witherstormmod.common;

import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPotions;

/** Poison plus a Withered Spider Eye brews the matching Potion of Decay, for every bottle type. */
@EventBusSubscriber(modid = "witherstormmod")
public final class WitherStormBrewing {
   private WitherStormBrewing() {
   }

   @SubscribeEvent
   public static void register(RegisterBrewingRecipesEvent event) {
      var builder = event.getBuilder();
      var eye = WitherStormModItems.WITHERED_SPIDER_EYE.get();
      builder.addMix(Potions.POISON, eye, WitherStormModPotions.WITHER);
      builder.addMix(Potions.LONG_POISON, eye, WitherStormModPotions.LONG_WITHER);
      builder.addMix(Potions.STRONG_POISON, eye, WitherStormModPotions.STRONG_WITHER);
   }
}
