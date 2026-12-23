package nonamecrackers2.witherstormmod.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.common.entity.SickenedIronGolem;

/** Sickened-specific crack overlays; replaces vanilla crack textures for this renderer. */
public final class SickenedIronGolemCrackinessLayer
      extends RenderLayer<SickenedIronGolem, nonamecrackers2.witherstormmod.client.model.SickenedIronGolemModel<SickenedIronGolem>> {
   private static final ResourceLocation LOW = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/sickened/sickened_iron_golem_crackiness_low.png");
   private static final ResourceLocation MEDIUM = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/sickened/sickened_iron_golem_crackiness_medium.png");
   private static final ResourceLocation HIGH = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/sickened/sickened_iron_golem_crackiness_high.png");

   public SickenedIronGolemCrackinessLayer(
         RenderLayerParent<SickenedIronGolem, nonamecrackers2.witherstormmod.client.model.SickenedIronGolemModel<SickenedIronGolem>> parent) {
      super(parent);
   }

   @Override
   public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
         SickenedIronGolem entity, float limbSwing, float limbSwingAmount,
         float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
      if (entity.isInvisible()) {
         return;
      }

      ResourceLocation texture = switch (entity.getCrackiness()) {
         case LOW -> LOW;
         case MEDIUM -> MEDIUM;
         case HIGH -> HIGH;
         default -> null;
      };
      if (texture != null) {
         this.getParentModel().renderToBuffer(
            poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(texture)),
            packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
      }
   }
}
