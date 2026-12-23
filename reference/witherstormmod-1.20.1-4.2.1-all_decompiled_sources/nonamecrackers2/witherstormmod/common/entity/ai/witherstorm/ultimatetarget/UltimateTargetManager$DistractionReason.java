/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.ultimatetarget;

import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.ultimatetarget.UltimateTargetManager;

public enum UltimateTargetManager$DistractionReason {
    public static final UltimateTargetManager.DistractionReason FINISHED_CHASING = new UltimateTargetManager.DistractionReason("FINISHED_CHASING", 0);
    public static final UltimateTargetManager.DistractionReason FINISHED_CHASING_DELAYED = new UltimateTargetManager.DistractionReason("FINISHED_CHASING_DELAYED", 1);
    public static final UltimateTargetManager.DistractionReason TIRED_OF_CHASING = new UltimateTargetManager.DistractionReason("TIRED_OF_CHASING", 2);
    public static final UltimateTargetManager.DistractionReason FORCED = new UltimateTargetManager.DistractionReason("FORCED", 3);
    private static final /* synthetic */ UltimateTargetManager.DistractionReason[] $VALUES;

    public static UltimateTargetManager.DistractionReason[] values() {
        return (UltimateTargetManager.DistractionReason[])$VALUES.clone();
    }

    public static UltimateTargetManager.DistractionReason valueOf(String name) {
        return (UltimateTargetManager.DistractionReason)Enum.valueOf(UltimateTargetManager.DistractionReason.class, name);
    }

    private UltimateTargetManager$DistractionReason() {
    }

    private static /* synthetic */ UltimateTargetManager.DistractionReason[] $values() {
        UltimateTargetManager.DistractionReason[] tmp0 = new UltimateTargetManager.DistractionReason[4];
        tmp0[0] = FINISHED_CHASING;
        tmp0[1] = FINISHED_CHASING_DELAYED;
        tmp0[2] = TIRED_OF_CHASING;
        tmp0[3] = FORCED;
        return tmp0;
    }

    static {
        $VALUES = UltimateTargetManager.DistractionReason.$values();
    }
}
