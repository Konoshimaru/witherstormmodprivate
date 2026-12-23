/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.mixin;

import java.util.function.Predicate;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={CrossbowItem.class})
public class MixinCrossbowItem {
    @Unique
    private static final Predicate<ItemStack> HELD = MixinCrossbowItem::lambda$static$0;

    @Inject(method={"getSupportedHeldProjectiles"}, at={@At(value="HEAD")}, cancellable=true)
    public void getSupportedHeldProjectilesHead(CallbackInfoReturnable<Predicate<ItemStack>> callback) {
        if (((Boolean)WitherStormModConfig.SERVER.crossbowsSupportEnderPearls.get()).booleanValue()) {
            callback.setReturnValue(ProjectileWeaponItem.f_43006_.or(HELD));
        }
    }

    @Inject(method={"shootProjectile"}, at={@At(value="HEAD")}, cancellable=true)
    private static void shootProjectile(Level world, LivingEntity entity, InteractionHand hand, ItemStack stack, ItemStack projectile, float shotPitch, boolean instabuild, float power, float f, float offset, CallbackInfo callback) {
        if (!world.f_46443_) {
            if (((Boolean)WitherStormModConfig.SERVER.crossbowsSupportEnderPearls.get()).booleanValue()) {
                if (projectile.m_41720_() == Items.f_42584_) {
                    Projectile projectileEntity = new ThrownEnderpearl(world, entity);
                    if (entity instanceof CrossbowAttackMob) {
                        CrossbowAttackMob crossbowUser = (CrossbowAttackMob)entity;
                        crossbowUser.m_5811_((LivingEntity)crossbowUser.m_5448_(), stack, projectileEntity, offset);
                    } else {
                        Vec3 upVector = entity.m_20289_(1f);
                        Quaternionf quaternion = new Quaternionf().setAngleAxis((double)(offset * 0.017453292f), upVector.f_82479_, upVector.f_82480_, upVector.f_82481_);
                        Vec3 viewVector = entity.m_20252_(1f);
                        Vector3f vector3f = viewVector.m_252839_().rotate(quaternion);
                        projectileEntity.m_6686_((double)vector3f.x(), (double)vector3f.y(), (double)vector3f.z(), power, f);
                    }
                    stack.m_41622_(3, entity, MixinCrossbowItem::lambda$shootProjectile$1 /* captured: hand */);
                    world.m_7967_(projectileEntity);
                    world.m_6263_(null, entity.m_20185_(), entity.m_20186_(), entity.m_20189_(), SoundEvents.f_11847_, SoundSource.PLAYERS, 1f, shotPitch);
                    callback.cancel();
                }
            }
        }
    }
}
