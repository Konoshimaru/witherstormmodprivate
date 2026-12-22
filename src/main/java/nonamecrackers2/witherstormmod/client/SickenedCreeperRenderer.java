package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Creeper;

public class SickenedCreeperRenderer extends CreeperRenderer {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_creeper.png");
   private static final ResourceLocation EYES = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_creeper_emissive.png");

   public SickenedCreeperRenderer(EntityRendererProvider.Context context) {
      super(context);
      addLayer(new EyesLayer<Creeper, CreeperModel<Creeper>>(this) {
         @Override
         public RenderType renderType() {
            return RenderType.eyes(EYES);
         }
      });
   }

   @Override
   public ResourceLocation getTextureLocation(Creeper entity) {
      return TEXTURE;
   }
}
