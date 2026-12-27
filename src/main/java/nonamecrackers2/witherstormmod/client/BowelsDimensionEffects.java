package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;

/** Client fog colour for the original Bowels dimension. */
public final class BowelsDimensionEffects extends DimensionSpecialEffects.NetherEffects {
   @Override
   public Vec3 getBrightnessDependentFogColor(Vec3 original, float sunHeight) {
      return BowelsFogColorManager.getBowelsFogColor()
         .orElseGet(() -> super.getBrightnessDependentFogColor(original, sunHeight));
   }
}
