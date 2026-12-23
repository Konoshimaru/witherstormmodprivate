/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.util;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.function.Predicate;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.util.HeadConfiguration;

public class HeadConfiguration$Builder {
    private final Predicate<WitherStormEntity> predicate;
    private final Int2ObjectMap<Vec3> offsetsByHead = new Int2ObjectOpenHashMap();

    private HeadConfiguration$Builder(Predicate<WitherStormEntity> predicate) {
        this.predicate = predicate;
    }

    public HeadConfiguration.Builder addOffset(int head, double x, double y, double z) {
        this.offsetsByHead.put(head, new Vec3(x, y, z));
        return this;
    }

    public HeadConfiguration build() {
        return new HeadConfiguration(this.predicate, this.offsetsByHead);
    }
}
