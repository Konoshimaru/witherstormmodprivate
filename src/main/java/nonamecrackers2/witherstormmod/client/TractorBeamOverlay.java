package nonamecrackers2.witherstormmod.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import nonamecrackers2.witherstormmod.common.config.FormidibombClientConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.util.TractorBeamHelper;

/** The original's screen overlay that builds up while the player is inside a tractor beam. */
@EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT)
public final class TractorBeamOverlay {
   private static final ResourceLocation TEXTURE =
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "textures/misc/tractor_beam_outline.png");
   private static int ticks;

   private TractorBeamOverlay() {
   }

   @SubscribeEvent
   public static void tick(ClientTickEvent.Post event) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.isPaused()) return;
      if (minecraft.level == null || minecraft.player == null) {
         ticks = 0;
         return;
      }
      if (inBeam(minecraft)) {
         if (ticks < 240) ticks++;
      } else if (ticks > 0) {
         ticks--;
      }
   }

   private static boolean inBeam(Minecraft minecraft) {
      for (var entity : minecraft.level.entitiesForRendering()) {
         if (!(entity instanceof WitherStormEntity storm) || !storm.isAlive()) continue;
         for (int head = 0; head < 3; head++) {
            if (TractorBeamHelper.isInsideTractorBeam(minecraft.player.position(), storm, 4.0, head)) return true;
         }
      }
      return false;
   }

   @SubscribeEvent
   public static void render(RenderGuiEvent.Post event) {
      if (ticks <= 0 || !FormidibombClientConfig.RENDER_TRACTOR_BEAMS.get()
            || !FormidibombClientConfig.RENDER_TRACTOR_BEAM_OVERLAY.get()) return;
      var graphics = event.getGuiGraphics();
      int width = graphics.guiWidth(), height = graphics.guiHeight();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.enableBlend();
      graphics.setColor(1.0F, 1.0F, 1.0F, Math.min(ticks, 120) / 240.0F);
      graphics.blit(TEXTURE, 0, 0, -90, 0.0F, 0.0F, width, height, width, height);
      graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.disableBlend();
      RenderSystem.depthMask(true);
      RenderSystem.enableDepthTest();
   }
}
