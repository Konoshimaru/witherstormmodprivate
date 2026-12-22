package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.PillagerRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Pillager;
import nonamecrackers2.witherstormmod.common.entity.SickenedPillager;

public class SickenedPillagerRenderer extends PillagerRenderer {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_pillager.png");
   private static final ResourceLocation EMISSIVE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_pillager_emissive.png");

   public SickenedPillagerRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.addLayer(new EyesLayer<Pillager, IllagerModel<Pillager>>(this) {
         @Override
         public RenderType renderType() {
            return RenderType.eyes(EMISSIVE);
         }
      });
   }

   @Override
   public ResourceLocation getTextureLocation(Pillager entity) {
      return TEXTURE;
   }
}
