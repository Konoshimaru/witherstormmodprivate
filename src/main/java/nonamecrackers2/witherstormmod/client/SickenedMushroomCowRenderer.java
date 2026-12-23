package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.layer.SickenedMushroomCowMushroomLayer;
import nonamecrackers2.witherstormmod.client.model.SickenedMushroomCowModel;
import nonamecrackers2.witherstormmod.common.entity.SickenedMushroomCow;

public class SickenedMushroomCowRenderer
      extends MobRenderer<SickenedMushroomCow, SickenedMushroomCowModel> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/sickened/sickened_mushroom_cow.png");
   private static final ResourceLocation EMISSIVE = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/sickened/sickened_mushroom_cow_emissive.png");

   public SickenedMushroomCowRenderer(EntityRendererProvider.Context context) {
      super(context, new SickenedMushroomCowModel(context.bakeLayer(ModelLayers.MOOSHROOM)), 0.7F);
      this.addLayer(new SickenedMushroomCowMushroomLayer(this, context.getBlockRenderDispatcher()));
      this.addLayer(new EyesLayer<SickenedMushroomCow, SickenedMushroomCowModel>(this) {
         @Override
         public RenderType renderType() {
            return RenderType.eyes(EMISSIVE);
         }
      });
   }

   @Override
   public ResourceLocation getTextureLocation(SickenedMushroomCow entity) {
      return TEXTURE;
   }
}
