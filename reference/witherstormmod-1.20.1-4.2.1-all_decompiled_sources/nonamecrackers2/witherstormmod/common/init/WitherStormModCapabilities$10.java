/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import nonamecrackers2.witherstormmod.common.capability.WitherStormAutoSpawner;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities;

class WitherStormModCapabilities$10
implements ICapabilitySerializable<CompoundTag> {
    final /* synthetic */ LazyOptional val$autoSpawner;

    WitherStormModCapabilities$10() {
        /* bytecode field initialization before constructor call normalized for Java source */
        this.val$autoSpawner = lazyOptional;
    }

    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        return (LazyOptional<T>)(LazyOptional)(cap == WitherStormModCapabilities.WITHER_STORM_AUTO_SPAWNER ? this.val$autoSpawner.cast() : LazyOptional.empty());
    }

    public CompoundTag serializeNBT() {
        return ((WitherStormAutoSpawner)this.val$autoSpawner.orElse(null)).write();
    }

    public void deserializeNBT(CompoundTag nbt) {
        ((WitherStormAutoSpawner)this.val$autoSpawner.orElse(null)).read(nbt);
    }
}
