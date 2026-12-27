package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.VillagerProfessionLayer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.model.SickenedVillagerModel;
import nonamecrackers2.witherstormmod.common.entity.SickenedVillager;

/** Renderer restoring the original custom zombie-villager-shaped Sickened model. */
public class SickenedVillagerRenderer extends HumanoidMobRenderer<SickenedVillager, SickenedVillagerModel<SickenedVillager>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/sickened/sickened_villager.png");
   private static final ResourceLocation EMISSIVE = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/sickened/sickened_villager_emissive.png");

   public SickenedVillagerRenderer(EntityRendererProvider.Context context) {
      super(context, new SickenedVillagerModel<>(context.bakeLayer(ClientEvents.SICKENED_VILLAGER)), 0.5F);
      this.addLayer(new HumanoidArmorLayer<>(this,
         new SickenedVillagerModel<>(context.bakeLayer(ClientEvents.SICKENED_VILLAGER_INNER_ARMOR)),
         new SickenedVillagerModel<>(context.bakeLayer(ClientEvents.SICKENED_VILLAGER_OUTER_ARMOR)),
         context.getModelManager()));
      this.addLayer(new VillagerProfessionLayer<>(this, context.getResourceManager(), "zombie_villager"));
      this.addLayer(new EyesLayer<SickenedVillager, SickenedVillagerModel<SickenedVillager>>(this) {
         @Override
         public RenderType renderType() {
            return RenderType.eyes(EMISSIVE);
         }
      });
   }

   @Override
   protected boolean isShaking(SickenedVillager entity) {
      return super.isShaking(entity) || entity.isConverting();
   }

   @Override
   public ResourceLocation getTextureLocation(SickenedVillager entity) {
      return TEXTURE;
   }
}
