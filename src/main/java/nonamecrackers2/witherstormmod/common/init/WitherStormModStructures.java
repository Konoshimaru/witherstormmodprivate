package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.common.world.StormSpawnPlatformPiece;
import nonamecrackers2.witherstormmod.common.world.StormSpawnPlatformStructure;

public final class WitherStormModStructures {
   public static final DeferredRegister<StructureType<?>> TYPES =
      DeferredRegister.create(Registries.STRUCTURE_TYPE, "witherstormmod");
   public static final DeferredRegister<StructurePieceType> PIECES =
      DeferredRegister.create(Registries.STRUCTURE_PIECE, "witherstormmod");

   public static final DeferredHolder<StructureType<?>, StructureType<StormSpawnPlatformStructure>> STORM_SPAWN_PLATFORM =
      TYPES.register("storm_spawn_platform", () -> () -> StormSpawnPlatformStructure.CODEC);
   public static final DeferredHolder<StructurePieceType, StructurePieceType> PLATFORM = PIECES.register("platform",
      () -> (StructurePieceType.StructureTemplateType) StormSpawnPlatformPiece::new);

   private WitherStormModStructures() {
   }
}
