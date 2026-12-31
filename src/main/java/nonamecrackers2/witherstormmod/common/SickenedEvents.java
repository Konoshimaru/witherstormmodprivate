package nonamecrackers2.witherstormmod.common;

import java.util.UUID;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.entity.npc.VillagerDataHolder;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.RegistryOps;
import com.mojang.serialization.Dynamic;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.village.ReputationEventType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherSickened;
import nonamecrackers2.witherstormmod.common.entity.SickenedVillager;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEffects;
import nonamecrackers2.witherstormmod.common.util.AdvancementHelper;
import nonamecrackers2.witherstormmod.common.world.tainting.MobConversionReloadListener;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

@EventBusSubscriber(modid = "witherstormmod")
public class SickenedEvents {
   private static final String TIMER = WitherSickened.CURE_TIMER_KEY;
   private static final String ORIGINAL_TYPE = "witherstormmod_original_entity_type";
   private static final String CURE_OWNER = "witherstormmod_cure_owner";
   /**
    * Preserves common noncombat entity state across Sickened conversion and cure.
    * Entity identity, position, passengers and unrelated persistent NBT stay under
    * the normal convertTo lifecycle and are deliberately not copied here.
    */
   private static void copyCommonMobState(Mob source, Mob target) {
      target.setCustomName(source.getCustomName());
      target.setCustomNameVisible(source.isCustomNameVisible());
      target.setInvulnerable(source.isInvulnerable());
      target.setNoGravity(source.isNoGravity());
      target.setSilent(source.isSilent());
      target.setNoAi(source.isNoAi());
      target.setYBodyRot(source.yBodyRot);
      target.setYHeadRot(source.getYHeadRot());

      if (source.isPersistenceRequired()) {
         target.setPersistenceRequired();
      }

      if (source instanceof AgeableMob from && target instanceof AgeableMob to) {
         to.setAge(from.getAge());
      }
   }

   /** Preserves remaining health only when a living Sickened mob is cured. */
   private static void copyRemainingHealth(Mob source, Mob target) {
      if (source.isAlive()) {
         target.setHealth(Math.min(source.getHealth(), target.getMaxHealth()));
      }
   }

   /**
    * Copies villager identity and trading data without reloading unrelated entity NBT.
    * Zombie Villager only exposes setters for its stored offers and gossip, so its
    * serialized data is read narrowly for those fields when converting to a Villager.
    */
   private static void copyVillagerState(Mob source, Mob target) {
      if (source instanceof VillagerDataHolder from && target instanceof VillagerDataHolder to) {
         to.setVillagerData(from.getVillagerData());
      }

      if (source instanceof Villager from && target instanceof Villager to) {
         to.setOffers(from.getOffers().copy());
         to.setGossips(from.getGossips().store(NbtOps.INSTANCE));
         to.setVillagerXp(from.getVillagerXp());
      } else if (source instanceof ZombieVillager from && target instanceof Villager to) {
         CompoundTag saved = from.saveWithoutId(new CompoundTag());
         Tag gossips = saved.get("Gossips");
         if (gossips != null) {
            to.getGossips().update(new Dynamic<>(NbtOps.INSTANCE, gossips));
         }

         Tag offers = saved.get("Offers");
         if (offers != null) {
            MerchantOffers.CODEC.parse(RegistryOps.create(NbtOps.INSTANCE, from.registryAccess()), offers)
               .result().ifPresent(to::setOffers);
         }
         to.setVillagerXp(from.getVillagerXp());
      } else if (source instanceof Villager from && target instanceof ZombieVillager to) {
         to.setTradeOffers(from.getOffers().copy());
         to.setGossips(from.getGossips().store(NbtOps.INSTANCE));
         to.setVillagerXp(from.getVillagerXp());
      }
   }

   /** Copies tame ownership and sitting state without reloading unrelated entity NBT. */
   private static void copyTameableState(TamableAnimal source, TamableAnimal target) {
      target.setTame(source.isTame(), false);
      target.setOwnerUUID(source.isTame() ? source.getOwnerUUID() : null);
      target.setInSittingPose(source.isInSittingPose());
   }

   /**
    * Cat and Wolf keep their vanilla collar colour in a private entity-data field.
    * Feeding only that one saved field through the public entity data reader updates
    * the colour without reloading UUID, position, health, ownership or other NBT.
    */
   private static void copyCollarColor(DyeColor color, Mob target) {
      CompoundTag colorData = new CompoundTag();
      colorData.putByte("CollarColor", (byte)color.getId());
      target.readAdditionalSaveData(colorData);
   }

