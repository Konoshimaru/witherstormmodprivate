package nonamecrackers2.witherstormmod.common;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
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
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

@EventBusSubscriber(modid = "witherstormmod")
public class SickenedEvents {
   private static final String TIMER = "witherstormmod_cure_time";

   private static EntityType<? extends Mob> sickenedOf(EntityType<?> type) {
      if (type == EntityType.ZOMBIE) return WitherStormModEntityTypes.SICKENED_ZOMBIE.get();
      if (type == EntityType.SKELETON) return WitherStormModEntityTypes.SICKENED_SKELETON.get();
      if (type == EntityType.SPIDER) return WitherStormModEntityTypes.SICKENED_SPIDER.get();
      if (type == EntityType.CREEPER) return WitherStormModEntityTypes.SICKENED_CREEPER.get();
      if (type == EntityType.COW) return WitherStormModEntityTypes.SICKENED_COW.get();
      if (type == EntityType.PIG) return WitherStormModEntityTypes.SICKENED_PIG.get();
      if (type == EntityType.CHICKEN) return WitherStormModEntityTypes.SICKENED_CHICKEN.get();
      return null;
   }

   private static EntityType<? extends Mob> originalOf(EntityType<?> type) {
      if (type == WitherStormModEntityTypes.SICKENED_ZOMBIE.get()) return EntityType.ZOMBIE;
      if (type == WitherStormModEntityTypes.SICKENED_SKELETON.get()) return EntityType.SKELETON;
      if (type == WitherStormModEntityTypes.SICKENED_SPIDER.get()) return EntityType.SPIDER;
      if (type == WitherStormModEntityTypes.SICKENED_CREEPER.get()) return EntityType.CREEPER;
      if (type == WitherStormModEntityTypes.SICKENED_COW.get()) return EntityType.COW;
      if (type == WitherStormModEntityTypes.SICKENED_PIG.get()) return EntityType.PIG;
      if (type == WitherStormModEntityTypes.SICKENED_CHICKEN.get()) return EntityType.CHICKEN;
      return null;
   }

   /** A mob killed by a sickened mob rises as its sickened form. */
   @SubscribeEvent
   public static void onDeath(LivingDeathEvent event) {
      if (event.getEntity().level().isClientSide
            || !(event.getSource().getEntity() instanceof WitherSickened)
            || !(event.getEntity() instanceof Mob victim)) return;
      EntityType<? extends Mob> type = sickenedOf(victim.getType());
      if (type == null) return;
      Mob converted = victim.convertTo(type, true);
      if (converted != null) {
         event.setCanceled(true);
         converted.playSound(WitherStormModSoundEvents.MOB_INFECTED.get());
         ((Mob) event.getSource().getEntity()).heal(8.0F);
      }
   }

   @SubscribeEvent
   public static void onTarget(LivingChangeTargetEvent event) {
      if (event.getEntity() instanceof WitherSickened && event.getNewAboutToBeSetTarget() instanceof WitherSickened) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onEffect(MobEffectEvent.Applicable event) {
      if (event.getEntity() instanceof WitherSickened && event.getEffectInstance().is(MobEffects.WITHER)) {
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
      int time = mob.getPersistentData().getInt(TIMER) - 1;
      mob.getPersistentData().putInt(TIMER, time);
      if (time > 0) return;
      EntityType<? extends Mob> type = originalOf(mob.getType());
      if (type == null) return;
      Mob cured = mob.convertTo(type, true);
      if (cured != null) {
         cured.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
         cured.playSound(WitherStormModSoundEvents.MOB_CURED.get());
      }
   }
}
