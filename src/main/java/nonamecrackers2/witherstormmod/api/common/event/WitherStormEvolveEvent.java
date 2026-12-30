package nonamecrackers2.witherstormmod.api.common.event;

import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/** Fired when the Storm is about to evolve to another phase. */
public class WitherStormEvolveEvent extends WitherStormEvent {
   private final int toPhase;

   public WitherStormEvolveEvent(WitherStormEntity storm, int toPhase) {
      super(storm);
      this.toPhase = toPhase;
   }

   public int getToPhase() {
      return toPhase;
   }
}
