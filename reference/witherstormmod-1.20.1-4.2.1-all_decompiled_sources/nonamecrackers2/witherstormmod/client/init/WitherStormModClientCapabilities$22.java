/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.init;

import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import nonamecrackers2.witherstormmod.client.init.WitherStormModClientCapabilities;

class WitherStormModClientCapabilities$22
implements ICapabilityProvider {
    final /* synthetic */ LazyOptional val$screenBlinder;

    WitherStormModClientCapabilities$22() {
        /* bytecode field initialization before constructor call normalized for Java source */
        this.val$screenBlinder = lazyOptional;
    }

    public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
        return (LazyOptional<T>)(LazyOptional)(capability == WitherStormModClientCapabilities.SCREEN_BLINDER ? this.val$screenBlinder.cast() : LazyOptional.empty());
    }
}
