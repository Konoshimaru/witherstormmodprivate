/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.mixin;

import com.mojang.datafixers.util.Pair;
import javax.annotation.Nullable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.SwellGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.util.TractorBeamHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(value={SwellGoal.class})
public abstract class MixinSwellGoal {
    @Final
    @Shadow
    private Creeper f_25916_;
    @Shadow
    @Nullable
    private LivingEntity f_25917_;

    @Inject(method={"canUse"}, at={@At(value="INVOKE", target="Lnet/minecraft/world/entity/monster/Creeper;getTarget()Lnet/minecraft/world/entity/LivingEntity;", shift=At.Shift.BY, by=2)}, cancellable=true, locals=LocalCapture.CAPTURE_FAILHARD)
    public void canUseInvoke(CallbackInfoReturnable<Boolean> ci, LivingEntity livingentity) {
        Vec3 headPos = this.getHeadPosOfTractorBeamCreeperIsIn(livingentity);
        if (headPos != null && Math.sqrt(this.f_25916_.m_20238_(headPos)) < 12.0 && this.f_25916_.m_217043_().m_188503_(3) == 0) {
            ci.setReturnValue(Boolean.valueOf(true));
        }
    }

    @Inject(method={"tick"}, at={@At(value="HEAD")}, cancellable=true)
    public void tickInvoke(CallbackInfo ci) {
        Vec3 headPos = this.getHeadPosOfTractorBeamCreeperIsIn(this.f_25917_);
        if (headPos != null) {
            if (this.f_25916_.m_146892_().m_82554_(headPos) > 16.0) {
                this.f_25916_.m_32283_(-1);
            } else {
                this.f_25916_.m_32283_(1);
            }
            ci.cancel();
        }
    }

    @Unique
    private @Nullable Vec3 getHeadPosOfTractorBeamCreeperIsIn(@Nullable LivingEntity target) {
        if (target instanceof WitherStormEntity) {
            WitherStormEntity storm = (WitherStormEntity)target;
            Pair<Boolean, Integer> pair = (Pair<Boolean, Integer>)(Pair)TractorBeamHelper.isInsideTractorBeam(this.f_25916_, storm, 4.0);
            if (((Boolean)pair.getFirst()).booleanValue()) {
                return storm.getHeadPos(((Integer)pair.getSecond()).intValue());
            }
        }
        return null;
    }
}
