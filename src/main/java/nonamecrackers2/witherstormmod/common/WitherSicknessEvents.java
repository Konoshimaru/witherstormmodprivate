package nonamecrackers2.witherstormmod.common;

import net.minecraft.resources.ResourceLocation;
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
         WitherSicknessTracker.tickClient(living);
         return;
      }

      boolean sicknessEnabled = WitherStormModConfig.WITHER_SICKNESS_ENABLED.get();
      boolean inBowels = living.level().dimension().location().equals(BOWELS_DIMENSION);
      boolean nearStorm = sicknessEnabled && (inBowels || living.level().getEntitiesOfClass(
            WitherStormEntity.class,
            living.getBoundingBox().inflate(EXPOSURE_RADIUS),
            storm -> storm.getPhase() > 1
               && storm.distanceToSqr(living) <= EXPOSURE_RADIUS * EXPOSURE_RADIUS)
         .stream().findAny().isPresent());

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
