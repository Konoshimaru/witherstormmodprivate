package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.WitherStormMod;

import java.util.function.Supplier;

public final class WitherStormModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
        DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, WitherStormMod.MODID);

    public static final Supplier<SoundEvent> PHLEGM_OPEN = register("withered_phlegm_block_open");
    public static final Supplier<SoundEvent> PHLEGM_CLOSE = register("withered_phlegm_block_close");

    // These events intentionally delegate to vanilla sound events in sounds.json.
    // They are registered here so infection/cure systems can share stable mod IDs.
    public static final Supplier<SoundEvent> MOB_INFECTED = register("mob_infected");
    public static final Supplier<SoundEvent> MOB_CURED = register("mob_cured");

    private static Supplier<SoundEvent> register(String name) {
        ResourceLocation id = new ResourceLocation(WitherStormMod.MODID, name);
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }

    private WitherStormModSounds() {}
}
