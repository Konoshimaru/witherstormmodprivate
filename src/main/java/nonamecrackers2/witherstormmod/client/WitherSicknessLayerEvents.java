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
   private static final ResourceLocation TEXTURE_32 = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/wither_sickness_layer/wither_sickness_layer_32.png");
   private static final ResourceLocation TEXTURE_64_32 = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/wither_sickness_layer/wither_sickness_layer_64_32.png");
   private static final ResourceLocation TEXTURE_128 = ResourceLocation.fromNamespaceAndPath(
      "witherstormmod", "textures/entity/wither_sickness_layer/wither_sickness_layer_128.png");

   /**
    * The original decal assets are supplied in the UV layouts used by the
    * vanilla-based Sickened models. Unknown modded entities keep the 64x64
    * fallback so their renderers are not forced into a guessed texture layout.
    */
   private static ResourceLocation textureFor(LivingEntity entity) {
      if (entity instanceof net.minecraft.world.entity.animal.IronGolem) {
         return TEXTURE_128;
      }
      if (entity instanceof net.minecraft.world.entity.animal.Parrot) {
         return TEXTURE_32;
      }
      if (entity instanceof net.minecraft.world.entity.animal.Cow
            || entity instanceof net.minecraft.world.entity.animal.Pig
            || entity instanceof net.minecraft.world.entity.animal.Chicken
            || entity instanceof net.minecraft.world.entity.animal.Wolf
            || entity instanceof net.minecraft.world.entity.animal.Cat
            || entity instanceof net.minecraft.world.entity.monster.Creeper
            || entity instanceof net.minecraft.world.entity.monster.Spider) {
         return TEXTURE_64_32;
      }
      return TEXTURE_64;
   }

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
         VertexConsumer consumer = event.getMultiBufferSource().getBuffer(RenderType.entityTranslucent(textureFor(entity)));
         model.renderToBuffer(event.getPoseStack(), consumer, event.getPackedLight(), OverlayTexture.NO_OVERLAY, argb);
      } finally {
         if (villagerModel != null) {
            villagerModel.hatVisible(true);
         }
      }
   }
}
