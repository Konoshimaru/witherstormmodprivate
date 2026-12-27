package nonamecrackers2.witherstormmod.common;

import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.item.CommandToolTier;
import nonamecrackers2.witherstormmod.common.item.FormidiBladeItem;
import nonamecrackers2.witherstormmod.common.network.ShakeScreenPayload;

@EventBusSubscriber(modid = "witherstormmod")
public final class CommandToolEvents {
   private CommandToolEvents() {
   }

   /** Dropped Command Block tools survive everything but the void and /kill. */
   @SubscribeEvent
   public static void onItemDropped(EntityJoinLevelEvent event) {
      if (event.getEntity() instanceof ItemEntity item && item.getItem().getItem() instanceof net.minecraft.world.item.TieredItem tool
            && tool.getTier() instanceof CommandToolTier tier && tier != CommandToolTier.FORMIDI_BLADE
            && tier != CommandToolTier.EYE_OF_THE_STORM) {
         item.setInvulnerable(true);
      }
   }

   @SubscribeEvent
   public static void onAttack(AttackEntityEvent event) {
      var player = event.getEntity();
      ItemStack stack = player.getMainHandItem();
      if (player.level().isClientSide || !(stack.getItem() instanceof FormidiBladeItem)
            || player.getCooldowns().isOnCooldown(stack.getItem())) {
         return;
      }
      float power = Math.min(1.0F, FormidiBladeItem.storedPower(stack));
      if (power <= 0.0F) return;
      FormidiBladeItem.write(stack, 2.0F, false);
      player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
         WitherStormModSoundEvents.FORMIDI_BLADE_DECHARGE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
      player.getCooldowns().addCooldown(stack.getItem(), 100);
      var hit = event.getTarget();
      player.level().explode(player, hit.getX(), hit.getY(), hit.getZ(), 4.0F * power, Level.ExplosionInteraction.NONE);
      for (ServerPlayer near : player.level().getEntitiesOfClass(ServerPlayer.class, player.getBoundingBox().inflate(32.0))) {
         PacketDistributor.sendToPlayer(near, new ShakeScreenPayload(40.0F, 2.5F));
      }
   }
}
