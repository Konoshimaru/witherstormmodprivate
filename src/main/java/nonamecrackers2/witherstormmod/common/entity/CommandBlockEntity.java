package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;
import nonamecrackers2.witherstormmod.common.network.ShakeScreenPayload;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

/**
 * The Command Block on the podium of a Storm playing dead. Only that part of the original entity is ported:
 * striking it wakes the Storm. The boss fight inside the bowels is not.
 */
public class CommandBlockEntity extends Entity {
   /** Original CommandBlockEntity.State, in order: each one advances to the next. */
   public enum State { IDLE, PLAYING_DEAD, LURING, REACTIVATING, BOSSFIGHT }

   private UUID owner;
   private UUID lured;
   private State state = State.PLAYING_DEAD;
   private int stateTicks;
   private int stagesLeft = 4;
   private int shielded;

   public CommandBlockEntity(EntityType<? extends CommandBlockEntity> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   public void setOwner(UUID owner) {
      this.owner = owner;
   }

   public UUID getOwner() {
      return owner;
   }

   public void setBossFight() {
      setState(State.BOSSFIGHT);
   }

   @Override
   public boolean isPickable() {
      return true;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (level().isClientSide) return true;
      if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         discard();
         return true;
      }
      LivingEntity attacker = source.getDirectEntity() instanceof LivingEntity living && living.getMainHandItem().is(
         ItemTags.create(ResourceLocation.fromNamespaceAndPath("witherstormmod", "command_block_tools"))) ? living : null;
      if (attacker != null) {
         playSound(WitherStormModSoundEvents.COMMAND_BLOCK_HIT.get(), 4.0F, 1.0F);
         if (state == State.BOSSFIGHT) {
            if (shielded == 0) strike();
            return false;
         }
         attacker.knockback(1.0, getX() - attacker.getX(), getZ() - attacker.getZ());
         attacker.hurtMarked = true;
      }
      if (state == State.PLAYING_DEAD && (attacker != null || source.is(DamageTypeTags.IS_EXPLOSION))) {
         setState(State.REACTIVATING);
      }
      return false;
   }

