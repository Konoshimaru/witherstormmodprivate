package nonamecrackers2.witherstormmod.common;

import net.minecraft.resources.ResourceLocation;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.MobDespawnEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherSicknessTracker;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.accessor.LivingEntityDeathProtectionAccessor;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEffects;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;

@EventBusSubscriber(modid = "witherstormmod")
public final class WitherSicknessEvents {
   private static final double EXPOSURE_RADIUS = 128.0D;
   private static final double EXPOSURE_RADIUS_SQR = EXPOSURE_RADIUS * EXPOSURE_RADIUS;

   // EntityTickEvent fires once for every living entity. Cache the nearby-Storm
   // broadphase per occupied 16x16x16 section and server tick instead of querying
   // the world's entity section storage separately for every mob.
   private static final Map<net.minecraft.world.level.Level, StormQueryCache> STORM_QUERY_CACHE = new WeakHashMap<>();

   private static final class StormQueryCache {
      private final long gameTime;
      private final Map<Long, List<WeakReference<WitherStormEntity>>> bySection = new HashMap<>();

      private StormQueryCache(long gameTime) {
         this.gameTime = gameTime;
      }
   }

   private static boolean isNearStorm(LivingEntity living) {
      net.minecraft.world.level.Level level = living.level();
      long gameTime = level.getGameTime();
      StormQueryCache cache = STORM_QUERY_CACHE.get(level);
      if (cache == null || cache.gameTime != gameTime) {
         cache = new StormQueryCache(gameTime);
         STORM_QUERY_CACHE.put(level, cache);
      }

      BlockPos pos = living.blockPosition();
      int sectionX = SectionPos.blockToSectionCoord(pos.getX());
      int sectionY = SectionPos.blockToSectionCoord(pos.getY());
      int sectionZ = SectionPos.blockToSectionCoord(pos.getZ());
      long key = SectionPos.asLong(sectionX, sectionY, sectionZ);
      List<WeakReference<WitherStormEntity>> storms = cache.bySection.computeIfAbsent(key, ignored -> {
         int minX = SectionPos.sectionToBlockCoord(sectionX);
         int minY = SectionPos.sectionToBlockCoord(sectionY);
         int minZ = SectionPos.sectionToBlockCoord(sectionZ);
         AABB sectionBounds = new AABB(minX, minY, minZ, minX + 16.0D, minY + 16.0D, minZ + 16.0D)
            .inflate(EXPOSURE_RADIUS);
         List<WeakReference<WitherStormEntity>> references = new ArrayList<>();
         for (WitherStormEntity storm : level.getEntitiesOfClass(WitherStormEntity.class, sectionBounds,
               candidate -> candidate.getPhase() > 1)) {
            references.add(new WeakReference<>(storm));
         }
         return references;
      });

      for (WeakReference<WitherStormEntity> reference : storms) {
         WitherStormEntity storm = reference.get();
         if (storm != null && storm.isAlive() && storm.distanceToSqr(living) <= EXPOSURE_RADIUS_SQR) {
            return true;
         }
      }
      return false;
   }

   private static final ResourceLocation BOWELS_DIMENSION =
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "bowels");

   private WitherSicknessEvents() {
   }

   @SubscribeEvent
   public static void onLivingTick(EntityTickEvent.Post event) {
      if (!(event.getEntity() instanceof LivingEntity living)
            || !living.isAlive() || WitherSicknessTracker.isImmune(living)) {
         return;
      }

      if (living.level().isClientSide) {
         return;
      }

      boolean sicknessEnabled = WitherStormModConfig.WITHER_SICKNESS_ENABLED.get();
      boolean inBowels = living.level().dimension().location().equals(BOWELS_DIMENSION);
      boolean nearStorm = sicknessEnabled && (inBowels || isNearStorm(living));

      WitherSicknessTracker.tick(living, nearStorm);
   }

   /** A Storm acquiring a target counts as a sickness exposure contact. */
   @SubscribeEvent
   public static void onStormTarget(LivingChangeTargetEvent event) {
      if (event.getEntity() instanceof WitherStormEntity storm && storm.getPhase() > 1
            && event.getNewAboutToBeSetTarget() instanceof LivingEntity target) {
         WitherSicknessTracker.countContact(target);
      }
   }

   /** Restores the original sickness-after-death option. */
   @SubscribeEvent
   public static void onPlayerClone(PlayerEvent.Clone event) {
      if (!event.isWasDeath()) {
         return;
      }

      Player original = event.getOriginal();
      Player replacement = event.getEntity();
      if (WitherStormModConfig.KEEP_SICKNESS_AFTER_RESPAWN.get()) {
         MobEffectInstance sickness = original.getEffect(WitherStormModEffects.WITHER_SICKNESS);
         if (sickness != null) {
            replacement.addEffect(sickness);
         }
      } else {
         WitherSicknessTracker.resetAfterRespawn(replacement);
      }
   }

   /** Infected or actively curing mobs remain in the world instead of naturally despawning. */
   @SubscribeEvent
   public static void onMobDespawn(MobDespawnEvent event) {
      LivingEntity entity = event.getEntity();
      if (WitherSicknessTracker.isInfected(entity) || WitherSicknessTracker.isBeingCured(entity)) {
         event.setResult(MobDespawnEvent.Result.DENY);
      }
   }

   /** Keeps the sickness effect through the original temporary death-protection window. */
   @SubscribeEvent
   public static void onEffectRemove(MobEffectEvent.Remove event) {
      if (event.getEffect().is(WitherStormModEffects.WITHER_SICKNESS)
            && event.getEntity() instanceof LivingEntityDeathProtectionAccessor accessor
            && accessor.witherstormmod$hasDeathProtection()) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onEffectApplicable(MobEffectEvent.Applicable event) {
      if (event.getEffectInstance().is(WitherStormModEffects.WITHER_SICKNESS)
            && (!WitherStormModConfig.WITHER_SICKNESS_ENABLED.get() || WitherSicknessTracker.isImmune(event.getEntity()))) {
         event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
      }
   }

   /** Golden Apple Stew starts the gradual cure for an infected living entity. */
   @SubscribeEvent
   public static void onCureInteract(PlayerInteractEvent.EntityInteract event) {
      if (!(event.getTarget() instanceof LivingEntity target)
            || !event.getItemStack().is(WitherStormModItems.GOLDEN_APPLE_STEW.get())
            || !WitherSicknessTracker.beginCure(target)) {
         return;
      }
      Player player = event.getEntity();

      if (!target.level().isClientSide && !player.getAbilities().instabuild) {
         ItemStack stack = event.getItemStack();
         stack.shrink(1);
         player.getInventory().add(new ItemStack(Items.BOWL));
      }

      event.setCancellationResult(InteractionResult.sidedSuccess(target.level().isClientSide));
      event.setCanceled(true);
   }
}
