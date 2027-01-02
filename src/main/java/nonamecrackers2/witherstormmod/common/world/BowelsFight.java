package nonamecrackers2.witherstormmod.common.world;

import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

/** Entry to and exit from the bowels, using the original bowels structure and its positions. */
@EventBusSubscriber(modid = "witherstormmod")
public final class BowelsFight {
   public static final ResourceKey<Level> BOWELS = ResourceKey.create(Registries.DIMENSION,
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "bowels"));
   private static final ResourceKey<Structure> STRUCTURE = ResourceKey.create(Registries.STRUCTURE,
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "bowels"));
   private static final String OWNER_KEY = "WitherStormBowelsOwner";
   private static final String RETURN_DIMENSION_KEY = "WitherStormBowelsReturnDimension";
   private static final String RETURN_X_KEY = "WitherStormBowelsReturnX";
   private static final String RETURN_Y_KEY = "WitherStormBowelsReturnY";
   private static final String RETURN_Z_KEY = "WitherStormBowelsReturnZ";
   private static final TicketType<ChunkPos> BOWELS_TICKET = TicketType.create(
      "witherstormmod:bowels", Comparator.comparingLong(ChunkPos::toLong));

   private BowelsFight() {
   }

   private static final class Arenas extends SavedData {
      final Set<UUID> prepared = new HashSet<>();
      final Set<UUID> completed = new HashSet<>();
      // Arenas whose Command Block was beaten; these are never restored.
      final Set<UUID> defeated = new HashSet<>();
      // Runtime only: consecutive checks on which the Command Block was missing.
      final Map<UUID, Integer> missingBlock = new java.util.HashMap<>();
      final Map<UUID, BlockPos> reservedCenters = new LinkedHashMap<>();
      // Runtime-only mirror of tickets applied to the chunk source.
      final Map<UUID, ChunkPos> forcedTickets = new LinkedHashMap<>();
      // The arena centre and the chunk containing its StructureStart are not
      // guaranteed to be the same chunk. Persist both so reloads resolve exactly.
      final Map<UUID, ChunkPos> reservedStartChunks = new LinkedHashMap<>();

      static Arenas get(ServerLevel level) {
         return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Arenas::new, Arenas::load), "witherstorm_bowels");
      }

      static Arenas load(CompoundTag tag, HolderLookup.Provider provider) {
         Arenas data = new Arenas();
         for (Tag entry : tag.getList("Storms", Tag.TAG_STRING)) {
            try {
               data.prepared.add(UUID.fromString(entry.getAsString()));
            } catch (IllegalArgumentException ignored) {
               // Ignore malformed legacy entries without discarding valid arena data.
            }
         }
         for (Tag entry : tag.getList("Completed", Tag.TAG_STRING)) {
            try {
               data.completed.add(UUID.fromString(entry.getAsString()));
            } catch (IllegalArgumentException ignored) {
               // Ignore malformed legacy entries without discarding valid arena data.
            }
         }
         for (Tag entry : tag.getList("Defeated", Tag.TAG_STRING)) {
            try {
               data.defeated.add(UUID.fromString(entry.getAsString()));
            } catch (IllegalArgumentException ignored) {
               // Ignore malformed entries without discarding valid arena data.
            }
         }
         for (Tag raw : tag.getList("Reservations", Tag.TAG_COMPOUND)) {
            if (!(raw instanceof CompoundTag entry) || !entry.hasUUID("Storm")
                  || !entry.contains("X", Tag.TAG_INT) || !entry.contains("Z", Tag.TAG_INT)) continue;
            UUID storm = entry.getUUID("Storm");
            data.reservedCenters.put(storm, new BlockPos(entry.getInt("X"), 0, entry.getInt("Z")));
            if (entry.contains("StartX", Tag.TAG_INT) && entry.contains("StartZ", Tag.TAG_INT)) {
               data.reservedStartChunks.put(storm, new ChunkPos(entry.getInt("StartX"), entry.getInt("StartZ")));
            }
         }
         return data;
      }

      @Override
      public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
         ListTag preparedList = new ListTag();
         for (UUID id : prepared) preparedList.add(net.minecraft.nbt.StringTag.valueOf(id.toString()));
         tag.put("Storms", preparedList);

         ListTag completedList = new ListTag();
         for (UUID id : completed) completedList.add(net.minecraft.nbt.StringTag.valueOf(id.toString()));
         tag.put("Completed", completedList);

         ListTag defeatedList = new ListTag();
         for (UUID id : defeated) defeatedList.add(net.minecraft.nbt.StringTag.valueOf(id.toString()));
         tag.put("Defeated", defeatedList);

         ListTag reservations = new ListTag();
         for (Map.Entry<UUID, BlockPos> reservation : reservedCenters.entrySet()) {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Storm", reservation.getKey());
            entry.putInt("X", reservation.getValue().getX());
            entry.putInt("Z", reservation.getValue().getZ());
            ChunkPos startChunk = reservedStartChunks.get(reservation.getKey());
            if (startChunk != null) {
               entry.putInt("StartX", startChunk.x);
               entry.putInt("StartZ", startChunk.z);
            }
            reservations.add(entry);
         }
         tag.put("Reservations", reservations);
         return tag;
      }

      boolean isReservedByOther(UUID storm, BlockPos center) {
         for (Map.Entry<UUID, BlockPos> reservation : reservedCenters.entrySet()) {
            if (!reservation.getKey().equals(storm)
                  && reservation.getValue().getX() == center.getX()
                  && reservation.getValue().getZ() == center.getZ()) return true;
         }
         return false;
      }

      void reserve(UUID storm, BlockPos center, ChunkPos startChunk) {
         BlockPos normalized = new BlockPos(center.getX(), 0, center.getZ());
         boolean changed = !normalized.equals(reservedCenters.put(storm, normalized));
         changed |= !startChunk.equals(reservedStartChunks.put(storm, startChunk));
         if (changed) setDirty();
      }
   }

   /** Adds/removes the original radius-three arena ticket, including forced ticking. */
   private static void forceChunks(ServerLevel level, UUID storm, BlockPos center, boolean force) {
      Arenas arenas = Arenas.get(level);
      ChunkPos chunk = new ChunkPos(center);
      ChunkPos previous = arenas.forcedTickets.get(storm);
      if (force) {
         if (chunk.equals(previous)) return;
         if (previous != null) {
            level.getChunkSource().removeRegionTicket(BOWELS_TICKET, previous, 3, previous, true);
         }
         level.getChunkSource().addRegionTicket(BOWELS_TICKET, chunk, 3, chunk, true);
         arenas.forcedTickets.put(storm, chunk);
      } else if (previous != null) {
         level.getChunkSource().removeRegionTicket(BOWELS_TICKET, previous, 3, previous, true);
         arenas.forcedTickets.remove(storm);
      }
   }

   /** Finds a loaded Storm in any server dimension, as the original manager did. */
   private static WitherStormEntity findStorm(ServerLevel bowels, UUID id) {
      for (ServerLevel level : bowels.getServer().getAllLevels()) {
         Entity entity = level.getEntity(id);
         if (entity instanceof WitherStormEntity storm) return storm;
      }
      return null;
   }

   /** Rebuilds the active arena tickets after startup and releases completed instances. */
   private static void refreshArenaTickets(ServerLevel bowels) {
      Arenas arenas = Arenas.get(bowels);
      for (Map.Entry<UUID, BlockPos> entry : arenas.reservedCenters.entrySet()) {
         UUID id = entry.getKey();
         WitherStormEntity storm = findStorm(bowels, id);
         if (storm != null && storm.isAlive()) {
            // A missing UUID lookup means the Storm may simply be in an unloaded
            // chunk/dimension. Do not permanently complete its arena on that basis.
            // Also heal false completion flags written by older versions while the
            // Storm was temporarily unavailable.
            if (arenas.completed.remove(id)) arenas.setDirty();
            forceChunks(bowels, id, entry.getValue(), true);
            restoreMissingCommandBlock(bowels, arenas, id, entry.getValue());
         } else {
            forceChunks(bowels, id, entry.getValue(), false);
            // Only a loaded, explicitly dead Storm is known to have completed.
            if (storm != null && arenas.completed.add(id)) arenas.setDirty();
         }
      }
   }

   /** Records that a Command Block was beaten, so that it is not restored. */
   public static void markDefeated(ServerLevel bowels, UUID storm) {
      Arenas arenas = Arenas.get(bowels);
      if (storm != null && arenas.defeated.add(storm)) arenas.setDirty();
   }

   /** Rebuilds a prepared arena's Command Block if it has vanished while a player is there. */
   private static void restoreMissingCommandBlock(ServerLevel bowels, Arenas arenas, UUID storm, BlockPos center) {
      BlockPos expected = center.above(110);
      boolean missing = arenas.prepared.contains(storm) && !arenas.defeated.contains(storm)
         && bowels.players().stream().anyMatch(player -> player.blockPosition().closerThan(expected, 96.0))
         && bowels.isPositionEntityTicking(expected)
         && bowels.areEntitiesLoaded(ChunkPos.asLong(expected))
         && bowels.getEntitiesOfClass(CommandBlockEntity.class,
               new net.minecraft.world.phys.AABB(expected).inflate(64.0), block -> storm.equals(block.getOwner())).isEmpty();
      if (!missing) {
         arenas.missingBlock.remove(storm);
         return;
      }
      // Several checks in a row, so entities that are still loading are not duplicated.
      if (arenas.missingBlock.merge(storm, 1, Integer::sum) < 5) return;
      arenas.missingBlock.remove(storm);
      StructureStart start = findStart(bowels, storm);
      if (start == null) return;
      arenas.prepared.remove(storm);
      prepare(bowels, storm, center, start.getPieces().get(0).getRotation());
   }

   // ADDITION (not in the original mod): used by the /witherstormmod test commands.
   /** Forgets that an arena was prepared or beaten, so a missing Command Block is rebuilt. */
   public static boolean testResetArena(ServerLevel bowels, UUID storm) {
      Arenas arenas = Arenas.get(bowels);
      boolean changed = arenas.defeated.remove(storm) | arenas.completed.remove(storm);
      if (changed) arenas.setDirty();
      return arenas.prepared.contains(storm);
   }

   /** Finds this Storm's copy of the bowels structure. */
   private static StructureStart findStart(ServerLevel bowels, UUID storm) {
      // Avoid scanning/generating thousands of chunks when this world disabled structures.
      if (!bowels.getServer().getWorldData().worldGenOptions().generateStructures()) return null;
      var holder = bowels.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolder(STRUCTURE).orElse(null);
      if (holder == null) return null;
      RandomSpreadStructurePlacement placement = null;
      for (var candidate : bowels.getChunkSource().getGeneratorState().getPlacementsForStructure(holder)) {
         if (candidate instanceof RandomSpreadStructurePlacement spread) placement = spread;
      }
      if (placement == null) return null;
      Arenas arenas = Arenas.get(bowels);
      BlockPos reservedCenter = arenas.reservedCenters.get(storm);
      // Re-resolve this Storm's saved structure-start chunk first. The first
      // structure piece's centre can be in a different chunk from its start.
      if (reservedCenter != null && arenas.reservedStartChunks.containsKey(storm)) {
         ChunkPos savedChunk = arenas.reservedStartChunks.get(storm);
         ChunkAccess savedAccess = bowels.getChunk(savedChunk.x, savedChunk.z, ChunkStatus.STRUCTURE_STARTS);
         StructureStart savedStart = bowels.structureManager().getStartForStructure(
            SectionPos.bottomOf(savedAccess), holder.value(), savedAccess);
         if (savedStart != null && savedStart.isValid() && !savedStart.getPieces().isEmpty()) {
            BlockPos middle = savedStart.getPieces().get(0).getBoundingBox().getCenter();
            if (reservedCenter.getX() == middle.getX() && reservedCenter.getZ() == middle.getZ()) {
               return savedStart;
            }
         }
         // This reservation already identifies the exact start chunk. Do not
         // silently bind the Storm to a different generated structure if that
         // saved start is missing or no longer matches its saved arena centre.
         return null;
      }

      // Match the original manager: search outward in square rings from the last
      // allocated arena instead of assigning each Storm an arbitrary X-axis slot.
      BlockPos origin;
      if (reservedCenter != null) {
         ChunkPos originChunk = arenas.reservedStartChunks.get(storm);
         if (originChunk == null) originChunk = new ChunkPos(reservedCenter);
         origin = new BlockPos((originChunk.x << 4) + 8, 0, (originChunk.z << 4) + 8);
      } else if (!arenas.reservedStartChunks.isEmpty()) {
         ChunkPos originChunk = arenas.reservedStartChunks.values().stream()
            .reduce((first, second) -> second).orElse(new ChunkPos(0, 0));
         origin = new BlockPos((originChunk.x << 4) + 8, 0, (originChunk.z << 4) + 8);
      } else if (!arenas.reservedCenters.isEmpty()) {
         origin = arenas.reservedCenters.values().stream()
            .reduce((first, second) -> second).orElse(BlockPos.ZERO);
      } else {
         origin = BlockPos.ZERO;
      }
      int sectionX = origin.getX() >> 4;
      int sectionZ = origin.getZ() >> 4;
      for (int area = 0; area <= 100; area++) {
         for (int x = -area; x <= area; x++) {
            boolean edgeX = x == -area || x == area;
            for (int z = -area; z <= area; z++) {
               if (!edgeX && z != -area && z != area) continue;
               ChunkPos at = placement.getPotentialStructureChunk(
                  bowels.getSeed(),
                  sectionX + placement.spacing() * x,
                  sectionZ + placement.spacing() * z);
               if (bowels.structureManager().checkStructurePresence(at, holder.value(), placement, false)
                     == StructureCheckResult.START_NOT_PRESENT) continue;
               ChunkAccess chunk = bowels.getChunk(at.x, at.z, ChunkStatus.STRUCTURE_STARTS);
               StructureStart start = bowels.structureManager().getStartForStructure(
                  SectionPos.bottomOf(chunk), holder.value(), chunk);
               if (start == null || !start.isValid() || start.getPieces().isEmpty()) continue;
               BlockPos middle = start.getPieces().get(0).getBoundingBox().getCenter();
               BlockPos center = new BlockPos(middle.getX(), 0, middle.getZ());
               if (reservedCenter != null && !reservedCenter.equals(center)) continue;
               if (arenas.isReservedByOther(storm, center)) continue;
               arenas.reserve(storm, center, at);
               return start;
            }
         }
      }
      return null;
   }

   /** Saves the latest collision-free destination while the owning Storm is loaded. */
   private static void rememberReturnPosition(ServerPlayer player, UUID stormId) {
      for (ServerLevel level : player.server.getAllLevels()) {
         Entity entity = level.getEntity(stormId);
         if (entity instanceof WitherStormEntity storm && storm.isAlive()) {
            BlockPos safe = findSafeStandingPosition(level, player, storm.blockPosition().below(5));
            // Keep the previous known-good destination if the Storm is currently
            // over obstructed terrain or an unloaded area.
            if (safe != null) storeReturnPosition(player, level, safe);
            return;
         }
      }
   }

   private static void storeReturnPosition(ServerPlayer player, ServerLevel level, BlockPos pos) {
      CompoundTag data = player.getPersistentData();
      data.putString(RETURN_DIMENSION_KEY, level.dimension().location().toString());
      data.putInt(RETURN_X_KEY, pos.getX());
      data.putInt(RETURN_Y_KEY, pos.getY());
      data.putInt(RETURN_Z_KEY, pos.getZ());
   }

   private record ReturnDestination(ServerLevel level, BlockPos position) {
   }

   /** Reads the last saved destination without teleporting before it is validated. */
   private static ReturnDestination getSavedReturnPosition(ServerPlayer player) {
      CompoundTag data = player.getPersistentData();
      ResourceLocation dimensionId = ResourceLocation.tryParse(data.getString(RETURN_DIMENSION_KEY));
      if (dimensionId == null) return null;
      ServerLevel level = player.server.getLevel(ResourceKey.create(Registries.DIMENSION, dimensionId));
      if (level == null) return null;
      return new ReturnDestination(level, new BlockPos(
         data.getInt(RETURN_X_KEY), data.getInt(RETURN_Y_KEY), data.getInt(RETURN_Z_KEY)));
   }

   /**
    * Finds a nearby standing position without forcing arbitrary chunks to load.
    * Search close horizontal rings first, and check both above and below the
    * requested height because a Storm can move through caves or overhangs.
    */
   private static BlockPos findSafeStandingPosition(ServerLevel level, ServerPlayer player, BlockPos origin) {
      for (int radius = 0; radius <= 8; radius++) {
         for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
               if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) continue;
               BlockPos column = origin.offset(dx, 0, dz);
               for (int dy = 0; dy <= 12; dy++) {
                  BlockPos above = column.above(dy);
                  if (isSafeEntrance(level, player, above)) return above;
                  if (dy != 0) {
                     BlockPos below = column.below(dy);
                     if (isSafeEntrance(level, player, below)) return below;
                  }
               }
            }
         }
      }
      return null;
   }

   private static void clearReturnData(ServerPlayer player) {
      CompoundTag data = player.getPersistentData();
      data.remove(OWNER_KEY);
      data.remove(RETURN_DIMENSION_KEY);
      data.remove(RETURN_X_KEY);
      data.remove(RETURN_Y_KEY);
      data.remove(RETURN_Z_KEY);
   }

   /** The original teleporter plays this transport cue only for the travelling player. */
   private static void playTransportSound(ServerPlayer player) {
      player.playNotifySound(WitherStormModSoundEvents.BOWELS_TRANSPORT.get(),
         SoundSource.AMBIENT, 1.0F, 1.0F);
   }

   public static void enter(ServerPlayer player, UUID storm) {
      ServerLevel bowels = player.server.getLevel(BOWELS);
      if (bowels == null || player.level() == bowels || player.isPassenger()) return;
      StructureStart start = findStart(bowels, storm);
      if (start == null) {
         player.sendSystemMessage(Component.literal("The bowels could not be found. Are structures enabled in this world?"));
         return;
      }
      Rotation rotation = start.getPieces().get(0).getRotation();
      BlockPos middle = start.getPieces().get(0).getBoundingBox().getCenter();
      BlockPos center = new BlockPos(middle.getX(), 0, middle.getZ());
      prepare(bowels, storm, center, rotation);
      BlockPos locatePos = getLocatePosition(bowels, start);
      BlockPos pos = findEntrance(bowels, locatePos, rotation, player);
      if (pos == null) {
         player.sendSystemMessage(Component.literal("A safe entrance into the bowels could not be found. Please try again."));
         return;
      }

      player.getPersistentData().putString(OWNER_KEY, storm.toString());
      // The entry location is always available as a fallback; replace it with the
      // Storm's last known location when that entity is currently loaded.
      storeReturnPosition(player, (ServerLevel)player.level(), player.blockPosition());
      rememberReturnPosition(player, storm);
      player.teleportTo(bowels, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5,
         player.getYRot(), player.getXRot());
      player.setDeltaMovement(Vec3.ZERO);
      player.fallDistance = 0.0F;
      playTransportSound(player);
   }

   /** Reproduces the locate position used by the original BowelsInstance. */
   private static BlockPos getLocatePosition(ServerLevel bowels, StructureStart start) {
      var holder = bowels.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolder(STRUCTURE).orElse(null);
      if (holder != null) {
         for (var candidate : bowels.getChunkSource().getGeneratorState().getPlacementsForStructure(holder)) {
            if (candidate instanceof RandomSpreadStructurePlacement spread) {
               return spread.getLocatePos(start.getChunkPos());
            }
         }
      }
      return start.getPieces().isEmpty() ? BlockPos.ZERO
         : start.getPieces().get(0).getBoundingBox().getCenter();
   }

   /**
    * Mirrors the original configurable random Bowels entrance search. The fixed
    * structure-aligned entrance remains the fallback when random entrances are
    * disabled or no suitable underground position is found.
    */
   private static BlockPos findEntrance(ServerLevel bowels, BlockPos locatePos, Rotation rotation,
         ServerPlayer player) {
      if (WitherStormModConfig.RANDOM_BOWELS_ENTRANCE.get()) {
         BlockPos selected = null;
         for (int radius = 96; radius > 35; radius -= 10) {
            int startAngle = bowels.random.nextInt(360);
            for (int i = 0; i < 360 / 20; i++) {
               double angle = Math.toRadians(startAngle + 20 * i);
               BlockPos candidate = new BlockPos(
                  locatePos.getX() + (int)(Math.sin(angle) * radius),
                  112,
                  locatePos.getZ() + (int)(Math.cos(angle) * radius));
               bowels.getChunk(candidate);
               for (int scan = 0; scan < 30; scan++) {
                  if (!bowels.getBlockState(candidate.below()).isAir()) break;
                  candidate = candidate.below();
               }
               if (!SpawnPlacements.isSpawnPositionOk(EntityType.PLAYER, bowels, candidate)
                     || !isSafeEntrance(bowels, player, candidate)) continue;
               long airBlocks = BlockPos.betweenClosedStream(candidate.offset(-10, -10, -10), candidate.offset(10, 10, 10))
                  .filter(scanPos -> bowels.getBlockState(scanPos).isAir()).count();
               if ((double)airBlocks / 8000.0D > 0.2D) continue;
               // Preserve the reference's last-valid-candidate selection order.
               selected = candidate;
            }
         }
         if (selected != null) return selected;
      }

      // Original static entrance: 112 blocks out along the structure, then down to the floor.
      BlockPos pos = locatePos.above(120).offset(new BlockPos(-112, 0, 0).rotate(rotation));
      bowels.getChunk(pos);
      while (pos.getY() > bowels.getMinBuildHeight() + 1
            && bowels.getBlockState(pos).isAir()) {
         pos = pos.below();
      }
      BlockPos fallback = pos.above();
      if (isSafeEntrance(bowels, player, fallback)) return fallback;

      // The old fixed coordinate can land under an overhang or against a wall.
      // Search nearby floor positions and only accept a full player-sized clear volume.
      for (int radius = 0; radius <= 8; radius++) {
         for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
               if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) continue;
               BlockPos column = fallback.offset(dx, 0, dz);
               bowels.getChunk(column);
               for (int dy = 0; dy <= 12; dy++) {
                  BlockPos up = column.above(dy);
                  if (isSafeEntrance(bowels, player, up)) return up;
                  if (dy != 0) {
                     BlockPos down = column.below(dy);
                     if (isSafeEntrance(bowels, player, down)) return down;
                  }
               }
            }
         }
      }

      // Never teleport into an unverified position when the entrance is obstructed.
      return null;
   }

   /** Requires a solid floor and collision-free standing space for the actual player hitbox. */
   private static boolean isSafeEntrance(ServerLevel level, ServerPlayer player, BlockPos feet) {
      if (feet.getY() <= level.getMinBuildHeight()
            || feet.getY() + 2 >= level.getMaxBuildHeight()
            || !level.getWorldBorder().isWithinBounds(feet)) return false;
      if (!level.hasChunkAt(feet) || !level.hasChunkAt(feet.below())
            || !level.hasChunkAt(feet.above(2))) return false;
      if (!level.getBlockState(feet.below()).isFaceSturdy(level, feet.below(), Direction.UP)) return false;

      double x = feet.getX() + 0.5D;
      double y = feet.getY();
      double z = feet.getZ() + 0.5D;
      AABB destination = player.getBoundingBox().move(x - player.getX(), y - player.getY(), z - player.getZ());
      return level.noCollision(player, destination);
   }

   private static void prepare(ServerLevel bowels, UUID storm, BlockPos center, Rotation rotation) {
      Arenas arenas = Arenas.get(bowels);
      forceChunks(bowels, storm, center, true);
      if (arenas.prepared.contains(storm)) return;
      // Original Command Block position: 110 up, 3 back along the structure.
      BlockPos pos = center.above(110).offset(new BlockPos(-3, 0, 0).rotate(rotation));
      bowels.getChunk(pos);
      bowels.getStructureManager().get(ResourceLocation.fromNamespaceAndPath("witherstormmod", "bowels_podium")).ifPresent(t -> {
         BlockPos origin = pos.offset(-t.getSize().getX() / 2, -1, -t.getSize().getZ() / 2);
         t.placeInWorld(bowels, origin, origin, new StructurePlaceSettings(), bowels.random, 2);
      });
      BlockPos top = pos;
      while (!bowels.getBlockState(top).isAir() && top.getY() < pos.getY() + 15) top = top.above();
      CommandBlockEntity block = WitherStormModEntityTypes.COMMAND_BLOCK.get().create(bowels);
      if (block == null) return;
      block.setOwner(storm);
      block.setBossFight();
      block.moveTo(top.getX() + 0.5, top.getY(), top.getZ() + 0.5, 0.0F, 0.0F);
      if (bowels.addFreshEntity(block)) {
         if (bowels.getEntitiesOfClass(nonamecrackers2.witherstormmod.common.entity.WitherStormHeadEntity.class,
               new net.minecraft.world.phys.AABB(pos).inflate(64.0)).isEmpty()) {
            spawnSeveredHeads(bowels, center, rotation);
         }
         arenas.prepared.add(storm);
         arenas.setDirty();
      }
   }

   /** The two dormant heads at the original's offsets from the structure centre. */
   private static void spawnSeveredHeads(ServerLevel bowels, BlockPos center, Rotation rotation) {
      BlockPos[] offsets = {new BlockPos(-2, 128, 27), new BlockPos(-3, 128, -23)};
      float turn = switch (rotation) {
         case CLOCKWISE_90 -> 90.0F;
         case CLOCKWISE_180 -> 180.0F;
         case COUNTERCLOCKWISE_90 -> 270.0F;
         default -> 0.0F;
      };
      for (int i = 0; i < 2; i++) {
         BlockPos pos = center.offset(offsets[i].rotate(rotation));
         bowels.getChunk(pos);
         var head = WitherStormModEntityTypes.WITHER_STORM_HEAD.get().create(bowels);
         if (head == null) continue;
         float yaw = turn + (i == 0 ? 180.0F : 0.0F);
         head.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yaw, 60.0F);
         head.setYBodyRot(yaw);
         head.setYHeadRot(yaw);
         head.setActive(false);
         head.setPersistenceRequired();
         bowels.addFreshEntity(head);
      }
   }

   /** Returns to a safe position near the live Storm, saved destination, or world spawn. */
   public static void leave(ServerPlayer player) {
      ServerLevel target = player.server.overworld();
      BlockPos spawn = target.getSharedSpawnPos();
      BlockPos destination = null;
      String stored = player.getPersistentData().getString(OWNER_KEY);
      UUID owner = null;
      if (!stored.isEmpty()) {
         try {
            owner = UUID.fromString(stored);
         } catch (IllegalArgumentException ignored) {
            // Invalid owner data falls through to the saved destination.
         }
      }

      if (owner != null) {
         for (ServerLevel level : player.server.getAllLevels()) {
            Entity entity = level.getEntity(owner);
            if (entity instanceof WitherStormEntity storm) {
               // As in the original: out beneath the Storm, in mid-air, even if it has just died.
               target = level;
               destination = storm.blockPosition().below(5);
               break;
            }
         }
      }

      if (destination == null) {
         ReturnDestination saved = getSavedReturnPosition(player);
         if (saved != null) {
            BlockPos safe = findSafeStandingPosition(saved.level(), player, saved.position());
            if (safe != null) {
               target = saved.level();
               destination = safe;
            }
         }
      }

      if (destination == null) {
         // The world spawn chunk is intentionally loaded for the final fallback.
         target.getChunk(spawn);
         destination = findSafeStandingPosition(target, player, spawn);
      }

      if (destination == null) {
         player.sendSystemMessage(Component.literal("A safe exit location could not be found. Please contact an administrator."));
         return;
      }

      player.teleportTo(target, destination.getX() + 0.5D, destination.getY(), destination.getZ() + 0.5D,
         player.getYRot(), player.getXRot());
      playTransportSound(player);
      player.setDeltaMovement(Vec3.ZERO);
      player.fallDistance = 0.0F;
      if (WitherStormModConfig.BOWELS_FALL_RESISTANCE.get()) {
         player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 255, false, false, false));
      }
      player.getPersistentData().putLong("WitherStormEscapeUntil", target.getGameTime() + 2400L);
      clearReturnData(player);
   }

   /** Keeps each live Storm's arena loaded and releases tickets for completed instances. */
   @SubscribeEvent
   public static void onBowelsLevelTick(LevelTickEvent.Post event) {
      if (event.getLevel() instanceof ServerLevel level && level.dimension() == BOWELS
            && level.getGameTime() % 20L == 0L) {
         refreshArenaTickets(level);
      }
   }

   /** Refreshes the exit fallback while inside; falling below Y 50 still exits. */
   @SubscribeEvent
   public static void onPlayerTick(PlayerTickEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer player && player.level().dimension() == BOWELS) {
         if (player.tickCount % 20 == 0) {
            String stored = player.getPersistentData().getString(OWNER_KEY);
            if (!stored.isEmpty()) {
               try {
                  rememberReturnPosition(player, UUID.fromString(stored));
               } catch (IllegalArgumentException ignored) {
                  // Exit will use the last valid fallback or the overworld spawn.
               }
            }
         }
         if (player.getY() < 50.0 && !player.isSpectator()) {
            leave(player);
         }
      }
   }
}
