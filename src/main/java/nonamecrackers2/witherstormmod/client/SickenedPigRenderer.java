package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.model.PigModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.common.entity.SickenedPig;

public class SickenedPigRenderer extends MobRenderer<SickenedPig, PigModel<SickenedPig>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_pig.png");
   private static final ResourceLocation EYES = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_pig_emissive.png");

   public SickenedPigRenderer(EntityRendererProvider.Context context) {
      super(context, new PigModel<>(context.bakeLayer(ModelLayers.PIG)), 0.7F);
      addLayer(new EyesLayer<SickenedPig, PigModel<SickenedPig>>(this) {
         @Override
         public RenderType renderType() {
            return RenderType.eyes(EYES);
         }
      });
   }

   @Override
   public ResourceLocation getTextureLocation(SickenedPig entity) {
      return TEXTURE;
   }
}
