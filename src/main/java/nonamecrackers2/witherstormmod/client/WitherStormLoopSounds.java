package nonamecrackers2.witherstormmod.client;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.util.TractorBeamHelper;

/** The original's tractor beam hum and Command Block pulse loops. */
@EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT)
public final class WitherStormLoopSounds {
   private static final double BEAM_RANGE = 30.0;
   private static final Map<Integer, AbstractTickableSoundInstance> LOOPS = new HashMap<>();

   private WitherStormLoopSounds() {
   }

   @SubscribeEvent
   public static void tick(ClientTickEvent.Post event) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.isPaused()) return;
      if (minecraft.level == null || minecraft.player == null) {
         LOOPS.clear();
         return;
      }
      LOOPS.values().removeIf(loop -> loop.isStopped());
      for (Entity entity : minecraft.level.entitiesForRendering()) {
         if (LOOPS.containsKey(entity.getId())) continue;
         AbstractTickableSoundInstance loop = null;
         if (entity instanceof CommandBlockEntity block && block.isAlive()) {
            loop = new BlockLoop(block);
         } else if (entity instanceof WitherStormEntity storm && storm.isAlive() && !storm.isDeadOrPlayingDead()
               && closestBeamPoint(storm) != null) {
            loop = new BeamLoop(storm);
         }
         if (loop != null) {
            LOOPS.put(entity.getId(), loop);
            minecraft.getSoundManager().play(loop);
         }
      }
   }

   /** The nearest point to the player on any active beam, if one is close enough to hear. */
   private static Vec3 closestBeamPoint(WitherStormEntity storm) {
      Vec3 player = Minecraft.getInstance().player.position();
      Vec3 best = null;
      for (int head = 0; head < 3; head++) {
         if (!storm.tractorBeamActive(head)) continue;
         Vec3 point = TractorBeamHelper.calculateClosestPoint(player, storm, head, 0.0);
         if (point.distanceTo(player) <= BEAM_RANGE && (best == null || point.distanceTo(player) < best.distanceTo(player))) {
            best = point;
         }
      }
      return best;
   }

   private static final class BeamLoop extends AbstractTickableSoundInstance {
      private final WitherStormEntity storm;

      private BeamLoop(WitherStormEntity storm) {
         super(WitherStormModSoundEvents.WITHER_STORM_TRACTOR_BEAM.get(), SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
         this.storm = storm;
         this.looping = true;
         this.delay = 0;
         this.volume = 0.01F;
         Vec3 start = closestBeamPoint(storm);
         if (start != null) {
            x = start.x;
            y = start.y;
            z = start.z;
         }
      }

      @Override
      public void tick() {
         Vec3 point = Minecraft.getInstance().player == null ? null : closestBeamPoint(storm);
         if (point == null || !storm.isAlive() || storm.isDeadOrPlayingDead() || storm.isRemoved()) {
            stop();
            return;
         }
         x = Mth.lerp(0.1, x, point.x);
         y = Mth.lerp(0.1, y, point.y);
         z = Mth.lerp(0.1, z, point.z);
         double distance = Minecraft.getInstance().player.position().distanceTo(new Vec3(x, y, z));
         // Stays just above silent so the engine does not drop it at the edge of the range.
         volume = (float) Math.max(0.01, 0.3 - distance / 60.0);
      }
   }

   private static final class BlockLoop extends AbstractTickableSoundInstance {
      private final CommandBlockEntity block;

      private BlockLoop(CommandBlockEntity block) {
         super(WitherStormModSoundEvents.COMMAND_BLOCK_PULSE_LOOP.get(), SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
         this.block = block;
         this.looping = true;
         this.delay = 0;
         this.volume = 0.01F;
         x = block.getX();
         y = block.getY();
         z = block.getZ();
      }

      @Override
      public boolean canStartSilent() {
         return true;
      }

      @Override
      public void tick() {
         if (!block.isAlive() || block.isRemoved()) {
            stop();
            return;
         }
         volume = block.getState() == CommandBlockEntity.State.PLAYING_DEAD
            ? Math.max(0.0F, volume - 0.1F) : Math.min(0.5F, volume + 0.1F);
         pitch = (block.getMaxHealth() - block.getHealth()) / block.getMaxHealth() * 0.4F + 1.0F;
         x = block.getX();
         y = block.getY();
         z = block.getZ();
      }
   }
}
