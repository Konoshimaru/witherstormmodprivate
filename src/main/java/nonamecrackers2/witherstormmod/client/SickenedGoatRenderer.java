package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.model.GoatModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.common.entity.SickenedGoat;

/** Uses the dedicated Sickened Goat model layer and the original shared snow-golem texture. */
public class SickenedGoatRenderer extends MobRenderer<SickenedGoat, GoatModel<SickenedGoat>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/sickened/sickened_snow_golem.png");
   private static final ResourceLocation EMISSIVE = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/sickened/sickened_snow_golem_emissive.png");

   public SickenedGoatRenderer(EntityRendererProvider.Context context) {
      super(context, new GoatModel<>(context.bakeLayer(ClientEvents.SICKENED_GOAT)), 0.5F);
      this.addLayer(new EyesLayer<SickenedGoat, GoatModel<SickenedGoat>>(this) {
         @Override
         public RenderType renderType() {
            return RenderType.eyes(EMISSIVE);
         }
      });
   }

   @Override
   public ResourceLocation getTextureLocation(SickenedGoat entity) {
      return TEXTURE;
   }
}
