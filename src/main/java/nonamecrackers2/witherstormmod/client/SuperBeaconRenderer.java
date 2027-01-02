package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import nonamecrackers2.witherstormmod.common.blockentity.SuperBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.SuperSupportBeaconBlockEntity;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/**
 * Main Withered Beacon renderer: vertical beam, the original floating inventory
 * carousel, and the original coloured support-sector boundary guides.
 */
public final class SuperBeaconRenderer implements BlockEntityRenderer<SuperBeaconBlockEntity> {
   public SuperBeaconRenderer(BlockEntityRendererProvider.Context context) {
   }

   @Override
   public void render(SuperBeaconBlockEntity beacon, float partialTick, PoseStack poseStack,
         MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
      Level level = beacon.getLevel();
      if (level == null) {
         return;
      }

      SuperBeaconCrystalRenderer.renderMain(beacon, partialTick, poseStack, bufferSource,
         packedLight, packedOverlay);

      BlockPos pos = beacon.getBlockPos();
      if (beacon.isActive() && beacon.getBeaconLevel() > 0 && beacon.getBeamHeight() > 0) {
         int[] rgb = beacon.getBeamColor();
         float activation = beacon.getActivateAnimation(partialTick);
         int red = Mth.floor(Mth.lerp(activation, 0.5F, (float) rgb[0] / 255.0F) * 255.0F);
         int green = Mth.floor(Mth.lerp(activation, 0.5F, (float) rgb[1] / 255.0F) * 255.0F);
         int blue = Mth.floor(Mth.lerp(activation, 0.5F, (float) rgb[2] / 255.0F) * 255.0F);
         int color = FastColor.ARGB32.color(255, red, green, blue);
         poseStack.pushPose();
         // Match the original AbstractSuperBeaconRenderer.renderBeam:
         // the vanilla beam is already horizontally centred; only lift it by half a block.
         poseStack.translate(0.0D, 0.5D, 0.0D);
         BeaconRenderer.renderBeaconBeam(poseStack, bufferSource, BeaconRenderer.BEAM_LOCATION,
            partialTick, 1.0F, level.getGameTime(), 0, beacon.getBeamHeight(), color,
            beacon.getThickness(), beacon.getOuterThickness());
         poseStack.popPose();
      }

      this.renderInventoryCarousel(beacon, partialTick, poseStack, bufferSource, packedLight, packedOverlay, level);

      if (beacon.showWorkingArea()) {
         this.renderWorkingAreaGuides(beacon, poseStack, bufferSource);
      }
   }

   /**
    * The original beacon displays its sixteen automation-fed inventory slots as
    * a slowly rotating ring of fixed-display item stacks.
    */
   private void renderInventoryCarousel(SuperBeaconBlockEntity beacon, float partialTick, PoseStack poseStack,
         MultiBufferSource bufferSource, int packedLight, int packedOverlay, Level level) {
      int total = beacon.getContainerSize();
      if (total <= 0) {
         return;
      }

      float ticks = (float) beacon.getTicks() + partialTick;
      float resummonTicks = beacon.getResummonTicks() > 0 ? beacon.getResummonElapsed() + partialTick : 0.0F;
      if (beacon.isResummoningStorm() && beacon.getResummonElapsed() > 60) {
         // The rising, spinning Command Block of the original resummon animation.
         float speed = 200.0F / (resummonTicks - 400.0F);
         float shakeX = (level.random.nextFloat() - 0.5F) * 0.02F;
         float shakeZ = (level.random.nextFloat() - 0.5F) * 0.02F;
         poseStack.pushPose();
         poseStack.translate(shakeX * speed, 3.0D, shakeZ * speed);
         poseStack.translate(0.5D, 0.5D, 0.5D);
         poseStack.mulPose(new Quaternionf().rotationZ((float) Math.toRadians(ticks * speed)));
         poseStack.mulPose(new Quaternionf().rotationX((float) Math.toRadians(-ticks * speed)));
         poseStack.translate(-0.5D, -0.5D, -0.5D);
         Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
            net.minecraft.world.level.block.Blocks.COMMAND_BLOCK.defaultBlockState(), poseStack, bufferSource,
            15728880, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
         poseStack.popPose();
      }
      float rotation;
      float scale = 1.0F;
      if (resummonTicks > 0.0F) {
         // Match the reference countdown animation: the carousel grows from
         // zero to full size while its rotation accelerates with remaining time.
         rotation = (ticks + resummonTicks * resummonTicks) * 0.02F;
         scale = Mth.clamp(1.0F - resummonTicks / 60.0F, 0.0F, 1.0F);
      } else {
         rotation = ticks * 0.02F;
      }

      poseStack.pushPose();
      poseStack.translate(0.5D, 0.5D, 0.5D);
      poseStack.scale(scale, scale, scale);
      poseStack.translate(0.0D, 1.0D, 0.0D);

      float interval = (float) (Math.PI * 2.0D) / (float) total;
      int seed = (int) posSeed(beacon.getBlockPos());
      for (int slot = 0; slot < total; slot++) {
         ItemStack stack = beacon.getItem(slot);
         if (stack.isEmpty()) {
            continue;
         }

         float angle = interval * (float) slot + rotation;
         float x = (float) Math.sin(angle);
         float z = (float) Math.cos(angle);

         poseStack.pushPose();
         poseStack.translate(x, (float) Math.sin((ticks + (float) (slot * total)) * 0.2F) * 0.05F, z);
         poseStack.mulPose(new Quaternionf().rotationY(ticks + (float) (slot * 100)));
         Minecraft.getInstance().getItemRenderer().renderStatic(
            stack, ItemDisplayContext.FIXED, packedLight, packedOverlay,
            poseStack, bufferSource, level, seed);
         poseStack.popPose();
      }
      poseStack.popPose();
   }

