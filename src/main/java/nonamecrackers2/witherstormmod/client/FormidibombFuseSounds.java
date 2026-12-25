package nonamecrackers2.witherstormmod.client;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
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
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import nonamecrackers2.witherstormmod.common.blockentity.FormidibombBlockEntity;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.FormidibombEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.util.IFormidibomb;

/** Fuse pulse sounds, and the screen shake and flash when a live bomb goes off. */
@EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT)
public final class FormidibombFuseSounds {
   private static final Set<IFormidibomb> PLAYING = new HashSet<>();
   private static final Map<FormidibombEntity, Vec3> LIVE = new HashMap<>();
   private static int shake;
   private static int flashAge = -1;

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
         LIVE.clear();
         shake = 0;
         flashAge = -1;
         return;
      }
      if (mc.isPaused()) return;
      if (shake > 0) shake--;
      if (flashAge >= 0 && ++flashAge > 75) flashAge = -1;
      PLAYING.removeIf(bomb -> bomb instanceof FormidibombEntity entity ? !entity.isAlive()
         : bomb instanceof FormidibombBlockEntity block && block.isRemoved());
      for (Entity entity : mc.level.entitiesForRendering()) {
         if (!(entity instanceof FormidibombEntity bomb)) continue;
         LIVE.put(bomb, bomb.position());
         if (PLAYING.add(bomb)) mc.getSoundManager().play(new Loop(bomb, bomb::isAlive, null));
      }
      LIVE.entrySet().removeIf(entry -> {
         FormidibombEntity bomb = entry.getKey();
         if (bomb.isAlive() && bomb.level() == mc.level) return false;
         if (bomb.getFuse() <= 2 && mc.player != null && mc.player.position().distanceTo(entry.getValue()) <= 100.0) {
            // Original shake: 480 ticks, strength 24.
            if (WitherStormModConfig.CAMERA_SHAKE.get()) shake = 480;
            if (WitherStormModConfig.BLINDING.get()) flashAge = 0;
         }
         return true;
      });
   }

   @SubscribeEvent
   public static void camera(ViewportEvent.ComputeCameraAngles event) {
      Minecraft mc = Minecraft.getInstance();
      if (shake <= 0 || mc.player == null || !mc.player.onGround()) return;
      // Scaled to degrees; fades out over the duration.
      float power = 24.0F * 0.1F * shake / 480.0F;
      event.setPitch(event.getPitch() + power * (mc.player.getRandom().nextFloat() * 2.0F - 1.0F));
      event.setYaw(event.getYaw() + power * (mc.player.getRandom().nextFloat() * 2.0F - 1.0F));
   }

   @SubscribeEvent
   public static void flash(RenderGuiEvent.Post event) {
      if (flashAge < 0) return;
      float alpha = flashAge < 5 ? flashAge / 5.0F : flashAge < 15 ? 1.0F : 1.0F - (flashAge - 15) / 60.0F;
      int color = (int) (Mth.clamp(alpha, 0.0F, 1.0F) * 255.0F) << 24 | 0xFFFFFF;
      event.getGuiGraphics().fill(0, 0, event.getGuiGraphics().guiWidth(), event.getGuiGraphics().guiHeight(), color);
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
