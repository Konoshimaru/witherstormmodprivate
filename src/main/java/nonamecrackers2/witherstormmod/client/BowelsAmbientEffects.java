package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.world.BowelsFight;

/**
 * Non-encounter ambient trembles in the Bowels dimension.
 * Health-triggered distress screams and boss-stage effects intentionally remain separate.
 */
@EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT)
public final class BowelsAmbientEffects {
   private static final RandomSource RANDOM = RandomSource.create();
   private static int nextTremble = 300 + RANDOM.nextInt(600);

   private BowelsAmbientEffects() {
   }

   @SubscribeEvent
   public static void tick(ClientTickEvent.Post event) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level == null || minecraft.player == null
            || !minecraft.level.dimension().equals(BowelsFight.BOWELS)) {
         nextTremble = 300 + RANDOM.nextInt(600);
         return;
      }
      if (minecraft.isPaused()) {
         return;
      }

      if (--nextTremble <= 0) {
         minecraft.player.playNotifySound(
            WitherStormModSoundEvents.BOWELS_TREMBLE.get(),
            SoundSource.AMBIENT, 1.0F, 1.0F);
         FormidibombClientEffects.shake(60.0F, 2.0F);
         nextTremble = 240 + RANDOM.nextInt(720);
      }
   }
}
