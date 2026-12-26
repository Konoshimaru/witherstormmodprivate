package nonamecrackers2.witherstormmod.common.world;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;

/** Entry to and exit from the bowels, using the original bowels structure and its positions. */
@EventBusSubscriber(modid = "witherstormmod")
public final class BowelsFight {
   public static final ResourceKey<Level> BOWELS = ResourceKey.create(Registries.DIMENSION,
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "bowels"));
   private static final ResourceKey<Structure> STRUCTURE = ResourceKey.create(Registries.STRUCTURE,
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "bowels"));

   private BowelsFight() {
   }

   private static final class Arenas extends SavedData {
      final Set<UUID> prepared = new HashSet<>();

      static Arenas get(ServerLevel level) {
         return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Arenas::new, Arenas::load), "witherstorm_bowels");
      }

      static Arenas load(CompoundTag tag, HolderLookup.Provider provider) {
         Arenas data = new Arenas();
         for (Tag entry : tag.getList("Storms", Tag.TAG_STRING)) data.prepared.add(UUID.fromString(entry.getAsString()));
         return data;
      }

      @Override
      public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
         ListTag list = new ListTag();
         for (UUID id : prepared) list.add(net.minecraft.nbt.StringTag.valueOf(id.toString()));
         tag.put("Storms", list);
         return tag;
      }
   }

   /** Finds this Storm's copy of the bowels structure. */
   private static StructureStart findStart(ServerLevel bowels, UUID storm) {
      var holder = bowels.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolder(STRUCTURE).orElse(null);
      if (holder == null) return null;
      RandomSpreadStructurePlacement placement = null;
      for (var candidate : bowels.getChunkSource().getGeneratorState().getPlacementsForStructure(holder)) {
         if (candidate instanceof RandomSpreadStructurePlacement spread) placement = spread;
      }
      if (placement == null) return null;
      int slot = Math.floorMod(storm.hashCode(), 500);
      for (int offset = 0; offset < 50; offset++) {
         ChunkPos at = placement.getPotentialStructureChunk(bowels.getSeed(), (slot + offset) * placement.spacing(), 0);
         ChunkAccess chunk = bowels.getChunk(at.x, at.z, ChunkStatus.STRUCTURE_STARTS);
         StructureStart start = bowels.structureManager().getStartForStructure(SectionPos.bottomOf(chunk), holder.value(), chunk);
         if (start != null && start.isValid()) return start;
      }
      return null;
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
      player.getPersistentData().putString("WitherStormBowelsOwner", storm.toString());

      // Original entrance: 112 blocks out along the structure, dropped to the floor.
      BlockPos pos = center.above(120).offset(new BlockPos(-112, 0, 0).rotate(rotation));
      bowels.getChunk(pos);
      while (bowels.getBlockState(pos).isAir() && pos.getY() > 0) pos = pos.below();
      pos = pos.above();
      player.teleportTo(bowels, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player.getYRot(), 0.0F);
   }

   private static void prepare(ServerLevel bowels, UUID storm, BlockPos center, Rotation rotation) {
      Arenas arenas = Arenas.get(bowels);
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
         arenas.prepared.add(storm);
         arenas.setDirty();
      }
   }

   /** Back to the Storm, 5 blocks below it, or to world spawn if it is gone. */
   public static void leave(ServerPlayer player) {
      ServerLevel target = player.server.overworld();
      BlockPos pos = target.getSharedSpawnPos();
      String stored = player.getPersistentData().getString("WitherStormBowelsOwner");
      if (!stored.isEmpty()) {
         for (ServerLevel level : player.server.getAllLevels()) {
            Entity entity = level.getEntity(UUID.fromString(stored));
            if (entity instanceof WitherStormEntity) {
               target = level;
               pos = entity.blockPosition().below(5);
            }
         }
      }
      player.teleportTo(target, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player.getYRot(), 0.0F);
      player.fallDistance = 0.0F;
      player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 255, false, false, false));
      player.getPersistentData().putLong("WitherStormEscapeUntil", target.getGameTime() + 2400L);
   }

   /** Original rule: falling below Y 50 in the bowels throws you out. */
   @SubscribeEvent
   public static void onPlayerTick(PlayerTickEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer player && player.level().dimension() == BOWELS && player.getY() < 50.0
            && !player.isSpectator()) {
         leave(player);
      }
   }
}
