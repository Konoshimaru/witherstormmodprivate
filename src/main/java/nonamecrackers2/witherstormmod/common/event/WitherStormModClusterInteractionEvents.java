package nonamecrackers2.witherstormmod.common.event;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.RegisterWorldInteractionsEvent;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.clustersource.BlockClusterSource;
import nonamecrackers2.witherstormmod.common.entity.HunchClusterSources;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.pullbehavior.BlockClusterPullBehavior;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.pullbehavior.ItemPullBehavior;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.pullbehavior.SlimePullBehavior;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;

/** Registers the default pull behaviours and block-cluster sources shipped by the mod. */
public final class WitherStormModClusterInteractionEvents {
   private WitherStormModClusterInteractionEvents() {
   }

   public static void registerClusterInteractions(RegisterWorldInteractionsEvent event) {
      event.registerPullBehavior(EntityType.SLIME, new SlimePullBehavior());
      event.registerPullBehavior(EntityType.ITEM, new ItemPullBehavior());
      event.registerPullBehavior(WitherStormModEntityTypes.BLOCK_CLUSTER.get(), new BlockClusterPullBehavior());

      // Preserve the reference source list and tick order.
      event.registerBlockClusterSource(new DefaultSource());
      event.registerBlockClusterSource(new HunchbackSource());
      event.registerBlockClusterSource(new SmallSource());
      event.registerBlockClusterSource(new NatureSource());
   }
}

abstract class BuiltInClusterSource extends BlockClusterSource {
   BuiltInClusterSource(int maximumAttempts) {
      super(maximumAttempts);
   }

   @Override protected float getClusterSizeRadius(WitherStormEntity storm) { return 1.0F; }
   @Override protected int calculateShakeTime(WitherStormEntity storm, RandomSource random) { return 0; }
   @Override protected int getPickupInterval(WitherStormEntity storm) { return Integer.MAX_VALUE; }
   @Override protected boolean canUse(WitherStormEntity storm) { return false; }
}

final class DefaultSource extends BuiltInClusterSource {
   DefaultSource() { super(256); }
   @Override public void tick(WitherStormEntity storm) { HunchClusterSources.tickDefault(storm); }
}

final class HunchbackSource extends BuiltInClusterSource {
   HunchbackSource() { super(256); }
   @Override public void tick(WitherStormEntity storm) { HunchClusterSources.tickHunchback(storm); }
}

final class SmallSource extends BuiltInClusterSource {
   SmallSource() { super(1024); }
   @Override public void tick(WitherStormEntity storm) { HunchClusterSources.tickSmall(storm); }
}

final class NatureSource extends BuiltInClusterSource {
   NatureSource() { super(256); }
   @Override public void tick(WitherStormEntity storm) { HunchClusterSources.tickNature(storm); }
}
