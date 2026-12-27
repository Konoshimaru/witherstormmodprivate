package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import nonamecrackers2.witherstormmod.common.entity.SickenedSkeleton;

public class SickenedSkeletonRenderer extends SkeletonRenderer<SickenedSkeleton> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_skeleton.png");
   private static final ResourceLocation EYES = ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/entity/sickened/sickened_skeleton_emissive.png");

   public SickenedSkeletonRenderer(EntityRendererProvider.Context context) {
      super(context);
      addLayer(new EyesLayer<SickenedSkeleton, SkeletonModel<SickenedSkeleton>>(this) {
         @Override
         public RenderType renderType() {
            return RenderType.eyes(EYES);
         }
      });
   }

   @Override
   public ResourceLocation getTextureLocation(SickenedSkeleton entity) {
      return TEXTURE;
   }
}
