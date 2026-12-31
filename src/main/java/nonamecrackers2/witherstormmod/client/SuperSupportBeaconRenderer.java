package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.blockentity.SuperBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.SuperSupportBeaconBlockEntity;

/** Renders a support beacon's coloured beam toward its linked main beacon. */
public final class SuperSupportBeaconRenderer implements BlockEntityRenderer<SuperSupportBeaconBlockEntity> {
   public SuperSupportBeaconRenderer(BlockEntityRendererProvider.Context context) {
   }

   @Override
   public void render(SuperSupportBeaconBlockEntity support, float partialTick, PoseStack poseStack,
         MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
      SuperBeaconCrystalRenderer.renderSupport(support, partialTick, poseStack, bufferSource,
         packedLight, packedOverlay);

      Level level = support.getLevel();
      BlockPos connectedPos = support.getConnectedBeacon();
      BlockPos beamPos = support.getBeamPos();
      if (level == null || !support.isActive() || support.getColor() == null
            || connectedPos == null || beamPos == null || !level.hasChunkAt(connectedPos)) {
         return;
      }
      if (!(level.getBlockEntity(connectedPos) instanceof SuperBeaconBlockEntity main) || !main.isActive()) {
         return;
      }

      Vec3 origin = Vec3.atCenterOf(support.getBlockPos());
      Vec3 offset = Vec3.atCenterOf(beamPos).subtract(origin).add(0.0D, -0.1D, 0.0D);
      if (offset.lengthSqr() < 0.000001D) {
         return;
      }

      float activation = support.getActivateAnimation(partialTick);
      if (activation <= 0.01F) {
         return;
      }

      int[] rgb = support.getBeamColor();
      int red = Mth.floor(Mth.lerp(activation, 0.5F, (float) rgb[0] / 255.0F) * 255.0F);
      int green = Mth.floor(Mth.lerp(activation, 0.5F, (float) rgb[1] / 255.0F) * 255.0F);
      int blue = Mth.floor(Mth.lerp(activation, 0.5F, (float) rgb[2] / 255.0F) * 255.0F);
      int alpha = Mth.floor(activation * 255.0F);
      float ticks = (float) support.getTicks() + partialTick;
      float width = Mth.lerp(activation, 0.2F, (Mth.sin(ticks * 0.1F) + 10.0F) * 0.035F);

      SuperBeaconConnectionRenderer.render(poseStack, bufferSource, offset,
         width, red, green, blue, alpha);
   }

   @Override
   public boolean shouldRenderOffScreen(SuperSupportBeaconBlockEntity support) {
      return support.isActive() && support.getConnectedBeacon() != null;
   }

   @Override
   public int getViewDistance() {
      return 256;
   }

   @Override
   public AABB getRenderBoundingBox(SuperSupportBeaconBlockEntity support) {
      BlockPos pos = support.getBlockPos();
      BlockPos mainPos = support.getBeamPos();
      return mainPos == null
         ? new AABB(pos).inflate(1.0D)
         : new AABB(pos).minmax(new AABB(mainPos)).inflate(1.0D);
   }
}
