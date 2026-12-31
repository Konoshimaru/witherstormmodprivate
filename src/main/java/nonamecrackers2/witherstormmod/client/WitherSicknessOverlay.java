package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEffects;

/**
 * Replaces the normal health-heart sprites while Wither Sickness is active.
 * Retains the original damage/heal blink and delayed previous-health display;
 * armour, hunger, air and the other HUD layers remain vanilla-rendered.
 */
@EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT)
public final class WitherSicknessOverlay {
   private static final ResourceLocation HEARTS =
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/gui/wither_sickness.png");
   private static final RandomSource RANDOM = RandomSource.create();

   private static int lastHealth;
   private static int displayHealth;
   private static long lastHealthTime;
   private static long healthBlinkTime;

   private WitherSicknessOverlay() {
   }

   @SubscribeEvent
   public static void onHealthLayer(RenderGuiLayerEvent.Pre event) {
      if (!VanillaGuiLayers.PLAYER_HEALTH.equals(event.getName())) {
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      if (player == null || minecraft.options.hideGui || player.isCreative() || player.isSpectator()
            || !player.hasEffect(WitherStormModEffects.WITHER_SICKNESS)) {
         return;
      }

      event.setCanceled(true);
      // The reference overlay explicitly enables blending for the custom heart
      // atlas. Keep this local to the replacement layer so no later HUD layer
      // inherits a modified render state.
      RenderSystem.enableBlend();
      try {
         renderSickenedHearts(event.getGuiGraphics(), minecraft.gui, player);
      } finally {
         RenderSystem.disableBlend();
      }
   }

   private static void renderSickenedHearts(GuiGraphics graphics, Gui gui, LocalPlayer player) {
      int health = Mth.ceil(player.getHealth());
      int tick = gui.getGuiTicks();
      boolean highlight = healthBlinkTime > (long) tick
         && (healthBlinkTime - (long) tick) / 3L % 2L == 1L;

      if (health < lastHealth && player.hurtTime > 0) {
         lastHealthTime = Util.getMillis();
         healthBlinkTime = (long) (tick + 20);
      } else if (health > lastHealth && player.hurtTime > 0) {
         lastHealthTime = Util.getMillis();
         healthBlinkTime = (long) (tick + 10);
      }

      long now = Util.getMillis();
      if (now - lastHealthTime > 1_000L) {
         lastHealth = health;
         displayHealth = health;
         lastHealthTime = now;
      }
      lastHealth = health;
      int healthLast = displayHealth;

      AttributeInstance maxHealthAttribute = player.getAttribute(Attributes.MAX_HEALTH);
      float healthMax = maxHealthAttribute == null ? player.getMaxHealth() : (float) maxHealthAttribute.getValue();
      int absorption = Mth.ceil(player.getAbsorptionAmount());
      int healthRows = Mth.ceil((healthMax + (float) absorption) / 2.0F / 10.0F);
      int rowHeight = Math.max(10 - (healthRows - 2), 3);

      RANDOM.setSeed((long) tick * 312871L);
      int left = graphics.guiWidth() / 2 - 91;
      int top = graphics.guiHeight() - gui.leftHeight;
      gui.leftHeight += healthRows * rowHeight;
      if (rowHeight != 10) {
         gui.leftHeight += 10 - rowHeight;
      }

      int regenerationHeart = player.hasEffect(MobEffects.REGENERATION)
         ? tick % Mth.ceil(healthMax + 5.0F) : -1;
      int hardcoreOffset = player.level().getLevelData().isHardcore() ? 9 : 0;
      int backgroundU = highlight ? 25 : 16;
      float absorptionRemaining = (float) absorption;
      int heart = Mth.ceil((healthMax + (float) absorption) / 2.0F) - 1;

      while (heart >= 0) {
         int row = Mth.ceil((float) (heart + 1) / 10.0F) - 1;
         int x = left + heart % 10 * 8;
         int y = top - row * rowHeight;

         if (health <= 4) {
            y += RANDOM.nextInt(2);
         }
         if (heart == regenerationHeart) {
            y -= 2;
         }

         graphics.blit(HEARTS, x, y, backgroundU, hardcoreOffset, 9, 9);

         // Flash the previous health state during the original damage/heal
         // blink window, then draw absorption and the current health state.
         if (highlight) {
            if (heart * 2 + 1 < healthLast) {
               graphics.blit(HEARTS, x, y, 34, hardcoreOffset, 9, 9);
            } else if (heart * 2 + 1 == healthLast) {
               graphics.blit(HEARTS, x, y, 43, hardcoreOffset, 9, 9);
            }
         }

         if (absorptionRemaining > 0.0F) {
            if (absorptionRemaining == (float) absorption && absorption % 2 == 1) {
               graphics.blit(HEARTS, x, y, 43, hardcoreOffset, 9, 9);
               absorptionRemaining -= 1.0F;
               heart--;
               continue;
            }
            graphics.blit(HEARTS, x, y, 34, hardcoreOffset, 9, 9);
            absorptionRemaining -= 2.0F;
            heart--;
            continue;
         }

         if (heart * 2 + 1 < health) {
            graphics.blit(HEARTS, x, y, 34, hardcoreOffset, 9, 9);
         } else if (heart * 2 + 1 == health) {
            graphics.blit(HEARTS, x, y, 43, hardcoreOffset, 9, 9);
         }
         heart--;
      }
   }
}
