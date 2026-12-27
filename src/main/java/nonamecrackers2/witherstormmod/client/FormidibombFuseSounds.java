package nonamecrackers2.witherstormmod.client;

import java.util.HashSet;
import java.util.Set;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import nonamecrackers2.witherstormmod.common.blockentity.FormidibombBlockEntity;
import nonamecrackers2.witherstormmod.common.entity.FormidibombEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.util.IFormidibomb;

/** Fuse pulse sounds. */
@EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT)
public final class FormidibombFuseSounds {
   private static final Set<IFormidibomb> PLAYING = new HashSet<>();

   private FormidibombFuseSounds() {
   }

   public static void play(FormidibombBlockEntity bomb) {
      if (PLAYING.add(bomb)) {
         Minecraft.getInstance().getSoundManager().play(new Loop(bomb, () -> !bomb.isRemoved(), Vec3.atCenterOf(bomb.getBlockPos())));
      }
   }

   @SubscribeEvent
   public static void tick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null) {
         PLAYING.clear();
         return;
      }
      if (mc.isPaused()) return;
      PLAYING.removeIf(bomb -> bomb instanceof FormidibombEntity entity ? !entity.isAlive()
         : bomb instanceof FormidibombBlockEntity block && block.isRemoved());
      for (Entity entity : mc.level.entitiesForRendering()) {
         if (!(entity instanceof FormidibombEntity bomb)) continue;
         if (PLAYING.add(bomb)) mc.getSoundManager().play(new Loop(bomb, bomb::isAlive, null));
      }
   }

   private static final class Loop extends AbstractTickableSoundInstance {
      private final IFormidibomb bomb;
      private final BooleanSupplier alive;
      private final Vec3 fixed;

      private Loop(IFormidibomb bomb, BooleanSupplier alive, Vec3 fixed) {
         super(WitherStormModSoundEvents.FORMIDIBOMB_PULSE_LOOP.get(), SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
         this.bomb = bomb;
         this.alive = alive;
         this.fixed = fixed;
         this.looping = true;
         move();
      }

      private void move() {
         Vec3 at = fixed != null ? fixed : ((FormidibombEntity) bomb).position();
         this.x = at.x;
         this.y = at.y;
         this.z = at.z;
      }

      @Override
      public void tick() {
         if (!alive.getAsBoolean()) {
            stop();
            return;
         }
         float done = bomb.getStartFuse() > 0 ? (bomb.getStartFuse() - bomb.getFuseLife()) / (float) bomb.getStartFuse() : 0.0F;
         this.volume = 1.0F + done * 2.0F;
         this.pitch = 1.0F + done * 0.1F + Math.max(0.0F, (120.0F - bomb.getFuseLife()) / 120.0F);
         move();
      }
   }
}
