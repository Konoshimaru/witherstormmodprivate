package nonamecrackers2.witherstormmod.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import nonamecrackers2.witherstormmod.common.accessor.LivingEntityDeathProtectionAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Tracks the same short-lived death-protection flag used by the original
 * Wither Sickness removal hook. This mixin deliberately contains no other
 * LivingEntity patches.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityDeathProtectionMixin implements LivingEntityDeathProtectionAccessor {
   @Unique
   private boolean witherstormmod$hasDeathProtection;

   @Inject(
      method = "checkTotemDeathProtection",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/LivingEntity;setHealth(F)V"
      )
   )
   private void witherstormmod$recordDeathProtection(DamageSource damageSource,
         CallbackInfoReturnable<Boolean> cir) {
      this.witherstormmod$hasDeathProtection = true;
   }

   @Inject(method = "removeAllEffects", at = @At("RETURN"))
   private void witherstormmod$clearDeathProtection(CallbackInfoReturnable<Boolean> cir) {
      if (!((LivingEntity)(Object)this).level().isClientSide) {
         this.witherstormmod$hasDeathProtection = false;
      }
   }

   @Override
   public boolean witherstormmod$hasDeathProtection() {
      return this.witherstormmod$hasDeathProtection;
   }
}
