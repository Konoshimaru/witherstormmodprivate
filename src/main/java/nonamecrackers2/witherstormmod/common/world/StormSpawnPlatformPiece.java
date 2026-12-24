package nonamecrackers2.witherstormmod.common.world;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import nonamecrackers2.witherstormmod.common.init.WitherStormModStructures;

public class StormSpawnPlatformPiece extends TemplateStructurePiece {
   private BlockPos spawnPos;

   public StormSpawnPlatformPiece(StructureTemplateManager manager, ResourceLocation template, BlockPos pos, Rotation rotation) {
      super(WitherStormModStructures.PLATFORM.get(), 0, manager, template, template.toString(), settings(rotation), pos);
   }

   public StormSpawnPlatformPiece(StructureTemplateManager manager, CompoundTag tag) {
      super(WitherStormModStructures.PLATFORM.get(), tag, manager, id -> settings(Rotation.valueOf(tag.getString("Rot"))));
      if (tag.contains("SpawnPos")) spawnPos = BlockPos.of(tag.getLong("SpawnPos"));
   }

   private static StructurePlaceSettings settings(Rotation rotation) {
      return new StructurePlaceSettings().setRotation(rotation).addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
   }

   public BlockPos getSpawnPos() {
      return spawnPos;
   }

   @Override
   protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
      super.addAdditionalSaveData(context, tag);
      tag.putString("Rot", placeSettings.getRotation().name());
      if (spawnPos != null) tag.putLong("SpawnPos", spawnPos.asLong());
   }

   @Override
   protected void handleDataMarker(String marker, BlockPos pos, ServerLevelAccessor level, RandomSource random, BoundingBox box) {
      if (marker.equals("spawn_position")) {
         spawnPos = pos.immutable();
         level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
      }
   }
}
