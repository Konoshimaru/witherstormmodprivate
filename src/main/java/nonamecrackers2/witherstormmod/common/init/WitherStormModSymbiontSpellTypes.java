package nonamecrackers2.witherstormmod.common.init;

import java.util.List;
import java.util.Optional;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType;
import nonamecrackers2.witherstormmod.common.entity.ai.symbiont.EmptySpell;
import nonamecrackers2.witherstormmod.common.entity.ai.symbiont.EvokerFangsSpell;
import nonamecrackers2.witherstormmod.common.entity.ai.symbiont.PullSpell;
import nonamecrackers2.witherstormmod.common.entity.ai.symbiont.SmashSpell;
import nonamecrackers2.witherstormmod.common.entity.ai.symbiont.WitherSkullsSpell;

/**
 * Stable NeoForge-side spell IDs. The original Forge registry lambda bodies are
 * absent from the checked-in decompiled tree, so exact cast windows and loop
 * sounds still require source/binary verification.
 */
public final class WitherStormModSymbiontSpellTypes {
   private WitherStormModSymbiontSpellTypes() { }
   public static final SpellType EMPTY = new SpellType(EmptySpell::new, 0, Optional.empty(), false);
   public static final SpellType EVOKER_FANGS = new SpellType(EvokerFangsSpell::new, 100, Optional.empty());
   public static final SpellType PULL = new SpellType(PullSpell::new, 100, Optional.empty());
   public static final SpellType SMASH = new SpellType(SmashSpell::new, 100, Optional.empty());
   public static final SpellType WITHER_SKULLS = new SpellType(WitherSkullsSpell::new, 160, Optional.empty());
   public static final List<SpellType> VALUES = List.of(EMPTY, EVOKER_FANGS, PULL, SMASH, WITHER_SKULLS);
   public static final List<String> IDS = List.of("empty", "evoker_fangs", "pull", "smash", "wither_skulls");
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