   /** Copies Wolf collar colour without losing its independent anger state. */
   private static void copyWolfCollarColor(Wolf source, Wolf target) {
      int angerTime = source.getRemainingPersistentAngerTime();
      UUID angerTarget = source.getPersistentAngerTarget();
      copyCollarColor(source.getCollarColor(), target);
      target.setRemainingPersistentAngerTime(angerTime);
      target.setPersistentAngerTarget(angerTarget);
   }

   /**
    * Preserves native species identity across conversion without replacing entity NBT.
    * Variant and owner data are applied after the narrow collar-data read so that
    * the reader cannot reset state that is unrelated to the collar.
    */
   private static void copySpeciesState(Mob source, Mob target) {
      if (source instanceof Wolf from && target instanceof Wolf to) {
         copyWolfCollarColor(from, to);
         to.setVariant(from.getVariant());
         copyTameableState(from, to);
      } else if (source instanceof Cat from && target instanceof Cat to) {
         copyCollarColor(from.getCollarColor(), to);
         to.setVariant(from.getVariant());
         copyTameableState(from, to);
      } else if (source instanceof Parrot from && target instanceof Parrot to) {
         to.setVariant(from.getVariant());
         copyTameableState(from, to);
      } else if (source instanceof Phantom from && target instanceof Phantom to) {
         to.setPhantomSize(from.getPhantomSize());
      }
   }

   @SuppressWarnings("unchecked")
   private static EntityType<? extends Mob> sickenedOf(EntityType<?> type) {
      EntityType<?> configured = MobConversionReloadListener.INSTANCE.getConvertedType(type);
      if (configured != null) {
         return (EntityType<? extends Mob>)configured;
      }
      if (type == EntityType.ZOMBIE || type == EntityType.HUSK || type == EntityType.DROWNED) return WitherStormModEntityTypes.SICKENED_ZOMBIE.get();
      if (type == EntityType.SKELETON || type == EntityType.STRAY) return WitherStormModEntityTypes.SICKENED_SKELETON.get();
      if (type == EntityType.SPIDER) return WitherStormModEntityTypes.SICKENED_SPIDER.get();
      if (type == EntityType.CREEPER) return WitherStormModEntityTypes.SICKENED_CREEPER.get();
      if (type == EntityType.COW) return WitherStormModEntityTypes.SICKENED_COW.get();
      if (type == EntityType.PIG) return WitherStormModEntityTypes.SICKENED_PIG.get();
      if (type == EntityType.CHICKEN) return WitherStormModEntityTypes.SICKENED_CHICKEN.get();
      if (type == EntityType.VILLAGER) return WitherStormModEntityTypes.SICKENED_VILLAGER.get();
      if (type == EntityType.PHANTOM) return WitherStormModEntityTypes.SICKENED_PHANTOM.get();
      if (type == EntityType.PARROT) return WitherStormModEntityTypes.SICKENED_PARROT.get();
      if (type == EntityType.WOLF) return WitherStormModEntityTypes.SICKENED_WOLF.get();
      if (type == EntityType.CAT) return WitherStormModEntityTypes.SICKENED_CAT.get();
      if (type == EntityType.MOOSHROOM) return WitherStormModEntityTypes.SICKENED_MUSHROOM_COW.get();
      if (type == EntityType.BEE) return WitherStormModEntityTypes.SICKENED_BEE.get();
      if (type == EntityType.PILLAGER) return WitherStormModEntityTypes.SICKENED_PILLAGER.get();
      if (type == EntityType.VINDICATOR) return WitherStormModEntityTypes.SICKENED_VINDICATOR.get();
      if (type == EntityType.IRON_GOLEM) return WitherStormModEntityTypes.SICKENED_IRON_GOLEM.get();
      if (type == EntityType.SNOW_GOLEM) return WitherStormModEntityTypes.SICKENED_SNOW_GOLEM.get();
      return null;
   }

   public static boolean canBecomeSickened(EntityType<?> type) {
      return sickenedOf(type) != null;
   }

   /** Whether the original data rules allow this species to become Sickened from Wither Sickness. */
   public static boolean canBecomeSickenedFromWitherSickness(EntityType<?> type) {
      return MobConversionReloadListener.INSTANCE.canConvertFromWitherSickness(type);
   }

   @SuppressWarnings("unchecked")
   private static EntityType<? extends Mob> originalOf(Mob mob) {
      String originalType = mob.getPersistentData().getString(ORIGINAL_TYPE);
      if (!originalType.isEmpty()) {
         ResourceLocation id = ResourceLocation.tryParse(originalType);
         if (id != null) {
            EntityType<?> stored = MobConversionReloadListener.INSTANCE
               .getOriginalType(mob.getType(), id);
            if (stored != null) {
               return (EntityType<? extends Mob>)stored;
            }
         }
      }
      return originalOf(mob.getType());
   }

