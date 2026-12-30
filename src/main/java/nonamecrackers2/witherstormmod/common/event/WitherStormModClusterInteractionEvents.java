package nonamecrackers2.witherstormmod.common.event;

import net.minecraft.world.entity.EntityType;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.RegisterWorldInteractionsEvent;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.pullbehavior.BlockClusterPullBehavior;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.pullbehavior.ItemPullBehavior;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.pullbehavior.SlimePullBehavior;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;

/** Registers the default pull behaviors shipped by Wither Storm Mod. */
public final class WitherStormModClusterInteractionEvents {
   private WitherStormModClusterInteractionEvents() {
   }

   public static void registerClusterInteractions(RegisterWorldInteractionsEvent event) {
      event.registerPullBehavior(EntityType.SLIME, new SlimePullBehavior());
      event.registerPullBehavior(EntityType.ITEM, new ItemPullBehavior());
      event.registerPullBehavior(WitherStormModEntityTypes.BLOCK_CLUSTER.get(), new BlockClusterPullBehavior());
   }
}
