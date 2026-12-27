/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.world.item.alchemy.Potion;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class WitherStormModPotions {
    public static final DeferredRegister<Potion> POTIONS = (DeferredRegister<Potion>)(DeferredRegister)DeferredRegister.create(ForgeRegistries.POTIONS, "witherstormmod");
    public static final RegistryObject<Potion> WITHER = POTIONS.register("wither", WitherStormModPotions::lambda$static$0);
    public static final RegistryObject<Potion> LONG_WITHER = POTIONS.register("long_wither", WitherStormModPotions::lambda$static$1);
    public static final RegistryObject<Potion> STRONG_WITHER = POTIONS.register("strong_wither", WitherStormModPotions::lambda$static$2);
}
