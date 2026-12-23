package nonamecrackers2.witherstormmod.common.init;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.WitherStormMod;
public final class WitherStormModSounds {
 public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, WitherStormMod.MODID);
 public static final java.util.function.Supplier<SoundEvent> PHLEGM_OPEN = SOUNDS.register("withered_phlegm_block_open", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(WitherStormMod.MODID, "withered_phlegm_block_open")));
 public static final java.util.function.Supplier<SoundEvent> PHLEGM_CLOSE = SOUNDS.register("withered_phlegm_block_close", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(WitherStormMod.MODID, "withered_phlegm_block_close")));
 private WitherStormModSounds() {}
}