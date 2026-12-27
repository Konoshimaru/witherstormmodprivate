package nonamecrackers2.witherstormmod.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;
import nonamecrackers2.witherstormmod.common.item.PhasometerItem;

/** Scope view and readings for the Phasometer. */
@EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT)
public final class PhasometerOverlay {
   private static final ResourceLocation SCOPE =
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/misc/phasometer_scope.png");

   private PhasometerOverlay() {
   }

   private static boolean scoping(Player player) {
      return player != null && player.isUsingItem() && player.getUseItem().is(WitherStormModItems.PHASOMETER.get());
   }

   @SubscribeEvent
   public static void zoom(ComputeFovModifierEvent event) {
      if (scoping(event.getPlayer()) && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
         event.setNewFovModifier(0.1F);
      }
   }

   @SubscribeEvent
   public static void render(RenderGuiEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (!scoping(mc.player) || !mc.options.getCameraType().isFirstPerson()) return;
      GuiGraphics graphics = event.getGuiGraphics();
      int width = graphics.guiWidth();
      int height = graphics.guiHeight();
      int size = Math.min(width, height);
      int left = (width - size) / 2;
      int top = (height - size) / 2;
      com.mojang.blaze3d.systems.RenderSystem.enableBlend();
      graphics.blit(SCOPE, left, top, 0, 0.0F, 0.0F, size, size, size, size);
      com.mojang.blaze3d.systems.RenderSystem.disableBlend();
      graphics.fill(0, top + size, width, height, 0xFF000000);
      graphics.fill(0, 0, width, top, 0xFF000000);
      graphics.fill(0, top, left, top + size, 0xFF000000);
      graphics.fill(left + size, top, width, top + size, 0xFF000000);

      List<Component> lines = lines(PhasometerItem.data(mc.player.getUseItem()), mc.player.tickCount);
      for (int i = 0; i < lines.size(); i++) {
         graphics.drawCenteredString(mc.font, lines.get(i), width / 2, 30 + i * (mc.font.lineHeight + 2), -1);
      }
   }

   private static List<Component> lines(CompoundTag tag, int ticks) {
      List<Component> lines = new ArrayList<>();
      if (!tag.contains("LookingAtPhase")) {
         lines.add(tag.contains("IsObstructed") ? line(ChatFormatting.RED, "obstructed")
            : line(ChatFormatting.GRAY, "searching", ".".repeat(ticks / 10 % 4)));
         return lines;
      }
      lines.add(line(ChatFormatting.GREEN, "phase", tag.getInt("LookingAtPhase")));
      if (tag.getBoolean("IsFormidibombable")) lines.add(line(ChatFormatting.GOLD, "formidibombable"));
      if (tag.getBoolean("BowelsAccessible")) lines.add(line(ChatFormatting.GOLD, "bowelsAccessible"));
      if (tag.getBoolean("IsDistracted")) lines.add(line(ChatFormatting.GOLD, "distracted"));
      if (tag.getBoolean("IsChasing")) lines.add(line(ChatFormatting.GOLD, "chasing"));
      if (tag.contains("UltimateTarget")) {
         lines.add(line(ChatFormatting.LIGHT_PURPLE, "ultimateTarget", tag.getString("UltimateTarget")));
      }
      if (tag.contains("UltimateTargetDirection")) {
         lines.add(line(ChatFormatting.LIGHT_PURPLE, "ultimateTargetDirection", tag.getString("UltimateTargetDirection")));
      }
      if (tag.contains("PhaseProgress")) {
         lines.add(line(ChatFormatting.LIGHT_PURPLE, "phaseProgress", tag.getInt("PhaseProgress") + "%"));
      }
      return lines;
   }

   private static Component line(ChatFormatting color, String key, Object... args) {
      return Component.translatable("description.phasometer." + key, args).withStyle(color);
   }
}
