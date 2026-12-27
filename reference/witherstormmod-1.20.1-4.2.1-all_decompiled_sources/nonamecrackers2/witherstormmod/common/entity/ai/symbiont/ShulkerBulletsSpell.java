/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.symbiont;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SymbiontSpell;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.mixin.IMixinShulkerBullet;
import org.jetbrains.annotations.NotNull;

public class ShulkerBulletsSpell
extends SymbiontSpell {
    public ShulkerBulletsSpell(WitheredSymbiontEntity symbiont, SpellType type) {
        super(symbiont, type);
    }

    public void start(@NotNull LivingEntity target) {
        this.projectiles.clear();
        double y = this.entity.m_20188_();
        int amount = this.entity.shouldIncreaseDifficulty() ? 6 : 5;
        for (int i = 0; i < amount; i++) {
            float theta = (float)(6.283185307179586 / (double)amount);
            float angle = theta * (float)i;
            double x = 5.0 * (double)Mth.m_14089_(angle) + this.entity.m_20185_();
            double z = 5.0 * (double)Mth.m_14031_(angle) + this.entity.m_20189_();
            ShulkerBullet projectile = new ShulkerBullet(EntityType.f_20522_, this.entity.m_9236_());
            projectile.m_6027_(x, y, z);
            projectile.m_20242_(true);
            projectile.m_5602_(this.entity);
            this.entity.m_9236_().m_7967_(projectile);
            this.projectiles.add(projectile);
        }
    }

    public void cast(LivingEntity target) {
        int size = this.projectiles.size();
        int i = 0;
        while (i < size) {
            Entity projectile = (Entity)this.projectiles.get(i);
            if (!(projectile instanceof ShulkerBullet)) {
                i++;
                continue;
            }
            IMixinShulkerBullet bullet = (IMixinShulkerBullet)projectile;
            bullet.setFinalTarget((Entity)this.entity.getRandomNearbyTargetOrFallback(target, WitheredSymbiontEntity.TARGET_PREDICATE));
            bullet.setCurrentMoveDirection(Direction.UP);
            bullet.callSelectNextMoveDirection(Direction.Axis.Y);
            projectile.m_20242_(false);
            i++;
        }
        this.entity.m_5496_(SoundEvents.f_12417_, 4f, 1f);
        this.projectiles.clear();
    }

    public void doCasting(LivingEntity target) {
        int size = this.projectiles.size();
        int spellCastingTime = this.type.spellTime() - this.entity.getSpellCastingTime();
        int i = 0;
        while (i < size) {
            Entity entity = (Entity)this.projectiles.get(i);
            if (!entity.m_6084_()) {
                i++;
                continue;
            }
            float theta = (float)(6.283185307179586 / (double)size);
            float angle = theta * (float)i + (float)spellCastingTime * 0.1f;
            double radius = 5.0;
            double x = radius * (double)Mth.m_14089_(angle) + this.entity.m_20185_();
            double y = this.entity.m_20188_();
            double z = radius * (double)Mth.m_14031_(angle) + this.entity.m_20189_();
            Vec3 wanted = new Vec3(x, y, z);
            double distance = entity.m_20182_().m_82554_(wanted);
            Vec3 delta = wanted.m_82546_(entity.m_20182_()).m_82541_().m_82542_(distance, distance, distance);
            entity.m_20256_(delta);
            BlockPos.m_121921_(entity.m_20191_().m_82400_(1.0)).forEach(ShulkerBulletsSpell::lambda$doCasting$0 /* captured: entity */);
            i++;
        }
    }

    public int getDelay(RandomSource random, float modifier) {
        return Math.max(500, random.m_188503_(620)) - Mth.m_14143_(modifier) * 10;
    }
}
