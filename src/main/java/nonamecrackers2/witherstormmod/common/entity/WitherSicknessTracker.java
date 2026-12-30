package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import nonamecrackers2.witherstormmod.common.SickenedEvents;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.init.WitherStormModAttachments;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEffects;
import nonamecrackers2.witherstormmod.common.tags.WitherStormModEntityTags;

/**
 * Server-side Wither Sickness progression. State is stored on the living entity
 * so it survives saves, dimension changes and (for players) death.
 */
public final class WitherSicknessTracker {
   private static final int MIN_DELAY_TICKS = 1_200;
   private static final int AMPLIFIER_DECAY_TICKS = 7_200;
   private static final int CONTACT_DECAY_TICKS = 9_600;
   private static final int EFFECT_DURATION = 12_000;
   private static final int REQUIRED_CONTACTS = 6;
   private static final String INITIALIZED = "Initialized";
   private static final String REQUIRED_PROXIMITY = "RequiredProximityTicks";
   private static final String APPLICATION_DELAY = "ApplicationDelayTicks";
   private static final String CURE_DELAY = "CureDelayTicksRequired";
   private static final String PROXIMITY_MODIFIER = "ProximityModifier";
   private static final String APPLICATION_MODIFIER = "ApplicationModifier";
   private static final String CURE_MODIFIER = "CureModifier";
   private static final String PROXIMITY_TICKS = "ProximityTicks";
   private static final String DELAY_TICKS = "DelayTicks";
   private static final String CONTACTS = "Contacts";
   private static final String TOTAL_INFECTIONS = "TotalInfections";
   private static final String TOTAL_CURES = "TotalCures";
   private static final String AMPLIFIER = "Amplifier";
   private static final String AMPLIFIER_DECAY = "AmplifierDecayTicks";
   private static final String CONTACT_DECAY = "ContactDecayTicks";
   private static final String CURE_TICKS = "CureProgressTicks";
   private static final String INFECTED = "Infected";
   private static final String BEING_CURED = "BeingCured";
   private static final String NEAR_STORM = "NearStorm";

   private WitherSicknessTracker() {
   }

   private static CompoundTag data(LivingEntity entity) {
      CompoundTag tag = entity.getData(WitherStormModAttachments.WITHER_SICKNESS_TRACKER);
      if (!tag.getBoolean(INITIALIZED)) {
         initialize(entity, tag);
         entity.syncData(WitherStormModAttachments.WITHER_SICKNESS_TRACKER);
      }
      return tag;
   }

   private static void initialize(LivingEntity entity, CompoundTag tag) {
      boolean highImmunity = entity.getType().is(WitherStormModEntityTags.HIGH_IMMUNITY);
      int proximity = (highImmunity
         ? WitherStormModConfig.REQUIRED_PROXIMITY_SECONDS.get()
         : WitherStormModConfig.LOW_IMMUNE_REQUIRED_PROXIMITY_SECONDS.get()) * 20;
      int application = (highImmunity
         ? WitherStormModConfig.APPLICATION_DELAY.get()
         : WitherStormModConfig.LOW_IMMUNE_APPLICATION_DELAY.get()) * 20;
      int cure = (highImmunity
         ? WitherStormModConfig.CURE_DELAY.get()
         : WitherStormModConfig.LOW_IMMUNE_CURE_DELAY.get()) * 20;
      int proximityRange = (highImmunity
         ? WitherStormModConfig.PROXIMITY_SECONDS_MODIFIER_MAX.get()
         : WitherStormModConfig.LOW_IMMUNE_PROXIMITY_MODIFIER_MAX.get()) * 20;
      int applicationRange = (highImmunity
         ? WitherStormModConfig.APPLICATION_DELAY_MODIFIER_MAX.get()
         : WitherStormModConfig.LOW_IMMUNE_APPLICATION_MODIFIER_MAX.get()) * 20;
      int cureRange = (highImmunity
         ? WitherStormModConfig.CURE_DELAY_MODIFIER_MAX.get()
         : WitherStormModConfig.LOW_IMMUNE_CURE_DELAY_MODIFIER_MAX.get()) * 20;

      tag.putInt(REQUIRED_PROXIMITY, proximity);
      tag.putInt(APPLICATION_DELAY, application);
      tag.putInt(CURE_DELAY, cure);
      tag.putInt(PROXIMITY_MODIFIER, randomModifier(entity, proximityRange, !highImmunity));
      tag.putInt(APPLICATION_MODIFIER, randomModifier(entity, applicationRange, !highImmunity));
      tag.putInt(CURE_MODIFIER, randomModifier(entity, cureRange, !highImmunity));
      tag.putBoolean(INITIALIZED, true);
   }

