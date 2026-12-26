package nonamecrackers2.witherstormmod.client;

import org.joml.Quaternionf;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FastColor;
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
      BlockPos mainPos = support.getConnectedBeacon();
      if (level == null || !support.isActive() || support.getColor() == null
            || mainPos == null || !level.hasChunkAt(mainPos)) {
         return;
      }
      if (!(level.getBlockEntity(mainPos) instanceof SuperBeaconBlockEntity main) || !main.isActive()) {
         return;
      }

      Vec3 origin = Vec3.atCenterOf(support.getBlockPos());
      Vec3 offset = Vec3.atCenterOf(mainPos).subtract(origin);
      double length = offset.length();
      if (length < 0.001D) {
         return;
      }

      Vec3 direction = offset.scale(1.0D / length);
      int[] rgb = support.getBeamColor();
      float activation = support.getActivateAnimation(partialTick);
      if (activation <= 0.01F) {
         return;
      }
      int red = Mth.floor(Mth.lerp(activation, 0.5F, (float) rgb[0] / 255.0F) * 255.0F);
      int green = Mth.floor(Mth.lerp(activation, 0.5F, (float) rgb[1] / 255.0F) * 255.0F);
      int blue = Mth.floor(Mth.lerp(activation, 0.5F, (float) rgb[2] / 255.0F) * 255.0F);
      int color = FastColor.ARGB32.color(255, red, green, blue);

      poseStack.pushPose();
      poseStack.translate(0.5D, 0.5D, 0.5D);
      poseStack.mulPose(new Quaternionf().rotationTo(0.0F, 1.0F, 0.0F,
         (float) direction.x, (float) direction.y, (float) direction.z));
      BeaconRenderer.renderBeaconBeam(poseStack, bufferSource, BeaconRenderer.BEAM_LOCATION,
         partialTick, 1.0F, level.getGameTime(), 0, Math.max(1, Mth.ceil((float) length)),
         color, support.getThickness(), support.getOuterThickness());
      poseStack.popPose();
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
      BlockPos mainPos = support.getConnectedBeacon();
      return mainPos == null
         ? new AABB(pos).inflate(1.0D)
         : new AABB(pos).minmax(new AABB(mainPos)).inflate(1.0D);
   }
}
