package nonamecrackers2.witherstormmod.api.common.event;

import net.neoforged.bus.api.Event;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/** Base class for public Wither Storm extension events. */
public abstract class WitherStormEvent extends Event {
   private final WitherStormEntity storm;

   protected WitherStormEvent(WitherStormEntity storm) {
      this.storm = storm;
   }

   public WitherStormEntity getEntity() {
      return storm;
   }
}
