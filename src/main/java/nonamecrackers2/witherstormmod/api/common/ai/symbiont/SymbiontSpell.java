package nonamecrackers2.witherstormmod.api.common.ai.symbiont;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;

public abstract class SymbiontSpell {
   protected final WitheredSymbiontEntity entity;
   protected final SpellType type;
   protected final List<Entity> projectiles = new ArrayList<>();
   protected SymbiontSpell(WitheredSymbiontEntity entity, SpellType type) {
      this.entity = entity;
      this.type = type;
   }
   public void start(LivingEntity target) { }
   public abstract void cast(LivingEntity target);
   public void finish() {
      for (Entity projectile : projectiles) {
         if (projectile.isAlive()) projectile.setNoPhysics(false);
      }
      projectiles.clear();
   }
   public void doCasting(LivingEntity target) { }
   public abstract int getDelay(RandomSource random, float modifier);
}
