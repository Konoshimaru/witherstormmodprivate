/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.world.gen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import nonamecrackers2.witherstormmod.common.world.gen.feature.TemplateFeature;
import nonamecrackers2.witherstormmod.common.world.gen.feature.template.BlockIgnoreIrreplacableProcessor;

public class BowelsPodiumFeature
extends TemplateFeature<NoneFeatureConfiguration> {
    private final ResourceLocation templateId;

    public BowelsPodiumFeature(Codec<NoneFeatureConfiguration> codec, ResourceLocation templateId) {
        super(codec);
        this.templateId = templateId;
    }

    protected TemplateFeature.TemplateFeaturePiece setupTemplate(BlockPos pos, RandomSource random, StructureTemplateManager manager) {
        return new TemplateFeature.TemplateFeaturePiece(manager.m_230359_(this.templateId), new StructurePlaceSettings().m_74379_(Rotation.m_221990_(RandomSource.m_216335_(pos.m_121878_()))).m_74377_(Mirror.NONE).m_74385_(BlockPos.f_121853_).m_74383_(BlockIgnoreIrreplacableProcessor.AIR));
    }

    public boolean placeWithTemplate(ServerLevel world, ChunkGenerator generator, RandomSource random, BlockPos pos, NoneFeatureConfiguration config, TemplateFeature.TemplateFeaturePiece piece) {
        StructureTemplate template = piece.template();
        BoundingBox box = template.m_74633_(piece.settings(), pos);
        Vec3i center = box.m_162394_();
        int xOffset = pos.m_123341_() - center.m_123341_();
        int zOffset = pos.m_123343_() - center.m_123343_();
        BlockPos newPos = pos.m_7918_(xOffset, -box.m_71057_(), zOffset);
        template.m_230328_(world, newPos, newPos, (StructurePlaceSettings)piece.settings(), random, 2);
        return true;
    }
}
