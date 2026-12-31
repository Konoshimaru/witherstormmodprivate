package nonamecrackers2.witherstormmod.mixin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.item.alchemy.PotionContents;
import nonamecrackers2.witherstormmod.common.entity.SymbiontDragonFireball;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(DragonFireball.class)
public class DragonFireballMixin {
   @ModifyArg(method = "onHit", at = @At(value = "INVOKE",
      target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"), require = 1)
   private Entity witherstormmod$symbiontCloud(Entity entity) {
      if ((Object) this instanceof SymbiontDragonFireball && entity instanceof AreaEffectCloud cloud) {
         cloud.setPotionContents(PotionContents.EMPTY);
         cloud.setParticle(ParticleTypes.SMOKE);
         cloud.setRadius(2.5F);
         cloud.setDuration(120);
         cloud.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 2));
         cloud.setRadiusPerTick((10.0F - cloud.getRadius()) / cloud.getDuration());
      }
      return entity;
   }
}