   private static int randomModifier(LivingEntity entity, int range, boolean negative) {
      int value = entity.getRandom().nextInt(Math.max(240, range));
      return negative ? -value : value;
   }

   private static boolean immune(LivingEntity entity) {
      return entity.getType().is(WitherStormModEntityTags.WITHER_SICKNESS_IMMUNE);
   }

   private static boolean playerCannotBeInfected(LivingEntity entity) {
      return entity instanceof Player player && (player.isCreative() || player.isSpectator());
   }

   private static int requiredProximity(CompoundTag tag) {
      return Math.max(MIN_DELAY_TICKS, tag.getInt(REQUIRED_PROXIMITY) + tag.getInt(PROXIMITY_MODIFIER));
   }

   private static int applicationDelay(CompoundTag tag) {
      return Math.max(MIN_DELAY_TICKS, tag.getInt(APPLICATION_DELAY) + tag.getInt(APPLICATION_MODIFIER));
   }

   private static int cureDelay(CompoundTag tag) {
      return Math.max(MIN_DELAY_TICKS, tag.getInt(CURE_DELAY) + tag.getInt(CURE_MODIFIER));
   }

   /**
    * Mirrors the original capability's client-side progression. The server remains
    * authoritative for applying/removing the effect; this only advances the synced
    * presentation counters between the server's periodic tracker snapshots.
    */
   public static void tickClient(LivingEntity entity) {
      if (!entity.level().isClientSide || immune(entity) || !entity.isAlive()) {
         return;
      }

      CompoundTag tag = entity.getData(WitherStormModAttachments.WITHER_SICKNESS_TRACKER);
      if (!tag.getBoolean(INITIALIZED)) {
         return;
      }

      int proximity = tag.getInt(PROXIMITY_TICKS);
      int previousProximity = proximity;
      if (tag.getBoolean(NEAR_STORM)) {
         if (proximity < requiredProximity(tag)) {
            proximity++;
         }
      } else {
         if (proximity > 0) {
            proximity--;
         }

         int amplifierDecay = tag.getInt(AMPLIFIER_DECAY) + 1;
         if (amplifierDecay >= AMPLIFIER_DECAY_TICKS) {
            amplifierDecay = 0;
            int amplifier = tag.getInt(AMPLIFIER);
            if (amplifier > 0 && !tag.getBoolean(INFECTED)) {
               tag.putInt(AMPLIFIER, amplifier - 1);
            }
         }
         tag.putInt(AMPLIFIER_DECAY, amplifierDecay);

         int contactDecay = tag.getInt(CONTACT_DECAY) + 1;
         if (contactDecay >= CONTACT_DECAY_TICKS) {
            contactDecay = 0;
            int contacts = tag.getInt(CONTACTS);
            if (contacts > 0) {
               tag.putInt(CONTACTS, contacts - 1);
            }
         }
         tag.putInt(CONTACT_DECAY, contactDecay);
      }
      tag.putInt(PROXIMITY_TICKS, proximity);

      if (previousProximity != proximity && proximity >= requiredProximity(tag) && !tag.getBoolean(INFECTED)) {
         beginInfection(tag);
      }

      if (tag.getBoolean(INFECTED)) {
         int delay = tag.getInt(DELAY_TICKS);
         if (delay < applicationDelay(tag) && !tag.getBoolean(BEING_CURED)) {
            tag.putInt(DELAY_TICKS, ++delay);
         }

         if (tag.getBoolean(BEING_CURED)) {
            int cureTicks = tag.getInt(CURE_TICKS) + 1;
            tag.putInt(CURE_TICKS, cureTicks);
            if (cureTicks >= cureDelay(tag)) {
               cure(entity, tag);
            }
         } else if (tag.getInt(CURE_TICKS) != 0) {
            tag.putInt(CURE_TICKS, 0);
         }
      } else if (tag.getInt(DELAY_TICKS) != 0) {
         tag.putInt(DELAY_TICKS, 0);
      }
   }

