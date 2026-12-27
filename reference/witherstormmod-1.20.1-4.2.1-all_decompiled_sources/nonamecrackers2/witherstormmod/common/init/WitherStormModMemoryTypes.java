/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

public class WitherStormModMemoryTypes {
    public static final DeferredRegister<MemoryModuleType<?>> MEMORY_MODULE_TYPES = (DeferredRegister<MemoryModuleType<?>>)(DeferredRegister)DeferredRegister.create(ForgeRegistries.MEMORY_MODULE_TYPES, "witherstormmod");
    public static final RegistryObject<MemoryModuleType<WitherStormEntity>> NEAREST_WITHER_STORM = MEMORY_MODULE_TYPES.register("nearest_wither_storm", WitherStormModMemoryTypes::lambda$static$0);
}
