package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.pullbehavior;

import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.pullbehavior.WitherStormPullBehavior;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/** Adapts the port's reference-equivalent BlockClusterEntity pull hooks to the public registry. */
public final class BlockClusterPullBehavior extends WitherStormPullBehavior<BlockClusterEntity> {
   @Override
   public Vec3 pullEntity(BlockClusterEntity cluster, WitherStormEntity storm, Vec3 absorptionPoint,
         Vec3 defaultVelocity, double defaultSpeed) {
      return cluster.applyStormPullBehavior(storm, absorptionPoint, defaultVelocity);
   }

   @Override
   public double getSpeed(BlockClusterEntity cluster, WitherStormEntity storm, Vec3 absorptionPoint) {
      return cluster.getStormPullSpeed(storm, cluster.position().distanceTo(absorptionPoint));
   }

   @Override
   public boolean canPullIn(BlockClusterEntity cluster, WitherStormEntity storm) {
      return cluster.getShakeTime() <= 0;
   }

   @Override
   public boolean doClientsideVelocityUpdates(BlockClusterEntity cluster, WitherStormEntity storm) {
      return true;
   }
}
