package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.model.CatModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.CatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Cat;
import nonamecrackers2.witherstormmod.common.entity.SickenedCat;

public class SickenedCatRenderer extends CatRenderer {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_cat.png");
   private static final ResourceLocation EMISSIVE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_cat_emissive.png");

   public SickenedCatRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.addLayer(new EyesLayer<Cat, CatModel<Cat>>(this) {
         @Override
         public RenderType renderType() {
            return RenderType.eyes(EMISSIVE);
         }
      });
   }

   @Override
   public ResourceLocation getTextureLocation(Cat entity) {
      return TEXTURE;
   }
}
