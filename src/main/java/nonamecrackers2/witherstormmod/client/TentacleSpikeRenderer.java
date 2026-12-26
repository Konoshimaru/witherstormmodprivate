package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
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
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import nonamecrackers2.witherstormmod.common.entity.TentacleSpike;

public class TentacleSpikeRenderer extends EntityRenderer<TentacleSpike> {
   private static final ResourceLocation TEXTURE = tex("tentacle_spike.png");
   private static final ResourceLocation EMISSIVE = tex("tentacle_spike_emissive.png");
   private final ModelPart base;

   public TentacleSpikeRenderer(EntityRendererProvider.Context context) {
      super(context);
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition bottom = mesh.getRoot().addOrReplaceChild("base",
         CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -7.0F, -3.0F, 6.0F, 7.0F, 6.0F), PartPose.ZERO);
      PartDefinition middle = bottom.addOrReplaceChild("middle",
         CubeListBuilder.create().texOffs(0, 13).addBox(-2.0F, -9.0F, -2.0F, 4.0F, 9.0F, 4.0F), PartPose.offset(0.0F, -7.0F, 0.0F));
      middle.addOrReplaceChild("end",
         CubeListBuilder.create().texOffs(16, 13).addBox(-1.0F, -11.0F, -1.0F, 2.0F, 11.0F, 2.0F), PartPose.offset(0.0F, -9.0F, 0.0F));
      this.base = LayerDefinition.create(mesh, 32, 32).bakeRoot().getChild("base");
   }

   private static ResourceLocation tex(String name) {
      return ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/tentacle_spike/" + name);
   }

   @Override
   public void render(TentacleSpike spike, float yaw, float pt, PoseStack stack, MultiBufferSource buffer, int light) {
      float progress = spike.getAnimationProgress(pt);
      if (progress == 0.0F) return;
      float wide = progress > 0.9F ? (1.0F - progress) / 0.1F : 1.0F;
      float tall = progress > 0.9F ? wide : progress < 0.08F ? progress / 0.08F : 1.0F;
      float sway = progress * (3.0F - progress) + RandomSource.create(spike.getId()).nextFloat() * 1000.0F;
      ModelPart middle = base.getChild("middle");
      for (ModelPart part : new ModelPart[] {base, middle, middle.getChild("end")}) {
         part.zRot = Mth.cos(sway) * 0.1F;
         part.xRot = Mth.sin(sway) * 0.1F;
      }
      stack.pushPose();
      stack.mulPose(Axis.YP.rotationDegrees(90.0F - spike.getYRot()));
      stack.scale(-wide, -tall, wide);
      base.render(stack, buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OverlayTexture.NO_OVERLAY);
      base.render(stack, buffer.getBuffer(RenderType.eyes(EMISSIVE)), light, OverlayTexture.NO_OVERLAY);
      stack.popPose();
      super.render(spike, yaw, pt, stack, buffer, light);
   }

   @Override
   public ResourceLocation getTextureLocation(TentacleSpike spike) {
      return TEXTURE;
   }
}
