package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;

/** The slower, soul-fire skull a head spits when it is broken. */
public class BlueFlamingWitherSkullEntity extends FlamingWitherSkullEntity {
   public BlueFlamingWitherSkullEntity(EntityType<? extends BlueFlamingWitherSkullEntity> type, Level level) {
      super(type, level);
   }

   public BlueFlamingWitherSkullEntity(Level level, LivingEntity owner, double x, double y, double z) {
      super(WitherStormModEntityTypes.BLUE_FLAMING_WITHER_SKULL.get(), level, owner, x, y, z);
   }

   @Override
   protected float getInertia() {
      return 0.85F;
   }

   @Override
   protected ParticleOptions getParticle() {
      return ParticleTypes.SOUL_FIRE_FLAME;
   }
}
