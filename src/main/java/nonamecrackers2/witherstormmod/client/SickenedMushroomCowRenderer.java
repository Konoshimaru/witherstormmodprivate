package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.model.CowModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.MushroomCowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.MushroomCow;
import nonamecrackers2.witherstormmod.common.entity.SickenedMushroomCow;

public class SickenedMushroomCowRenderer extends MushroomCowRenderer {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_mushroom_cow.png");
   private static final ResourceLocation EMISSIVE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_mushroom_cow_emissive.png");

   public SickenedMushroomCowRenderer(EntityRendererProvider.Context context) {
      super(context);\n      this.addLayer(new SickenedMushroomCowMushroomLayer(this, context.getBlockRenderDispatcher()));
      this.addLayer(new EyesLayer<MushroomCow, CowModel<MushroomCow>>(this) {
         @Override
         public RenderType renderType() {
            return RenderType.eyes(EMISSIVE);
         }
      });
   }

   @Override
   public ResourceLocation getTextureLocation(MushroomCow entity) {
      return TEXTURE;
   }
}
