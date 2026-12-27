/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class WitherStormModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = (DeferredRegister<MobEffect>)(DeferredRegister)DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, "witherstormmod");
    public static final RegistryObject<MobEffect> WITHER_SICKNESS = EFFECTS.register("wither_sickness", WitherStormModEffects::lambda$static$0);
}
