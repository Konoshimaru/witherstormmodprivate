package nonamecrackers2.witherstormmod.common.entity;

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
   private UUID owner;
   private int reactivating = -1;
   private boolean bossFight;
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
      this.bossFight = true;
   }

   @Override
   public boolean isPickable() {
      return true;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (level().isClientSide) return true;
      boolean tool = source.getDirectEntity() instanceof LivingEntity living && living.getMainHandItem().is(
         ItemTags.create(ResourceLocation.fromNamespaceAndPath("witherstormmod", "command_block_tools")));
      if (tool) playSound(WitherStormModSoundEvents.COMMAND_BLOCK_HIT.get(), 4.0F, 1.0F);
      if (bossFight) {
         if (tool && shielded == 0) strike();
         return false;
      }
      if ((tool || source.is(DamageTypeTags.IS_EXPLOSION)) && reactivating < 0) {
         reactivating = 0;
      }
      return false;
   }

   @Override
   public void tick() {
      super.tick();
      if (!(level() instanceof ServerLevel server)) return;
      if (bossFight) {
         if (shielded > 0) shielded--;
         return;
      }
      lurePlayers(server);
      Entity entity = owner == null ? null : server.getEntity(owner);
      if (reactivating >= 0 && ++reactivating > 60 && entity instanceof WitherStormEntity storm) {
         storm.reviveFromPlayingDead();
      }
      if (entity == null && tickCount > 1200) discard();
   }

   private int luring = -1;
   private UUID lured;

   /** Original PLAYING_DEAD then LURING: a player who comes near is drawn in, and that wakes the Storm. */
   private void lurePlayers(ServerLevel server) {
      if (reactivating >= 0 || tickCount < 60) return;
      net.minecraft.world.entity.player.Player player = lured == null ? null : server.getPlayerByUUID(lured);
      if (luring < 0) {
         for (net.minecraft.server.level.ServerPlayer near : server.players()) {
            if (near.isSpectator() || near.isCreative() || near.distanceTo(this) > 12.0F) continue;
            lured = near.getUUID();
            luring = 0;
            playSound(WitherStormModSoundEvents.COMMAND_BLOCK_ACTIVATES.get(), 5.0F, 1.0F);
            playSound(WitherStormModSoundEvents.TREMBLE.get(), 10.0F, 1.0F);
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntity(this,
               new nonamecrackers2.witherstormmod.common.network.ShakeScreenPayload(40.0F, 5.0F));
            break;
         }
         return;
      }
      luring++;
      if (player == null || player.distanceTo(this) > 12.0F || luring >= 240 || player.distanceTo(this) < 3.0F) {
         reactivating = 0;
         return;
      }
      net.minecraft.world.phys.Vec3 pull = position().subtract(player.position()).normalize().scale(0.025);
      player.setDeltaMovement(pull.x, player.getDeltaMovement().y, pull.z);
      player.hurtMarked = true;
      server.sendParticles(nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes.COMMAND_BLOCK.get(),
         player.getX(), player.getY() + player.getBbHeight() * 0.5, player.getZ(), 4, 0.25, 0.7, 0.25, 0.1);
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
      reactivating = tag.contains("Reactivating") ? tag.getInt("Reactivating") : -1;
      bossFight = tag.getBoolean("BossFight");
      stagesLeft = tag.contains("StagesLeft") ? tag.getInt("StagesLeft") : 4;
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag tag) {
      if (owner != null) tag.putUUID("Owner", owner);
      tag.putInt("Reactivating", reactivating);
      tag.putBoolean("BossFight", bossFight);
      tag.putInt("StagesLeft", stagesLeft);
   }
}
