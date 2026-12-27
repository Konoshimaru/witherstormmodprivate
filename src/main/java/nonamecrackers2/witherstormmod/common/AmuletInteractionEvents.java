package nonamecrackers2.witherstormmod.common;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import nonamecrackers2.witherstormmod.common.item.AmuletItem;

/** Original: binding happens before a mob's own right-click action (trading, riding and so on). */
@EventBusSubscriber(modid = "witherstormmod")
public class AmuletInteractionEvents {
   @SubscribeEvent
   public static void onInteract(PlayerInteractEvent.EntityInteract event) {
      if (!(event.getItemStack().getItem() instanceof AmuletItem) || !(event.getTarget() instanceof LivingEntity target)) return;
      var result = event.getItemStack().interactLivingEntity(event.getEntity(), target, event.getHand());
      if (result.consumesAction()) {
         event.setCancellationResult(result);
         event.setCanceled(true);
      }
   }
}
