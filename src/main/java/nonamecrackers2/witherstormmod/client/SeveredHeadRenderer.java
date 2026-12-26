package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.HeadModel;
import nonamecrackers2.witherstormmod.common.entity.WitherStormHeadEntity;

public class SeveredHeadRenderer extends MobRenderer<WitherStormHeadEntity, SeveredHeadRenderer.Model> {
   public SeveredHeadRenderer(EntityRendererProvider.Context context) {
      super(context, new Model(), 3.5F);
      addLayer(new Eyes(this));
   }

   private static ResourceLocation tex(String name) {
      return ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/wither_storm_head/" + name + ".png");
   }

   @Override
   protected void scale(WitherStormHeadEntity entity, PoseStack stack, float pt) {
      stack.scale(2.0F, 2.0F, 2.0F);
   }

   @Override
   public ResourceLocation getTextureLocation(WitherStormHeadEntity entity) {
      return tex(entity.isHurt() ? "wither_storm_head_hurt" : "wither_storm_head");
   }

   public static class Model extends EntityModel<WitherStormHeadEntity> {
      private final HeadModel<WitherStormHeadEntity> head;

      private Model() {
         MeshDefinition mesh = new MeshDefinition();
         HeadModel.populateDefinition(mesh.getRoot());
         ModelPart root = LayerDefinition.create(mesh, 160, 160).bakeRoot();
         this.head = new HeadModel<>(root, 3.0F);
      }

      @Override
      public void setupAnim(WitherStormHeadEntity entity, float limbSwing, float amount, float age, float yaw, float pitch) {
         head.setupAnimations(entity, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false), age, yaw, pitch, 0);
      }

      @Override
      public void renderToBuffer(PoseStack stack, VertexConsumer buffer, int light, int overlay, int color) {
         stack.pushPose();
         head.scale(stack);
         head.root().render(stack, buffer, light, overlay, color);
         stack.popPose();
      }
   }

   private static class Eyes extends RenderLayer<WitherStormHeadEntity, Model> {
      private Eyes(RenderLayerParent<WitherStormHeadEntity, Model> parent) {
         super(parent);
      }

      @Override
      public void render(PoseStack stack, MultiBufferSource buffer, int light, WitherStormHeadEntity entity, float limbSwing,
            float amount, float pt, float age, float yaw, float pitch) {
         if (!entity.isActive()) return;
         ResourceLocation glow = tex(entity.isHurt() ? "wither_storm_head_emissive_hurt" : "wither_storm_head_emissive");
         getParentModel().renderToBuffer(stack, buffer.getBuffer(RenderType.eyes(glow)), light, OverlayTexture.NO_OVERLAY, -1);
      }
   }
}
