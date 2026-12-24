package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import nonamecrackers2.witherstormmod.common.entity.FlamingWitherSkullEntity;

public class FlamingWitherSkullRenderer extends EntityRenderer<FlamingWitherSkullEntity> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/flaming_wither_skull/flaming_wither_skull.png");
   private static final ResourceLocation EMISSIVE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/flaming_wither_skull/flaming_wither_skull_emissive.png");
   private static final ResourceLocation BLUE_TEXTURE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/flaming_wither_skull/blue_flaming_wither_skull.png");
   private static final ResourceLocation BLUE_EMISSIVE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/flaming_wither_skull/blue_flaming_wither_skull_emissive.png");
   private final ModelPart root;
   private final ModelPart head;

   public FlamingWitherSkullRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.root = context.bakeLayer(ClientEvents.FLAMING_SKULL);
      this.head = root.getChild("head");
   }

   /** Ported from the original model class; the head turns with the skull's rotation. */
   public static LayerDefinition createLayerDefinition() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      PartDefinition base = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, false), PartPose.offset(0.0F, -3.5F, 0.0F));
      PartDefinition flame = base.addOrReplaceChild("flame", CubeListBuilder.create()
         .texOffs(0, 24).addBox(-4.0F, -8.0F, 4.0F, 8.0F, 0.0F, 8.0F, CubeDeformation.NONE, 0.5F, 0.5F)
         .texOffs(0, 24).addBox(-4.0F, 0.0F, 4.0F, 8.0F, 0.0F, 8.0F, CubeDeformation.NONE, 0.5F, 0.5F), PartPose.offset(0.0F, 4.0F, 0.0F));
      flame.addOrReplaceChild("flameSide", CubeListBuilder.create()
         .texOffs(0, 16).addBox(0.0F, -4.0F, -4.0F, 0.0F, 8.0F, 8.0F, CubeDeformation.NONE, 0.5F, 0.5F)
         .texOffs(0, 16).addBox(8.0F, -4.0F, -4.0F, 0.0F, 8.0F, 8.0F, CubeDeformation.NONE, 0.5F, 0.5F), PartPose.offsetAndRotation(-4.0F, -4.0F, 8.0F, -1.5708F, 0.0F, 0.0F));
      return LayerDefinition.create(mesh, 32, 32);
   }

   @Override
   protected int getBlockLightLevel(FlamingWitherSkullEntity entity, BlockPos pos) {
      return 15;
   }

   @Override
   public void render(FlamingWitherSkullEntity entity, float yaw, float partialTicks, PoseStack stack, MultiBufferSource buffer, int packedLight) {
      stack.pushPose();
      stack.scale(-1.0F, -1.0F, 1.0F);
      stack.scale(1.8F, 1.8F, 1.8F);
      head.yRot = Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot()) * (float) (Math.PI / 180.0);
      head.xRot = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot()) * (float) (Math.PI / 180.0);
      VertexConsumer body = buffer.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(entity)));
      root.render(stack, body, packedLight, OverlayTexture.NO_OVERLAY);
      VertexConsumer glow = buffer.getBuffer(RenderType.eyes(entity instanceof nonamecrackers2.witherstormmod.common.entity.BlueFlamingWitherSkullEntity ? BLUE_EMISSIVE : EMISSIVE));
      root.render(stack, glow, packedLight, OverlayTexture.NO_OVERLAY);
      stack.popPose();
      super.render(entity, yaw, partialTicks, stack, buffer, packedLight);
   }

   @Override
   public ResourceLocation getTextureLocation(FlamingWitherSkullEntity entity) {
      return entity instanceof nonamecrackers2.witherstormmod.common.entity.BlueFlamingWitherSkullEntity ? BLUE_TEXTURE : TEXTURE;
   }
}
