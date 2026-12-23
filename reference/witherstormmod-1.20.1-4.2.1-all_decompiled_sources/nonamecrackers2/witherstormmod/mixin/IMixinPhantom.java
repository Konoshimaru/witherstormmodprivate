/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={Phantom.class})
public interface IMixinPhantom {
    @Accessor
    public Vec3 getMoveTargetPoint();

    @Accessor
    public void setMoveTargetPoint(Vec3 var1);

    @Accessor
    public BlockPos getAnchorPoint();

    @Accessor
    public void setAnchorPoint(BlockPos var1);
}
