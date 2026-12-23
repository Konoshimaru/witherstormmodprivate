/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.item.Items;
import nonamecrackers2.witherstormmod.common.entity.SickenedZombie;

class SickenedZombie$SickenedZombieTridentAttackGoal
extends RangedAttackGoal {
    private final SickenedZombie zombie;

    public SickenedZombie$SickenedZombieTridentAttackGoal(RangedAttackMob attackMob, double p_25769_, int p_25770_, float p_25771_) {
        super(attackMob, p_25769_, p_25770_, p_25771_);
        this.zombie = (SickenedZombie)attackMob;
    }

    public boolean m_8036_() {
        return !(!super.m_8036_()) && (!(!this.zombie.m_21205_().m_150930_(Items.f_42713_)));
    }

    public void m_8056_() {
        super.m_8056_();
        this.zombie.m_21561_(true);
        this.zombie.m_6672_(InteractionHand.MAIN_HAND);
    }

    public void m_8041_() {
        super.m_8041_();
        this.zombie.m_5810_();
        this.zombie.m_21561_(false);
    }
}
