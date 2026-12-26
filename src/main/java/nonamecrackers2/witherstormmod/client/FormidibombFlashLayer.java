package nonamecrackers2.witherstormmod.client;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** The white flash sits under the hotbar, as in the original. */
@EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class FormidibombFlashLayer {
   private FormidibombFlashLayer() {
   }

   @SubscribeEvent
   public static void register(RegisterGuiLayersEvent event) {
      event.registerBelow(VanillaGuiLayers.HOTBAR, ResourceLocation.fromNamespaceAndPath("witherstormmod", "blinding"),
         (graphics, delta) -> {
            float fade = FormidibombClientEffects.blindness(delta.getGameTimeDeltaPartialTick(false));
            if (fade > 0.0F) {
               graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), (int) (Math.min(1.0F, fade) * 255.0F) << 24 | 0xFFFFFF);
            }
         });
   }
}
