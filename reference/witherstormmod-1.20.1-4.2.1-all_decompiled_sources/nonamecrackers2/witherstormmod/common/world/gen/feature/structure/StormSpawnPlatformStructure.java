/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.world.gen.feature.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.init.WitherStormModStructures;
import nonamecrackers2.witherstormmod.common.tags.WitherStormModBiomeTags;

public class StormSpawnPlatformStructure
extends Structure {
    public static final Codec<StormSpawnPlatformStructure> CODEC = RecordCodecBuilder.create(StormSpawnPlatformStructure::lambda$static$1);
    private static final ResourceLocation DESERT = new ResourceLocation("witherstormmod", "desert_storm_spawn_platform");
    private static final ResourceLocation JUNGLE = new ResourceLocation("witherstormmod", "jungle_storm_spawn_platform");
    private static final ResourceLocation SAVANNA = new ResourceLocation("witherstormmod", "savanna_storm_spawn_platform");
    private static final ResourceLocation TAIGA = new ResourceLocation("witherstormmod", "taiga_storm_spawn_platform");
    private static final ResourceLocation SNOWY = new ResourceLocation("witherstormmod", "snowy_storm_spawn_platform");
    private static final ResourceLocation RUINS = new ResourceLocation("witherstormmod", "ruins_storm_spawn_platform");
    private static final ResourceLocation ORDER_TEMPLE = new ResourceLocation("witherstormmod", "order_temple_storm_spawn_platform");
    private static final ResourceLocation FOREST = new ResourceLocation("witherstormmod", "forest_storm_spawn_platform");
    private static final ResourceLocation AUTO_SPAWN = WitherStormMod.id("auto_spawn_platform");
    private BlockPos spawnPos;

    public StormSpawnPlatformStructure(Structure.StructureSettings settings, BlockPos pos) {
        super(settings);
        this.spawnPos = pos;
    }

    private boolean isInChunk(ChunkPos pos) {
        return !(this.spawnPos.m_123341_() < pos.m_45604_()) && (!(this.spawnPos.m_123341_() > pos.m_45608_()) && (!(this.spawnPos.m_123343_() < pos.m_45605_()) && (!(this.spawnPos.m_123343_() > pos.m_45609_()))));
    }

    private static boolean isFeatureChunk(Structure.GenerationContext context, StormSpawnPlatformStructure structure) {
        return structure.isInChunk((ChunkPos)context.f_226628_());
    }

    public Optional<Structure.GenerationStub> m_214086_(Structure.GenerationContext context) {
        if (StormSpawnPlatformStructure.isFeatureChunk(context, this)) {
            Rotation rotation = Rotation.m_221990_(context.f_226626_());
            ChunkPos chunk = context.f_226628_();
            BlockPos prePos = new BlockPos(chunk.m_45604_(), 0, chunk.m_45605_());
            BlockPos pos = prePos.m_6630_(context.f_226622_().m_214096_(prePos.m_123341_(), prePos.m_123343_(), Heightmap.Types.WORLD_SURFACE_WG, (LevelHeightAccessor)context.f_226629_(), (RandomState)context.f_226624_()));
            Holder<Biome> biome = (Holder<Biome>)(Holder)context.f_226623_().m_203407_(QuartPos.m_175400_(pos.m_123341_()), QuartPos.m_175400_(pos.m_123342_()), QuartPos.m_175400_(pos.m_123343_()), context.f_226624_().m_224579_());
            ResourceLocation structure = StormSpawnPlatformStructure.getStructureForBiome(biome, (RandomSource)context.f_226626_());
            return (Optional<Structure.GenerationStub>)(Optional)Optional.of(new Structure.GenerationStub(pos, StormSpawnPlatformStructure::lambda$findGenerationPoint$2 /* captured: context, structure, pos, rotation */));
        }
        return (Optional<Structure.GenerationStub>)(Optional)Optional.empty();
    }

    private static ResourceLocation getStructureForBiome(Holder<Biome> biome, RandomSource random) {
        if (((Boolean)WitherStormModConfig.COMMON.autoSpawnWitherStorm.get()).booleanValue()) {
            return AUTO_SPAWN;
        }
        if (!(!biome.m_203656_(WitherStormModBiomeTags.HAS_RUINS_STORM_SPAWN_PLATFORM)) && (!(random.m_188501_() > 0.2f))) {
            return RUINS;
        }
        if (!(!biome.m_203656_(WitherStormModBiomeTags.HAS_ORDER_TEMPLE_STORM_SPAWN_PLATFORM)) && (!(random.m_188501_() > 0.25f))) {
            return ORDER_TEMPLE;
        }
        if (!(!biome.m_203656_(WitherStormModBiomeTags.HAS_FOREST_STORM_SPAWN_PLATFORM)) && (!(random.m_188501_() > 0.2f))) {
            return FOREST;
        }
        if (biome.m_203656_(WitherStormModBiomeTags.HAS_DESERT_STORM_SPAWN_PLATFORM)) {
            return DESERT;
        }
        if (biome.m_203656_(WitherStormModBiomeTags.HAS_JUNGLE_STORM_SPAWN_PLATFORM)) {
            return JUNGLE;
        }
        if (biome.m_203656_(WitherStormModBiomeTags.HAS_SAVANNA_STORM_SPAWN_PLATFORM)) {
            return SAVANNA;
        }
        if (biome.m_203656_(WitherStormModBiomeTags.HAS_SNOWY_STORM_SPAWN_PLATFORM)) {
            return SNOWY;
        }
        if (biome.m_203656_(WitherStormModBiomeTags.HAS_TAIGA_STORM_SPAWN_PLATFORM)) {
            return TAIGA;
        }
        return WitherStormModStructures.STORM_SPAWN_PLATFORM.getId();
    }

    public StructureType<?> m_213658_() {
        return (StructureType<?>)(StructureType)(StructureType)WitherStormModStructures.STORM_SPAWN_PLATFORM.get();
    }
}
