/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import nonamecrackers2.witherstormmod.common.capability.ChunkLoadingBlockEntities;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities;

class WitherStormModCapabilities$7
implements ICapabilitySerializable<CompoundTag> {
    final /* synthetic */ LazyOptional val$chunkLoadingBlockEntities;

    WitherStormModCapabilities$7() {
        /* bytecode field initialization before constructor call normalized for Java source */
        this.val$chunkLoadingBlockEntities = lazyOptional;
    }

    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        return (LazyOptional<T>)(LazyOptional)(cap == WitherStormModCapabilities.CHUNK_LOADING_BLOCK_ENTITIES ? this.val$chunkLoadingBlockEntities.cast() : LazyOptional.empty());
    }

    public CompoundTag serializeNBT() {
        return ((ChunkLoadingBlockEntities)this.val$chunkLoadingBlockEntities.orElse(null)).write();
    }

    public void deserializeNBT(CompoundTag nbt) {
        ((ChunkLoadingBlockEntities)this.val$chunkLoadingBlockEntities.orElse(null)).read(nbt);
    }
}
