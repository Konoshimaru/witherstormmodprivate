package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class WitherStormModTriggers {
   public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
      DeferredRegister.create(Registries.TRIGGER_TYPE, "witherstormmod");
   public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> PLAY_DEAD =
      TRIGGERS.register("wither_storm_play_dead", PlayerTrigger::new);
   public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> REVIVAL =
      TRIGGERS.register("wither_storm_revival", PlayerTrigger::new);
   public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> NEARLY_KILL_WITHER_STORM =
      TRIGGERS.register("nearly_kill_wither_storm", PlayerTrigger::new);

   public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> RING_BELL =
      TRIGGERS.register("ring_bell_near_storm", PlayerTrigger::new);

   public static final DeferredHolder<CriterionTrigger<?>, nonamecrackers2.witherstormmod.common.advancement.LinkAmuletTrigger>
      LINK_AMULET = TRIGGERS.register("link_amulet", nonamecrackers2.witherstormmod.common.advancement.LinkAmuletTrigger::new);

   private WitherStormModTriggers() {
   }
}
