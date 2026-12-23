package nonamecrackers2.witherstormmod.client.dimension;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;

/** Nether-style sky rendering with the resource-pack-configurable Bowels fog color. */
public final class BowelsSpecialEffects extends DimensionSpecialEffects.NetherEffects {
    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 originalColor, float sunHeight) {
        return BowelsFogColorConfig.INSTANCE.getFogColor().orElseGet(
            () -> super.getBrightnessDependentFogColor(originalColor, sunHeight));
    }
}
