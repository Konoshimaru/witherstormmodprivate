package nonamecrackers2.witherstormmod.api.common.event;

import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.ICancellableEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/**
 * Fired when the Wither Storm is credited with consuming an entity or block cluster.
 * Listeners may change the consumed amount or cancel the progression credit entirely.
 * Cancelling does not prevent the original absorption/removal operation.
 */
public class WitherStormConsumeEvent extends WitherStormEvent implements ICancellableEvent {
   @Nullable
   private final Entity consumedEntity;
   private int consumedAmount;

   public WitherStormConsumeEvent(WitherStormEntity storm, @Nullable Entity consumedEntity, int consumedAmount) {
      super(storm);
      this.consumedEntity = consumedEntity;
      this.consumedAmount = consumedAmount;
   }

   @Nullable
   public Entity getConsumedEntity() {
      return consumedEntity;
   }

   public int getConsumedAmount() {
      return consumedAmount;
   }

   public void setConsumedAmount(int amount) {
      consumedAmount = amount;
   }
}
