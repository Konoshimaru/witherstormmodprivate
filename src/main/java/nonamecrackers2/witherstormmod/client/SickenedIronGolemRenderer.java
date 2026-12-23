package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.model.IronGolemModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.layer.SickenedIronGolemCrackinessLayer;
import nonamecrackers2.witherstormmod.common.entity.SickenedIronGolem;

public class SickenedIronGolemRenderer
      extends MobRenderer<SickenedIronGolem, IronGolemModel<SickenedIronGolem>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/sickened/sickened_iron_golem.png");
   private static final ResourceLocation EMISSIVE = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/sickened/sickened_iron_golem_emissive.png");

   public SickenedIronGolemRenderer(EntityRendererProvider.Context context) {
      super(context, new IronGolemModel<>(context.bakeLayer(ModelLayers.IRON_GOLEM)), 0.5F);
      this.addLayer(new SickenedIronGolemCrackinessLayer(this));
      this.addLayer(new EyesLayer<SickenedIronGolem, IronGolemModel<SickenedIronGolem>>(this) {
         @Override
         public RenderType renderType() {
            return RenderType.eyes(EMISSIVE);
         }
      });
   }

   @Override
   public ResourceLocation getTextureLocation(SickenedIronGolem entity) {
      return TEXTURE;
   }
}
