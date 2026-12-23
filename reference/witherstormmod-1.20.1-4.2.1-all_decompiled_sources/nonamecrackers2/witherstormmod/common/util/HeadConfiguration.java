/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.util;

import com.google.common.collect.ImmutableList;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

public record HeadConfiguration(Predicate<WitherStormEntity> predicate, Int2ObjectMap<Vec3> offsetsByHead) {
    public static Builder builder(Predicate<WitherStormEntity> predicate) {
        return new Builder(predicate);
    }

    public static Builder forPhase(int phase) {
        return HeadConfiguration.builder(HeadConfiguration::lambda$forPhase$0 /* captured: phase */);
    }

    public Vec3 getOffsetForHead(int head) {
        return (Vec3)((Int2ObjectMap<Vec3>)(Int2ObjectMap)this.offsetsByHead()).getOrDefault(head, Vec3.f_82478_);
    }

    public static List<HeadConfiguration> makeSameFor(Consumer<Builder> consumer, int ... phases) {
        ImmutableList.Builder<HeadConfiguration> configurations = (ImmutableList.Builder<HeadConfiguration>)(ImmutableList.Builder)ImmutableList.builder();
        for (int phase : phases) {
            Builder builder = HeadConfiguration.forPhase(phase);
            consumer.accept(builder);
            configurations.add(builder.build());
        }
        return (List<HeadConfiguration>)(List)configurations.build();
    }
}
