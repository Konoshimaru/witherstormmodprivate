/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.api.common.ai.witherstorm;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.fml.ModLoader;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.RegisterWorldInteractionsEvent;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.clustersource.BlockClusterSource;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.pullbehavior.WitherStormPullBehavior;

public class WitherStormWorldInteractions {
    @Nullable
    private static WitherStormWorldInteractions instance;
    private final Map<EntityType<?>, WitherStormPullBehavior<?>> pullBehaviors;
    private final List<BlockClusterSource> sources;

    private WitherStormWorldInteractions(Map<EntityType<?>, WitherStormPullBehavior<?>> pullBehaviors, List<BlockClusterSource> sources) {
        this.pullBehaviors = pullBehaviors;
        this.sources = sources;
    }

    public <T extends Entity> WitherStormPullBehavior<T> getPullBehavior(EntityType<?> type) {
        return (WitherStormPullBehavior<T>)(WitherStormPullBehavior)(WitherStormPullBehavior)Objects.requireNonNull((WitherStormPullBehavior)this.pullBehaviors.get((EntityType)type), "Pull behavior does not exist for entity!");
    }

    public boolean hasPullBehavior(EntityType<?> type) {
        return this.pullBehaviors.containsKey((EntityType)type);
    }

    public List<BlockClusterSource> getClusterSources() {
        return (List<BlockClusterSource>)(List)this.sources;
    }

    public static void initialize() {
        if (instance != null) {
            throw new IllegalStateException("Cluster interactions have already been initialized!");
        }
        List<RegisterWorldInteractionsEvent> postedEvents = (List<RegisterWorldInteractionsEvent>)(List)Lists.newArrayList();
        ImmutableMap.Builder<EntityType<?>, WitherStormPullBehavior<?>> pullBehaviors = (ImmutableMap.Builder<EntityType<?>, WitherStormPullBehavior<?>>)(ImmutableMap.Builder)ImmutableMap.builder();
        ImmutableList.Builder<BlockClusterSource> sources = (ImmutableList.Builder<BlockClusterSource>)(ImmutableList.Builder)ImmutableList.builder();
        ModLoader.get().runEventGenerator(WitherStormWorldInteractions::lambda$initialize$0 /* captured: postedEvents */);
        Iterator var3 = postedEvents.iterator();
        while (true) {
            if (!var3.hasNext()) break;
            RegisterWorldInteractionsEvent event = (RegisterWorldInteractionsEvent)var3.next();
            pullBehaviors.putAll(event.pullBehaviors);
            sources.addAll(event.sources);
        }
        instance = new WitherStormWorldInteractions((Map<EntityType<?>, WitherStormPullBehavior<?>>)(Map)pullBehaviors.buildKeepingLast(), (List<BlockClusterSource>)(List)sources.build());
    }

    public static WitherStormWorldInteractions getInstance() {
        return (WitherStormWorldInteractions)Objects.requireNonNull(instance, "Cluster interactions have not been initialized yet");
    }
}
