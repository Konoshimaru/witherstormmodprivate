/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.init;

import com.mojang.serialization.Codec;
import java.util.function.Function;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import nonamecrackers2.witherstormmod.common.particle.TractorBeamParticleOptions;

public class WitherStormModParticleTypes {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = (DeferredRegister<ParticleType<?>>)(DeferredRegister)DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, "witherstormmod");
    public static final RegistryObject<SimpleParticleType> COMMAND_BLOCK = PARTICLE_TYPES.register("command_block", WitherStormModParticleTypes::lambda$static$0);
    public static final RegistryObject<ParticleType<TractorBeamParticleOptions>> TRACTOR_BEAM = WitherStormModParticleTypes.register("tractor_beam", false, TractorBeamParticleOptions.DESERIALIZIER, WitherStormModParticleTypes::lambda$static$1);
    public static final RegistryObject<SimpleParticleType> PHLEGM = PARTICLE_TYPES.register("phlegm", WitherStormModParticleTypes::lambda$static$2);

    public static <T extends ParticleOptions> RegistryObject<ParticleType<T>> register(String name, boolean overrideLimiter, ParticleOptions.Deserializer<T> deserializer, Function<ParticleType<T>, Codec<T>> codecGetter) {
        return (RegistryObject<ParticleType<T>>)(RegistryObject)PARTICLE_TYPES.register(name, WitherStormModParticleTypes::lambda$register$3 /* captured: overrideLimiter, deserializer, codecGetter */);
    }
}