   private static long posSeed(BlockPos pos) {
      return pos.asLong();
   }

   /**
    * Recreates the original short, coloured boundary markers for each linked
    * support beacon's 90-degree effect sector.
    */
   private void renderWorkingAreaGuides(SuperBeaconBlockEntity beacon,
         PoseStack poseStack, MultiBufferSource bufferSource) {
      if (beacon.getConnected().isEmpty()) {
         return;
      }
      VertexConsumer lines = bufferSource.getBuffer(RenderType.lines());
      poseStack.pushPose();
      poseStack.translate(0.5D, 0.5D, 0.5D);

      for (var entry : beacon.getConnected().entrySet()) {
         BlockPos supportPos = entry.getValue();
         SuperBeaconBlockEntity.Color color = entry.getKey();
         float angle = SuperSupportBeaconBlockEntity.angleBetween(supportPos, beacon.getBlockPos());

         this.drawGuideLine(poseStack, lines, angle + 45.0F, -0.05F, 0.0F, 10.0F,
            color.red(), color.green(), color.blue());
         this.drawGuideLine(poseStack, lines, angle + 45.0F, -0.05F, 11.0F, 1.0F,
            color.red(), color.green(), color.blue());
         this.drawGuideLine(poseStack, lines, angle + 45.0F, -0.05F, 13.0F, 1.0F,
            color.red(), color.green(), color.blue());
         this.drawGuideLine(poseStack, lines, angle + 45.0F, -0.05F, 15.0F, 0.5F,
            color.red(), color.green(), color.blue());

         this.drawGuideLine(poseStack, lines, angle - 45.0F, 0.05F, 0.0F, 10.0F,
            color.red(), color.green(), color.blue());
         this.drawGuideLine(poseStack, lines, angle - 45.0F, 0.05F, 11.0F, 1.0F,
            color.red(), color.green(), color.blue());
         this.drawGuideLine(poseStack, lines, angle - 45.0F, 0.05F, 13.0F, 1.0F,
            color.red(), color.green(), color.blue());
         this.drawGuideLine(poseStack, lines, angle - 45.0F, 0.05F, 15.0F, 0.5F,
            color.red(), color.green(), color.blue());
      }

      poseStack.popPose();
   }

   private void drawGuideLine(PoseStack poseStack, VertexConsumer consumer,
         float angleDegrees, float xOffset, float zOffset, float length, int red, int green, int blue) {
      poseStack.pushPose();
      poseStack.mulPose(new Quaternionf().rotationY((float) Math.toRadians(angleDegrees)));
      poseStack.translate(xOffset, 0.0D, 0.0D);

      Matrix4f pose = poseStack.last().pose();
      consumer.addVertex(pose, 0.0F, 0.0F, zOffset)
         .setColor(red, green, blue, 255)
         .setNormal(poseStack.last(), 0.0F, 1.0F, 0.0F);
      consumer.addVertex(pose, 0.0F, 0.0F, zOffset + length)
         .setColor(red, green, blue, 255)
         .setNormal(poseStack.last(), 0.0F, 1.0F, 0.0F);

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
