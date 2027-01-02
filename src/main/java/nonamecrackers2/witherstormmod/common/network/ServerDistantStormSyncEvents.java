package nonamecrackers2.witherstormmod.common.network;

import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;

/**
 * Broadcasts distant visual snapshots independently of the entity tick.
 * A Storm may remain loaded while its chunk is outside the server's entity-ticking area.
 */
@EventBusSubscriber(modid = "witherstormmod", bus = EventBusSubscriber.Bus.GAME)
public final class ServerDistantStormSyncEvents {
   private ServerDistantStormSyncEvents() {
   }

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      for (ServerLevel level : event.getServer().getAllLevels()) {
         if ((level.getGameTime() & 1L) != 0L) {
            continue;
         }

         for (Entity entity : level.getAllEntities()) {
            if (entity instanceof WitherStormEntity storm
                  && (storm.getType() == WitherStormModEntityTypes.WITHER_STORM.get()
                     || storm.getType() == WitherStormModEntityTypes.WITHER_STORM_SEGMENT.get())
                  && !storm.isRemoved()) {
               DistantStormSnapshotPayload.sendSnapshot(level, storm);
            }
         }
      }
   }
}
