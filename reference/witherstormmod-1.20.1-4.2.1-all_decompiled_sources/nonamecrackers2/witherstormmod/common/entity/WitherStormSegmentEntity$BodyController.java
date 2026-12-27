/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.util.Mth;
import nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.controller.WitherStormBodyController;

class WitherStormSegmentEntity$BodyController
extends WitherStormBodyController {
    public WitherStormSegmentEntity$BodyController() {
        super(WitherStormSegmentEntity.this);
    }

    protected float getYRotD() {
        return Mth.m_14177_(super.getYRotD() + WitherStormSegmentEntity.this.randomBodyRotAngleOffset);
    }
}
