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
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import nonamecrackers2.witherstormmod.common.world.gen.feature.RemovableTemplateFeature;
import nonamecrackers2.witherstormmod.common.world.gen.feature.TemplateFeature;
import nonamecrackers2.witherstormmod.common.world.gen.feature.template.BlockIgnoreIrreplacableProcessor;

public class CommandBlockPodiumFeature
extends TemplateFeature<NoneFeatureConfiguration>
implements RemovableTemplateFeature<NoneFeatureConfiguration> {
    private final ResourceLocation templateId;

    public CommandBlockPodiumFeature(Codec<NoneFeatureConfiguration> codec, ResourceLocation templateId) {
        super(codec);
        this.templateId = templateId;
    }

    protected TemplateFeature.TemplateFeaturePiece setupTemplate(BlockPos pos, RandomSource random, StructureTemplateManager manager) {
        StructureTemplate template = manager.m_230359_(this.templateId);
        RandomSource newRandom = RandomSource.m_216335_(pos.m_121878_());
        StructurePlaceSettings settings = new StructurePlaceSettings().m_74379_(Rotation.m_221990_(newRandom)).m_74377_(Mirror.NONE).m_74385_(BlockPos.f_121853_).m_74383_(BlockIgnoreIrreplacableProcessor.AIR);
        return new TemplateFeature.TemplateFeaturePiece(template, settings);
    }

    public TemplateFeature.TemplateFeaturePiece setupRemovalTemplate(BlockPos pos, RandomSource random, StructureTemplateManager manager) {
        StructureTemplate template = manager.m_230359_(this.templateId);
        RandomSource newRandom = RandomSource.m_216335_(pos.m_121878_());
        StructurePlaceSettings settings = new StructurePlaceSettings().m_74379_(Rotation.m_221990_(newRandom)).m_74377_(Mirror.NONE).m_74385_(BlockPos.f_121853_).m_74383_(BlockIgnoreIrreplacableProcessor.AIR_REMOVE);
        return new TemplateFeature.TemplateFeaturePiece(template, settings);
    }

    public boolean placeWithTemplate(ServerLevel world, ChunkGenerator generator, RandomSource random, BlockPos pos, NoneFeatureConfiguration config, TemplateFeature.TemplateFeaturePiece piece) {
        StructureTemplate template = piece.template();
        Vec3i center = template.m_74633_(piece.settings(), pos).m_162394_();
        int xOffset = pos.m_123341_() - center.m_123341_();
        int yOffset = pos.m_123342_() - center.m_123342_();
        int zOffset = pos.m_123343_() - center.m_123343_();
        BlockPos newPos = pos.m_7918_(xOffset, yOffset, zOffset);
        template.m_230328_(world, newPos, newPos, (StructurePlaceSettings)piece.settings(), random, 2);
        return true;
    }
}
