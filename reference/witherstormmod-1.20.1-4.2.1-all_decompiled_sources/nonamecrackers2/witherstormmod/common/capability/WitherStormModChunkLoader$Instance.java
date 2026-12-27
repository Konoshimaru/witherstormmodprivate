/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.capability;

import net.minecraft.world.level.ChunkPos;
import nonamecrackers2.witherstormmod.common.capability.WitherStormModChunkLoader;
import nonamecrackers2.witherstormmod.common.entity.ChunkLoader;

public class WitherStormModChunkLoader$Instance {
    private ChunkPos current;
    private int radius;
    private boolean needsInit = true;
    private final ChunkLoader loader;

    public WitherStormModChunkLoader$Instance(ChunkLoader loader, ChunkPos current, int radius) {
        this.loader = loader;
        this.current = current;
        this.radius = radius;
    }

    public int getRadius() {
        return this.radius;
    }

    public ChunkPos getPos() {
        return this.current;
    }

    public void updateCurrentPosition(ChunkPos pos) {
        if (!this.current.equals(pos)) {
            this.unload();
            this.current = pos;
            this.load();
        }
    }

    public void unload() {
        WitherStormModChunkLoader.LOGGER.debug("Unloading chunk {}", this.current);
        WitherStormModChunkLoader.this.level.m_7726_().removeRegionTicket(WitherStormModChunkLoader.WITHER_STORM, this.current, this.radius, this.current, true);
    }

    public void load() {
        WitherStormModChunkLoader.LOGGER.debug("Loading chunk {} with radius {}", this.current, Integer.valueOf(this.radius));
        WitherStormModChunkLoader.this.level.m_7726_().addRegionTicket(WitherStormModChunkLoader.WITHER_STORM, this.current, this.radius, this.current, true);
    }

    public boolean checkAndClearNeedsInit() {
        boolean flag = this.needsInit;
        if (flag) {
            this.needsInit = false;
        }
        return flag;
    }
}
