/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.predicate;

import java.util.List;
import java.util.function.Predicate;
import nonamecrackers2.witherstormmod.common.predicate.PredicateBuilder;

public enum PredicateBuilder$Comparison {
    public static final PredicateBuilder.Comparison OR = new PredicateBuilder.Comparison.1("OR", 0);
    public static final PredicateBuilder.Comparison AND = new PredicateBuilder.Comparison.2("AND", 1);
    private static final /* synthetic */ PredicateBuilder.Comparison[] $VALUES;

    public static PredicateBuilder.Comparison[] values() {
        return (PredicateBuilder.Comparison[])$VALUES.clone();
    }

    public static PredicateBuilder.Comparison valueOf(String name) {
        return (PredicateBuilder.Comparison)Enum.valueOf(PredicateBuilder.Comparison.class, name);
    }

    private PredicateBuilder$Comparison() {
    }

    protected abstract <T> Predicate<T> combine(Predicate<T> var1, Predicate<T> var2);

    public <T> Predicate<T> combine(List<Predicate<T>> predicates) {
        if (predicates.isEmpty()) {
            return PredicateBuilder.Comparison::lambda$combine$0;
        }
        Predicate<T> base = (Predicate<T>)(Predicate)(Predicate)predicates.get(0);
        int i = 1;
        while (true) {
            if (i >= predicates.size()) break;
            base = (Predicate<T>)(Predicate)this.combine(base, (Predicate<T>)(Predicate)(Predicate)predicates.get(i));
            i++;
        }
        return base;
    }

    private static /* synthetic */ PredicateBuilder.Comparison[] $values() {
        PredicateBuilder.Comparison[] tmp0 = new PredicateBuilder.Comparison[2];
        tmp0[0] = OR;
        tmp0[1] = AND;
        return tmp0;
    }

    static {
        $VALUES = PredicateBuilder.Comparison.$values();
    }
}
