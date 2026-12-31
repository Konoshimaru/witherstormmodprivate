package nonamecrackers2.witherstormmod.api.common.ai.witherstorm;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.clustersource.BlockClusterSource;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.pullbehavior.WitherStormPullBehavior;

/** Mod-bus event used to register entity pull behaviours and block-cluster sources. */
public class RegisterWorldInteractionsEvent extends Event implements IModBusEvent {
   protected final Map<EntityType<?>, WitherStormPullBehavior<?>> pullBehaviors = new HashMap<>();
   protected final List<BlockClusterSource> sources = new ArrayList<>();

   public void registerPullBehavior(EntityType<?> type, WitherStormPullBehavior<?> behavior) {
      Objects.requireNonNull(type, "type");
      Objects.requireNonNull(behavior, "behavior");
      if (pullBehaviors.containsKey(type)) {
         throw new IllegalArgumentException("Type '" + type + "' is already registered");
      }
      pullBehaviors.put(type, behavior);
   }

   /** Registers a source which is ticked for each Wither Storm in registration order. */
   public void registerBlockClusterSource(BlockClusterSource source) {
      sources.add(Objects.requireNonNull(source, "source"));
   }
}
