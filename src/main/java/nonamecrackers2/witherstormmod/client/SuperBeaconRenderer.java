package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import nonamecrackers2.witherstormmod.common.blockentity.AbstractSuperBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.SuperSupportBeaconBlockEntity;

/**
 * Renders the active super-beacon beam using vanilla's beacon beam implementation.
 *
 * The support-beacon tint comes from its validated support-base colour. The original
 * beam layout/direction is not reproduced yet; this is a visible, non-invasive first pass.
 */
public final class SuperBeaconRenderer<T extends AbstractSuperBeaconBlockEntity>
      implements BlockEntityRenderer<T> {

   public SuperBeaconRenderer(BlockEntityRendererProvider.Context context) {
   }

   @Override
   public void render(T beacon, float partialTick, PoseStack poseStack,
         MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
      if (!beacon.isActive() || beacon.getLevel() == null) {
         return;
      }

      int color = 0xFFFFFFFF;
      if (beacon instanceof SuperSupportBeaconBlockEntity support && support.getColor() != null) {
         int[] rgb = support.getBeamColor();
         color = (255 << 24) | (rgb[0] << 16) | (rgb[1] << 8) | rgb[2];
      }

      BeaconRenderer.renderBeaconBeam(
         poseStack,
         bufferSource,
         BeaconRenderer.BEAM_LOCATION,
         partialTick,
         1.0F,
         beacon.getLevel().getGameTime(),
         0,
         BeaconRenderer.MAX_RENDER_Y,
         color,
         0.15F,
         0.25F
      );
   }

   @Override
   public boolean shouldRenderOffScreen(T beacon) {
      return beacon.isActive();
   }

   @Override
   public int getViewDistance() {
      return 256;
   }
}
