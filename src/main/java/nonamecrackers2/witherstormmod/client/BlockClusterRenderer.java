package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;

public class BlockClusterRenderer extends EntityRenderer<BlockClusterEntity> {
   public BlockClusterRenderer(EntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public boolean shouldRender(BlockClusterEntity entity, net.minecraft.client.renderer.culling.Frustum frustum, double x, double y, double z) {
      // Beam clusters can be much larger than the normal ground clusters and rotate around
      // their centre. Keep the complete rotated payload inside the frustum test.
      return frustum.isVisible(entity.getBoundingBox().inflate(16.0));
   }

   @Override
   public void render(BlockClusterEntity entity, float yaw, float partialTicks, PoseStack stack, MultiBufferSource buffer, int packedLight) {
      stack.pushPose();
      // The reference rotates only by its accumulated rotation delta and shake.
      // Clusters without a configured delta remain still instead of free-spinning.
      // Rotation is around the centre of the sized bounds, not the entity's feet.
      float shakeX = entity.getShakeX(partialTicks);
      float shakeZ = entity.getShakeZ(partialTicks);
      stack.translate(0.0, 0.5, 0.0);
      stack.mulPose(Axis.YP.rotationDegrees(-entity.getSpinY(partialTicks) - shakeX * 50.0F));
      stack.mulPose(Axis.XP.rotationDegrees(entity.getSpinX(partialTicks) - shakeZ * 30.0F));
      stack.translate(0.0, -0.5, 0.0);

      double xOffset = -0.5 + (Math.round(entity.getBoundingBox().getXsize()) % 2L == 0L ? -0.5 : 0.0);
      double yOffset = -0.5 + (Math.round(entity.getBoundingBox().getYsize()) % 2L == 0L ? -0.5 : 0.0);
      double zOffset = -0.5 + (Math.round(entity.getBoundingBox().getZsize()) % 2L == 0L ? -0.5 : 0.0);
      stack.translate(xOffset, yOffset, zOffset);

      // Match the reference renderer: a 0.8-1.0 scale and RGB fade tint.
      // The reference passes alpha=1.0; this is not an alpha/transparency fade.
      float fade = entity.getFadeAmount(partialTicks);
      float scale = Math.max(0.8F, fade * 0.5F + 0.5F);
      stack.scale(scale, scale, scale);
      stack.translate(shakeX, 0.0, shakeZ);

      MultiBufferSource.BufferSource immediate = buffer instanceof MultiBufferSource.BufferSource source ? source : null;
      if (immediate != null) immediate.endBatch();
      RenderSystem.setShaderColor(Math.min(1.0F, fade + 0.1F), fade, Math.min(1.0F, fade + 0.2F), 1.0F);
      try {
         for (Map.Entry<BlockPos, BlockState> entry : entity.getBlocks().entrySet()) {
            BlockPos pos = entry.getKey();
            stack.pushPose();
            stack.translate(pos.getX(), pos.getY() + entity.getBbHeight() / 2.0, pos.getZ());
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(entry.getValue(), stack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
            stack.popPose();
         }

         // The original renderer draws animated block entities in a separate pass.
         // Their full NBT is synchronized with the cluster and rebound to the
         // block's current render position before constructing the client instance.
         Minecraft minecraft = Minecraft.getInstance();
         for (Map.Entry<BlockPos, CompoundTag> entry : entity.getBlockEntityData().entrySet()) {
            BlockPos relative = entry.getKey();
            BlockState state = entity.getBlocks().get(relative);
            if (state == null || state.getRenderShape() != RenderShape.ENTITYBLOCK_ANIMATED) {
               continue;
            }

            BlockPos renderPos = BlockPos.containing(
               entity.getX() + relative.getX(),
               entity.getY() + relative.getY() + entity.getBbHeight() / 2.0D - 0.5D,
               entity.getZ() + relative.getZ());
            CompoundTag data = entry.getValue().copy();
            ResourceLocation typeId = ResourceLocation.tryParse(data.getString("id"));
            if (typeId == null) {
               continue;
            }
            BlockEntityType<?> blockEntityType = BuiltInRegistries.BLOCK_ENTITY_TYPE.get(typeId);
            if (blockEntityType == null) {
               continue;
            }
            BlockEntity blockEntity = blockEntityType.create(renderPos, state);
            if (blockEntity == null) {
               continue;
            }

            data.putInt("x", renderPos.getX());
            data.putInt("y", renderPos.getY());
            data.putInt("z", renderPos.getZ());
            BlockEntity.addEntityType(data, blockEntity.getType());
            blockEntity.setLevel(entity.level());
            blockEntity.loadWithComponents(data, entity.level().registryAccess());

            BlockEntityRenderer renderer = minecraft.getBlockEntityRenderDispatcher().getRenderer(blockEntity);
            if (renderer != null) {
               stack.pushPose();
               stack.translate(relative.getX(), relative.getY() + entity.getBbHeight() / 2.0D, relative.getZ());
               renderer.render(blockEntity, partialTicks, stack, buffer,
                  LevelRenderer.getLightColor(entity.level(), renderPos), OverlayTexture.NO_OVERLAY);
               stack.popPose();
            }
         }
      } finally {
         if (immediate != null) immediate.endBatch();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      }
      stack.popPose();
   }

   @Override
   public ResourceLocation getTextureLocation(BlockClusterEntity entity) {
      return TextureAtlas.LOCATION_BLOCKS;
   }
}
