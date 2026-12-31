package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Server-side marker for a dragon fireball created by the Symbiont. It keeps the vanilla entity type;
 * DragonFireballMixin changes the cloud it leaves behind. The marker is lost if the entity is reloaded.
 */
public class SymbiontDragonFireball extends DragonFireball {
   public SymbiontDragonFireball(Level level, LivingEntity owner, Vec3 movement) {
      super(level, owner, movement);
   }
}
