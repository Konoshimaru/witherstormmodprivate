/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.init;

import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import nonamecrackers2.witherstormmod.client.init.WitherStormModClientCapabilities;

class WitherStormModClientCapabilities$21
implements ICapabilityProvider {
    final /* synthetic */ LazyOptional val$cameraShaker;

    WitherStormModClientCapabilities$21() {
        /* bytecode field initialization before constructor call normalized for Java source */
        this.val$cameraShaker = lazyOptional;
    }

    public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
        return (LazyOptional<T>)(LazyOptional)(capability == WitherStormModClientCapabilities.CAMERA_SHAKER ? this.val$cameraShaker.cast() : LazyOptional.empty());
    }
}
