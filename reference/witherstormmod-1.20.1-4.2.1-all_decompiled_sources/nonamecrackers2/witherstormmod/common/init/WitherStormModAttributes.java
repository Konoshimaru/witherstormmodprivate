/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class WitherStormModAttributes {
    public static final DeferredRegister<Attribute> ATTRIBUTES = (DeferredRegister<Attribute>)(DeferredRegister)DeferredRegister.create(ForgeRegistries.ATTRIBUTES, "witherstormmod");
    public static final RegistryObject<Attribute> TARGET_STATIONARY_FLYING_SPEED = ATTRIBUTES.register("target_stationary_flying_speed", WitherStormModAttributes::lambda$static$0);
    public static final RegistryObject<Attribute> SLOW_FLYING_SPEED = ATTRIBUTES.register("slow_flying_speed", WitherStormModAttributes::lambda$static$1);
    public static final RegistryObject<Attribute> EVOLUTION_SPEED = ATTRIBUTES.register("evolution_speed", WitherStormModAttributes::lambda$static$2);
    public static final RegistryObject<Attribute> HUNCHBACK_FOLLOW_RANGE = ATTRIBUTES.register("hunchback_follow_range", WitherStormModAttributes::lambda$static$3);
}
