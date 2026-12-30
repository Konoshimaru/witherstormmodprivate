package nonamecrackers2.witherstormmod.api.common.event;

import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/** Fired immediately before the Storm's phase value is changed. */
public class WitherStormChangePhaseEvent extends WitherStormEvent {
   private final int toPhase;

   public WitherStormChangePhaseEvent(WitherStormEntity storm, int toPhase) {
      super(storm);
      this.toPhase = toPhase;
   }

   public int getToPhase() {
      return toPhase;
   }
}
