package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.model.IronGolemModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.IronGolemRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.IronGolem;
import nonamecrackers2.witherstormmod.common.entity.SickenedIronGolem;

public class SickenedIronGolemRenderer extends IronGolemRenderer {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_iron_golem.png");
   private static final ResourceLocation EMISSIVE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_iron_golem_emissive.png");

   public SickenedIronGolemRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.addLayer(new EyesLayer<IronGolem, IronGolemModel<IronGolem>>(this) {
         @Override
         public RenderType renderType() {
            return RenderType.eyes(EMISSIVE);
         }
      });
   }

   @Override
   public ResourceLocation getTextureLocation(IronGolem entity) {
      return TEXTURE;
   }
}
