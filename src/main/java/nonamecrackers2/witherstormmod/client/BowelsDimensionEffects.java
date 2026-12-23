package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;

/** Client fog colour for the original Bowels dimension. */
public final class BowelsDimensionEffects extends DimensionSpecialEffects.NetherEffects {
   private static final int FOG_COLOR = 16739320;

   @Override
   public Vec3 getBrightnessDependentFogColor(Vec3 original, float sunHeight) {
      return new Vec3(
         ((FOG_COLOR >> 16) & 255) / 255.0D,
         ((FOG_COLOR >> 8) & 255) / 255.0D,
         (FOG_COLOR & 255) / 255.0D
      );
   }
}
