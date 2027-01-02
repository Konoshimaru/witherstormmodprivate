package nonamecrackers2.witherstormmod.common.world;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import net.neoforged.neoforge.common.world.chunk.TicketController;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/**
 * Keeps every Wither Storm and segment loaded and ticking. NeoForge saves these tickets with the
 * world, so a distant Storm is loaded again after a restart.
 */
@EventBusSubscriber(modid = "witherstormmod", bus = EventBusSubscriber.Bus.MOD)
public final class StormChunkLoading {
   private static final TicketController CONTROLLER =
      new TicketController(ResourceLocation.fromNamespaceAndPath("witherstormmod", "storm"));
   private static final String KEY = "witherstormmodForcedChunk";
   private static final int RADIUS = 2;

   private StormChunkLoading() {
   }

   @SubscribeEvent
   public static void register(RegisterTicketControllersEvent event) {
      event.register(CONTROLLER);
   }

   /** Short-lived ticket for the configured area; the saved tickets above only keep the centre alive. */
   private static final net.minecraft.server.level.TicketType<ChunkPos> AREA = net.minecraft.server.level.TicketType.create(
      "witherstormmod:storm_area", java.util.Comparator.comparingLong(ChunkPos::toLong), 40);

   private static void set(ServerLevel level, WitherStormEntity storm, ChunkPos center, boolean load) {
      for (int x = -RADIUS; x <= RADIUS; x++) {
         for (int z = -RADIUS; z <= RADIUS; z++) {
            CONTROLLER.forceChunk(level, storm, center.x + x, center.z + z, load, true);
         }
      }
   }

   @EventBusSubscriber(modid = "witherstormmod")
   public static final class Updates {
      @SubscribeEvent
      public static void onTick(EntityTickEvent.Post event) {
         if (!(event.getEntity() instanceof WitherStormEntity storm) || !(storm.level() instanceof ServerLevel level)
               || !storm.isAlive()) return;
         var data = storm.getPersistentData();
         ChunkPos now = storm.chunkPosition();
         if (storm.tickCount % 20 == 0 || storm.tickCount == 1) {
            level.getChunkSource().addRegionTicket(AREA, now,
               nonamecrackers2.witherstormmod.common.config.WitherStormModConfig.CHUNK_LOADING_RADIUS.get(), now);
         }
         boolean held = data.contains(KEY);
         if (held && data.getLong(KEY) == now.toLong()) return;
         // Load the new area before releasing the old one; shared chunks are then re-added.
         if (held) set(level, storm, new ChunkPos(data.getLong(KEY)), false);
         set(level, storm, now, true);
         data.putLong(KEY, now.toLong());
      }

      /** Releases the area when the Storm dies or changes dimension, but not when it is merely unloaded. */
      @SubscribeEvent
      public static void onLeave(EntityLeaveLevelEvent event) {
         if (!(event.getEntity() instanceof WitherStormEntity storm) || !(event.getLevel() instanceof ServerLevel level)) return;
         var reason = storm.getRemovalReason();
         var data = storm.getPersistentData();
         if (reason != null && (reason.shouldDestroy() || reason == net.minecraft.world.entity.Entity.RemovalReason.CHANGED_DIMENSION)
               && data.contains(KEY)) {
            set(level, storm, new ChunkPos(data.getLong(KEY)), false);
            data.remove(KEY);
         }
      }
   }
}
