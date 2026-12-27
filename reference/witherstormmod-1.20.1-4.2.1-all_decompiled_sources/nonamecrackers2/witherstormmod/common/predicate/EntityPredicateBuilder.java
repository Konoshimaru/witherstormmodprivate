/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.predicate;

import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import nonamecrackers2.witherstormmod.common.predicate.PredicateBuilder;

public class EntityPredicateBuilder<T extends Entity>
extends PredicateBuilder<T, EntityPredicateBuilder<T>> {
    private EntityPredicateBuilder(PredicateBuilder.Comparison comparisonMethod) {
        super(comparisonMethod);
    }

    public static <T extends Entity> EntityPredicateBuilder<T> or() {
        return new EntityPredicateBuilder(PredicateBuilder.Comparison.OR);
    }

    public static <T extends Entity> EntityPredicateBuilder<T> and() {
        return new EntityPredicateBuilder(PredicateBuilder.Comparison.AND);
    }

    public EntityPredicateBuilder<T> isExactly(EntityType<? extends T> type) {
        return (EntityPredicateBuilder)this.addTest(EntityPredicateBuilder::lambda$isExactly$0 /* captured: type */);
    }

    public EntityPredicateBuilder<T> isNotExactly(EntityType<? extends T> type) {
        return (EntityPredicateBuilder)this.addTest(EntityPredicateBuilder::lambda$isNotExactly$1 /* captured: type */);
    }

    public EntityPredicateBuilder<T> isTag(TagKey<EntityType<?>> tag) {
        return (EntityPredicateBuilder)this.addTest(EntityPredicateBuilder::lambda$isTag$2 /* captured: tag */);
    }

    public EntityPredicateBuilder<T> isNotTag(TagKey<EntityType<?>> tag) {
        return (EntityPredicateBuilder)this.addTest(EntityPredicateBuilder::lambda$isNotTag$3 /* captured: tag */);
    }
}
