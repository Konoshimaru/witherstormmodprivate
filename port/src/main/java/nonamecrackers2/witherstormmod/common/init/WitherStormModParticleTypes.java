package nonamecrackers2.witherstormmod.common.init;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraftforge.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.WitherStormMod;
public final class WitherStormModParticleTypes {
 public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, WitherStormMod.MODID);
 public static final java.util.function.Supplier<SimpleParticleType> PHLEGM = PARTICLE_TYPES.register("phlegm", () -> new SimpleParticleType(false));
 private WitherStormModParticleTypes() {}
}