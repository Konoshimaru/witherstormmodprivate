package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.model.WolfModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Wolf;
import nonamecrackers2.witherstormmod.common.entity.SickenedWolf;

public class SickenedWolfRenderer extends WolfRenderer {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_wolf.png");
   private static final ResourceLocation EMISSIVE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_wolf_emissive.png");

   public SickenedWolfRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.addLayer(new EyesLayer<Wolf, WolfModel<Wolf>>(this) {
         @Override
         public RenderType renderType() {
            return RenderType.eyes(EMISSIVE);
         }
      });
   }

   @Override
   public ResourceLocation getTextureLocation(Wolf entity) {
      return TEXTURE;
   }
}
