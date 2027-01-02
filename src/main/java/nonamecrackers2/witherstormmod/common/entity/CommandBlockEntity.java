package nonamecrackers2.witherstormmod.common.entity;

import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;
import nonamecrackers2.witherstormmod.common.network.ShakeScreenPayload;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import nonamecrackers2.witherstormmod.common.util.StructureAnimationHelper;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

/**
 * The Storm's play-dead podium component and the central object of the Bowels boss encounter.
 */
public class CommandBlockEntity extends Mob {
   /** Original CommandBlockEntity.State, in order: each one advances to the next. */
   public enum State { IDLE, PLAYING_DEAD, LURING, REACTIVATING, BOSSFIGHT }

   private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(CommandBlockEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> HITS = SynchedEntityData.defineId(CommandBlockEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(CommandBlockEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DEATH_TICKS = SynchedEntityData.defineId(CommandBlockEntity.class, EntityDataSerializers.INT);
   private final java.util.List<StructureAnimationHelper> ribs = new java.util.ArrayList<>();
   private UUID owner;
   private UUID lured;
   private int stateTicks, glareTicks, seenHits;
   private float protectionY, protectionYO;
   private UUID killer;
   private UUID podiumClusterUUID;
   private BlockClusterEntity podiumCluster;
   private final ServerBossEvent bossInfo;
   private final BowelsBossFight fight = new BowelsBossFight(this);

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes()
         .add(Attributes.MAX_HEALTH, 64.0D)
         .add(Attributes.ARMOR, 32.0D)
         .add(Attributes.ARMOR_TOUGHNESS, 32.0D)
         .add(Attributes.FOLLOW_RANGE, 1024.0D)
         .add(Attributes.ATTACK_DAMAGE, 32.0D);
   }

   @Override
   protected void registerGoals() {
      // The original Command Block has no navigation or autonomous AI goals.
   }

   public CommandBlockEntity(EntityType<? extends CommandBlockEntity> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
      this.setNoAi(true);
      this.bossInfo = new ServerBossEvent(Component.literal("Command Block"), BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.PROGRESS);
      for (float angle : new float[] {0, 180, 145, 35, -35, 215}) ribs.add(new StructureAnimationHelper(angle));
   }

   public void setOwner(UUID owner) {
      this.owner = owner;
   }

   public UUID getOwner() {
      return owner;
   }

   public void setBossFight() { setState(State.BOSSFIGHT); }

   // ADDITION (not in the original mod): used by the /witherstormmod test commands.
   public boolean testFightHit() {
      if (getState() != State.BOSSFIGHT || !fight.isVulnerable()) return false;
      fight.hit();
      return true;
   }

   // ADDITION (not in the original mod): used by the /witherstormmod test commands.
   public void testSummonSymbiont() {
      if (level() instanceof ServerLevel server) fight.testSummonSymbiont(server);
   }
   public State getState() { return State.values()[Mth.clamp(entityData.get(STATE), 0, State.values().length - 1)]; }
   public boolean hasRibs() { return getState() != State.BOSSFIGHT; }
   public java.util.List<StructureAnimationHelper> getRibStructure() { return ribs; }
   public int getHits() { return entityData.get(HITS); }
   public void setHits(int hits) { entityData.set(HITS, hits); }
   public int getFightPhase() { return entityData.get(PHASE); }
   public void setFightPhase(int phase) { entityData.set(PHASE, phase); }
   public int getDeathTicks() { return entityData.get(DEATH_TICKS); }
   public void setDeathTicks(int ticks) { entityData.set(DEATH_TICKS, ticks); }
   public int getGlareTicks() { return glareTicks; }
   public UUID getKiller() { return killer; }
   public void updateBossBar(boolean visible) {
      this.bossInfo.setProgress(getMaxHealth() <= 0.0F ? 0.0F : Mth.clamp(getHealth() / getMaxHealth(), 0.0F, 1.0F));
      this.bossInfo.setVisible(visible);
   }
   @Override
   public void startSeenByPlayer(ServerPlayer player) {
      super.startSeenByPlayer(player);
      this.bossInfo.addPlayer(player);
   }
   @Override
   public void stopSeenByPlayer(ServerPlayer player) {
      super.stopSeenByPlayer(player);
      this.bossInfo.removePlayer(player);
   }
   public void createPodiumCluster() {
      if (!(level() instanceof ServerLevel server)) return;
      findPodiumCluster();
      if (podiumCluster != null && podiumCluster.isAlive()) return;
      BlockClusterEntity cluster = WitherStormModEntityTypes.BLOCK_CLUSTER.get().create(server);
      if (cluster == null) return;
      BlockPos min = blockPosition().offset(-5, -13, -5);
      BlockPos max = min.offset(10, 19, 10);
      cluster.populateBox(min, max);
      cluster.setResetGravityOnLoad(false);
      cluster.setPhysics(false);
      cluster.setNoGravity(true);
      // The reference podium remains visible even when ordinary Block Cluster
      // rendering is disabled in the client's performance settings.
      cluster.setForceRender(true);
      if (server.addFreshEntity(cluster)) {
         podiumCluster = cluster;
         podiumClusterUUID = cluster.getUUID();
      }
   }
   public void movePodiumCluster(Vec3 delta) {
      if (level() instanceof ServerLevel) findPodiumCluster();
      if (podiumCluster != null && podiumCluster.isAlive()) {
         podiumCluster.setDeltaMovement(delta);
         podiumCluster.hasImpulse = true;
         setPos(getX() + delta.x, getY() + delta.y, getZ() + delta.z);
      }
   }
   /** Original finish action: the raised platform becomes solid blocks again. */
   public void stopPodiumCluster() {
      if (level() instanceof ServerLevel) findPodiumCluster();
      Vec3 pos = Vec3.atBottomCenterOf(blockPosition());
      if (podiumCluster != null && podiumCluster.isAlive()) {
         podiumCluster.setDeltaMovement(Vec3.ZERO);
         podiumCluster.setPos(pos.x, pos.y + (podiumCluster.getY() - getY()) + 1.0, pos.z);
         podiumCluster.placeNow();
      }
      setPos(pos.x, pos.y, pos.z);
      podiumCluster = null;
      podiumClusterUUID = null;
   }
   private void findPodiumCluster() {
      if (podiumCluster == null && podiumClusterUUID != null && level() instanceof ServerLevel server
            && server.getEntity(podiumClusterUUID) instanceof BlockClusterEntity found) podiumCluster = found;
   }
   public float getProtectionYOffset(float pt) { return Mth.lerp(pt, protectionYO, protectionY); }

   @Override
   protected net.minecraft.sounds.SoundEvent getDeathSound() {
      return WitherStormModSoundEvents.COMMAND_BLOCK_DEATH.get();
   }

   @Override
   public boolean isPickable() {
      return true;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (level().isClientSide) return true;
      if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         fight.removeTentacles();
         discard();
         return true;
      }
      State state = getState();
      LivingEntity attacker = source.getDirectEntity() instanceof LivingEntity living && living.getMainHandItem().is(
         ItemTags.create(ResourceLocation.fromNamespaceAndPath("witherstormmod", "command_block_tools"))) ? living : null;
      if (attacker != null) {
         playSound(WitherStormModSoundEvents.COMMAND_BLOCK_HIT.get(), 4.0F, 1.0F);
         if (state == State.BOSSFIGHT) {
            if (fight.isVulnerable()) {
               killer = attacker.getUUID();
               float quarterHealth = getMaxHealth() / 4.0F;
               if (getHealth() <= quarterHealth) {
                  // Let LivingEntity enter its real death state; tickDeath is held
                  // by the boss controller until its 240-tick collapse completes.
                  super.hurt(source, Float.MAX_VALUE);
               } else {
                  setHealth(getHealth() - quarterHealth);
               }
               fight.hit();
               updateBossBar(true);
               return true;
            }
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
      entityData.set(STATE, next.ordinal());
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

   public void sound(SoundEvent sound, float volume) {
      level().playSound(null, getX(), getY(), getZ(), sound, SoundSource.HOSTILE, volume, 1.0F);
   }

   public void shake(float duration, float power) {
      net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntity(this, new nonamecrackers2.witherstormmod.common.network.ShakeScreenPayload(duration, power));
   }

   @Override
   protected void tickDeath() {
      if (getState() == State.BOSSFIGHT && fight.isDeathStarted()) return;
      super.tickDeath();
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
      super.onSyncedDataUpdated(accessor);
      if (level().isClientSide && STATE.equals(accessor)) stateTicks = 0;
      if (level().isClientSide && HITS.equals(accessor)) {
         if (getHits() > seenHits && tickCount > 1) glareTicks = 60;
         seenHits = getHits();
      }
   }

   @Override
   public void tick() {
      super.tick();
      stateTicks++;
      if (!(level() instanceof ServerLevel server)) { animate(); return; }
      State state = getState();
      if (state != State.PLAYING_DEAD) {
         Vec3 eye = position().add(0.0, getBbHeight() * 0.5, 0.0);
         for (int i = 0; i < 5; i++) {
            Vec3 from = eye.add(random.nextGaussian(), random.nextGaussian(), random.nextGaussian());
            particle(server, from.x, from.y, from.z, eye.subtract(from).normalize().scale(0.1));
         }
      }
      if (state == State.BOSSFIGHT) {
         findPodiumCluster();
         fight.tick(server);
         return;
      }
      WitherStormEntity storm = owner != null && server.getEntity(owner) instanceof WitherStormEntity found ? found : null;
      if (storm == null && tickCount > 1200) { discard(); return; }
      if (state == State.PLAYING_DEAD) {
         for (ServerPlayer near : server.players()) {
            if (isSearchable(near, 6.0)) { lured = near.getUUID(); setState(State.LURING); return; }
         }
         if (WitherStormModConfig.REVIVAL_TIMER.get() && stateTicks > WitherStormModConfig.REVIVAL_TIME_MINUTES.get() * 1200) setState(State.REACTIVATING);
      } else if (state == State.LURING) {
         if (storm != null) storm.showBossBarWhileReviving();
         lure(server);
      } else if (state == State.REACTIVATING && storm != null) {
         storm.showBossBarWhileReviving();
         if (stateTicks > 60) storm.reviveFromPlayingDead();
      }
   }

   private void animate() {
      if (glareTicks > 0) glareTicks--;
      protectionYO = protectionY;
      State state = getState();
      if (state == State.PLAYING_DEAD) {
         java.util.Random seeded = new java.util.Random(getUUID().getLeastSignificantBits());
         boolean moved = false;
         for (StructureAnimationHelper rib : ribs) {
            moved |= rib.lerpBaseTo(-50.0F, 0.0F, Math.max(4, seeded.nextInt(11)));
            moved |= rib.lerpTo(Math.max(30.0F, seeded.nextInt(131)), seeded.nextInt(21) - 10.0F, Math.max(4, seeded.nextInt(11)));
         }
         if (moved) crack();
      } else if (state == State.LURING && stateTicks > 40) pose(-50.0F, 10, 60.0F, 20);
      else if (state == State.REACTIVATING && stateTicks > 20) {
         pose(0.0F, 40, 70.0F, 20);
         if (protectionY > -0.8F && stateTicks > 40) protectionY -= 0.05F;
      } else if (state == State.BOSSFIGHT) protectionY = 0.0F;
      ribs.forEach(StructureAnimationHelper::tick);
   }

   private void pose(float base, int baseSteps, float curl, int steps) {
      boolean moved = false;
      for (StructureAnimationHelper rib : ribs) {
         moved |= rib.lerpBaseTo(base, 0.0F, baseSteps);
         moved |= rib.lerpTo(curl, 0.0F, steps);
      }
      if (moved) crack();
   }

   private void crack() {
      for (int i = 0; i < ribs.size(); i++) {
         level().playLocalSound(getX() + random.nextGaussian() * 3.0, getY(), getZ() + random.nextGaussian() * 3.0,
            WitherStormModSoundEvents.RIB_BONE_CRACK.get(), SoundSource.AMBIENT, 0.2F, 0.8F, false);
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

   public WitherStormEntity findStorm(ServerLevel from) {
      if (owner == null) return null;
      for (ServerLevel level : from.getServer().getAllLevels()) {
         if (level.getEntity(owner) instanceof WitherStormEntity storm) return storm;
      }
      return null;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(STATE, State.PLAYING_DEAD.ordinal());
      builder.define(HITS, 0);
      builder.define(PHASE, 0);
      builder.define(DEATH_TICKS, 0);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
      State state = State.PLAYING_DEAD;
      if (tag.contains("State")) state = State.values()[Math.floorMod(tag.getInt("State"), State.values().length)];
      else if (tag.getBoolean("BossFight")) state = State.BOSSFIGHT;
      else state = tag.contains("Reactivating") && tag.getInt("Reactivating") >= 0 ? State.REACTIVATING : State.PLAYING_DEAD;
      entityData.set(STATE, state.ordinal());
      stateTicks = tag.getInt("StateTicks");
      lured = tag.hasUUID("Lured") ? tag.getUUID("Lured") : null;
      killer = tag.hasUUID("Killer") ? tag.getUUID("Killer") : null;
      podiumClusterUUID = tag.hasUUID("PodiumCluster") ? tag.getUUID("PodiumCluster") : null;
      podiumCluster = null;
      setHits(tag.getInt("Hits"));
      fight.load(tag);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      if (owner != null) tag.putUUID("Owner", owner);
      tag.putInt("State", getState().ordinal());
      tag.putInt("StateTicks", stateTicks);
      if (lured != null) tag.putUUID("Lured", lured);
      if (killer != null) tag.putUUID("Killer", killer);
      if (podiumClusterUUID != null) tag.putUUID("PodiumCluster", podiumClusterUUID);
      tag.putInt("Hits", getHits());
      fight.save(tag);
   }
}
