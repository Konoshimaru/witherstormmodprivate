package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.VindicatorRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Vindicator;
import nonamecrackers2.witherstormmod.common.entity.SickenedVindicator;

public class SickenedVindicatorRenderer extends VindicatorRenderer {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_vindicator.png");
   private static final ResourceLocation EMISSIVE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_vindicator_emissive.png");

   public SickenedVindicatorRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.addLayer(new EyesLayer<Vindicator, IllagerModel<Vindicator>>(this) {
         @Override
         public RenderType renderType() {
            return RenderType.eyes(EMISSIVE);
         }
      });
   }

   @Override
   public ResourceLocation getTextureLocation(Vindicator entity) {
      return TEXTURE;
   }
}
