package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import nonamecrackers2.witherstormmod.common.blockentity.SuperBeaconBlockEntity;

/** Renders the active main Withered Beacon's vertical beam. */
public final class SuperBeaconRenderer implements BlockEntityRenderer<SuperBeaconBlockEntity> {
   public SuperBeaconRenderer(BlockEntityRendererProvider.Context context) {
   }

   @Override
   public void render(SuperBeaconBlockEntity beacon, float partialTick, PoseStack poseStack,
         MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
      Level level = beacon.getLevel();
      if (level == null || !beacon.isActive() || beacon.getBeaconLevel() <= 0) {
         return;
      }

      BlockPos pos = beacon.getBlockPos();
      int height = Math.max(1, level.getMaxBuildHeight() - pos.getY());
      poseStack.pushPose();
      poseStack.translate(0.5D, 0.0D, 0.5D);
      BeaconRenderer.renderBeaconBeam(poseStack, bufferSource, BeaconRenderer.BEAM_LOCATION,
         partialTick, 1.0F, level.getGameTime(), 0, height, 0xFFFFFFFF, 0.15F, 0.22F);
      poseStack.popPose();
   }

   @Override
   public boolean shouldRenderOffScreen(SuperBeaconBlockEntity beacon) {
      return beacon.isActive();
   }

   @Override
   public int getViewDistance() {
      return 256;
   }

   @Override
   public AABB getRenderBoundingBox(SuperBeaconBlockEntity beacon) {
      BlockPos pos = beacon.getBlockPos();
      Level level = beacon.getLevel();
      if (level == null) {
         return new AABB(pos).inflate(1.0D);
      }
      return new AABB(pos).expandTowards(0.0D,
         level.getMaxBuildHeight() - pos.getY(), 0.0D).inflate(1.0D);
   }
}
