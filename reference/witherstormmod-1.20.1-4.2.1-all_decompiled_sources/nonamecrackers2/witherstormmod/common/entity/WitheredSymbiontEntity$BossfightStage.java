/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;

public enum WitheredSymbiontEntity$BossfightStage {
    public static final WitheredSymbiontEntity.BossfightStage ATTACKING = new WitheredSymbiontEntity.BossfightStage.1("ATTACKING", 0);
    public static final WitheredSymbiontEntity.BossfightStage SUMMONING = new WitheredSymbiontEntity.BossfightStage.2("SUMMONING", 1);
    public static final WitheredSymbiontEntity.BossfightStage VULNERABLE = new WitheredSymbiontEntity.BossfightStage.3("VULNERABLE", 2);
    private static final /* synthetic */ WitheredSymbiontEntity.BossfightStage[] $VALUES;

    public static WitheredSymbiontEntity.BossfightStage[] values() {
        return (WitheredSymbiontEntity.BossfightStage[])$VALUES.clone();
    }

    public static WitheredSymbiontEntity.BossfightStage valueOf(String name) {
        return (WitheredSymbiontEntity.BossfightStage)Enum.valueOf(WitheredSymbiontEntity.BossfightStage.class, name);
    }

    private WitheredSymbiontEntity$BossfightStage() {
    }

    public boolean shouldDoNothing() {
        return false;
    }

    public void init(WitheredSymbiontEntity entity) {
        entity.setStageTicks(0);
    }

    public void finish(WitheredSymbiontEntity entity) {
    }

    public boolean shouldMoveToNextStage(WitheredSymbiontEntity entity) {
        return false;
    }

    private static /* synthetic */ WitheredSymbiontEntity.BossfightStage[] $values() {
        WitheredSymbiontEntity.BossfightStage[] tmp0 = new WitheredSymbiontEntity.BossfightStage[3];
        tmp0[0] = ATTACKING;
        tmp0[1] = SUMMONING;
        tmp0[2] = VULNERABLE;
        return tmp0;
    }

    static {
        $VALUES = WitheredSymbiontEntity.BossfightStage.$values();
    }
}