   private static EntityType<? extends Mob> originalOf(EntityType<?> type) {
      if (type == WitherStormModEntityTypes.SICKENED_ZOMBIE.get()) return EntityType.ZOMBIE;
      if (type == WitherStormModEntityTypes.SICKENED_SKELETON.get()) return EntityType.SKELETON;
      if (type == WitherStormModEntityTypes.SICKENED_SPIDER.get()) return EntityType.SPIDER;
      if (type == WitherStormModEntityTypes.SICKENED_CREEPER.get()) return EntityType.CREEPER;
      if (type == WitherStormModEntityTypes.SICKENED_COW.get()) return EntityType.COW;
      if (type == WitherStormModEntityTypes.SICKENED_PIG.get()) return EntityType.PIG;
      if (type == WitherStormModEntityTypes.SICKENED_CHICKEN.get()) return EntityType.CHICKEN;
      if (type == WitherStormModEntityTypes.SICKENED_VILLAGER.get()) return EntityType.VILLAGER;
      if (type == WitherStormModEntityTypes.SICKENED_PHANTOM.get()) return EntityType.PHANTOM;
      if (type == WitherStormModEntityTypes.SICKENED_PARROT.get()) return EntityType.PARROT;
      if (type == WitherStormModEntityTypes.SICKENED_WOLF.get()) return EntityType.WOLF;
      if (type == WitherStormModEntityTypes.SICKENED_CAT.get()) return EntityType.CAT;
      if (type == WitherStormModEntityTypes.SICKENED_MUSHROOM_COW.get()) return EntityType.MOOSHROOM;
      if (type == WitherStormModEntityTypes.SICKENED_BEE.get()) return EntityType.BEE;
      if (type == WitherStormModEntityTypes.SICKENED_PILLAGER.get()) return EntityType.PILLAGER;
      if (type == WitherStormModEntityTypes.SICKENED_VINDICATOR.get()) return EntityType.VINDICATOR;
      if (type == WitherStormModEntityTypes.SICKENED_IRON_GOLEM.get()) return EntityType.IRON_GOLEM;
      if (type == WitherStormModEntityTypes.SICKENED_SNOW_GOLEM.get()) return EntityType.SNOW_GOLEM;
      return null;
   }

