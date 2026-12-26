package nonamecrackers2.witherstormmod.common.entity.goal.symbiont;

import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSymbiontSpellTypes;

public final class PrepareSpellGoal extends Goal {
   private final WitheredSymbiontEntity entity;
   public PrepareSpellGoal(WitheredSymbiontEntity entity) { this.entity = entity; }
   @Override public boolean canUse() {
      LivingEntity target = entity.getTarget();
      return target != null && target.isAlive() && !entity.isCastingSpell() && entity.canPickSpell();
   }
   @Override public boolean canContinueToUse() {
      LivingEntity target = entity.getTarget();
      return target != null && target.isAlive() && entity.canPickSpell();
   }
   @Override public void start() {
      SpellType current = entity.getSpell();
      List<SpellType> available = WitherStormModSymbiontSpellTypes.VALUES.stream()
         .filter(type -> type != WitherStormModSymbiontSpellTypes.EMPTY && type != current).toList();
      if (available.isEmpty()) return;
      entity.setSpell(available.get(entity.getRandom().nextInt(available.size())));
      entity.getUseSpellGoal().setNextAttackTickCount(entity.tickCount + 40 + entity.getRandom().nextInt(20));
      entity.playSound(WitherStormModSoundEvents.WITHERED_SYMBIONT_PREPARE_SPELL.get(), 4.0F, 1.0F);
      entity.setNextSpellPickCount(400 + entity.getRandom().nextInt(400) - (entity.shouldIncreaseDifficulty() ? 320 : 0));
      if (entity.shouldNotGoOverHalfHealth() && entity.getHealth() / entity.getMaxHealth() <= 0.5F) entity.setHalfHealthLimit(false);
   }
}
