package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.model.SpiderModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.common.entity.SickenedSpider;

public class SickenedSpiderRenderer extends SpiderRenderer<SickenedSpider> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_spider.png");
   private static final ResourceLocation EYES = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_spider_emissive.png");

   public SickenedSpiderRenderer(EntityRendererProvider.Context context) {
      super(context);
      layers.removeIf(layer -> layer instanceof net.minecraft.client.renderer.entity.layers.SpiderEyesLayer);
      addLayer(new EyesLayer<SickenedSpider, SpiderModel<SickenedSpider>>(this) {
         @Override
         public RenderType renderType() {
            return RenderType.eyes(EYES);
         }
      });
   }

   @Override
   public ResourceLocation getTextureLocation(SickenedSpider entity) {
      return TEXTURE;
   }

   @Override
   protected void scale(SickenedSpider entity, com.mojang.blaze3d.vertex.PoseStack stack, float partialTick) {
      stack.scale(1.2F, 1.2F, 1.2F);
   }
}
