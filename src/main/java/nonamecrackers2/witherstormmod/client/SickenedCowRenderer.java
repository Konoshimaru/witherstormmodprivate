package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.model.CowModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.common.entity.SickenedCow;

public class SickenedCowRenderer extends MobRenderer<SickenedCow, CowModel<SickenedCow>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_cow.png");
   private static final ResourceLocation EYES = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_cow_emissive.png");

   public SickenedCowRenderer(EntityRendererProvider.Context context) {
      super(context, new CowModel<>(context.bakeLayer(ModelLayers.COW)), 0.7F);
      addLayer(new EyesLayer<SickenedCow, CowModel<SickenedCow>>(this) {
         @Override
         public RenderType renderType() {
            return RenderType.eyes(EYES);
         }
      });
   }

   @Override
   public ResourceLocation getTextureLocation(SickenedCow entity) {
      return TEXTURE;
   }
}
