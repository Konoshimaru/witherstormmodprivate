package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.model.BeeModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.BeeRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Bee;
import nonamecrackers2.witherstormmod.common.entity.SickenedBee;

public class SickenedBeeRenderer extends BeeRenderer {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_bee.png");
   private static final ResourceLocation EMISSIVE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_bee_emissive.png");

   public SickenedBeeRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.addLayer(new EyesLayer<Bee, BeeModel<Bee>>(this) {
         @Override
         public RenderType renderType() {
            return RenderType.eyes(EMISSIVE);
         }
      });
   }

   @Override
   public ResourceLocation getTextureLocation(Bee entity) {
      return TEXTURE;
   }
}
