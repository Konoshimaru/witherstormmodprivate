package nonamecrackers2.witherstormmod.common.entity.ai.symbiont;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SymbiontSpell;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;

public final class SmashSpell extends SymbiontSpell {
   private int stomps;
   private int cooldown;
   public SmashSpell(WitheredSymbiontEntity entity, SpellType type) { super(entity, type); }
   @Override public void start(LivingEntity target) { stomps = entity.getRandom().nextInt(3) + 1; }
   @Override public void cast(LivingEntity target) { if (!entity.getBlockStateOn().isAir()) stomp(target); }
   private void stomp(LivingEntity target) {
      if (entity.getBlockStateOn().isAir()) return;
      double x = entity.getX() - target.getX();
      double z = entity.getZ() - target.getZ();
      double scale = Math.min(0.2D, entity.distanceTo(target) * 0.05D);
      Vec3 previous = entity.getDeltaMovement();
      entity.setDeltaMovement(new Vec3(-x * scale + previous.x, 1.0D, -z * scale + previous.z));
      entity.setSmashing(true);
   }
   @Override public void doCasting(LivingEntity target) {
      if (stomps > 0 && cooldown <= 0) {
         stomp(target);
         stomps--;
         cooldown = 5;
         if (stomps > 0) cast(entity.getRandomNearbyTargetOrFallback(target, WitheredSymbiontEntity.TARGET_PREDICATE));
      } else cooldown--;
   }
   @Override public int getDelay(RandomSource random, float modifier) {
      return Math.max(160, random.nextInt(200)) - Mth.floor(modifier) * 10;
   }
}
