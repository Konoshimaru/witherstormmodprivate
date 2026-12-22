package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.model.ParrotModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ParrotRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Parrot;
import nonamecrackers2.witherstormmod.common.entity.SickenedParrot;

public class SickenedParrotRenderer extends ParrotRenderer {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_parrot.png");
   private static final ResourceLocation EMISSIVE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_parrot_emissive.png");

   public SickenedParrotRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.addLayer(new EyesLayer<Parrot, ParrotModel>(this) {
         @Override
         public RenderType renderType() {
            return RenderType.eyes(EMISSIVE);
         }
      });
   }

   @Override
   public ResourceLocation getTextureLocation(Parrot entity) {
      return TEXTURE;
   }
}
