package nonamecrackers2.witherstormmod.common.entity.goal;

import java.util.Comparator;
import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.mixin.PhantomAccessor;

public class PhantomOrbitWitherStormGoal extends Goal {
   private final Phantom phantom;
   @Nullable
   private WitherStormEntity storm;
   private float angle;
   private float distance;
   private float height;
   private float clockwise;

   public PhantomOrbitWitherStormGoal(Phantom phantom) {
      this.phantom = phantom;
      setFlags(EnumSet.of(Goal.Flag.MOVE));
   }

   @Override
   public boolean canUse() {
      if (phantom.getRandom().nextInt(100) == 0) {
         storm = phantom.level().getEntitiesOfClass(WitherStormEntity.class,
               phantom.getBoundingBox().inflate(100.0), found -> found.isAlive() && phantom.hasLineOfSight(found))
            .stream().min(Comparator.comparingDouble((WitherStormEntity found) -> found.distanceToSqr(phantom))).orElse(null);
      }
      return storm != null && storm.isAlive() && storm.getPhase() > 2;
   }

   @Override
   public void start() {
      distance = 25.0F + phantom.getRandom().nextFloat() * 10.0F;
      height = -4.0F + phantom.getRandom().nextFloat() * 9.0F;
      clockwise = phantom.getRandom().nextBoolean() ? 1.0F : -1.0F;
      selectNext();
   }

   @Override
   public void tick() {
      if (phantom.getRandom().nextInt(350) == 0) height = -4.0F + phantom.getRandom().nextFloat() * 9.0F;
      if (phantom.getRandom().nextInt(250) == 0 && ++distance > 75.0F) {
         distance = 25.0F;
         clockwise = -clockwise;
      }
      if (phantom.getRandom().nextInt(450) == 0) {
         angle = phantom.getRandom().nextFloat() * Mth.TWO_PI;
         selectNext();
      }
      PhantomAccessor access = (PhantomAccessor) phantom;
      if (access.witherstormmod$getMoveTargetPoint().distanceToSqr(phantom.position()) < 4.0) selectNext();
      boolean blockedBelow = !phantom.level().isEmptyBlock(phantom.blockPosition().below());
      if (blockedBelow && access.witherstormmod$getMoveTargetPoint().y < phantom.getY()) {
         height = Math.max(1.0F, height);
         selectNext();
      }
      if (blockedBelow && access.witherstormmod$getMoveTargetPoint().y > phantom.getY()) {
         height = Math.min(-1.0F, height);
         selectNext();
      }
   }

   private void selectNext() {
      angle += clockwise * 15.0F * Mth.DEG_TO_RAD;
      PhantomAccessor access = (PhantomAccessor) phantom;
      if (storm != null) {
         access.witherstormmod$setAnchorPoint(storm.blockPosition().above((int) storm.getBbHeight() + 20));
      }
      BlockPos anchor = access.witherstormmod$getAnchorPoint();
      access.witherstormmod$setMoveTargetPoint(Vec3.atLowerCornerOf(anchor)
         .add(distance * Mth.cos(angle), -4.0F + height, distance * Mth.sin(angle)));
   }
}
