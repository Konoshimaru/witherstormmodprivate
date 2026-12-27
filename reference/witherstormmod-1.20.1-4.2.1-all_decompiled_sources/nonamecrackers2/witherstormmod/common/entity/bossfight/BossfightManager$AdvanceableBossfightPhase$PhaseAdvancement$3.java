/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.bossfight;

import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.common.entity.bossfight.BossfightManager;

final class BossfightManager$AdvanceableBossfightPhase$PhaseAdvancement$3
extends BossfightManager.AdvanceableBossfightPhase.PhaseAdvancement {
    public <T extends Entity> void toNextPhase(BossfightManager<T> manager, BossfightManager.AdvanceableBossfightPhase<T> phase) {
        manager.setCurrentPhase(phase.getPhaseToGoTo());
    }
}
