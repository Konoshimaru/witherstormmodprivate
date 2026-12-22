package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEffects;

/**
 * Replaces the normal health-heart sprites while Wither Sickness is active.
 * Armour, hunger, air and the other HUD layers remain vanilla-rendered.
 */
@EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT)
public final class WitherSicknessOverlay {
   private static final ResourceLocation HEARTS =
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/gui/wither_sickness.png");
   private static final RandomSource RANDOM = RandomSource.create();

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
      renderSickenedHearts(event.getGuiGraphics(), minecraft.gui, player);
   }

   private static void renderSickenedHearts(GuiGraphics graphics, Gui gui, LocalPlayer player) {
      int health = Mth.ceil(player.getHealth());
      int maxHealth = Mth.ceil(player.getMaxHealth());
      int absorption = Mth.ceil(player.getAbsorptionAmount());
      int totalHealth = maxHealth + absorption;
      int rows = Mth.ceil((float) totalHealth / 20.0F);
      int rowHeight = Math.max(10 - (rows - 2), 3);

      int tick = gui.getGuiTicks();
      RANDOM.setSeed((long) tick * 312871L);

      int left = graphics.guiWidth() / 2 - 91;
      int top = graphics.guiHeight() - gui.leftHeight;
      gui.leftHeight += rows * rowHeight;
      if (rowHeight != 10) {
         gui.leftHeight += 10 - rowHeight;
      }

      int regenerationHeart = player.hasEffect(MobEffects.REGENERATION)
         ? tick % Mth.ceil(player.getMaxHealth() + 5.0F) : -1;
      int hardcoreOffset = player.level().getLevelData().isHardcore() ? 9 : 0;
      float absorptionRemaining = absorption;
      int heartCount = Mth.ceil((float) totalHealth / 2.0F);

      for (int heart = heartCount - 1; heart >= 0; heart--) {
         int row = Mth.ceil((float) (heart + 1) / 10.0F) - 1;
         int x = left + heart % 10 * 8;
         int y = top - row * rowHeight;

         if (health <= 4) {
            y += RANDOM.nextInt(2);
         }
         if (heart == regenerationHeart) {
            y -= 2;
         }

         graphics.blit(HEARTS, x, y, 16, hardcoreOffset, 9, 9);

         if (absorptionRemaining > 0.0F) {
            if (absorptionRemaining == (float) absorption && absorption % 2 == 1) {
               graphics.blit(HEARTS, x, y, 43, hardcoreOffset, 9, 9);
               absorptionRemaining -= 1.0F;
            } else {
               graphics.blit(HEARTS, x, y, 34, hardcoreOffset, 9, 9);
               absorptionRemaining -= 2.0F;
            }
         } else if (heart * 2 + 1 < health) {
            graphics.blit(HEARTS, x, y, 34, hardcoreOffset, 9, 9);
         } else if (heart * 2 + 1 == health) {
            graphics.blit(HEARTS, x, y, 43, hardcoreOffset, 9, 9);
         }
      }
   }
}
