package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.pullbehavior;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.pullbehavior.WitherStormPullBehavior;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/** Reference ItemPullBehavior. */
public final class ItemPullBehavior extends WitherStormPullBehavior<ItemEntity> {
   private static final double MAX_ITEM_SPEED = 5.0D;
   private static final double ITEM_ROTATION_SPEED = 0.25D;

   @Override
   public Vec3 pullEntity(ItemEntity item, WitherStormEntity storm, Vec3 absorptionPoint,
         Vec3 defaultVelocity, double defaultSpeed) {
      double distance = item.position().distanceTo(absorptionPoint);
      if (distance > storm.getUnmodifiedWidth() * 1.5D && distance > 4.0D) {
         Vec3 direction = absorptionPoint.subtract(item.position()).normalize();
         Vec3 rotation = direction.cross(new Vec3(0.0D, -1.0D, 0.0D))
            .normalize().scale(ITEM_ROTATION_SPEED);
         Vec3 velocity = direction.scale(defaultSpeed).add(rotation);
         if (velocity.length() > MAX_ITEM_SPEED) {
            velocity = velocity.normalize().scale(MAX_ITEM_SPEED);
         }
         return velocity;
      }
      return defaultVelocity;
   }

   @Override
   public double getSpeed(ItemEntity item, WitherStormEntity storm, Vec3 absorptionPoint) {
      double speed = 0.375D;
      double modifier = WitherStormModConfig.BLOCK_CLUSTER_PULL_SPEED_MODIFIER.get();
      return speed * modifier * Mth.clamp(item.position().distanceTo(absorptionPoint) / modifier, 0.1D, 1.0D);
   }

   @Override
   public boolean doClientsideVelocityUpdates(ItemEntity item, WitherStormEntity storm) {
      return true;
   }
}
