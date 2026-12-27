package nonamecrackers2.witherstormmod.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.client.WitherStormSkyFogEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
   @Inject(method = "getSkyDarken", at = @At("RETURN"), cancellable = true)
   private void witherstormmod$phaseSkyDarken(float partialTick, CallbackInfoReturnable<Float> cir) {
      cir.setReturnValue(WitherStormSkyFogEffects.blendSkyDarken(cir.getReturnValue()));
   }

   @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
   private void witherstormmod$phaseSkyColor(Vec3 cameraPosition, float partialTick,
         CallbackInfoReturnable<Vec3> cir) {
      cir.setReturnValue(WitherStormSkyFogEffects.blendSkyColor(cir.getReturnValue(), partialTick));
   }

   @Inject(method = "getCloudColor", at = @At("RETURN"), cancellable = true)
   private void witherstormmod$phaseCloudColor(float partialTick, CallbackInfoReturnable<Vec3> cir) {
      cir.setReturnValue(WitherStormSkyFogEffects.blendCloudColor(cir.getReturnValue(), partialTick));
   }
}