   /** A mob killed by a sickened mob rises as its sickened form. */
   /** Original: sickened mobs never turn on a Withered Symbiont, even when its spells hit them. */
   @SubscribeEvent
   public static void protectSymbiont(net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent event) {
      if (event.getEntity() instanceof WitherSickened
            && event.getNewAboutToBeSetTarget() instanceof nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onDeath(LivingDeathEvent event) {
      if (event.getEntity().level().isClientSide
            || !(event.getSource().getEntity() instanceof WitherSickened
               || event.getSource().getEntity() instanceof nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity)
            || !(event.getEntity() instanceof Mob victim)) return;
      if (convertToSickened(victim) != null) {
         event.setCanceled(true);
         ((Mob) event.getSource().getEntity()).heal(8.0F);
      }
   }

   /** Turns a mob into its Sickened form, or returns null if it has none. */
   @javax.annotation.Nullable
   public static Mob convertToSickened(Mob victim) {
      EntityType<?> originalType = victim.getType();
      EntityType<? extends Mob> type = sickenedOf(originalType);
      if (type == null) return null;
      Mob converted = victim.convertTo(type, true);
      if (converted != null) {
         copyCommonMobState(victim, converted);
         copyVillagerState(victim, converted);
         copySpeciesState(victim, converted);
         ResourceLocation originalId = BuiltInRegistries.ENTITY_TYPE.getKey(originalType);
         if (originalId != null) {
            converted.getPersistentData().putString(ORIGINAL_TYPE, originalId.toString());
         }
         converted.playSound(WitherStormModSoundEvents.MOB_INFECTED.get());
      }
      return converted;
   }

   @SubscribeEvent
   public static void onTarget(LivingChangeTargetEvent event) {
      if (event.getEntity() instanceof WitherSickened
            && (event.getNewAboutToBeSetTarget() instanceof WitherSickened
               || event.getNewAboutToBeSetTarget() instanceof WitherStormEntity
               || event.getNewAboutToBeSetTarget() instanceof WitheredSymbiontEntity)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onEffect(MobEffectEvent.Applicable event) {
      if (event.getEntity() instanceof WitherSickened
            && (event.getEffectInstance().is(MobEffects.WITHER)
               || event.getEffectInstance().is(WitherStormModEffects.WITHER_SICKNESS))) {
         event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
      }
   }

   @SubscribeEvent
   public static void onInteract(PlayerInteractEvent.EntityInteract event) {
      ItemStack stack = event.getItemStack();
      if (!(event.getTarget() instanceof Mob mob) || !(mob instanceof WitherSickened)
            || !stack.is(WitherStormModItems.GOLDEN_APPLE_STEW.get())) return;
      if (!mob.level().isClientSide && !mob.getPersistentData().contains(TIMER)) {
         int time = mob.getRandom().nextInt(2401) + 3600;
         mob.getPersistentData().putInt(TIMER, time);
         if (mob instanceof SickenedVillager villager) {
            villager.setConverting(true);
         }
         mob.getPersistentData().putUUID(CURE_OWNER, event.getEntity().getUUID());
         mob.setPersistenceRequired();
         mob.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, time, 0));
         mob.playSound(SoundEvents.ZOMBIE_VILLAGER_CURE);
         if (!event.getEntity().getAbilities().instabuild) {
            stack.shrink(1);
            event.getEntity().getInventory().add(new ItemStack(Items.BOWL));
         }
      }
      event.setCancellationResult(InteractionResult.sidedSuccess(mob.level().isClientSide));
      event.setCanceled(true);
   }

   @SubscribeEvent
   public static void onTick(EntityTickEvent.Post event) {
      if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide || !mob.isAlive()
            || !mob.getPersistentData().contains(TIMER)) return;
      if (mob instanceof SickenedVillager villager) {
         villager.setConverting(true);
      }
      int time = mob.getPersistentData().getInt(TIMER) - 1;
      mob.getPersistentData().putInt(TIMER, time);
      if (time > 0) return;
      EntityType<? extends Mob> type = originalOf(mob);
      if (type == null) return;
      UUID cureOwner = mob.getPersistentData().hasUUID(CURE_OWNER)
         ? mob.getPersistentData().getUUID(CURE_OWNER) : null;
      Mob cured = mob.convertTo(type, true);
      if (cured != null) {
         copyCommonMobState(mob, cured);
         copyRemainingHealth(mob, cured);
         copyVillagerState(mob, cured);
         copySpeciesState(mob, cured);
         if (cureOwner != null && mob.level() instanceof ServerLevel serverLevel) {
            ServerPlayer player = serverLevel.getServer().getPlayerList().getPlayer(cureOwner);
            if (player != null) {
               if (cured instanceof Villager villager) {
                  serverLevel.onReputationEvent(ReputationEventType.ZOMBIE_VILLAGER_CURED, player, villager);
               }
               AdvancementHelper.award(player, "main/cured_sickened_mob", "cured_sickened_mob");
            }
         }
         cured.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
         cured.playSound(WitherStormModSoundEvents.MOB_CURED.get());
      }
   }

   /**
    * Restores a nearby Sickened mob when its Wither Storm dies, following the original
    * WitherSickened.cure(ServerLevel) lifecycle through this port's conversion helpers.
    */
   public static boolean cureFromStormDeath(Mob mob) {
      if (mob.level().isClientSide || !(mob instanceof WitherSickened)) return false;

      EntityType<? extends Mob> originalType = originalOf(mob);
      if (originalType == null) return false;

      UUID cureOwner = mob.getPersistentData().hasUUID(CURE_OWNER)
         ? mob.getPersistentData().getUUID(CURE_OWNER) : null;
      Mob cured = mob.convertTo(originalType, true);
      if (cured == null) return false;

      copyCommonMobState(mob, cured);
      copyRemainingHealth(mob, cured);
      copyVillagerState(mob, cured);
      copySpeciesState(mob, cured);
      cured.getPersistentData().remove(ORIGINAL_TYPE);
      cured.getPersistentData().remove(TIMER);
      cured.getPersistentData().remove(CURE_OWNER);
      cured.removeEffect(WitherStormModEffects.WITHER_SICKNESS);
      cured.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
      cured.playSound(WitherStormModSoundEvents.MOB_CURED.get());

      if (cureOwner != null && cured.level() instanceof ServerLevel serverLevel) {
         ServerPlayer player = serverLevel.getServer().getPlayerList().getPlayer(cureOwner);
         if (player != null) {
            if (cured instanceof Villager villager) {
               serverLevel.onReputationEvent(ReputationEventType.ZOMBIE_VILLAGER_CURED, player, villager);
            }
            AdvancementHelper.award(player, "main/cured_sickened_mob", "cured_sickened_mob");
         }
      }
      return true;
   }
}
