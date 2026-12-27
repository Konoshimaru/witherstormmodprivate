package nonamecrackers2.witherstormmod.common.entity.goal.symbiont;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

public final class UseSpellGoal extends Goal {
   private final WitheredSymbiontEntity entity;
   private int nextAttackTickCount;
   public UseSpellGoal(WitheredSymbiontEntity entity) {
      this.entity = entity;
      setFlags(EnumSet.of(Goal.Flag.MOVE));
   }
   public void setNextAttackTickCount(int tick) { nextAttackTickCount = tick; }
   @Override public boolean canUse() {
      LivingEntity target = entity.getTarget();
      return target != null && target.isAlive() && !entity.isCastingSpell() && entity.hasSpell()
         && entity.getSpellInstance() != null && entity.tickCount > nextAttackTickCount;
   }
   @Override public boolean canContinueToUse() {
      LivingEntity target = entity.getTarget();
      return target != null && target.isAlive() && entity.hasSpell() && entity.tickCount >= nextAttackTickCount
         || entity.isCastingSpell();
   }
   @Override public void start() {
      float effectiveDifficulty = entity.level().getCurrentDifficultyAt(entity.blockPosition()).getEffectiveDifficulty();
      int delay = entity.getSpellInstance().getDelay(entity.getRandom(),
         effectiveDifficulty + (entity.shouldIncreaseDifficulty() ? 60.0F : 0.0F));
      nextAttackTickCount = entity.tickCount + Math.max(delay, entity.getSpell().spellTime() + 10);
      entity.playSound(WitherStormModSoundEvents.WITHERED_SYMBIONT_CAST_SPELL.get(), 4.0F, 1.0F);
      entity.beginSpellCasting();
      if (entity.getTarget() instanceof net.minecraft.world.entity.player.Player) entity.spellUsed();
   }
}
