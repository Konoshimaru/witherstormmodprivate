package nonamecrackers2.witherstormmod.common.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;

/** Spawns one Storm at the spawn platform after a delay, when enabled in the config. */
@EventBusSubscriber(modid = "witherstormmod")
public class StormAutoSpawner extends SavedData {
   private int ticks;
   private boolean spawned;

   private static StormAutoSpawner load(CompoundTag tag, HolderLookup.Provider provider) {
      StormAutoSpawner data = new StormAutoSpawner();
      data.ticks = tag.getInt("TickCount");
      data.spawned = tag.getBoolean("HasSpawnedWitherStorm");
      return data;
   }

   @Override
   public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
      tag.putInt("TickCount", ticks);
      tag.putBoolean("HasSpawnedWitherStorm", spawned);
      return tag;
   }

   @SubscribeEvent
   public static void onLevelTick(LevelTickEvent.Post event) {
      if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD
            || !WitherStormModConfig.AUTO_SPAWN_WITHER_STORM.get() || level.players().isEmpty()) return;
      StormAutoSpawner data = level.getDataStorage().computeIfAbsent(
         new SavedData.Factory<>(StormAutoSpawner::new, StormAutoSpawner::load), "witherstorm_auto_spawn");
      if (data.spawned) return;
      data.ticks++;
      data.setDirty();
      if (data.ticks <= Math.max(WitherStormModConfig.AUTO_SPAWN_TIME.get() * 1200, 100)) return;

       BlockPos pos = platformSpawn(level);
       WitherStormEntity storm = WitherStormModEntityTypes.WITHER_STORM.get().create(level);
       if (storm == null) return;

       storm.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
       storm.setInvulnerableTicks(220);

       if (level.addFreshEntity(storm)) {
           data.spawned = true;
           data.setDirty();
       }
   }

   private static BlockPos platformSpawn(ServerLevel level) {
      for (StructureStart start : level.getChunk(0, 0).getAllStarts().values()) {
         for (StructurePiece piece : start.getPieces()) {
            if (piece instanceof StormSpawnPlatformPiece platform && platform.getSpawnPos() != null) {
               return platform.getSpawnPos();
            }
         }
      }
      return new BlockPos(0, level.getHeight(Heightmap.Types.WORLD_SURFACE, 0, 0), 0);
   }
}
