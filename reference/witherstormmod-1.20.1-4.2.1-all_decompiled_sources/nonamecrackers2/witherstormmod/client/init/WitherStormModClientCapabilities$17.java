/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.init;

import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import nonamecrackers2.witherstormmod.client.init.WitherStormModClientCapabilities;

class WitherStormModClientCapabilities$17
implements ICapabilityProvider {
    final /* synthetic */ LazyOptional val$bowelsEffects;

    WitherStormModClientCapabilities$17() {
        /* bytecode field initialization before constructor call normalized for Java source */
        this.val$bowelsEffects = lazyOptional;
    }

    public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
        return (LazyOptional<T>)(LazyOptional)(capability == WitherStormModClientCapabilities.BOWELS_EFFECTS_MANAGER ? this.val$bowelsEffects.cast() : LazyOptional.empty());
    }
}
