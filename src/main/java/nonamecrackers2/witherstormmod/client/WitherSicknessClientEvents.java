package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherSicknessTracker;

/**
 * Advances client-side sickness presentation once per client tick, matching the
 * reference ClientTickEvent.END loop over the entities present in the client level.
 * The server remains authoritative for applying and removing the actual effect.
 */
@EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT)
public final class WitherSicknessClientEvents {
   private WitherSicknessClientEvents() {
   }

   @SubscribeEvent
   public static void onClientTick(ClientTickEvent.Post event) {
      Minecraft minecraft = Minecraft.getInstance();
      ClientLevel level = minecraft.level;
      if (level == null || minecraft.isPaused()) {
         return;
      }

      for (Entity entity : level.entitiesForRendering()) {
         if (entity instanceof LivingEntity living) {
            WitherSicknessTracker.tickClient(living);
         }
      }
   }
}
