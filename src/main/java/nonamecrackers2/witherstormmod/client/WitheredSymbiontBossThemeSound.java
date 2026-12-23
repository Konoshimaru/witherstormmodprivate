package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;

/** Non-positional looping music that fades in/out while the listener is in range. */
public final class WitheredSymbiontBossThemeSound extends AbstractTickableSoundInstance {
   private static final float FADE_STEP = 1.0F / 120.0F;

   private final WitheredSymbiontEntity entity;
   private final SoundEvent theme;
   private float fade;
   private boolean fadingOut;

   public WitheredSymbiontBossThemeSound(WitheredSymbiontEntity entity, SoundEvent theme) {
      super(theme, SoundSource.MUSIC, SoundInstance.createUnseededRandom());
      this.entity = entity;
      this.theme = theme;
      this.looping = true;
      this.delay = 0;
      this.attenuation = SoundInstance.Attenuation.NONE;
      this.fade = 0.01F;
      this.volume = this.fade;
      this.x = entity.getX();
      this.y = entity.getY();
      this.z = entity.getZ();
   }

   @Override
   public void tick() {
      if (this.fadingOut) {
         this.fade = Math.max(0.0F, this.fade - FADE_STEP);
         this.volume = this.fade;
         if (this.fade <= 0.0F) {
            this.stop();
         }
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null || minecraft.level == null
            || minecraft.level != this.entity.level()
            || this.entity.isRemoved() || !this.entity.isAlive()
            || !this.entity.shouldPlayBossTheme()
            || this.entity.getBossTheme() != this.theme
            || minecraft.player.distanceToSqr(this.entity)
               >= this.entity.getBossThemeDistance() * this.entity.getBossThemeDistance()
            || minecraft.options.getSoundSourceVolume(SoundSource.MUSIC) <= 0.0F) {
         this.fadeOut();
         return;
      }

      this.x = this.entity.getX();
      this.y = this.entity.getY();
      this.z = this.entity.getZ();
      this.fade = Math.min(1.0F, this.fade + FADE_STEP);
      this.volume = this.fade;
   }

   public void fadeOut() {
      this.fadingOut = true;
   }

   public boolean matches(WitheredSymbiontEntity candidate, SoundEvent candidateTheme) {
      return !this.fadingOut && !this.isStopped()
         && this.entity == candidate && this.theme == candidateTheme;
   }
}
