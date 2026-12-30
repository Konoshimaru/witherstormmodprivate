package nonamecrackers2.witherstormmod.common.init;

import nonamecrackers2.witherstormmod.common.entity.ai.symbiont.ArrowsSpell;
import nonamecrackers2.witherstormmod.common.entity.ai.symbiont.BombingSpell;
import nonamecrackers2.witherstormmod.common.entity.ai.symbiont.FireballSpell;
import nonamecrackers2.witherstormmod.common.entity.ai.symbiont.PulseSpell;
import nonamecrackers2.witherstormmod.common.entity.ai.symbiont.ShulkerBulletsSpell;
import nonamecrackers2.witherstormmod.common.entity.ai.symbiont.ThrowingSpell;
import java.util.List;
import java.util.Optional;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType;
import nonamecrackers2.witherstormmod.common.entity.ai.symbiont.EmptySpell;
import nonamecrackers2.witherstormmod.common.entity.ai.symbiont.EvokerFangsSpell;
import nonamecrackers2.witherstormmod.common.entity.ai.symbiont.PullSpell;
import nonamecrackers2.witherstormmod.common.entity.ai.symbiont.SmashSpell;
import nonamecrackers2.witherstormmod.common.entity.ai.symbiont.WitherSkullsSpell;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

/** Spell list in the original registry order, with the original cast times. */
public final class WitherStormModSymbiontSpellTypes {
   private WitherStormModSymbiontSpellTypes() { }
   public static final SpellType EMPTY = new SpellType(EmptySpell::new, 0, Optional.empty(), false);
   public static final SpellType EVOKER_FANGS = new SpellType(EvokerFangsSpell::new, 20, Optional.empty());
   public static final SpellType SHULKER_BULLETS = new SpellType(ShulkerBulletsSpell::new, 80, Optional.empty());
   public static final SpellType ARROWS = new SpellType(ArrowsSpell::new, 120, Optional.empty());
   public static final SpellType SMASH = new SpellType(SmashSpell::new, 40, Optional.empty());
   public static final SpellType FIRE_BALLS = new SpellType(FireballSpell::new, 160, Optional.empty());
   public static final SpellType WITHER_SKULLS = new SpellType(WitherSkullsSpell::new, 220, Optional.empty());
   public static final SpellType PULL = new SpellType(PullSpell::new, 240,
      Optional.of(() -> WitherStormModSoundEvents.WITHERED_SYMBIONT_PULL.get()), false);
   public static final SpellType THROWING = new SpellType(ThrowingSpell::new, 240, Optional.empty());
   public static final SpellType BOMBING = new SpellType(BombingSpell::new, 60, Optional.empty());
   public static final SpellType PULSE = new SpellType(PulseSpell::new, 160, Optional.empty(), true, 6.0, 2.0);
   public static final List<SpellType> VALUES = List.of(EMPTY, EVOKER_FANGS, SHULKER_BULLETS, ARROWS, SMASH, FIRE_BALLS,
      WITHER_SKULLS, PULL, THROWING, BOMBING, PULSE);
   public static final List<String> IDS = List.of("empty", "evoker_fangs", "shulker_bullets", "arrows", "smash", "fire_balls",
      "wither_skulls", "pull", "throwing", "bombing", "pulse");
   public static SpellType byId(int id) { return VALUES.get(Math.floorMod(id, VALUES.size())); }
   public static int idOf(SpellType type) {
      int id = VALUES.indexOf(type);
      return id < 0 ? 0 : id;
   }
   public static String nameOf(SpellType type) { return IDS.get(idOf(type)); }
   public static SpellType byName(String name) {
      int id = IDS.indexOf(name);
      return byId(id < 0 ? 0 : id);
   }
}
