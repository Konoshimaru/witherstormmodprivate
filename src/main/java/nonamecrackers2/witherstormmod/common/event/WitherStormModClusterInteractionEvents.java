package nonamecrackers2.witherstormmod.common.event;

import net.minecraft.world.entity.EntityType;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.clustersource.BlockClusterSource;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.RegisterWorldInteractionsEvent;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.pullbehavior.BlockClusterPullBehavior;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.pullbehavior.ItemPullBehavior;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.pullbehavior.SlimePullBehavior;
import nonamecrackers2.witherstormmod.common.entity.HunchClusterSources;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;

/** Registers the default pull behaviors shipped by Wither Storm Mod. */
public final class WitherStormModClusterInteractionEvents {
   private WitherStormModClusterInteractionEvents() {
   }

   public static void registerClusterInteractions(RegisterWorldInteractionsEvent event) {
      event.registerPullBehavior(EntityType.SLIME, new SlimePullBehavior());
      event.registerPullBehavior(EntityType.ITEM, new ItemPullBehavior());
      event.registerPullBehavior(WitherStormModEntityTypes.BLOCK_CLUSTER.get(), new BlockClusterPullBehavior());
      event.registerBlockClusterSource(new BuiltInClusterSources());
   }
}

/** Keeps the existing built-in extraction implementation behind the restored public source registry. */
final class BuiltInClusterSources extends BlockClusterSource {
   BuiltInClusterSources() {
      super(256);
   }

   @Override
   public void tick(nonamecrackers2.witherstormmod.common.entity.WitherStormEntity storm) {
      HunchClusterSources.tickDefault(storm);
      HunchClusterSources.tick(storm);
   }

   @Override protected float getClusterSizeRadius(nonamecrackers2.witherstormmod.common.entity.WitherStormEntity storm) { return 1.0F; }
   @Override protected int calculateShakeTime(nonamecrackers2.witherstormmod.common.entity.WitherStormEntity storm, net.minecraft.util.RandomSource random) { return 0; }
   @Override protected int getPickupInterval(nonamecrackers2.witherstormmod.common.entity.WitherStormEntity storm) { return Integer.MAX_VALUE; }
   @Override protected boolean canUse(nonamecrackers2.witherstormmod.common.entity.WitherStormEntity storm) { return false; }
}
