package nonamecrackers2.witherstormmod.common;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherSickened;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEffects;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.util.AdvancementHelper;
import nonamecrackers2.witherstormmod.common.world.tainting.MobConversionReloadListener;

@EventBusSubscriber(modid = "witherstormmod")
public final class SickenedEvents {
   private static final String TIMER = "witherstormmod_cure_time";
   private static final String ORIGINAL_TYPE = "witherstormmod_original_entity_type";
   private static final String ORIGINAL_DATA = "witherstormmod_original_entity_data";
   private static final String CURE_OWNER = "witherstormmod_cure_owner";

   private SickenedEvents() {
   }

   @SuppressWarnings("unchecked")
   private static EntityType<? extends Mob> sickenedOf(EntityType<?> type) {
      EntityType<?> configured = MobConversionReloadListener.INSTANCE.getConvertedType(type);
      if (configured != null) {
         return (EntityType<? extends Mob>)configured;
      }
      if (type == EntityType.ZOMBIE || type == EntityType.HUSK || type == EntityType.DROWNED) return WitherStormModEntityTypes.SICKENED_ZOMBIE.get();
      if (type == EntityType.ZOMBIE_VILLAGER) return WitherStormModEntityTypes.SICKENED_VILLAGER.get();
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
      if (type == EntityType.GOAT) return WitherStormModEntityTypes.SICKENED_GOAT.get();
      return null;
   }

   public static boolean canBecomeSickened(EntityType<?> type) {
      return sickenedOf(type) != null;
   }

   public static boolean canBecomeSickenedFromWitherSickness(EntityType<?> type) {
      return MobConversionReloadListener.INSTANCE.canConvertFromWitherSickness(type);
   }

   @SuppressWarnings("unchecked")
   private static EntityType<? extends Mob> originalOf(Mob mob) {
      String storedId = mob.getPersistentData().getString(ORIGINAL_TYPE);
      if (!storedId.isEmpty()) {
         ResourceLocation id = ResourceLocation.tryParse(storedId);
         if (id != null) {
            EntityType<?> stored = BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
            if (stored != null) {
               return (EntityType<? extends Mob>)stored;
            }
         }
      }
      return originalOf(mob.getType());
   }

