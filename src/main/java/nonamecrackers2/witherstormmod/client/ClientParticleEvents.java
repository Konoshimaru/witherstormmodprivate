package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import nonamecrackers2.witherstormmod.api.common.entity.WitherStormBase;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;
import nonamecrackers2.witherstormmod.common.particle.TractorBeamParticleOptions;
import nonamecrackers2.witherstormmod.common.util.TractorBeamHelper;

/** Client-only ambient particles; no gameplay or server-side Storm behaviour is changed. */
@EventBusSubscriber(modid = "witherstormmod", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class ClientParticleEvents {
   private ClientParticleEvents() {
   }

   @SubscribeEvent
   public static void onClientTick(ClientTickEvent.Post event) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.isPaused() || minecraft.level == null) {
         return;
      }

      ClientLevel level = minecraft.level;
      var random = level.getRandom();
      for (Entity entity : level.entitiesForRendering()) {
         if (entity instanceof ItemEntity item
               && item.getItem().is(WitherStormModItems.COMMAND_BLOCK_BOOK.get())) {
            for (int i = 0; i < 2; i++) {
               double x = item.getX() + random.nextGaussian() * 0.4D;
               double y = item.getEyeY() + random.nextGaussian() * 0.4D;
               double z = item.getZ() + random.nextGaussian() * 0.4D;
               Vec3 delta = item.getEyePosition(1.0F).subtract(x, y, z)
                  .normalize().scale(0.05D);
               level.addParticle(WitherStormModParticleTypes.COMMAND_BLOCK.get(),
                  x, y, z, delta.x, delta.y, delta.z);
            }
         }

         if (entity instanceof WitherStormBase storm) {
            for (int head = 0; head < 3; head++) {
               if (!storm.tractorBeamActive(head)) {
                  continue;
               }

               Vec3 origin = storm.getHeadPos(head);
               Vec3 direction = TractorBeamHelper.getViewVector(
                  storm.getHeadXRot(head), storm.getHeadYRot(head)
               );
               double distance = 1.5D + random.nextDouble() * 24.0D;
               Vec3 position = origin.add(direction.scale(distance))
                  .add(random.nextGaussian() * 0.08D,
                       random.nextGaussian() * 0.08D,
                       random.nextGaussian() * 0.08D);
               level.addParticle(new TractorBeamParticleOptions(entity.getId(), head),
                  position.x, position.y, position.z,
                  random.nextGaussian() * 0.004D,
                  random.nextGaussian() * 0.004D,
                  random.nextGaussian() * 0.004D);
            }
         }
      }
   }
}
