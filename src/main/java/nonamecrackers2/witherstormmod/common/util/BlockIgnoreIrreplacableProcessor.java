package nonamecrackers2.witherstormmod.common.util;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/** Source-equivalent block-ignore processor for the removable Command Block podium template. */
public final class BlockIgnoreIrreplacableProcessor extends BlockIgnoreProcessor {
   private static final TagKey<Block> FEATURES_CANNOT_REPLACE =
      TagKey.create(Registries.BLOCK,ResourceLocation.fromNamespaceAndPath("minecraft","features_cannot_replace"));
   public static final BlockIgnoreIrreplacableProcessor AIR=new BlockIgnoreIrreplacableProcessor(List.of(Blocks.AIR),false);
   public static final BlockIgnoreIrreplacableProcessor AIR_REMOVE=new BlockIgnoreIrreplacableProcessor(List.of(Blocks.AIR),true);
   private final boolean removeMode;
   private BlockIgnoreIrreplacableProcessor(List<Block> ignored,boolean removeMode){super(ignored);this.removeMode=removeMode;}
   @Override public StructureTemplate.StructureBlockInfo processBlock(LevelReader level,BlockPos offset,BlockPos pos,
      StructureTemplate.StructureBlockInfo original,StructureTemplate.StructureBlockInfo current,StructurePlaceSettings settings){
      StructureTemplate.StructureBlockInfo result=current;
      BlockState previous=level.getBlockState(current.pos());
      if(previous.is(FEATURES_CANNOT_REPLACE))result=null;
      if(super.processBlock(level,offset,pos,original,current,settings)==null)result=null;
      if(removeMode&&result!=null)result=new StructureTemplate.StructureBlockInfo(result.pos(),Blocks.AIR.defaultBlockState(),result.nbt());
      return result;
   }
}
