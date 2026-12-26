package nonamecrackers2.witherstormmod.common.entity;

import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

/** The spike the Eye of the Storm raises from the ground. */
public class TentacleSpike extends Entity {
   private UUID owner;
   private int warmup;
   private int life = 22;
   private boolean sent;
   private boolean attacking;

   public TentacleSpike(EntityType<? extends TentacleSpike> type, Level level) {
      super(type, level);
   }

   public void setUp(LivingEntity by, float angle, int delay) {
      owner = by.getUUID();
      warmup = delay;
      setYRot(angle * (180.0F / (float) Math.PI));
   }

   @Override
   public void tick() {
      super.tick();
      if (level().isClientSide) {
         if (attacking && --life == 20) {
            for (int i = 0; i < 12; i++) {
               level().addParticle(ParticleTypes.CRIT, getX() + (random.nextDouble() - 0.5) * getBbWidth(),
                  getY() + 0.05 + random.nextDouble() * 2.0, getZ() + (random.nextDouble() - 0.5) * getBbWidth(),
                  (random.nextDouble() * 2.0 - 1.0) * 0.3, 0.3 + random.nextDouble() * 0.3, (random.nextDouble() * 2.0 - 1.0) * 0.3);
            }
         }
      } else if (--warmup < 0) {
         if (warmup == -2) {
            for (LivingEntity hit : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.6, 0.0, 0.6))) {
               damage(hit);
            }
         }
         if (!sent) {
            level().broadcastEntityEvent(this, (byte) 4);
            sent = true;
         }
         if (--life < 0) discard();
      }
   }

   private void damage(LivingEntity hit) {
      Entity by = owner != null && level() instanceof ServerLevel server ? server.getEntity(owner) : null;
      if (!hit.isAlive() || hit.isInvulnerable() || hit == by) return;
      if (by instanceof LivingEntity living) {
         if (!living.isAlliedTo(hit)) hit.hurt(damageSources().indirectMagic(this, living), 6.0F);
      } else {
         hit.hurt(damageSources().magic(), 6.0F);
      }
   }

   @Override
   public void handleEntityEvent(byte event) {
      super.handleEntityEvent(event);
      if (event == 4) {
         attacking = true;
         level().playLocalSound(getX(), getY(), getZ(), WitherStormModSoundEvents.TENTACLE_SPIKE_STAB.get(), SoundSource.PLAYERS,
            1.0F, random.nextFloat() * 0.2F + 0.85F, false);
      }
   }

   public float getAnimationProgress(float pt) {
      if (!attacking) return 0.0F;
      int left = life - 2;
      return left <= 0 ? 1.0F : 1.0F - (left - pt) / 20.0F;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag tag) {
      warmup = tag.getInt("WarmupDelay");
      owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag tag) {
      tag.putInt("WarmupDelay", warmup);
      if (owner != null) tag.putUUID("Owner", owner);
   }
}
