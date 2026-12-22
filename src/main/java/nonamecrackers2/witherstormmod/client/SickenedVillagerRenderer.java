package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.common.entity.SickenedVillager;

/** Renderer using the vanilla villager model for the custom villager subtype. */
public class SickenedVillagerRenderer extends MobRenderer<SickenedVillager, VillagerModel<SickenedVillager>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/sickened/sickened_villager.png");
   private static final ResourceLocation EMISSIVE = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/sickened/sickened_villager_emissive.png");

   public SickenedVillagerRenderer(EntityRendererProvider.Context context) {
      super(context, new VillagerModel<>(context.bakeLayer(ModelLayers.VILLAGER)), 0.5F);
      this.addLayer(new EyesLayer<SickenedVillager, VillagerModel<SickenedVillager>>(this) {
         @Override
         public RenderType renderType() {
            return RenderType.eyes(EMISSIVE);
         }
      });
   }

   @Override
   public ResourceLocation getTextureLocation(SickenedVillager entity) {
      return TEXTURE;
   }
}
