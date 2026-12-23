/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.init;

import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;

class WitherStormModClientCapabilities$20
implements ICapabilityProvider {
    final /* synthetic */ Capability val$capability;
    final /* synthetic */ LazyOptional val$optional;

    WitherStormModClientCapabilities$20() {
        /* bytecode field initialization before constructor call normalized for Java source */
        this.val$capability = capability;
        this.val$optional = lazyOptional;
    }

    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        return (LazyOptional<T>)(LazyOptional)(cap == this.val$capability ? this.val$optional.cast() : LazyOptional.empty());
    }
}
