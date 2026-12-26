package nonamecrackers2.witherstormmod.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import nonamecrackers2.witherstormmod.client.FormidibombClientEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
   @Inject(method = "renderLevel", at = @At("TAIL"))
   private void witherstormmod$distortion(DeltaTracker delta, CallbackInfo ci) {
      FormidibombClientEffects.renderDistortion(delta.getGameTimeDeltaPartialTick(false));
   }

   @Inject(method = "bobView", at = @At("TAIL"))
   private void witherstormmod$shake(PoseStack pose, float partialTicks, CallbackInfo ci) {
      pose.translate(Mth.sin((float) Math.toRadians(FormidibombClientEffects.xShake(partialTicks))),
         Mth.sin((float) Math.toRadians(FormidibombClientEffects.yShake(partialTicks))), 0.0F);
   }
}
