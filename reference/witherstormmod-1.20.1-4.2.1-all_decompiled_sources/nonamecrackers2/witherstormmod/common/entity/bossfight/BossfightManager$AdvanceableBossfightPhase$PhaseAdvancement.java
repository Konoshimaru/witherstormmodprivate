/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.bossfight;

import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.common.entity.bossfight.BossfightManager;

public enum BossfightManager$AdvanceableBossfightPhase$PhaseAdvancement {
    public static final BossfightManager.AdvanceableBossfightPhase.PhaseAdvancement NEXT = new BossfightManager.AdvanceableBossfightPhase.PhaseAdvancement.1("NEXT", 0);
    public static final BossfightManager.AdvanceableBossfightPhase.PhaseAdvancement PREVIOUS = new BossfightManager.AdvanceableBossfightPhase.PhaseAdvancement.2("PREVIOUS", 1);
    public static final BossfightManager.AdvanceableBossfightPhase.PhaseAdvancement SPECIFIED = new BossfightManager.AdvanceableBossfightPhase.PhaseAdvancement.3("SPECIFIED", 2);
    private static final /* synthetic */ BossfightManager.AdvanceableBossfightPhase.PhaseAdvancement[] $VALUES;

    public static BossfightManager.AdvanceableBossfightPhase.PhaseAdvancement[] values() {
        return (BossfightManager.AdvanceableBossfightPhase.PhaseAdvancement[])$VALUES.clone();
    }

    public static BossfightManager.AdvanceableBossfightPhase.PhaseAdvancement valueOf(String name) {
        return (BossfightManager.AdvanceableBossfightPhase.PhaseAdvancement)Enum.valueOf(BossfightManager.AdvanceableBossfightPhase.PhaseAdvancement.class, name);
    }

    private BossfightManager$AdvanceableBossfightPhase$PhaseAdvancement() {
    }

    public abstract <T extends Entity> void toNextPhase(BossfightManager<T> var1, BossfightManager.AdvanceableBossfightPhase<T> var2);

    private static /* synthetic */ BossfightManager.AdvanceableBossfightPhase.PhaseAdvancement[] $values() {
        BossfightManager.AdvanceableBossfightPhase.PhaseAdvancement[] tmp0 = new BossfightManager.AdvanceableBossfightPhase.PhaseAdvancement[3];
        tmp0[0] = NEXT;
        tmp0[1] = PREVIOUS;
        tmp0[2] = SPECIFIED;
        return tmp0;
    }

    static {
        $VALUES = BossfightManager.AdvanceableBossfightPhase.PhaseAdvancement.$values();
    }
}
