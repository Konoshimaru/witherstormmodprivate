/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.capability;

import nonamecrackers2.witherstormmod.common.capability.WitherStormBowelsManager;

public enum WitherStormBowelsManager$BowelsEnterStatus {
    public static final WitherStormBowelsManager.BowelsEnterStatus SUCCESS = new WitherStormBowelsManager.BowelsEnterStatus("SUCCESS", 0);
    public static final WitherStormBowelsManager.BowelsEnterStatus CANT_SETUP_BOWELS = new WitherStormBowelsManager.BowelsEnterStatus("CANT_SETUP_BOWELS", 1);
    public static final WitherStormBowelsManager.BowelsEnterStatus ENTITY_CANNOT_CHANGE = new WitherStormBowelsManager.BowelsEnterStatus("ENTITY_CANNOT_CHANGE", 2);
    private static final /* synthetic */ WitherStormBowelsManager.BowelsEnterStatus[] $VALUES;

    public static WitherStormBowelsManager.BowelsEnterStatus[] values() {
        return (WitherStormBowelsManager.BowelsEnterStatus[])$VALUES.clone();
    }

    public static WitherStormBowelsManager.BowelsEnterStatus valueOf(String name) {
        return (WitherStormBowelsManager.BowelsEnterStatus)Enum.valueOf(WitherStormBowelsManager.BowelsEnterStatus.class, name);
    }

    private WitherStormBowelsManager$BowelsEnterStatus() {
    }

    private static /* synthetic */ WitherStormBowelsManager.BowelsEnterStatus[] $values() {
        WitherStormBowelsManager.BowelsEnterStatus[] tmp0 = new WitherStormBowelsManager.BowelsEnterStatus[3];
        tmp0[0] = SUCCESS;
        tmp0[1] = CANT_SETUP_BOWELS;
        tmp0[2] = ENTITY_CANNOT_CHANGE;
        return tmp0;
    }

    static {
        $VALUES = WitherStormBowelsManager.BowelsEnterStatus.$values();
    }
}
