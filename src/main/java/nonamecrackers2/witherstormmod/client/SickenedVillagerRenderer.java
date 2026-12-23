package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.model.ZombieVillagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.VillagerProfessionLayer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.common.entity.SickenedVillager;

/** Original zombie-villager silhouette, armour, profession clothing and emissive infection overlay. */
public final class SickenedVillagerRenderer
      extends HumanoidMobRenderer<SickenedVillager, ZombieVillagerModel<SickenedVillager>> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/sickened/sickened_villager.png");
   private static final ResourceLocation EMISSIVE = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/sickened/sickened_villager_emissive.png");

   public SickenedVillagerRenderer(EntityRendererProvider.Context context) {
      super(context, new ZombieVillagerModel<>(context.bakeLayer(ModelLayers.ZOMBIE_VILLAGER)), 0.5F);
      this.addLayer(new HumanoidArmorLayer(this,
         new ZombieVillagerModel<>(context.bakeLayer(ModelLayers.ZOMBIE_VILLAGER_INNER_ARMOR)),
         new ZombieVillagerModel<>(context.bakeLayer(ModelLayers.ZOMBIE_VILLAGER_OUTER_ARMOR)),
         context.getModelManager()));
      this.addLayer(new VillagerProfessionLayer<>(this, context.getResourceManager(), "zombie_villager"));
      this.addLayer(new EyesLayer<SickenedVillager, ZombieVillagerModel<SickenedVillager>>(this) {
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

   @Override
   protected boolean isShaking(SickenedVillager entity) {
      return super.isShaking(entity) || entity.isConverting();
   }
}