   private void setState(State next) {
      state = next;
      stateTicks = 0;
      if (!(level() instanceof ServerLevel server)) return;
      if (next == State.LURING) {
         playSound(WitherStormModSoundEvents.COMMAND_BLOCK_ACTIVATES.get(), 5.0F, 1.0F);
         playSound(WitherStormModSoundEvents.TREMBLE.get(), 10.0F, 1.0F);
         shake(40.0F);
         for (int i = 0; i < 10; i++) {
            particle(server, getX(), getY() + 0.5, getZ(), new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).scale(0.5));
         }
      } else if (next == State.REACTIVATING) {
         playSound(WitherStormModSoundEvents.TREMBLE.get(), 10.0F, 1.0F);
         shake(120.0F);
      }
   }

   private void shake(float duration) {
      PacketDistributor.sendToPlayersTrackingEntity(this, new ShakeScreenPayload(duration, 5.0F));
   }

   /** A count of zero makes the velocity exact. */
   private void particle(ServerLevel server, double x, double y, double z, Vec3 velocity) {
      server.sendParticles(WitherStormModParticleTypes.COMMAND_BLOCK.get(), x, y, z, 0, velocity.x, velocity.y, velocity.z, 1.0);
   }

   @Override
   public void tick() {
      super.tick();
      if (!(level() instanceof ServerLevel server)) return;
      stateTicks++;
      if (state != State.PLAYING_DEAD) {
         Vec3 eye = position().add(0.0, getBbHeight() * 0.5, 0.0);
         for (int i = 0; i < 5; i++) {
            Vec3 from = eye.add(random.nextGaussian(), random.nextGaussian(), random.nextGaussian());
            particle(server, from.x, from.y, from.z, eye.subtract(from).normalize().scale(0.1));
         }
      }
      if (state == State.BOSSFIGHT) {
         if (shielded > 0) shielded--;
         return;
      }
      WitherStormEntity storm = owner != null && server.getEntity(owner) instanceof WitherStormEntity found ? found : null;
      if (storm == null && tickCount > 1200) {
         discard();
         return;
      }
      if (state == State.PLAYING_DEAD) {
         for (ServerPlayer near : server.players()) {
            if (isSearchable(near, 6.0)) {
               lured = near.getUUID();
               setState(State.LURING);
               return;
            }
         }
         if (WitherStormModConfig.REVIVAL_TIMER.get() && stateTicks > WitherStormModConfig.REVIVAL_TIME_MINUTES.get() * 1200) {
            setState(State.REACTIVATING);
         }
      } else if (state == State.LURING) {
         if (storm != null) storm.showBossBarWhileReviving();
         lure(server);
      } else if (state == State.REACTIVATING && storm != null) {
         storm.showBossBarWhileReviving();
         if (stateTicks > 60) storm.reviveFromPlayingDead();
      }
   }

   private boolean isSearchable(Player player, double range) {
      return player.isAlive() && !player.isSpectator() && !player.isCreative() && player.distanceTo(this) <= range;
   }

   private void lure(ServerLevel server) {
      Player player = lured == null ? null : server.getPlayerByUUID(lured);
      if (player == null || !isSearchable(player, 12.0) || stateTicks >= 240) {
         setState(State.REACTIVATING);
         return;
      }
      Vec3 pull = position().subtract(player.position()).normalize().scale(0.025);
      player.setDeltaMovement(pull.x, player.getDeltaMovement().y, pull.z);
      player.hurtMarked = true;
      for (int i = 0; i < 4; i++) {
         Vec3 from = new Vec3(player.getX() + random.nextGaussian() * player.getBbWidth() * 0.4,
            player.getY() + player.getBbHeight() * 0.5 + random.nextGaussian() * player.getBbHeight() * 0.4,
            player.getZ() + random.nextGaussian() * player.getBbWidth() * 0.4);
         particle(server, from.x, from.y, from.z, position().subtract(from).normalize().scale(0.1));
      }
      if (player.distanceTo(this) < 3.0F) setState(State.REACTIVATING);
   }

   /** One of four hits. Each leaves the block shielded for a while and calls in defenders. */
   private void strike() {
      ServerLevel server = (ServerLevel) level();
      shielded = 200;
      stagesLeft--;
      playSound(WitherStormModSoundEvents.COMMAND_BLOCK_DAMAGE.get(), 16.0F, 1.0F);
      playSound(WitherStormModSoundEvents.COMMAND_BLOCK_CRACKS.get(), 16.0F, 1.0F);
      if (stagesLeft > 0) {
         for (int i = 0; i < 2 + (3 - stagesLeft); i++) {
            var mob = nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.SICKENED_ZOMBIE.get().create(server);
            if (mob == null) continue;
            mob.moveTo(getX() + random.nextInt(9) - 4, getY(), getZ() + random.nextInt(9) - 4, 0.0F, 0.0F);
            server.addFreshEntity(mob);
         }
         return;
      }
      playSound(WitherStormModSoundEvents.COMMAND_BLOCK_DEATH.get(), 16.0F, 1.0F);
      killOwner(server);
      for (net.minecraft.server.level.ServerPlayer player : java.util.List.copyOf(server.players())) {
         if (player.distanceToSqr(this) <= 10000.0) {
            player.getInventory().placeItemBackInInventory(new net.minecraft.world.item.ItemStack(
               nonamecrackers2.witherstormmod.common.init.WitherStormModItems.WITHERED_NETHER_STAR.get()));
            nonamecrackers2.witherstormmod.common.world.BowelsFight.leave(player);
         }
      }
      discard();
   }

   private void killOwner(ServerLevel from) {
      for (ServerLevel level : from.getServer().getAllLevels()) {
         if (level.getEntity(owner) instanceof WitherStormEntity storm) {
            storm.hurt(storm.damageSources().genericKill(), Float.MAX_VALUE);
         }
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag tag) {
      owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
      if (tag.contains("State")) state = State.values()[Math.floorMod(tag.getInt("State"), State.values().length)];
      else if (tag.getBoolean("BossFight")) state = State.BOSSFIGHT;
      else state = tag.contains("Reactivating") && tag.getInt("Reactivating") >= 0 ? State.REACTIVATING : State.PLAYING_DEAD;
      stateTicks = tag.getInt("StateTicks");
      lured = tag.hasUUID("Lured") ? tag.getUUID("Lured") : null;
      stagesLeft = tag.contains("StagesLeft") ? tag.getInt("StagesLeft") : 4;
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag tag) {
      if (owner != null) tag.putUUID("Owner", owner);
      tag.putInt("State", state.ordinal());
      tag.putInt("StateTicks", stateTicks);
      if (lured != null) tag.putUUID("Lured", lured);
      tag.putInt("StagesLeft", stagesLeft);
   }
}