   public static void tick(LivingEntity entity, boolean nearStorm) {
      if (entity.level().isClientSide || immune(entity) || !entity.isAlive()) {
         return;
      }

      CompoundTag tag = data(entity);
      boolean changed = tag.getBoolean(NEAR_STORM) != nearStorm;
      tag.putBoolean(NEAR_STORM, nearStorm);

      int proximity = tag.getInt(PROXIMITY_TICKS);
      int previousProximity = proximity;
      if (nearStorm) {
         if (proximity < requiredProximity(tag)) {
            proximity++;
         }
      } else {
         if (proximity > 0) {
            proximity--;
         }

         int amplifierDecay = tag.getInt(AMPLIFIER_DECAY) + 1;
         if (amplifierDecay >= AMPLIFIER_DECAY_TICKS) {
            amplifierDecay = 0;
            int amplifier = tag.getInt(AMPLIFIER);
            if (amplifier > 0 && !tag.getBoolean(INFECTED)) {
               tag.putInt(AMPLIFIER, amplifier - 1);
               changed = true;
            }
         }
         tag.putInt(AMPLIFIER_DECAY, amplifierDecay);

         int contactDecay = tag.getInt(CONTACT_DECAY) + 1;
         if (contactDecay >= CONTACT_DECAY_TICKS) {
            contactDecay = 0;
            int contacts = tag.getInt(CONTACTS);
            if (contacts > 0) {
               tag.putInt(CONTACTS, contacts - 1);
               changed = true;
            }
         }
         tag.putInt(CONTACT_DECAY, contactDecay);
      }
      tag.putInt(PROXIMITY_TICKS, proximity);

      if (previousProximity != proximity && proximity >= requiredProximity(tag) && !tag.getBoolean(INFECTED)) {
         beginInfection(tag);
         changed = true;
      }

      if (tag.getBoolean(INFECTED)) {
         int delay = tag.getInt(DELAY_TICKS);
         int previousDelay = delay;
         if (delay < applicationDelay(tag) && !tag.getBoolean(BEING_CURED)) {
            delay++;
            tag.putInt(DELAY_TICKS, delay);
         }

         if (delay >= applicationDelay(tag) && delay != previousDelay && !tag.getBoolean(BEING_CURED)) {
            applyInfection(entity, tag);
            changed = true;
         }

         if (WitherStormModConfig.WITHER_SICKNESS_ENABLED.get() && delay >= applicationDelay(tag) && !tag.getBoolean(BEING_CURED)) {
            MobEffectInstance effect = entity.getEffect(WitherStormModEffects.WITHER_SICKNESS);
            if (effect != null && effect.getDuration() < 7_200) {
               entity.addEffect(new MobEffectInstance(WitherStormModEffects.WITHER_SICKNESS,
                  EFFECT_DURATION, effect.getAmplifier(), false, false, true));
               changed = true;
            }
         }

         if (!entity.hasEffect(WitherStormModEffects.WITHER_SICKNESS)
               && delay >= applicationDelay(tag) && !tag.getBoolean(BEING_CURED)) {
            tag.putBoolean(INFECTED, false);
            tag.putInt(PROXIMITY_TICKS, 0);
            changed = true;
         }

         if (tag.getBoolean(BEING_CURED)) {
            int cureTicks = tag.getInt(CURE_TICKS) + 1;
            tag.putInt(CURE_TICKS, cureTicks);
            if (cureTicks >= cureDelay(tag)) {
               cure(entity, tag);
               changed = true;
            }
         } else if (tag.getInt(CURE_TICKS) != 0) {
            tag.putInt(CURE_TICKS, 0);
            changed = true;
         }
      } else if (tag.getInt(DELAY_TICKS) != 0) {
         tag.putInt(DELAY_TICKS, 0);
         changed = true;
      }

      if (changed || entity.tickCount % 120 == 0) {
         entity.syncData(WitherStormModAttachments.WITHER_SICKNESS_TRACKER);
      }
   }

   private static void beginInfection(CompoundTag tag) {
      tag.putBoolean(INFECTED, true);
      tag.putBoolean(BEING_CURED, false);
      tag.putInt(CURE_TICKS, 0);
   }

   private static int infectionAmplifier(LivingEntity entity, CompoundTag tag) {
      int base = tag.getInt(AMPLIFIER);
      return Math.max(0, base + (SickenedEvents.canBecomeSickenedFromWitherSickness(entity.getType()) ? 5 : 0));
   }

   private static void applyInfection(LivingEntity entity, CompoundTag tag) {
      if (!WitherStormModConfig.WITHER_SICKNESS_ENABLED.get() || tag.getBoolean(BEING_CURED) || immune(entity) || playerCannotBeInfected(entity)) {
         return;
      }
      int amplifier = infectionAmplifier(entity, tag);
      entity.addEffect(new MobEffectInstance(WitherStormModEffects.WITHER_SICKNESS,
         EFFECT_DURATION, amplifier, false, false, true));
      tag.putInt(TOTAL_INFECTIONS, tag.getInt(TOTAL_INFECTIONS) + 1);
      if (WitherStormModConfig.INCREASE_AMPLIFIER.get()) {
         tag.putInt(AMPLIFIER, tag.getInt(AMPLIFIER) + 1);
      }
   }

