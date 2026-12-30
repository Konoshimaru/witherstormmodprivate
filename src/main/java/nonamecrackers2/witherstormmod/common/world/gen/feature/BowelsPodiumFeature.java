package nonamecrackers2.witherstormmod.common.world.gen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/**
 * Places the Bowels podium template using the same position-centering and
 * deterministic rotation rules as the original feature.
 */
public final class BowelsPodiumFeature extends Feature<NoneFeatureConfiguration> {
   private static final ResourceLocation TEMPLATE_ID =
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "bowels_podium");

   public BowelsPodiumFeature() {
      super(NoneFeatureConfiguration.CODEC);
   }

   @Override
   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
      if (!(context.level() instanceof ServerLevel level)) {
         return false;
      }

      BlockPos origin = context.origin();
      RandomSource rotationRandom = RandomSource.create(origin.asLong());
      StructureTemplateManager manager = level.getStructureManager();
      StructureTemplate template = manager.getOrCreate(TEMPLATE_ID);
      StructurePlaceSettings settings = new StructurePlaceSettings()
         .setRotation(Rotation.getRandom(rotationRandom))
         .setMirror(Mirror.NONE)
         .setRotationPivot(BlockPos.ZERO)
         .addProcessor(BlockIgnoreIrreplacableProcessor.AIR);

      BoundingBox bounds = template.getBoundingBox(settings, origin);
      Vec3i center = bounds.getCenter();
      int xOffset = origin.getX() - center.getX();
      int zOffset = origin.getZ() - center.getZ();
      BlockPos placementPos = origin.offset(xOffset, -bounds.minY(), zOffset);

      return template.placeInWorld(level, placementPos, placementPos, settings, context.random(), 2);
   }
}
