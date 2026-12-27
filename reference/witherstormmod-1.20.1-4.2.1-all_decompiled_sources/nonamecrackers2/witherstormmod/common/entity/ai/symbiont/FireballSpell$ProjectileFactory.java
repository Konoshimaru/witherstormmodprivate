/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.symbiont;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;

@FunctionalInterface
public interface FireballSpell$ProjectileFactory {
    public AbstractHurtingProjectile make(Level var1, LivingEntity var2, double var3, double var5, double var7);
}
