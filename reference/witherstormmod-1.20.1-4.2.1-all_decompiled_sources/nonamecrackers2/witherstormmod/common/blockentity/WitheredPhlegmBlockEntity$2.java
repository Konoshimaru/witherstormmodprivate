/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.blockentity;

import net.minecraft.world.inventory.ContainerData;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredPhlegmBlockEntity;

class WitheredPhlegmBlockEntity$2
implements ContainerData {
    WitheredPhlegmBlockEntity$2() {
    }

    public void m_8050_(int slot, int data) {
        if (slot == 0) {
            WitheredPhlegmBlockEntity.this.storedExperience = data;
        }
    }

    public int m_6499_() {
        return 1;
    }

    public int m_6413_(int slot) {
        return slot == 0 ? WitheredPhlegmBlockEntity.this.storedExperience : 0;
    }
}