   @SuppressWarnings("unchecked")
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
      if (type == WitherStormModEntityTypes.SICKENED_GOAT.get()) return EntityType.GOAT;
      return null;
   }

   private static CompoundTag captureOriginalData(Mob mob) {
      CompoundTag data = mob.saveWithoutId(new CompoundTag());
      // The target entity is recreated at its current position with a fresh UUID.
      // Keep the species-specific payload (villager data/trades, variants, etc.).
      data.remove("Pos");
      data.remove("Motion");
      data.remove("Rotation");
      data.remove("UUID");
      data.remove("UUIDMost");
      data.remove("UUIDLeast");
      data.remove("Dimension");
      data.remove("PortalCooldown");
      data.remove("Passengers");
      data.remove("Leash");
      data.remove("RootVehicle");
      return data;
   }

   private static boolean convertToSickened(Mob victim, EntityType<? extends Mob> targetType, boolean fromSickness, Entity source) {
      ResourceLocation originalId = BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType());
      if (originalId == null) {
         return false;
      }
      CompoundTag originalData = captureOriginalData(victim);
      Mob converted = victim.convertTo(targetType, false);
      if (converted == null) {
         return false;
      }
      converted.getPersistentData().putString(ORIGINAL_TYPE, originalId.toString());
      converted.getPersistentData().put(ORIGINAL_DATA, originalData);
      if (converted instanceof SickenedVillager sickenedVillager) {
         sickenedVillager.readOriginalVillagerData(originalData);
      }
      converted.playSound(WitherStormModSoundEvents.MOB_INFECTED.get());
      if (!fromSickness && source instanceof Mob attacker) {
         int heal = ((WitherSickened)attacker).getInfectedHealAmount();
         if (heal > 0) {
            attacker.heal((float)heal);
         }
      }
      return true;
   }

   /** Converts a mob only when a Sickened creature actually kills it. */
   @SubscribeEvent
   public static void onDeath(LivingDeathEvent event) {
      if (event.getEntity().level().isClientSide
            || !(event.getSource().getEntity() instanceof Mob attacker)
            || !(attacker instanceof WitherSickened sickenedAttacker)
            || !(event.getEntity() instanceof Mob victim)
            || !sickenedAttacker.sickenedCanAttack(victim)) {
         return;
      }

      EntityType<? extends Mob> targetType = sickenedOf(victim.getType());
      if (targetType != null && convertToSickened(victim, targetType, false, attacker)) {
         event.setCanceled(true);
      }
   }

   /** Applies the original weaponless Wither touch and blocks allied projectiles from hurting Sickened mobs. */
   @SubscribeEvent
   public static void onDamage(LivingDamageEvent.Pre event) {
      Entity direct = event.getSource().getDirectEntity();
      if (event.getEntity() instanceof WitherSickened
            && (direct instanceof AbstractHurtingProjectile || direct instanceof AbstractArrow)
            && direct instanceof Projectile projectile
            && projectile.getOwner() instanceof WitherSickened) {
         event.setNewDamage(0.0F);
         return;
      }

      if (event.getSource().getEntity() instanceof Mob attacker
            && attacker instanceof WitherSickened sickenedAttacker
            && direct == attacker
            && sickenedAttacker.sickenedCanAttack(event.getEntity())
            && attacker.getMainHandItem().isEmpty()) {
         int duration = 120 * (int)attacker.level()
            .getCurrentDifficultyAt(attacker.blockPosition()).getEffectiveDifficulty();
         if (duration > 0) {
            event.getEntity().addEffect(new MobEffectInstance(MobEffects.WITHER, duration), attacker);
         }
      }
   }

   @SubscribeEvent
   public static void onTarget(LivingChangeTargetEvent event) {
      if (event.getEntity() instanceof WitherSickened
            && (event.getNewAboutToBeSetTarget() instanceof WitherSickened
               || event.getNewAboutToBeSetTarget() instanceof WitherStormEntity
               || event.getNewAboutToBeSetTarget() instanceof WitheredSymbiontEntity
               || event.getNewAboutToBeSetTarget() instanceof nonamecrackers2.witherstormmod.common.entity.TentacleEntity
               || event.getNewAboutToBeSetTarget() instanceof nonamecrackers2.witherstormmod.common.entity.WitherStormHeadEntity)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onEffect(MobEffectEvent.Applicable event) {
      if (event.getEntity() instanceof WitherSickened
            && (event.getEffectInstance().is(MobEffects.WITHER)
               || event.getEffectInstance().is(WitherStormModEffects.WITHER_SICKNESS.get()))) {
         event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
      }
   }

   @SubscribeEvent
   public static void onInteract(PlayerInteractEvent.EntityInteract event) {
      ItemStack stack = event.getItemStack();
      if (!(event.getTarget() instanceof Mob mob) || !(mob instanceof WitherSickened)
            || !stack.is(WitherStormModItems.GOLDEN_APPLE_STEW.get())) {
         return;
      }

      if (originalOf(mob) == null) {
         event.setCancellationResult(InteractionResult.CONSUME);
         event.setCanceled(true);
         return;
      }

      CompoundTag data = mob.getPersistentData();
      if (!mob.level().isClientSide && !data.contains(TIMER)) {
         int time = mob.getRandom().nextInt(2401) + 3600;
         data.putInt(TIMER, time);
         data.putUUID(CURE_OWNER, event.getEntity().getUUID());
         mob.setPersistenceRequired();
         mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, time, 0));
         mob.playSound(SoundEvents.ZOMBIE_VILLAGER_CURE);
         if (!event.getEntity().getAbilities().instabuild) {
            stack.shrink(1);
            event.getEntity().getInventory().add(new ItemStack(Items.BOWL));
         }
      }

      event.setCancellationResult(InteractionResult.sidedSuccess(mob.level().isClientSide));
      event.setCanceled(true);
   }

   /** The original cure progresses slowly, with occasional extra progress around beds. */
   private static int conversionProgress(Mob mob) {
      int progress = 1;
      if (mob.getRandom().nextFloat() < 0.01F) {
         int bedsFound = 0;
         BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
         int minX = mob.getBlockX() - 4;
         int maxX = mob.getBlockX() + 4;
         int minY = mob.getBlockY() - 4;
         int maxY = mob.getBlockY() + 4;
         int minZ = mob.getBlockZ() - 4;
         int maxZ = mob.getBlockZ() + 4;
         for (int x = minX; x < maxX && bedsFound < 14; x++) {
            for (int y = minY; y < maxY && bedsFound < 14; y++) {
               for (int z = minZ; z < maxZ && bedsFound < 14; z++) {
                  if (mob.level().getBlockState(pos.set(x, y, z)).is(Blocks.HAY_BLOCK)
                        || mob.level().getBlockState(pos).getBlock() instanceof BedBlock) {
                     if (mob.getRandom().nextFloat() < 0.3F) {
                        progress++;
                     }
                     bedsFound++;
                  }
               }
            }
         }
      }
      return progress;
   }

   private static void cure(Mob sickened, ServerLevel level) {
      EntityType<? extends Mob> originalType = originalOf(sickened);
      if (originalType == null) {
         return;
      }

      CompoundTag persistent = sickened.getPersistentData();
      CompoundTag originalData = persistent.contains(ORIGINAL_DATA)
         ? persistent.getCompound(ORIGINAL_DATA).copy() : new CompoundTag();
      UUID cureOwner = persistent.hasUUID(CURE_OWNER) ? persistent.getUUID(CURE_OWNER) : null;

      double x = sickened.getX();
      double y = sickened.getY();
      double z = sickened.getZ();
      float yaw = sickened.getYRot();
      float pitch = sickened.getXRot();
      float health = sickened.getHealth();

      Mob cured = sickened.convertTo(originalType, false);
      if (cured == null) {
         return;
      }

      if (!originalData.isEmpty()) {
         cured.load(originalData);
      }
      cured.moveTo(x, y, z, yaw, pitch);
      cured.setHealth(Math.max(1.0F, Math.min(health, cured.getMaxHealth())));
      cured.removeEffect(MobEffects.WITHER);
      cured.removeEffect(WitherStormModEffects.WITHER_SICKNESS);
      cured.removeEffect(MobEffects.WEAKNESS);
      cured.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
      cured.playSound(WitherStormModSoundEvents.MOB_CURED.get());

      CompoundTag curedData = cured.getPersistentData();
      curedData.remove(TIMER);
      curedData.remove(ORIGINAL_TYPE);
      curedData.remove(ORIGINAL_DATA);
      curedData.remove(CURE_OWNER);

      if (cureOwner != null) {
         ServerPlayer player = level.getServer().getPlayerList().getPlayer(cureOwner);
         if (player != null) {
            AdvancementHelper.award(player, "main/cured_sickened_mob", "cured_sickened_mob");
         }
      }
   }

   @SubscribeEvent
   public static void onTick(EntityTickEvent.Post event) {
      if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide || !mob.isAlive()) {
         return;
      }
      CompoundTag data = mob.getPersistentData();
      if (!data.contains(TIMER)) {
         return;
      }

      int remaining = data.getInt(TIMER) - conversionProgress(mob);
      data.putInt(TIMER, remaining);
      if (remaining <= 0 && mob.level() instanceof ServerLevel serverLevel) {
         cure(mob, serverLevel);
      }
   }
}
