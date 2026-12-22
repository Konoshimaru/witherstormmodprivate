package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.model.ChickenModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.common.entity.SickenedChicken;

public class SickenedChickenRenderer extends MobRenderer<SickenedChicken, ChickenModel<SickenedChicken>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_chicken.png");
   private static final ResourceLocation EYES = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_chicken_emissive.png");

   public SickenedChickenRenderer(EntityRendererProvider.Context context) {
      super(context, new ChickenModel<>(context.bakeLayer(ModelLayers.CHICKEN)), 0.3F);
      addLayer(new EyesLayer<SickenedChicken, ChickenModel<SickenedChicken>>(this) {
         @Override
         public RenderType renderType() {
            return RenderType.eyes(EYES);
         }
      });
   }

   @Override
   public ResourceLocation getTextureLocation(SickenedChicken entity) {
      return TEXTURE;
   }

   @Override
   protected float getBob(SickenedChicken entity, float partialTick) {
      return entity.onGround() ? 0.0F : (float) (Math.sin((entity.tickCount + partialTick) * 0.9F) + 1.0);
   }
}
