package nonamecrackers2.witherstormmod.api.common.ai.symbiont;

import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvent;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;

public record SpellType(BiFunction<WitheredSymbiontEntity, SpellType, SymbiontSpell> spellFactory,
      int spellTime, Optional<Supplier<SoundEvent>> spellLoop, boolean doProtection,
      double protectionRadius, double protectionThrowStrength) {
   public SpellType(BiFunction<WitheredSymbiontEntity, SpellType, SymbiontSpell> factory,
         int spellTime, Optional<Supplier<SoundEvent>> loop, boolean doProtection) {
      this(factory, spellTime, loop, doProtection, 3.0D, 1.0D);
   }
   public SpellType(BiFunction<WitheredSymbiontEntity, SpellType, SymbiontSpell> factory,
         int spellTime, Optional<Supplier<SoundEvent>> loop) {
      this(factory, spellTime, loop, true);
   }
   public SymbiontSpell makeSpell(WitheredSymbiontEntity entity) {
      return spellFactory.apply(entity, this);
   }
}
