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
import nonamecrackers2.witherstormmod.common.capability.WitherStormBowelsManager;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities;

class WitherStormModCapabilities$9
implements ICapabilitySerializable<Tag> {
    final /* synthetic */ LazyOptional val$bowelsManager;

    WitherStormModCapabilities$9() {
        /* bytecode field initialization before constructor call normalized for Java source */
        this.val$bowelsManager = lazyOptional;
    }

    public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
        return (LazyOptional<T>)(LazyOptional)(capability == WitherStormModCapabilities.BOWELS_MANAGER ? this.val$bowelsManager.cast() : LazyOptional.empty());
    }

    public Tag serializeNBT() {
        return ((WitherStormBowelsManager)this.val$bowelsManager.orElse(null)).write();
    }

    public void deserializeNBT(Tag nbt) {
        ((WitherStormBowelsManager)this.val$bowelsManager.orElse(null)).read((CompoundTag)nbt);
    }
}
