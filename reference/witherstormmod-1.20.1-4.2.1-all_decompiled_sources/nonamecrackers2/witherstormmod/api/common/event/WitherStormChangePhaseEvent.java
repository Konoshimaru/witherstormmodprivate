/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.api.common.event;

import nonamecrackers2.witherstormmod.api.common.event.WitherStormEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

public class WitherStormChangePhaseEvent
extends WitherStormEvent {
    private final int toPhase;

    public WitherStormChangePhaseEvent(WitherStormEntity storm, int toPhase) {
        super(storm);
        this.toPhase = toPhase;
    }

    public int getToPhase() {
        return this.toPhase;
    }
}
