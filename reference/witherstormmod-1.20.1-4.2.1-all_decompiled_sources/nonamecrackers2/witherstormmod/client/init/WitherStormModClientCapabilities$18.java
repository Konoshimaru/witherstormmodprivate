/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.init;

import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import nonamecrackers2.witherstormmod.client.init.WitherStormModClientCapabilities;

class WitherStormModClientCapabilities$18
implements ICapabilityProvider {
    final /* synthetic */ LazyOptional val$ambientEffects;

    WitherStormModClientCapabilities$18() {
        /* bytecode field initialization before constructor call normalized for Java source */
        this.val$ambientEffects = lazyOptional;
    }

    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        return (LazyOptional<T>)(LazyOptional)(cap == WitherStormModClientCapabilities.AMBIENT_EFFECTS ? this.val$ambientEffects.cast() : LazyOptional.empty());
    }
}
