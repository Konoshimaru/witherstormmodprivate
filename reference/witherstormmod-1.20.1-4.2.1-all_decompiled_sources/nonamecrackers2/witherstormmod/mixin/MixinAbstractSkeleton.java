/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.mixin;

import com.mojang.datafixers.util.Pair;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.util.TractorBeamHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(value={AbstractSkeleton.class})
public abstract class MixinAbstractSkeleton
extends Monster {
    private MixinAbstractSkeleton(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Inject(method={"performRangedAttack"}, at={@At(value="INVOKE", target="Lnet/minecraft/world/entity/LivingEntity;getX()D", ordinal=0)}, cancellable=true, locals=LocalCapture.CAPTURE_FAILHARD)
    public void performRangedAttackInvoke(LivingEntity entity, float f, CallbackInfo ci, ItemStack stack, AbstractArrow arrow) {
        if (entity instanceof WitherStormEntity) {
            WitherStormEntity storm = (WitherStormEntity)entity;
            Pair<Boolean, Integer> pair = (Pair<Boolean, Integer>)(Pair)TractorBeamHelper.isInsideTractorBeam(this, storm, 4.0);
            if (((Boolean)pair.getFirst()).booleanValue()) {
                Vec3 pos = storm.getHeadPos(((Integer)pair.getSecond()).intValue());
                double x = pos.m_7096_() - this.m_20185_();
                double y = pos.m_7098_() - arrow.m_20186_();
                double z = pos.m_7094_() - this.m_20189_();
                double dist = Math.sqrt(x * x + z * z);
                arrow.m_6686_(x, y + dist * 0.20000000298023224, z, 1.6f, (float)(14 - this.m_9236_().m_46791_().m_19028_() * 4));
                this.m_5496_(SoundEvents.f_12382_, 1f, 1f / (this.m_217043_().m_188501_() * 0.4f + 0.8f));
                this.m_9236_().m_7967_(arrow);
                ci.cancel();
            }
        }
    }
}