   public static void countContact(LivingEntity entity) {
      if (entity.level().isClientSide || immune(entity) || !WitherStormModConfig.WITHER_SICKNESS_ENABLED.get()) {
         return;
      }
      CompoundTag tag = data(entity);
      int contacts = tag.getInt(CONTACTS) + 1;
      tag.putInt(CONTACTS, contacts);
      if (contacts > WitherStormModConfig.REQUIRED_CONTACTS.get()) {
         beginInfection(tag);
      }
      entity.syncData(WitherStormModAttachments.WITHER_SICKNESS_TRACKER);
   }

   /** Starts infection progression directly, as used by the original admin command. */
   public static boolean beginInfection(LivingEntity entity) {
      if (entity.level().isClientSide || immune(entity)) {
         return false;
      }
      CompoundTag tag = data(entity);
      if (tag.getBoolean(INFECTED)) {
         return false;
      }
      beginInfection(tag);
      entity.syncData(WitherStormModAttachments.WITHER_SICKNESS_TRACKER);
      return true;
   }

   /** Re-rolls the three exposure/application/cure modifiers using the configured immunity profile. */
   public static boolean randomizeModifiers(LivingEntity entity) {
      if (entity.level().isClientSide || immune(entity)) {
         return false;
      }
      CompoundTag tag = data(entity);
      initialize(entity, tag);
      entity.syncData(WitherStormModAttachments.WITHER_SICKNESS_TRACKER);
      return true;
   }

   public static int getDelayTicks(LivingEntity entity) {
      return data(entity).getInt(DELAY_TICKS);
   }

   public static int getApplicationDelay(LivingEntity entity) {
      return applicationDelay(data(entity));
   }

   public static int getCureDelay(LivingEntity entity) {
      return cureDelay(data(entity));
   }

   public static int getCureDelayTicks(LivingEntity entity) {
      return data(entity).getInt(CURE_TICKS);
   }

   /** Applies the original non-persistent sickness state reset after a player death. */
   public static void resetAfterRespawn(LivingEntity entity) {
       if (entity.level().isClientSide) {
           return;
       }
       CompoundTag tag = data(entity);
       tag.putBoolean(INFECTED, false);
       tag.putBoolean(BEING_CURED, false);
       tag.putInt(PROXIMITY_TICKS, 0);
       tag.putInt(CONTACTS, 0);
       tag.putInt(CONTACT_DECAY, 0);
       tag.putInt(DELAY_TICKS, 0);
       tag.putInt(CURE_TICKS, 0);
       entity.syncData(WitherStormModAttachments.WITHER_SICKNESS_TRACKER);
   }

   public static boolean beginCure(LivingEntity entity) {
      if (entity.level().isClientSide || immune(entity)) {
         return false;
      }
      CompoundTag tag = data(entity);
      if (!tag.getBoolean(INFECTED) || tag.getBoolean(BEING_CURED)) {
         return false;
      }
      tag.putBoolean(BEING_CURED, true);
      entity.syncData(WitherStormModAttachments.WITHER_SICKNESS_TRACKER);
      return true;
   }

   public static boolean isInfected(LivingEntity entity) {
      return !immune(entity) && data(entity).getBoolean(INFECTED);
   }

   public static boolean isBeingCured(LivingEntity entity) {
      return !immune(entity) && data(entity).getBoolean(BEING_CURED);
   }

   public static boolean isImmune(LivingEntity entity) {
      return immune(entity);
   }

   /** Mirrors the original capability cure() call made for nearby entities when the Storm dies. */
   public static void cureFromStormDeath(LivingEntity entity) {
      if (entity.level().isClientSide || immune(entity)) return;
      CompoundTag tag = data(entity);
      if (!tag.getBoolean(INFECTED)) return;
      cure(entity, tag);
      entity.syncData(WitherStormModAttachments.WITHER_SICKNESS_TRACKER);
   }

   private static void cure(LivingEntity entity, CompoundTag tag) {
      entity.removeEffect(WitherStormModEffects.WITHER_SICKNESS);
      tag.putBoolean(INFECTED, false);
      tag.putBoolean(BEING_CURED, false);
      tag.putInt(PROXIMITY_TICKS, 0);
      tag.putInt(DELAY_TICKS, 0);
      tag.putInt(CURE_TICKS, 0);
      tag.putInt(TOTAL_CURES, tag.getInt(TOTAL_CURES) + 1);
   }

}
