/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.mixin;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.concurrent.locks.ReadWriteLock;
import net.minecraft.network.syncher.SynchedEntityData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={SynchedEntityData.class})
public interface IMixinSynchedEntityData {
    @Accessor
    public Int2ObjectMap<SynchedEntityData.DataItem<?>> getItemsById();

    @Accessor
    public ReadWriteLock getLock();
}
