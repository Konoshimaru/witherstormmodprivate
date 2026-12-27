/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.api.common.entity;

import nonamecrackers2.witherstormmod.api.common.entity.WitherStormBase;

public enum WitherStormBase$DistractionType {
    public static final WitherStormBase.DistractionType ENTITY_BASED = new WitherStormBase.DistractionType("ENTITY_BASED", 0);
    public static final WitherStormBase.DistractionType STRUCTURES = new WitherStormBase.DistractionType("STRUCTURES", 1);
    private static final /* synthetic */ WitherStormBase.DistractionType[] $VALUES;

    public static WitherStormBase.DistractionType[] values() {
        return (WitherStormBase.DistractionType[])$VALUES.clone();
    }

    public static WitherStormBase.DistractionType valueOf(String name) {
        return (WitherStormBase.DistractionType)Enum.valueOf(WitherStormBase.DistractionType.class, name);
    }

    private WitherStormBase$DistractionType() {
    }

    private static /* synthetic */ WitherStormBase.DistractionType[] $values() {
        WitherStormBase.DistractionType[] tmp0 = new WitherStormBase.DistractionType[2];
        tmp0[0] = ENTITY_BASED;
        tmp0[1] = STRUCTURES;
        return tmp0;
    }

    static {
        $VALUES = WitherStormBase.DistractionType.$values();
    }
}
