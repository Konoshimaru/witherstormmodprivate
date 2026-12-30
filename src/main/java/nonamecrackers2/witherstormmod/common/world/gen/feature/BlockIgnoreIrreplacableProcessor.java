package nonamecrackers2.witherstormmod.common.world.gen.feature;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * Matches the original podium processor: preserve existing replaceable blocks
 * and ignore air blocks stored in the template.
 */
public final class BlockIgnoreIrreplacableProcessor extends BlockIgnoreProcessor {
   public static final BlockIgnoreIrreplacableProcessor AIR =
      new BlockIgnoreIrreplacableProcessor(List.of(Blocks.AIR));

   public BlockIgnoreIrreplacableProcessor(List<Block> ignoredBlocks) {
      super(ignoredBlocks);
   }

   @Override
   public StructureTemplate.StructureBlockInfo processBlock(LevelReader level, BlockPos offset, BlockPos pos,
         StructureTemplate.StructureBlockInfo original, StructureTemplate.StructureBlockInfo relative,
         StructurePlaceSettings settings) {
      if (level.getBlockState(relative.pos()).is(BlockTags.REPLACEABLE)) {
         return null;
      }
      return super.processBlock(level, offset, pos, original, relative, settings);
   }
}
