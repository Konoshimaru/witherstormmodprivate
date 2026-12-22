package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class WitherStormModParticleTypes {
   public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
      DeferredRegister.create(Registries.PARTICLE_TYPE, "witherstormmod");

   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PHLEGM =
      PARTICLE_TYPES.register("phlegm", () -> new SimpleParticleType(true));

   private WitherStormModParticleTypes() {
   }
}
