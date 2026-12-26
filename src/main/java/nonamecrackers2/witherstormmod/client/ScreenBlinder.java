package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** The original PlayerScreenBlinder. */
public final class ScreenBlinder {
   private static int duration, fadeIn, fadeOut;
   private static float fade, fadeOld;

   private ScreenBlinder() {
   }

   public static void blind(int ticks, int in, int out) {
      duration = ticks;
      fadeIn = in;
      fadeOut = out;
   }

   @EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT)
   public static final class Ticker {
      @SubscribeEvent
      public static void tick(ClientTickEvent.Post event) {
         if (Minecraft.getInstance().level == null) {
            fade = fadeOld = 0.0F;
            duration = fadeIn = fadeOut = 0;
            return;
         }
         if (Minecraft.getInstance().isPaused()) return;
         fadeOld = fade;
         if (fadeIn > 0) fade += (1.0F - fade) / fadeIn--;
         else if (duration > 0) duration--;
         else if (fadeOut > 0) fade += (0.0F - fade) / fadeOut--;
      }
   }

   @EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
   public static final class Layer {
      @SubscribeEvent
      public static void register(RegisterGuiLayersEvent event) {
         event.registerBelow(VanillaGuiLayers.HOTBAR, ResourceLocation.fromNamespaceAndPath("witherstormmod", "screen_blinder"),
            (graphics, delta) -> {
               float alpha = Mth.lerp(delta.getGameTimeDeltaPartialTick(false), fadeOld, fade);
               if (alpha > 0.0F) {
                  graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), (int) (Math.min(1.0F, alpha) * 255.0F) << 24 | 0xFFFFFF);
               }
            });
      }
   }
}
