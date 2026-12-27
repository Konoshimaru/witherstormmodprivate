package nonamecrackers2.witherstormmod.common.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;

/** Identifies the Storm and head whose active tractor beam owns this visual particle. */
public record TractorBeamParticleOptions(int storm, int head) implements ParticleOptions {
   public static final MapCodec<TractorBeamParticleOptions> CODEC = RecordCodecBuilder.mapCodec(instance ->
      instance.group(
         Codec.INT.fieldOf("storm").forGetter(TractorBeamParticleOptions::storm),
         Codec.INT.fieldOf("head").forGetter(TractorBeamParticleOptions::head)
      ).apply(instance, TractorBeamParticleOptions::new)
   );

   public static final StreamCodec<RegistryFriendlyByteBuf, TractorBeamParticleOptions> STREAM_CODEC =
      StreamCodec.composite(
         ByteBufCodecs.VAR_INT, TractorBeamParticleOptions::storm,
         ByteBufCodecs.VAR_INT, TractorBeamParticleOptions::head,
         TractorBeamParticleOptions::new
      );

   @Override
   public ParticleType<?> getType() {
      return WitherStormModParticleTypes.TRACTOR_BEAM.get();
   }
}
