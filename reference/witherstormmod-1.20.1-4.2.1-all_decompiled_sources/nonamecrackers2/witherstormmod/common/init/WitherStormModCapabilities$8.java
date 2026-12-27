/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import nonamecrackers2.witherstormmod.common.capability.WitherStormModChunkLoader;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities;

class WitherStormModCapabilities$8
implements ICapabilitySerializable<Tag> {
    final /* synthetic */ LazyOptional val$chunkLoader;

    WitherStormModCapabilities$8() {
        /* bytecode field initialization before constructor call normalized for Java source */
        this.val$chunkLoader = lazyOptional;
    }

    public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
        return (LazyOptional<T>)(LazyOptional)(capability == WitherStormModCapabilities.CHUNK_LOADER ? this.val$chunkLoader.cast() : LazyOptional.empty());
    }

    public Tag serializeNBT() {
        return ((WitherStormModChunkLoader)this.val$chunkLoader.orElse(null)).write();
    }

    public void deserializeNBT(Tag nbt) {
        ((WitherStormModChunkLoader)this.val$chunkLoader.orElse(null)).read((CompoundTag)nbt);
    }
}
