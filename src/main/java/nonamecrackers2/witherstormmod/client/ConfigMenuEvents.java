package nonamecrackers2.witherstormmod.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.config.ModConfig;
import nonamecrackers2.crackerslib.client.event.impl.ConfigMenuButtonEvent;
import nonamecrackers2.crackerslib.client.event.impl.RegisterConfigScreensEvent;
import nonamecrackers2.crackerslib.client.gui.ConfigHomeScreen;
import nonamecrackers2.crackerslib.client.gui.title.ImageTitle;
import nonamecrackers2.witherstormmod.common.config.FormidibombClientConfig;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;

/** The original configuration menu, built with CrackersLib. */
@EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ConfigMenuEvents {
   private ConfigMenuEvents() {
   }

   @SubscribeEvent
   public static void registerConfigScreen(RegisterConfigScreensEvent event) {
      event.builder(ConfigHomeScreen.builder(ImageTitle.ofMod("witherstormmod", 256, 128, 1.0F))
            .crackersDefault("https://github.com/nonamecrackers2/crackers-wither-storm-mod/issues")
            .addLinkButton(
               net.minecraft.network.chat.Component.translatable("gui.witherstormmod.screen.wsmoptions.nazaKofi")
                  .withStyle(net.minecraft.ChatFormatting.GREEN),
               "https://ko-fi.com/nazaru",
               net.minecraft.client.gui.components.Tooltip.create(
                  net.minecraft.network.chat.Component.translatable("gui.witherstormmod.screen.wsmoptions.nazaKofi.info")))
            .build())
         .addSpec(ModConfig.Type.CLIENT, FormidibombClientConfig.SPEC)
         .addSpec(ModConfig.Type.SERVER, WitherStormModConfig.SPEC)
         .register();
   }

   @SubscribeEvent
   public static void registerConfigMenuButton(ConfigMenuButtonEvent event) {
      event.defaultButtonWithSingleCharacter('W', 7143633);
   }
}
