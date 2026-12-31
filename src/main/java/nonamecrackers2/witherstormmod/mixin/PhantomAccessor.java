package nonamecrackers2.witherstormmod.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Phantom.class)
public interface PhantomAccessor {
   @Accessor("moveTargetPoint")
   Vec3 witherstormmod$getMoveTargetPoint();

   @Accessor("moveTargetPoint")
   void witherstormmod$setMoveTargetPoint(Vec3 point);

   @Accessor("anchorPoint")
   BlockPos witherstormmod$getAnchorPoint();

   @Accessor("anchorPoint")
   void witherstormmod$setAnchorPoint(BlockPos point);
}
