package nonamecrackers2.witherstormmod.common;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModTriggers;

/** Awards the advancement for ringing a bell within 300 blocks of a Wither Storm. */
@EventBusSubscriber(modid = "witherstormmod")
public final class BellAdvancementEvents {
   private BellAdvancementEvents() { }
   @SubscribeEvent
   public static void onUseBell(PlayerInteractEvent.RightClickBlock event) {
      if (event.getEntity() instanceof ServerPlayer player && event.getLevel().getBlockState(event.getPos()).is(Blocks.BELL)
            && !event.getLevel().getEntitiesOfClass(WitherStormEntity.class, player.getBoundingBox().inflate(300.0D)).isEmpty()) {
         WitherStormModTriggers.RING_BELL.get().trigger(player);
      }
   }
}
