/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import java.util.function.Supplier;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;

record WitherStormEntity$DataAccessorHolder<T>(EntityDataAccessor<T> accessor, Supplier<T> defaultValue) {
    private void defineTo(SynchedEntityData data) {
        data.m_135372_(this.accessor, this.defaultValue.get());
    }
}
