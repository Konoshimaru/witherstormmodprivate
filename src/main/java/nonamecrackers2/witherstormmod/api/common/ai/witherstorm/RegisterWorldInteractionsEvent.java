package nonamecrackers2.witherstormmod.api.common.ai.witherstorm;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.pullbehavior.WitherStormPullBehavior;

/** Mod-bus event used to register entity-specific Wither Storm pull behavior. */
public class RegisterWorldInteractionsEvent extends Event implements IModBusEvent {
   protected final Map<EntityType<?>, WitherStormPullBehavior<?>> pullBehaviors = new HashMap<>();

   public void registerPullBehavior(EntityType<?> type, WitherStormPullBehavior<?> behavior) {
      if (pullBehaviors.containsKey(type)) {
         throw new IllegalArgumentException("Type '" + type + "' is already registered");
      }
      pullBehaviors.put(type, behavior);
   }
}
