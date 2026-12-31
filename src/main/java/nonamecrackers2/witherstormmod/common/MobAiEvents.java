package nonamecrackers2.witherstormmod.common;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherSickened;
import nonamecrackers2.witherstormmod.common.entity.goal.AvoidWitherStormGoal;
import nonamecrackers2.witherstormmod.common.entity.goal.FightSickenedMobsGoal;
import nonamecrackers2.witherstormmod.common.entity.goal.NearestAttackingWitherStormGoal;
import nonamecrackers2.witherstormmod.common.entity.goal.PhantomOrbitWitherStormGoal;
import nonamecrackers2.witherstormmod.mixin.BrainAccessor;
import nonamecrackers2.witherstormmod.mixin.MobGoalsAccessor;

/** Adds the original's Storm reactions to other mobs as they join a level. */
@EventBusSubscriber(modid = "witherstormmod")
public final class MobAiEvents {
   private MobAiEvents() {
   }

   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      if (event.getLevel().isClientSide() || !(event.getEntity() instanceof PathfinderMob || event.getEntity() instanceof Phantom)
            || !WitherStormModConfig.INJECT_CUSTOM_AI.get()
            || WitherStormModConfig.INJECT_AI_MOB_BLACKLIST.get()
               .contains(BuiltInRegistries.ENTITY_TYPE.getKey(event.getEntity().getType()).toString())) {
         return;
      }
      if (event.getEntity() instanceof Phantom phantom && WitherStormModConfig.PHANTOMS_ORBIT_WITHER_STORM.get()
            && !(phantom instanceof WitherSickened)) {
         var goals = ((MobGoalsAccessor) phantom).witherstormmod$getGoalSelector();
         goals.removeAllGoals(goal -> goal instanceof PhantomOrbitWitherStormGoal);
         goals.addGoal(1, new PhantomOrbitWitherStormGoal(phantom));
      }
      if (!(event.getEntity() instanceof PathfinderMob mob)
            || mob instanceof WitherSickened || mob instanceof WitherSkeleton) {
         return;
      }
      var goals = ((MobGoalsAccessor) mob).witherstormmod$getGoalSelector();
      var targets = ((MobGoalsAccessor) mob).witherstormmod$getTargetSelector();
      if ((mob instanceof Zombie || mob instanceof Spider || mob instanceof AbstractSkeleton || mob instanceof Creeper
            || mob instanceof AbstractPiglin || mob instanceof Pillager || mob instanceof Animal)
            && ((BrainAccessor) mob.getBrain()).witherstormmod$getCoreActivities().isEmpty()) {
         goals.removeAllGoals(goal -> goal instanceof AvoidWitherStormGoal);
         goals.addGoal(0, new AvoidWitherStormGoal(mob, 300.0F, 1.55, 1.55));
      }
      if (mob instanceof Creeper || mob instanceof AbstractSkeleton) {
         targets.removeAllGoals(goal -> goal instanceof NearestAttackingWitherStormGoal);
         targets.addGoal(0, new NearestAttackingWitherStormGoal(mob, 10));
      }
      if (mob instanceof Shulker || mob instanceof Evoker || mob instanceof Vex || mob instanceof Witch
            || mob instanceof Ravager || mob instanceof Llama || mob instanceof Vindicator
            || mob instanceof ZombifiedPiglin || mob instanceof AbstractPiglin || mob instanceof Hoglin
            || mob instanceof Silverfish || mob instanceof Blaze || mob instanceof Wolf || mob instanceof Bee) {
         targets.removeAllGoals(goal -> goal instanceof FightSickenedMobsGoal);
         targets.addGoal(-1, new FightSickenedMobsGoal(mob));
      }
   }
}
