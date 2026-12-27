/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.predicate;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.function.Predicate;

public abstract class PredicateBuilder<T, B extends PredicateBuilder<T, B>> {
    private final List<Predicate<T>> predicates = (List<Predicate<T>>)(List)Lists.newArrayList();
    private final Comparison comparisonMethod;

    protected PredicateBuilder(Comparison comparisonMethod) {
        this.comparisonMethod = comparisonMethod;
    }

    public B addTest(Predicate<T> predicate) {
        this.predicates.add(predicate);
        return (B)this;
    }

    public B isInstanceOf(Class<?> clazz) {
        return (B)this.addTest(PredicateBuilder::lambda$isInstanceOf$0 /* captured: clazz */);
    }

    public B isNotInstanceOf(Class<?> clazz) {
        return (B)this.addTest(PredicateBuilder::lambda$isNotInstanceOf$1 /* captured: clazz */);
    }

    public B isExactly(Class<? extends T> clazz) {
        return (B)this.addTest(PredicateBuilder::lambda$isExactly$2 /* captured: clazz */);
    }

    public B isNotExactly(Class<? extends T> clazz) {
        return (B)this.addTest(PredicateBuilder::lambda$isNotExactly$3 /* captured: clazz */);
    }

    public Predicate<T> build() {
        return (Predicate<T>)(Predicate)this.comparisonMethod.combine(this.predicates);
    }
}
