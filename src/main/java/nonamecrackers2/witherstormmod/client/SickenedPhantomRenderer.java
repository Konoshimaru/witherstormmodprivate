package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.PhantomRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Phantom;
import nonamecrackers2.witherstormmod.common.entity.SickenedPhantom;

public class SickenedPhantomRenderer extends PhantomRenderer {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_phantom.png");
   private static final ResourceLocation EMISSIVE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_phantom_emissive.png");

   public SickenedPhantomRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.addLayer(new EyesLayer(this) {
         @Override
         public RenderType renderType() {
            return RenderType.eyes(EMISSIVE);
         }
      });
   }

   @Override
   public ResourceLocation getTextureLocation(Phantom entity) {
      return TEXTURE;
   }
}
