package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.model.SnowGolemModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.layer.SickenedSnowGolemHeadLayer;
import nonamecrackers2.witherstormmod.common.entity.SickenedSnowGolem;

public class SickenedSnowGolemRenderer
      extends MobRenderer<SickenedSnowGolem, SnowGolemModel<SickenedSnowGolem>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/sickened/sickened_snow_golem.png");
   private static final ResourceLocation EMISSIVE = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/sickened/sickened_snow_golem_emissive.png");

   public SickenedSnowGolemRenderer(EntityRendererProvider.Context context) {
      super(context, new SnowGolemModel<>(context.bakeLayer(ModelLayers.SNOW_GOLEM)), 0.5F);
      this.addLayer(new SickenedSnowGolemHeadLayer(this, context.getBlockRenderDispatcher()));
      this.addLayer(new EyesLayer<SickenedSnowGolem, SnowGolemModel<SickenedSnowGolem>>(this) {
         @Override
         public RenderType renderType() {
            return RenderType.eyes(EMISSIVE);
         }
      });
   }

   @Override
   public ResourceLocation getTextureLocation(SickenedSnowGolem entity) {
      return TEXTURE;
   }
}
