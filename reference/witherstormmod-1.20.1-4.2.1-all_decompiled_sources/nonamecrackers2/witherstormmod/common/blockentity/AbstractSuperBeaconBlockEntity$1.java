/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.blockentity;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.inventory.ContainerData;
import nonamecrackers2.witherstormmod.common.blockentity.AbstractSuperBeaconBlockEntity;

class AbstractSuperBeaconBlockEntity$1
implements ContainerData {
    AbstractSuperBeaconBlockEntity$1() {
    }

    public void m_8050_(int id, int value) {
        block107: {
            switch (id) {
                case 0:
                    AbstractSuperBeaconBlockEntity.this.beaconLevel = value;
                    return;
                case 1:
                    MobEffect effect = MobEffect.m_19453_(value);
                    if (effect != null) {
                        if (!AbstractSuperBeaconBlockEntity.this.getValidEffects().contains(effect)) break block107;
                    }
                    AbstractSuperBeaconBlockEntity.this.effect = effect;
                    return;
                case 2:
                    AbstractSuperBeaconBlockEntity.this.setShowWorkingArea(!(value != 1));
                    return;
                case 3:
                    AbstractSuperBeaconBlockEntity.this.effectSetCooldown = value;
                    return;
                default:
                    return;
            }
        }
    }

    public int m_6499_() {
        return 4;
    }

    public int m_6413_(int id) {
        switch (id) {
            case 0:
                return AbstractSuperBeaconBlockEntity.this.beaconLevel;
            case 1:
                return MobEffect.m_19459_(AbstractSuperBeaconBlockEntity.this.effect);
            case 2:
                return AbstractSuperBeaconBlockEntity.this.showWorkingArea() ? 1 : 0;
            case 3:
                return AbstractSuperBeaconBlockEntity.this.effectSetCooldown;
            default:
                return 0;
        }
    }
}
