package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import nonamecrackers2.witherstormmod.common.entity.TentacleEntity;

/** The original five-segment Command Block tentacle model. */
public class CommandTentacleRenderer extends EntityRenderer<TentacleEntity> {
   private static final ResourceLocation TEXTURE =
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/tentacle/tentacle.png");
   private final ModelPart root;
   private final ModelPart[] segments = new ModelPart[5];

   public CommandTentacleRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.shadowRadius = 0.5F;
      this.root = createLayer().bakeRoot();
      ModelPart parent = root;
      for (int i = 0; i < segments.length; i++) {
         segments[i] = parent.getChild("segment" + i);
         parent = segments[i];
      }
   }

   private static LayerDefinition createLayer() {
      MeshDefinition mesh = new MeshDefinition();
      int[][] uv = {{0, 0}, {0, 24}, {40, 16}, {34, 44}, {0, 50}};
      int[] width = {12, 10, 8, 6, 4};
      int[] length = {12, 16, 20, 24, 24};
      PartDefinition parent = mesh.getRoot();
      for (int i = 0; i < 5; i++) {
         float half = width[i] / 2.0F;
         parent = parent.addOrReplaceChild("segment" + i,
            CubeListBuilder.create().texOffs(uv[i][0], uv[i][1])
               .addBox(-half, -length[i], -half, width[i], length[i], width[i]),
            i == 0 ? PartPose.ZERO : PartPose.offset(0.0F, -length[i - 1], 0.0F));
      }
      return LayerDefinition.create(mesh, 128, 128);
   }

   @Override
   public void render(TentacleEntity entity, float yaw, float pt, PoseStack stack, MultiBufferSource buffer, int light) {
      stack.pushPose();
      stack.scale(-1.0F, -1.0F, 1.0F);
      stack.scale(2.0F, 2.0F, 2.0F);
      float previous = 0.0F;
      for (int i = 0; i < segments.length; i++) {
         float pitch = entity.getSegmentPitch(i, Mth.lerp(pt, entity.xRotO, entity.getXRot()));
         segments[i].xRot = (pitch - previous) * Mth.DEG_TO_RAD;
         segments[i].yRot = i == 0 ? (Mth.rotLerp(pt, entity.yRotO, entity.getYRot()) - 90.0F) * Mth.DEG_TO_RAD : 0.0F;
         previous = pitch;
      }
      root.render(stack, buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light,
         LivingEntityRenderer.getOverlayCoords(entity, 0.0F));
      stack.popPose();
      super.render(entity, yaw, pt, stack, buffer, light);
   }

   @Override
   public ResourceLocation getTextureLocation(TentacleEntity entity) {
      return TEXTURE;
   }
}
