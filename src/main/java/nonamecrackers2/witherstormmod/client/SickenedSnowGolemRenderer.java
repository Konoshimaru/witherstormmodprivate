package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.model.SnowGolemModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.SnowGolemRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.SnowGolem;
import nonamecrackers2.witherstormmod.common.entity.SickenedSnowGolem;

public class SickenedSnowGolemRenderer extends SnowGolemRenderer {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_snow_golem.png");
   private static final ResourceLocation EMISSIVE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_snow_golem_emissive.png");

   public SickenedSnowGolemRenderer(EntityRendererProvider.Context context) {
      super(context);\n      this.addLayer(new SickenedSnowGolemHeadLayer(this, context.getBlockRenderDispatcher()));
      this.addLayer(new EyesLayer<SnowGolem, SnowGolemModel<SnowGolem>>(this) {
         @Override
         public RenderType renderType() {
            return RenderType.eyes(EMISSIVE);
         }
      });
   }

   @Override
   public ResourceLocation getTextureLocation(SnowGolem entity) {
      return TEXTURE;
   }
}
