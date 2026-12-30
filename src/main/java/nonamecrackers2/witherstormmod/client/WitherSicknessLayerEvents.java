package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.VillagerHeadModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import nonamecrackers2.witherstormmod.common.config.FormidibombClientConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherSicknessTracker;

/**
 * Renders the original Wither Sickness skin texture over infected living entities.
 * RenderLivingEvent.Post provides the already-posed model, so this covers vanilla
 * and modded living renderers without maintaining a renderer registration list.
 */
@EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT)
public final class WitherSicknessLayerEvents {
   private static final ResourceLocation TEXTURE_64 = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/wither_sickness_layer/wither_sickness_layer.png");

   private WitherSicknessLayerEvents() {
   }

   @SubscribeEvent
   public static void onLivingRender(RenderLivingEvent.Post<?, ?> event) {
      LivingEntity entity = event.getEntity();
      if (!FormidibombClientConfig.WITHER_SICKNESS_LAYER.get()) return;
      if (entity.isInvisible() || WitherSicknessTracker.isImmune(entity)
            || (!WitherSicknessTracker.isInfected(entity) && !WitherSicknessTracker.isBeingCured(entity))) {
         return;
      }

      int applicationDelay = Math.max(1, WitherSicknessTracker.getApplicationDelay(entity));
      float maxHealth = Math.max(1.0F, entity.getMaxHealth());
      float healthRatio = 0.8F - entity.getHealth() / maxHealth;
      float alpha = ((float) WitherSicknessTracker.getDelayTicks(entity) / (float) applicationDelay)
         * 0.5F
         * (Mth.cos(((float) entity.tickCount + event.getPartialTick()) * healthRatio) + 2.0F)
         * 0.25F
         + 0.2F;

      if (WitherSicknessTracker.isBeingCured(entity)) {
         int cureDelay = Math.max(1, WitherSicknessTracker.getCureDelay(entity));
         int cureTicks = WitherSicknessTracker.getCureDelayTicks(entity);
         alpha = ((float) cureDelay - (float) cureTicks) / (float) cureDelay * alpha;
      }

      alpha = Mth.clamp(alpha, 0.0F, 1.0F);
      int argb = (Mth.floor(alpha * 255.0F) << 24) | 0x00FFFFFF;
      EntityModel<?> model = event.getRenderer().getModel();
      VillagerHeadModel villagerModel = model instanceof VillagerHeadModel villager ? villager : null;
      if (villagerModel != null) {
         villagerModel.hatVisible(false);
      }

      try {
         VertexConsumer consumer = event.getMultiBufferSource().getBuffer(RenderType.entityDecal(TEXTURE_64));
         model.renderToBuffer(event.getPoseStack(), consumer, event.getPackedLight(), OverlayTexture.NO_OVERLAY, argb);
      } finally {
         if (villagerModel != null) {
            villagerModel.hatVisible(true);
         }
      }
   }
}
