/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import nonamecrackers2.witherstormmod.common.entity.WitherSickened;

public class SickenedVillager$SickenedData
extends WitherSickened.Data {
    public EntityType<?> getStoredOriginalType() {
        return (EntityType<?>)(EntityType)EntityType.f_20492_;
    }

    public void setOriginal(EntityType<?> originalType, CompoundTag originalData) {
    }
}
