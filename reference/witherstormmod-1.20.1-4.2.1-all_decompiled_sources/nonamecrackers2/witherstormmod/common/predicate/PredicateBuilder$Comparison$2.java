/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.predicate;

import java.util.function.Predicate;
import nonamecrackers2.witherstormmod.common.predicate.PredicateBuilder;

final class PredicateBuilder$Comparison$2
extends PredicateBuilder.Comparison {
    protected <T> Predicate<T> combine(Predicate<T> current, Predicate<T> other) {
        return (Predicate<T>)(Predicate)current.and(other);
    }
}
