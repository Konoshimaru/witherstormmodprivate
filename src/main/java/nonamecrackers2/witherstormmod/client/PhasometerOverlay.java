package nonamecrackers2.witherstormmod.client;

import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;

/**
 * Passive Phasometer scope readout. The upgraded flag is stored in the item stack's
 * 1.21.1 custom_data component, while the Storm phase/progress values are synced
 * entity data and can therefore be displayed by the client.
 */
@EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT)
public final class PhasometerOverlay {
   private static final double MAX_RANGE = 256.0D;

   private PhasometerOverlay() {
   }

   @SubscribeEvent
   public static void render(RenderGuiEvent.Post event) {
      Minecraft minecraft = Minecraft.getInstance();
      Player player = minecraft.player;
      if (player == null || minecraft.level == null || !player.isUsingItem()) {
         return;
      }

      ItemStack stack = player.getUseItem();
      if (!stack.is(WitherStormModItems.PHASOMETER.get())) {
         return;
      }

      WitherStormEntity aimedStorm = findAimedStorm(minecraft, player);
      boolean upgraded = isUpgraded(stack);
      GuiGraphics graphics = event.getGuiGraphics();
      Font font = minecraft.font;
      int screenWidth = minecraft.getWindow().getGuiScaledWidth();
      int screenHeight = minecraft.getWindow().getGuiScaledHeight();

      Component firstLine;
      Component secondLine = null;
      if (aimedStorm == null) {
         firstLine = Component.translatable("description.phasometer.searching", "...");
      } else {
         firstLine = Component.translatable("description.phasometer.phase", aimedStorm.getPhase());
         if (upgraded) {
            secondLine = Component.translatable("description.phasometer.phaseProgress",
               getPhaseProgress(aimedStorm));
         }
      }

      drawCentered(graphics, font, firstLine, screenWidth, screenHeight - (secondLine == null ? 42 : 54));
      if (secondLine != null) {
         drawCentered(graphics, font, secondLine, screenWidth, screenHeight - 42);
      }
   }

   private static boolean isUpgraded(ItemStack stack) {
      CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
      return customData != null && customData.contains("IsUpgraded")
         && customData.copyTag().getBoolean("IsUpgraded");
   }

   private static String getPhaseProgress(WitherStormEntity storm) {
      int phase = storm.getPhase();
      if (phase >= WitherStormEntity.MAX_PHASE) {
         return "100%";
      }

      int start = phase == 0 ? 0 : WitherStormEntity.getConsumptionAmountForPhase(phase - 1);
      int end = WitherStormEntity.getConsumptionAmountForPhase(phase);
      if (end <= start) {
         return "100%";
      }

      float progress = Mth.clamp(
         (storm.getConsumedEntities() - start) / (float) (end - start), 0.0F, 1.0F);
      return Math.round(progress * 100.0F) + "%";
   }

   private static WitherStormEntity findAimedStorm(Minecraft minecraft, Player player) {
      Vec3 start = player.getEyePosition();
      Vec3 end = start.add(player.getLookAngle().scale(MAX_RANGE));
      AABB searchBounds = player.getBoundingBox().inflate(MAX_RANGE);
      WitherStormEntity closest = null;
      double closestDistance = Double.MAX_VALUE;

      for (WitherStormEntity storm : minecraft.level.getEntitiesOfClass(
            WitherStormEntity.class, searchBounds, stormEntity -> stormEntity.isAlive())) {
         Optional<Vec3> hit = storm.getBoundingBox().inflate(0.25D).clip(start, end);
         if (hit.isEmpty()) {
            continue;
         }

         double distance = start.distanceToSqr(hit.get());
         if (distance < closestDistance) {
            closestDistance = distance;
            closest = storm;
         }
      }
      return closest;
   }

   private static void drawCentered(GuiGraphics graphics, Font font, Component text,
         int screenWidth, int y) {
      int x = (screenWidth - font.width(text)) / 2;
      graphics.drawString(font, text, x, y, 0xFFFFFF, true);
   }
}
