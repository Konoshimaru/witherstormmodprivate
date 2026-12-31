package nonamecrackers2.witherstormmod.api.common.ai.witherstorm;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.fml.ModLoader;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.clustersource.BlockClusterSource;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.pullbehavior.WitherStormPullBehavior;

/** Immutable registry populated from every mod's RegisterWorldInteractionsEvent. */
public final class WitherStormWorldInteractions {
   private static WitherStormWorldInteractions instance;

   private final Map<EntityType<?>, WitherStormPullBehavior<?>> pullBehaviors;
   private final List<BlockClusterSource> sources;

   private WitherStormWorldInteractions(Map<EntityType<?>, WitherStormPullBehavior<?>> pullBehaviors,
         List<BlockClusterSource> sources) {
      this.pullBehaviors = Map.copyOf(pullBehaviors);
      this.sources = List.copyOf(sources);
   }

   @SuppressWarnings("unchecked")
   public <T extends Entity> WitherStormPullBehavior<T> getPullBehavior(EntityType<?> type) {
      return (WitherStormPullBehavior<T>) Objects.requireNonNull(
         pullBehaviors.get(type), "Pull behavior does not exist for entity!");
   }

   public boolean hasPullBehavior(EntityType<?> type) {
      return pullBehaviors.containsKey(type);
   }

   /** Returns the immutable source list in the order mods registered their sources. */
   public List<BlockClusterSource> getClusterSources() {
      return sources;
   }

   public static void initialize() {
      if (instance != null) {
         throw new IllegalStateException("World interactions have already been initialized!");
      }

      List<RegisterWorldInteractionsEvent> postedEvents = new ArrayList<>();
      ModLoader.runEventGenerator(container -> {
         RegisterWorldInteractionsEvent event = new RegisterWorldInteractionsEvent();
         postedEvents.add(event);
         return event;
      });

      Map<EntityType<?>, WitherStormPullBehavior<?>> behaviors = new LinkedHashMap<>();
      List<BlockClusterSource> sources = new ArrayList<>();
      for (RegisterWorldInteractionsEvent event : postedEvents) {
         // The original uses buildKeepingLast(), so later mod registrations replace earlier ones.
         behaviors.putAll(event.pullBehaviors);
         sources.addAll(event.sources);
      }
      instance = new WitherStormWorldInteractions(behaviors, sources);
   }

   public static WitherStormWorldInteractions getInstance() {
      return Objects.requireNonNull(instance, "World interactions have not been initialized yet");
   }
}
