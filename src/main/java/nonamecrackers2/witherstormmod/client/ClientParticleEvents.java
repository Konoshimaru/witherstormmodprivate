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
import nonamecrackers2.witherstormmod.common.config.FormidibombClientConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormHeadEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import nonamecrackers2.witherstormmod.common.particle.TractorBeamParticleOptions;
import nonamecrackers2.witherstormmod.common.util.TractorBeamHelper;

/** Client-only ambient particles; no gameplay or server-side Storm behaviour is changed. */
@EventBusSubscriber(modid = "witherstormmod", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class ClientParticleEvents {
   private ClientParticleEvents() {
   }

   /** Ambient particles of the original: smoke, powered sparks, command block debris and spawn effect. */
   private static void phaseParticles(ClientLevel level, WitherStormEntity storm) {
      var random = storm.getRandom();
      int phase = storm.getPhase();
      if (phase < 4) {
         for (int head = 0; head < 3; head++) {
            Vec3 pos = head == 0 ? new Vec3(storm.getX(), storm.getEyeY(), storm.getZ()) : storm.getHeadPos(head);
            level.addParticle(ParticleTypes.SMOKE, pos.x + random.nextGaussian() * 0.3,
               pos.y + random.nextGaussian() * 0.3, pos.z + random.nextGaussian() * 0.3, 0.0, 0.0, 0.0);
            if (storm.isPowered() && level.random.nextInt(4) == 0) {
               level.addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0.7F, 0.7F, 0.5F),
                  pos.x + random.nextGaussian() * 0.3, pos.y + random.nextGaussian() * 0.3,
                  pos.z + random.nextGaussian() * 0.3, 0.0, 0.0, 0.0);
            }
         }
      }
      if (phase < 3) {
         float angle = (storm.yBodyRot + 90.0F) * Mth.DEG_TO_RAD;
         Vec3 core = new Vec3(storm.getX() + Mth.cos(angle) * 0.3, storm.getY() + 1.4, storm.getZ() + Mth.sin(angle) * 0.3);
         for (int i = 0; i < 5; i++) {
            Vec3 start = core.add(random.nextGaussian(), random.nextGaussian(), random.nextGaussian());
            Vec3 delta = core.subtract(start).normalize().scale(0.1);
            level.addParticle(WitherStormModParticleTypes.COMMAND_BLOCK.get(),
               start.x, start.y, start.z, delta.x, delta.y, delta.z);
         }
      }
      if (phase < 4 && storm.getInvulnerableTicks() > 0) {
         for (int i = 0; i < 3; i++) {
            level.addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0.7F, 0.7F, 0.9F),
               storm.getX() + random.nextGaussian(), storm.getY() + random.nextFloat() * 3.3F,
               storm.getZ() + random.nextGaussian(), 0.0, 0.0, 0.0);
         }
      }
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

         if (entity instanceof WitherStormEntity storm && storm.isAlive()) {
            phaseParticles(level, storm);
         }

         if (!FormidibombClientConfig.TRACTOR_BEAM_PARTICLES.get()) {
            continue;
         }

         // The original severed head samples five randomized points along its one active beam.
         // Do not feed it through the generic three-head path below: it has exactly one head.
         if (entity instanceof WitherStormHeadEntity headEntity) {
            if (!headEntity.tractorBeamActive(0)) {
               continue;
            }

            var headRandom = headEntity.getRandom();
            Vec3 headPosition = headEntity.getHeadPos(0);
            for (int amount = 0; amount < 5; amount++) {
               Vec3 direction = TractorBeamHelper.getViewVector(
                  headEntity.getHeadXRot(0), headEntity.getHeadYRot(0)
               ).scale(headRandom.nextFloat() * 200.0F);
               Vec3 position = headPosition.add(direction).add(0.0D, 1.5D, 0.0D);
               double distanceFromHead = position.distanceTo(headPosition);
               double distanceAllowed = distanceFromHead * 2.0D * 0.02D;
               position = position.add(
                  headRandom.nextGaussian() * distanceAllowed,
                  headRandom.nextGaussian() * distanceAllowed,
                  headRandom.nextGaussian() * distanceAllowed
               );

               if (!TractorBeamHelper.isInsideTractorBeam(position, headEntity, 4.0D, 0)) {
                  continue;
               }

               Vec3 velocity = position.subtract(headPosition).normalize().scale(-0.8D);
               level.addAlwaysVisibleParticle(new TractorBeamParticleOptions(entity.getId(), 0), true,
                  position.x, position.y, position.z, velocity.x, velocity.y, velocity.z);
            }
            continue;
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
