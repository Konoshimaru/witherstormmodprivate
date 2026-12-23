/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.world.gen.feature.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.EmptyPoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import nonamecrackers2.witherstormmod.common.init.WitherStormModStructures;

public class BowelsStructure
extends Structure {
    public static final Codec<BowelsStructure> CODEC = RecordCodecBuilder.create(BowelsStructure::lambda$static$2);
    private final Holder<StructureTemplatePool> startPool;
    private final HeightProvider startHeight;

    public BowelsStructure(Structure.StructureSettings settings, Holder<StructureTemplatePool> startPool, HeightProvider heightProvider) {
        super(settings);
        this.startPool = startPool;
        this.startHeight = heightProvider;
    }

    public Optional<Structure.GenerationStub> m_214086_(Structure.GenerationContext context) {
        RegistryAccess access = context.f_226621_();
        ChunkGenerator generator = context.f_226622_();
        StructureTemplateManager manager = context.f_226625_();
        LevelHeightAccessor heightAccessor = context.f_226629_();
        WorldgenRandom random = context.f_226626_();
        Registry<StructureTemplatePool> registry = (Registry<StructureTemplatePool>)(Registry)access.m_175515_(Registries.f_256948_);
        Rotation rotation = Rotation.NONE;
        StructureTemplatePool pool = (StructureTemplatePool)this.startPool.m_203334_();
        StructurePoolElement start = pool.m_227355_(random);
        if (start == EmptyPoolElement.f_210175_) {
            return (Optional<Structure.GenerationStub>)(Optional)Optional.empty();
        }
        ChunkPos chunk = context.f_226628_();
        int i = this.startHeight.m_213859_(random, new WorldGenerationContext(generator, heightAccessor));
        BlockPos pos = new BlockPos(chunk.m_45604_(), i, chunk.m_45605_());
        PoolElementStructurePiece startPiece = new PoolElementStructurePiece(manager, start, pos, start.m_210540_(), rotation, start.m_214015_(manager, pos, rotation));
        BoundingBox box = startPiece.m_73547_();
        int x = pos.m_123341_() + box.m_71056_() / 2;
        int z = pos.m_123343_() + box.m_71058_() / 2;
        int y = pos.m_123342_();
        int l = box.m_162396_() + startPiece.m_72647_();
        startPiece.m_6324_(0, y - l, 0);
        return (Optional<Structure.GenerationStub>)(Optional)Optional.of(new Structure.GenerationStub(new BlockPos(x, y, z), BowelsStructure::lambda$findGenerationPoint$4 /* captured: startPiece, x, y, z, box, context, generator, manager, heightAccessor, random, registry */));
    }

    public StructureType<?> m_213658_() {
        return (StructureType<?>)(StructureType)(StructureType)WitherStormModStructures.BOWELS.get();
    }
}
