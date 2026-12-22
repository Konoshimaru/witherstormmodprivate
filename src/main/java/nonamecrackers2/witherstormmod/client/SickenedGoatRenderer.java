package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.model.GoatModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.GoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.goat.Goat;
import nonamecrackers2.witherstormmod.common.entity.SickenedGoat;

public class SickenedGoatRenderer extends GoatRenderer {
   // The original renderer reuses the Sickened Snow Golem texture for this species.
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_snow_golem.png");
   private static final ResourceLocation EMISSIVE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_snow_golem_emissive.png");

   public SickenedGoatRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.addLayer(new EyesLayer<Goat, GoatModel<Goat>>(this) {
         @Override
         public RenderType renderType() {
            return RenderType.eyes(EMISSIVE);
         }
      });
   }

   @Override
   public ResourceLocation getTextureLocation(Goat entity) {
      return TEXTURE;
   }
}
