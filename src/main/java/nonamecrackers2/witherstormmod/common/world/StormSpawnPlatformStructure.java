package nonamecrackers2.witherstormmod.common.world;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import nonamecrackers2.witherstormmod.common.init.WitherStormModStructures;

/** The single storm spawn platform (starting house and biome variants) at the world origin, as in the original. */
public class StormSpawnPlatformStructure extends Structure {
   public static final MapCodec<StormSpawnPlatformStructure> CODEC = simpleCodec(StormSpawnPlatformStructure::new);

   public StormSpawnPlatformStructure(StructureSettings settings) {
      super(settings);
   }

   @Override
   public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
      ChunkPos chunk = context.chunkPos();
      if (chunk.x != 0 || chunk.z != 0) return Optional.empty();
      RandomSource random = context.random();
      Rotation rotation = Rotation.getRandom(random);
      int y = context.chunkGenerator().getFirstOccupiedHeight(0, 0, Heightmap.Types.WORLD_SURFACE_WG,
         context.heightAccessor(), context.randomState());
      BlockPos pos = new BlockPos(0, y, 0);
      Holder<Biome> biome = context.biomeSource().getNoiseBiome(QuartPos.fromBlock(0), QuartPos.fromBlock(y),
         QuartPos.fromBlock(0), context.randomState().sampler());
      ResourceLocation template = templateFor(biome, random);
      return Optional.of(new GenerationStub(pos, builder -> builder.addPiece(
         new StormSpawnPlatformPiece(context.structureTemplateManager(), template, pos, rotation))));
   }

   private static boolean in(Holder<Biome> biome, String name) {
      return biome.is(TagKey.create(Registries.BIOME,
         ResourceLocation.fromNamespaceAndPath("witherstormmod", "has_structure/" + name + "_storm_spawn_platform")));
   }

   private static ResourceLocation templateFor(Holder<Biome> biome, RandomSource random) {
      String name = null;
      if (in(biome, "ruins") && random.nextFloat() <= 0.2F) name = "ruins";
      else if (in(biome, "order_temple") && random.nextFloat() <= 0.25F) name = "order_temple";
      else if (in(biome, "forest") && random.nextFloat() <= 0.2F) name = "forest";
      else {
         for (String variant : new String[]{"desert", "jungle", "savanna", "snowy", "taiga"}) {
            if (in(biome, variant)) {
               name = variant;
               break;
            }
         }
      }
      return ResourceLocation.fromNamespaceAndPath("witherstormmod",
         name == null ? "storm_spawn_platform" : name + "_storm_spawn_platform");
   }

   @Override
   public StructureType<?> type() {
      return WitherStormModStructures.STORM_SPAWN_PLATFORM.get();
   }
}
