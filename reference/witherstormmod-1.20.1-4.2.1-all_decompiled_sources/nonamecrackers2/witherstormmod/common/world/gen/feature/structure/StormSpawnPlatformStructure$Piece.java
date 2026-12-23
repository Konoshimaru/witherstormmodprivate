/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.world.gen.feature.structure;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import nonamecrackers2.witherstormmod.common.init.WitherStormModStructures;
import nonamecrackers2.witherstormmod.common.world.gen.feature.structure.StormSpawnPlatformStructure;

public class StormSpawnPlatformStructure$Piece
extends TemplateStructurePiece {
    @Nullable
    private BlockPos spawnPos;

    public StormSpawnPlatformStructure$Piece(StructureTemplateManager manager, ResourceLocation location, BlockPos pos, Rotation rotation, int offsetY) {
        super(WitherStormModStructures.PLATFORM, 0, manager, location, location.toString(), StormSpawnPlatformStructure.Piece.makeSettings(rotation, pos), pos);
    }

    public StormSpawnPlatformStructure$Piece(StructureTemplateManager manager, CompoundTag nbt) {
        super(WitherStormModStructures.PLATFORM, nbt, manager, StormSpawnPlatformStructure.Piece::lambda$new$0 /* captured: manager, nbt */);
        if (nbt.m_128425_("SpawnPos", 10)) {
            this.spawnPos = NbtUtils.m_129239_(nbt.m_128469_("SpawnPos"));
        }
    }

    protected void m_183620_(StructurePieceSerializationContext context, CompoundTag tag) {
        super.m_183620_(context, tag);
        tag.m_128359_("Rot", (String)this.f_73657_.m_74404_().name());
        if (this.spawnPos != null) {
            tag.m_128365_("SpawnPos", NbtUtils.m_129224_(this.spawnPos));
        }
    }

    private static StructurePlaceSettings makeSettings(Rotation rotation, BlockPos pos) {
        return new StructurePlaceSettings().m_74379_(rotation).m_74377_(Mirror.NONE).m_74383_(BlockIgnoreProcessor.f_74046_);
    }

    protected void m_213704_(String metadata, BlockPos pos, ServerLevelAccessor level, RandomSource random, BoundingBox box) {
        if (metadata.equals("spawn_position")) {
            this.spawnPos = pos;
            level.m_7731_(pos, (BlockState)Blocks.f_50016_.m_49966_(), 3);
        }
    }

    public @Nullable BlockPos getSpawnPos() {
        return this.spawnPos;
    }
}
