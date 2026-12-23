/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.capability;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import nonamecrackers2.witherstormmod.common.capability.EntityCapability;

public class EntityCapability$Serializable<O extends EntityCapability<?, ?>, C extends Capability<O>>
implements ICapabilitySerializable<Tag> {
    private final C capability;
    private final LazyOptional<O> optional;

    public EntityCapability$Serializable(C capability, LazyOptional<O> optional) {
        this.capability = capability;
        this.optional = optional;
    }

    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        return (LazyOptional<T>)(LazyOptional)(cap == this.capability ? this.optional.cast() : LazyOptional.empty());
    }

    public Tag serializeNBT() {
        return this.optional.isPresent() ? ((EntityCapability)this.optional.orElse(null)).write() : null;
    }

    public void deserializeNBT(Tag nbt) {
        if (this.optional.isPresent()) {
            ((EntityCapability)this.optional.orElse(null)).read((CompoundTag)nbt);
        }
    }
}
