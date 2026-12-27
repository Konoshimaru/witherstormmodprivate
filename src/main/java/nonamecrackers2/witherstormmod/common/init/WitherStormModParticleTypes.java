package nonamecrackers2.witherstormmod.common.init;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.common.particle.TractorBeamParticleOptions;

public final class WitherStormModParticleTypes {
   public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
      DeferredRegister.create(Registries.PARTICLE_TYPE, "witherstormmod");

   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PHLEGM =
      PARTICLE_TYPES.register("phlegm", () -> new SimpleParticleType(true));

   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> COMMAND_BLOCK =
      PARTICLE_TYPES.register("command_block", () -> new SimpleParticleType(true));

   public static final DeferredHolder<ParticleType<?>, ParticleType<TractorBeamParticleOptions>> TRACTOR_BEAM =
      PARTICLE_TYPES.register("tractor_beam", () -> new ParticleType<TractorBeamParticleOptions>(false) {
         @Override
         public MapCodec<TractorBeamParticleOptions> codec() {
            return TractorBeamParticleOptions.CODEC;
         }

         @Override
         public StreamCodec<? super RegistryFriendlyByteBuf, TractorBeamParticleOptions> streamCodec() {
            return TractorBeamParticleOptions.STREAM_CODEC;
         }
      });

   private WitherStormModParticleTypes() {
   }
}
