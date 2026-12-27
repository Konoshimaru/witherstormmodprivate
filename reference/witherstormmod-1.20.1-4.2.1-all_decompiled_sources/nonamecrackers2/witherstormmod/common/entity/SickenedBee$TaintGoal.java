/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import nonamecrackers2.witherstormmod.common.entity.SickenedBee;
import nonamecrackers2.witherstormmod.common.world.tainting.WorldTainting;

class SickenedBee$TaintGoal
extends Goal {
    private static final int MAX_USE_TICKS = 120;
    private int useTicks;

    SickenedBee$TaintGoal() {
    }

    public boolean m_8036_() {
        if (SickenedBee.this.m_21660_()) {
            return false;
        }
        if (SickenedBee.access$000(SickenedBee.this).m_188501_() < 0.3f) {
            return false;
        }
        return true;
    }

    public boolean m_8045_() {
        return !(SickenedBee.this.m_21660_()) && (!(this.useTicks <= 0));
    }

    public void m_8056_() {
        this.useTicks = 120;
    }

    public void m_8037_() {
        this.useTicks = this.useTicks - 1;
        if (SickenedBee.access$100(SickenedBee.this).m_188503_(this.m_183277_(30)) == 0) {
            BlockPos pos = SickenedBee.this.m_20183_();
            BlockPos saved = SickenedBee.this.m_27851_();
            if (SickenedBee.TAINTABLE.test(SickenedBee.this.m_9236_().m_8055_(pos))) {
                WorldTainting.getInstance().convertBlock(pos, (Level)SickenedBee.this.m_9236_());
            } else {
                if (saved != null) {
                    if (pos.m_123333_(saved) <= 1) {
                        WorldTainting.getInstance().convertBlock(saved, (Level)SickenedBee.this.m_9236_());
                    }
                }
            }
        }
    }
}
