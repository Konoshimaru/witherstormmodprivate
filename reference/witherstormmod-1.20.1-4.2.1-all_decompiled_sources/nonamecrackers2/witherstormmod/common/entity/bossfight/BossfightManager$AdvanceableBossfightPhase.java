/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.bossfight;

import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.common.entity.bossfight.BossfightManager;
import nonamecrackers2.witherstormmod.common.entity.bossfight.BossfightPhase;

public class BossfightManager$AdvanceableBossfightPhase<T extends Entity> {
    private final BossfightPhase<T> phase;
    private final BossfightManager.AdvanceableBossfightPhase.PhaseAdvancement phaseAdvancement;
    private final int nextPhase;

    public BossfightManager$AdvanceableBossfightPhase(BossfightPhase<T> phase, BossfightManager.AdvanceableBossfightPhase.PhaseAdvancement advancement, int next) {
        this.phase = phase;
        this.phaseAdvancement = advancement;
        this.nextPhase = next;
    }

    public void advance(BossfightManager<T> manager) {
        this.phaseAdvancement.toNextPhase(manager, this);
    }

    public int getPhaseToGoTo() {
        return this.nextPhase;
    }

    public BossfightPhase<T> getPhase() {
        return (BossfightPhase<T>)(BossfightPhase)this.phase;
    }
}
