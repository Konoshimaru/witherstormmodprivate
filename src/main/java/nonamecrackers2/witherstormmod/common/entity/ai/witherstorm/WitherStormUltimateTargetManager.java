package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import nonamecrackers2.witherstormmod.api.common.event.WitherStormFindUltimateTargetEvent;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;
import nonamecrackers2.witherstormmod.common.tags.WitherStormModItemTags;

/** Where the Storm travels: the original UltimateTargetManager. */
public final class WitherStormUltimateTargetManager {
   private enum DistractionReason { FINISHED_CHASING, FINISHED_CHASING_DELAYED, TIRED_OF_CHASING, FORCED }

   private static final TagKey<Structure> DISTRACTABLE = TagKey.create(Registries.STRUCTURE,
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm_distractable"));

   private final WitherStormEntity storm;
   private LivingEntity target;
   private Vec3 targetO;
   private UUID targetOverride;
   private BlockPos blockTargetOverride;
   private BlockPos alternativeTarget;
   private BlockPos distractedPos;
   private BlockPos strollPos;
   private ChunkPos center;
   private boolean stationary;
   private int stationaryTicks;
   private int runawayAttempts;
   private int runawayDiminishTicks;
   private boolean canCountRunawayAttempt;
   private boolean canBeDistracted;
   private boolean distracted;
   private int ticksSinceDistracted;
   private int distractedFor;
   private int distractionWait;
   private int tillShowHole;
   private DistractionReason reason;
   private int tiredTicks;
   private int tillStroll;
   private int cannotSeeFor;
   private UUID ignoredTarget;
   private int ignoringFor;
   private int cannotReachFor;
   private int tillIgnore = 1500;
   private UUID chosenPlayer;
   private long chosenAt;
   private TargetingType randomizedType;
   private long randomizedAt;

   public WitherStormUltimateTargetManager(WitherStormEntity storm) {
      this.storm = storm;
   }

   public void tick() {
      if (!(storm.level() instanceof ServerLevel level) || storm.isNoAi() || !storm.isAlive() || storm.isDeadOrDying()) return;
      if (ignoringFor > 0 && --ignoringFor == 0) ignoredTarget = null;
      List<ServerPlayer> players = level.players().stream()
         .filter(p -> p.isAlive() && !p.getUUID().equals(ignoredTarget)).toList();
      LivingEntity found = findTarget(level, players);
      if (found != target) {
         cannotReachFor = 0;
         tillIgnore = 1200 + storm.getRandom().nextInt(600);
         targetO = null;
      }
      target = found;
      if (found != null) {
         alternativeTarget = found.blockPosition();
         if (WitherStormModConfig.IGNORE_HIDDEN_TARGET.get() && !distracted && players.size() > 1 && ignoredTarget == null
               && !storm.hasLineOfSight(found) && storm.position().subtract(found.position()).horizontalDistance() < 150.0) {
            if (++cannotReachFor > tillIgnore) {
               ignoredTarget = found.getUUID();
               ignoringFor = 12000 + storm.getRandom().nextInt(6000);
            }
         } else if (cannotReachFor > 0) {
            cannotReachFor--;
         }
      }
      tickRandomStroll(level, players);
      Vec3 pos = getUltimateTargetPos();
      if (pos != null) tickChase(pos);
      if (tillStroll > 0 && --tillStroll == 0) findStrollPos(level);
      tickHoleVisibility(players);
      if (found != null) targetO = found.position();
   }

   private void tickChase(Vec3 pos) {
      BlockPos blockPos = BlockPos.containing(pos);
      if (center == null) setCenter(new ChunkPos(blockPos));
      double scaled = storm.position().distanceTo(pos) * WitherStormModConfig.DISTANCE_MULTIPLIER.get();
      if (WitherStormModConfig.PHASE_DISTANCE_MULTIPLIER.get()) scaled *= storm.getPhase() * 0.2 + 1.0;
      int distance = (int) scaled;
      int stationaryTime = WitherStormModConfig.TARGET_STATIONARY_MINUTES.get() * 1200;
      int runawayTime = stationaryTime - WitherStormModConfig.TARGET_RUNAWAY_MINUTES.get() * 1200;
      double followRange = storm.getAttributeValue(Attributes.FOLLOW_RANGE);

      if (distracted) {
         ticksSinceDistracted++;
         if (ticksSinceDistracted > distractedFor) makeFocused();
         if (reason != DistractionReason.TIRED_OF_CHASING && distractedPos != null
               && storm.position().distanceTo(Vec3.atCenterOf(distractedPos)) < followRange * 2.5) {
            makeFocused();
         }
         if (reason == DistractionReason.TIRED_OF_CHASING && target != null && targetO != null) {
            if (targetSpeed() >= 0.39) {
               if (tiredTicks < WitherStormModConfig.BOATING_SECONDS.get() * 20) tiredTicks++;
            } else if (tiredTicks > 0 && --tiredTicks == 0) {
               makeFocused();
            }
         }
      } else {
         cannotSeeFor = target != null && storm.hasLineOfSight(target) ? 0 : cannotSeeFor + 1;
         if (!WitherStormModConfig.STROLL_WHEN_HIDDEN.get() || pos.distanceTo(storm.position()) >= 300.0 || cannotSeeFor <= 600) {
            strollPos = null;
            tillStroll = 0;
         } else if (tillStroll == 0) {
            tillStroll = strollPos == null ? 600 : 1200 + storm.getRandom().nextInt(600);
         }
      }

      if (inChunkRadius(blockPos)) {
         if (stationaryTicks > Math.max(2400, stationaryTime - distance)) stationary = true;
         if (stationaryTicks <= Math.max(2400, stationaryTime)) {
            stationaryTicks++;
            if (stationaryTicks > WitherStormModConfig.TARGET_RUNAWAY_ATTEMPT_MINUTES.get() * 1200
                  && WitherStormModConfig.TARGET_RUNAWAY_ATTEMPTS.get()) {
               canCountRunawayAttempt = true;
            }
         }
         if (runawayDiminishTicks > WitherStormModConfig.TARGET_RUNAWAY_DIMINISH_MINUTES.get() * 1200) {
            if (runawayAttempts > 0) runawayAttempts--;
            runawayDiminishTicks = 0;
         } else {
            runawayDiminishTicks++;
         }
      } else if (stationaryTicks <= Math.max(2400, runawayTime - distance)) {
         // The target left after being chased: the Storm may lose interest.
         if (stationary && storm.getPhase() > 3) {
            // The original suppresses all distraction RNG while the Bowels Command Block
            // has lost health. Keep the health check before the random draws to preserve
            // the reference's random sequence as well as its eligibility rule.
            nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity commandBlock = storm.getBowelsCommandBlock();
            boolean commandBlockHealthy = commandBlock == null || commandBlock.getHealth() >= commandBlock.getMaxHealth();
            if (commandBlockHealthy) {
               boolean chance = WitherStormModConfig.RANDOM_DISTRACTIONS.get();
               boolean never = chance && storm.getRandom().nextInt(30) == 1;
               boolean always = chance && storm.getRandom().nextInt(10) == 1;
               if ((mayBeDistracted() || always) && !never) {
                  int minimum = WitherStormModConfig.DISTRACTION_MIN_DISTANCE.get();
                  if (minimum != 0 && storm.position().distanceTo(pos) < followRange + minimum) {
                     distractionWait = WitherStormModConfig.DISTRACTION_WAIT_MINUTES.get() * 1200 + storm.getRandom().nextInt(1200);
                  }
                  makeDistracted(DistractionReason.FINISHED_CHASING);
               }
            }
         }
         stationary = false;
         setCenter(new ChunkPos(blockPos));
         stationaryTicks = 0;
      } else {
         stationaryTicks--;
         stationary = true;
      }

      if (stationary && !canBeDistracted
            && storm.position().distanceTo(pos) < followRange + WitherStormModConfig.DISTRACTION_MAX_DISTANCE.get()) {
         canBeDistracted = true;
      }
      if (distractionWait > 0 && --distractionWait <= 0 && mayBeDistracted()
            && storm.position().distanceTo(pos) >= followRange + 50.0 && !stationary) {
         makeDistracted(DistractionReason.FINISHED_CHASING_DELAYED);
      }
      if (WitherStormModConfig.BOATING_DISTRACTIONS.get() && stationary && mayBeDistracted() && target != null && targetO != null) {
         if (targetSpeed() >= 0.39) tiredTicks++;
         else if (tiredTicks > 0) tiredTicks--;
         if (tiredTicks > WitherStormModConfig.BOATING_SECONDS.get() * 20) makeDistracted(DistractionReason.TIRED_OF_CHASING);
      }
      if (runawayAttempts >= WitherStormModConfig.TARGET_RUNAWAY_ATTEMPTS_REQUIRED.get()
            && WitherStormModConfig.TARGET_RUNAWAY_ATTEMPTS.get() && !distracted) {
         accelerate();
         canCountRunawayAttempt = false;
         runawayAttempts = 0;
      }
   }

   /**
    * The original starts a randomized phase-7 countdown when any eligible player
    * carries a Command Block tool. The timer exposes a synced hole flag even if the
    * Storm has not quite reached its final consumption threshold yet.
    */
   private void tickHoleVisibility(List<ServerPlayer> players) {
      if (tillShowHole == 0 && storm.getPhase() > 6 && !storm.isBeingTornApart()) {
         boolean hasCommandBlockTool = players.stream().anyMatch(player ->
            player.getInventory().items.stream().anyMatch(stack -> stack.is(WitherStormModItemTags.COMMAND_BLOCK_TOOLS)));
         if (hasCommandBlockTool) {
            tillShowHole = WitherStormModConfig.TILL_SHOULD_SHOW_HOLE.get() * 1200
               + storm.getRandom().nextInt(4800);
         }
      }

      if (tillShowHole > 0 && --tillShowHole == 0 && storm.getPhase() > 6) {
         storm.setShouldShowHole(true);
      }
   }

   private double targetSpeed() {
      return targetO.subtract(target.position()).horizontalDistance();
   }

   private LivingEntity findTarget(ServerLevel level, List<ServerPlayer> players) {
      LivingEntity override = null;
      if (WitherStormModConfig.AMULET_OVERRIDE.get()) {
         override = players.stream().filter(p -> !p.isSpectator()
               && p.getInventory().items.stream().anyMatch(stack -> stack.is(WitherStormModItems.AMULET.get())))
            .min(Comparator.comparingDouble((ServerPlayer p) -> p.distanceToSqr(storm))).orElse(null);
      }
      if (targetOverride != null && level.getEntity(targetOverride) instanceof LivingEntity living && living != storm
            && !(living instanceof nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity)) {
         override = living;
      }
      if (WitherStormModConfig.FOLLOW_BIGGER_STORMS.get()) {
         var bigger = level.getEntitiesOfClass(WitherStormEntity.class, storm.getBoundingBox().inflate(1000.0),
               other -> other != storm && other.isAlive() && !other.isDeadOrPlayingDead() && storm.distanceTo(other) < 1000.0F
                  && other.getConsumedEntities() > storm.getConsumedEntities())
            .stream().min(Comparator.comparingDouble((WitherStormEntity other) -> storm.distanceToSqr(other)));
         if (bigger.isPresent()) override = bigger.get();
      }
      LivingEntity selected = override != null ? override : pick(WitherStormModConfig.TARGETING_TYPE.get(), players);
      WitherStormFindUltimateTargetEvent event = new WitherStormFindUltimateTargetEvent(storm, selected);
      NeoForge.EVENT_BUS.post(event);
      return event.getOriginalUltimateTarget();
   }

   private ServerPlayer pick(TargetingType type, List<ServerPlayer> players) {
      List<ServerPlayer> visible = players.stream().filter(p -> !p.isSpectator()).toList();
      Comparator<ServerPlayer> byDistance = Comparator.comparingDouble(p -> p.distanceToSqr(storm));
      return switch (type) {
         case NEAREST -> visible.stream().min(byDistance).orElse(null);
         case GROUP -> visible.stream().max(Comparator.comparingInt((ServerPlayer p) ->
            (int) visible.stream().filter(other -> p.getBoundingBox().inflate(20.0).intersects(other.getBoundingBox())).count())).orElse(null);
         case FARTHEST, RANDOM_PLAYER -> {
            long now = System.currentTimeMillis();
            long length = type == TargetingType.FARTHEST ? WitherStormModConfig.TARGET_FARTHEST_MINUTES.get() * 60000L : 300000L;
            ServerPlayer current = visible.stream().filter(p -> p.getUUID().equals(chosenPlayer)).findFirst().orElse(null);
            if (current == null || now - chosenAt >= length) {
               if (type == TargetingType.FARTHEST) {
                  current = visible.stream().max(byDistance).orElse(null);
               } else {
                  List<ServerPlayer> survival = visible.stream().filter(p -> p.gameMode.isSurvival()).toList();
                  current = survival.isEmpty() ? visible.stream().min(byDistance).orElse(null)
                     : survival.get(storm.getRandom().nextInt(survival.size()));
               }
               chosenPlayer = current == null ? null : current.getUUID();
               chosenAt = now;
            }
            yield current;
         }
         case RANDOMIZED -> {
            long now = System.currentTimeMillis();
            if (randomizedType == null || now - randomizedAt >= WitherStormModConfig.TARGET_RANDOMIZED_MINUTES.get() * 60000L) {
               List<TargetingType> types = players.size() <= 1
                  ? List.of(TargetingType.NEAREST, TargetingType.RANDOM_STROLL, TargetingType.RANDOM_STROLL_NEAR_PLAYER)
                  : List.of(TargetingType.NEAREST, TargetingType.FARTHEST, TargetingType.GROUP, TargetingType.RANDOM_STROLL,
                     TargetingType.RANDOM_PLAYER);
               TargetingType last = randomizedType;
               do {
                  randomizedType = types.get(storm.getRandom().nextInt(types.size()));
               } while (randomizedType == last);
               randomizedAt = now;
               if (storm.getRandom().nextInt(10) == 0 && storm.getPhase() >= 4 && WitherStormModConfig.RANDOM_SPEED_UP.get()) {
                  accelerate();
               }
            }
            yield pick(randomizedType, players);
         }
         case NONE, RANDOM_STROLL, RANDOM_STROLL_NEAR_PLAYER -> null;
      };
   }

   /** The two strolling types pick wandering destinations instead of a player. */
   private void tickRandomStroll(ServerLevel level, List<ServerPlayer> players) {
      TargetingType type = WitherStormModConfig.TARGETING_TYPE.get() == TargetingType.RANDOMIZED
         ? randomizedType : WitherStormModConfig.TARGETING_TYPE.get();
      ServerPlayer near = players.stream().filter(p -> !p.isSpectator())
         .min(Comparator.comparingDouble((ServerPlayer p) -> p.distanceToSqr(storm))).orElse(null);
      boolean nearPlayer = type == TargetingType.RANDOM_STROLL_NEAR_PLAYER && near != null;
      if (type != TargetingType.RANDOM_STROLL && !nearPlayer) return;
      if (alternativeTarget != null && storm.position().subtract(Vec3.atCenterOf(alternativeTarget)).horizontalDistance() >= 100.0) return;
      int radius = WitherStormModConfig.TARGET_STROLL_RADIUS.get();
      for (int i = 0; i < 10; i++) {
         BlockPos from = nearPlayer ? near.blockPosition() : storm.blockPosition();
         BlockPos next = from.offset(storm.getRandom().nextInt(radius * 2) - radius, 0, storm.getRandom().nextInt(radius * 2) - radius);
         if ((alternativeTarget == null || Math.sqrt(alternativeTarget.distSqr(next)) > radius / 2.0
               && storm.position().subtract(Vec3.atCenterOf(next)).horizontalDistance() > radius / 2.0)
               && level.getWorldBorder().isWithinBounds(next)) {
            alternativeTarget = next;
            return;
         }
      }
   }

   private void findStrollPos(ServerLevel level) {
      Vec3 pos = getUltimateTargetPos();
      BlockPos next = null;
      for (int i = 0; pos != null && i < 10; i++) {
         float angle = storm.getRandom().nextFloat() * Mth.TWO_PI;
         float reach = storm.getRandom().nextInt(50) + 150.0F;
         BlockPos candidate = BlockPos.containing(pos.x + Mth.cos(angle) * reach, pos.y, pos.z + Mth.sin(angle) * reach);
         if (strollPos == null || Math.sqrt(strollPos.distSqr(candidate)) > 100.0
               && storm.position().subtract(Vec3.atCenterOf(candidate)).horizontalDistance() > 100.0) {
            next = candidate;
            break;
         }
      }
      strollPos = next;
   }

   private BlockPos findDistractPos(ServerLevel level) {
      BlockPos pos = level.findNearestMapStructure(DISTRACTABLE, storm.blockPosition(), 100, false);
      if (pos != null) return pos;
      double range = storm.getAttributeValue(Attributes.FOLLOW_RANGE) * 2.0;
      Vec3 targetPos = getUltimateTargetPos();
      for (int i = 0; i < 10; i++) {
         BlockPos candidate = BlockPos.containing(storm.getRandomX(range), storm.getY(), storm.getRandomZ(range));
         if (level.isLoaded(candidate) && level.getBlockState(candidate).isAir()
               && (targetPos == null || Math.sqrt(candidate.distToCenterSqr(targetPos)) > 500.0)) {
            return candidate;
         }
      }
      return null;
   }

   private boolean mayBeDistracted() {
      return canBeDistracted && WitherStormModConfig.DISTRACTIONS.get();
   }

   private void makeDistracted(DistractionReason why) {
      if (!(storm.level() instanceof ServerLevel level) || !WitherStormModConfig.DISTRACTIONS.get() || distractionWait > 0) return;
      BlockPos pos = findDistractPos(level);
      if (pos == null) return;
      distractedPos = pos;
      distracted = true;
      distractedFor = Math.max(4800, WitherStormModConfig.DISTRACTION_MINUTES.get() * 1200 + storm.getRandom().nextInt(12000)
         - (int) Math.sqrt(storm.blockPosition().distSqr(pos)) * 2);
      canBeDistracted = false;
      reason = why;
   }

   public void makeDistracted() {
      makeDistracted(DistractionReason.FORCED);
   }

   public void makeFocused() {
      distracted = canBeDistracted = false;
      ticksSinceDistracted = distractedFor = distractionWait = 0;
      distractedPos = null;
      reason = null;
   }

   /** Ends a chase sequence. */
   public void deaccelerate() {
      stationaryTicks = 0;
      stationary = false;
   }

   public void accelerate() {
      if (distracted) makeFocused();
      stationaryTicks = WitherStormModConfig.TARGET_STATIONARY_MINUTES.get() * 1200;
      stationary = true;
   }

   private void setCenter(ChunkPos pos) {
      center = pos;
      if (canCountRunawayAttempt) {
         runawayAttempts++;
         canCountRunawayAttempt = false;
      }
   }

   private boolean inChunkRadius(BlockPos pos) {
      int radius = WitherStormModConfig.TARGET_CHUNK_RADIUS.get();
      return Math.abs((pos.getX() >> 4) - center.x) <= radius && Math.abs((pos.getZ() >> 4) - center.z) <= radius;
   }

   public boolean isTargetStationary() { return stationary; }
   public boolean isDistracted() { return distracted; }

   public void setUltimateTarget(@Nullable LivingEntity next) { target = next; }

   @Nullable
   public LivingEntity getUltimateTarget() {
      return target != null && target.isAlive() ? target : null;
   }

   @Nullable
   public Vec3 getUltimateTargetPos() {
      if (blockTargetOverride != null) return Vec3.atCenterOf(blockTargetOverride);
      LivingEntity current = getUltimateTarget();
      if (current != null) return current.position();
      return alternativeTarget == null ? null : Vec3.atCenterOf(alternativeTarget);
   }

   /** Where the body heads: a distraction or a stroll comes before the target. */
   @Nullable
   public Vec3 getTravelPos() {
      if (blockTargetOverride == null) {
         if (distracted && distractedPos != null) return Vec3.atCenterOf(distractedPos);
         if (strollPos != null) return Vec3.atCenterOf(strollPos);
      }
      return getUltimateTargetPos();
   }

   public void setTargetOverride(@Nullable UUID uuid) { targetOverride = uuid; }
   @Nullable
   public UUID getTargetOverride() { return targetOverride; }
   public void setBlockTargetOverride(@Nullable BlockPos pos) { blockTargetOverride = pos == null ? null : pos.immutable(); }
   @Nullable
   public BlockPos getBlockTargetOverride() { return blockTargetOverride; }

   private static void putPos(CompoundTag tag, String key, BlockPos pos) {
      if (pos != null) tag.putLong(key, pos.asLong());
   }

   private static BlockPos getPos(CompoundTag tag, String key) {
      return tag.contains(key) ? BlockPos.of(tag.getLong(key)) : null;
   }

   public void save(CompoundTag tag) {
      CompoundTag data = new CompoundTag();
      if (targetOverride != null) data.putUUID("TargetOverride", targetOverride);
      if (ignoredTarget != null) data.putUUID("IgnoredTarget", ignoredTarget);
      putPos(data, "Block", blockTargetOverride);
      putPos(data, "Alternative", alternativeTarget);
      putPos(data, "Distracted", distractedPos);
      putPos(data, "Stroll", strollPos);
      if (center != null) data.putLong("Center", center.toLong());
      data.putBoolean("Stationary", stationary);
      data.putInt("StationaryTicks", stationaryTicks);
      data.putInt("RunawayAttempts", runawayAttempts);
      data.putBoolean("CanBeDistracted", canBeDistracted);
      data.putBoolean("IsDistracted", distracted);
      data.putInt("TicksSinceDistracted", ticksSinceDistracted);
      data.putInt("DistractedFor", distractedFor);
      data.putInt("DistractionWait", distractionWait);
      data.putInt("TillShowHole", tillShowHole);
      if (reason != null) data.putInt("Reason", reason.ordinal());
      data.putInt("TiredTicks", tiredTicks);
      data.putInt("TillStroll", tillStroll);
      data.putInt("CannotSeeFor", cannotSeeFor);
      data.putInt("IgnoringFor", ignoringFor);
      data.putInt("CannotReachFor", cannotReachFor);
      data.putInt("TillIgnore", tillIgnore);
      tag.put("UltimateTargeting", data);
   }

   public void read(CompoundTag tag) {
      // Overrides saved by the previous manager keep working.
      if (tag.hasUUID("UltimateTargetOverride")) targetOverride = tag.getUUID("UltimateTargetOverride");
      if (!tag.contains("UltimateTargeting")) return;
      CompoundTag data = tag.getCompound("UltimateTargeting");
      targetOverride = data.hasUUID("TargetOverride") ? data.getUUID("TargetOverride") : null;
      ignoredTarget = data.hasUUID("IgnoredTarget") ? data.getUUID("IgnoredTarget") : null;
      blockTargetOverride = getPos(data, "Block");
      alternativeTarget = getPos(data, "Alternative");
      distractedPos = getPos(data, "Distracted");
      strollPos = getPos(data, "Stroll");
      center = data.contains("Center") ? new ChunkPos(data.getLong("Center")) : null;
      stationary = data.getBoolean("Stationary");
      stationaryTicks = data.getInt("StationaryTicks");
      runawayAttempts = data.getInt("RunawayAttempts");
      canBeDistracted = data.getBoolean("CanBeDistracted");
      distracted = data.getBoolean("IsDistracted");
      ticksSinceDistracted = data.getInt("TicksSinceDistracted");
      distractedFor = data.getInt("DistractedFor");
      distractionWait = data.getInt("DistractionWait");
      tillShowHole = Math.max(0, data.getInt("TillShowHole"));
      reason = data.contains("Reason") ? DistractionReason.values()[Math.floorMod(data.getInt("Reason"), 4)] : null;
      tiredTicks = data.getInt("TiredTicks");
      tillStroll = data.getInt("TillStroll");
      cannotSeeFor = data.getInt("CannotSeeFor");
      ignoringFor = data.getInt("IgnoringFor");
      cannotReachFor = data.getInt("CannotReachFor");
      tillIgnore = Math.max(1200, data.getInt("TillIgnore"));
   }
}
