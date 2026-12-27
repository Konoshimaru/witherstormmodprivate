/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.util;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class LegacyDebrisChunks {
    private final List<DebrisChunk> chunks;
    private final float radius;
    private final float yOffset;
    private final int phase;

    public LegacyDebrisChunks(boolean hidden, int amount, float radius, float yOffset, int verticalOffset, int distanceFromCenter, float boundary, int phase) {
        List<DebrisChunk> debris = new ArrayList();
        for (int i = 0; i < amount; i++) {
            Random debrisRandom = new Random();
            DebrisChunk chunk = new DebrisChunk(debrisRandom, verticalOffset, distanceFromCenter);
            chunk.disabled = hidden;
            debris.add(chunk);
        }
        this.chunks = debris;
        this.radius = radius;
        this.yOffset = yOffset;
        this.phase = phase;
        this.clean();
    }

    public LegacyDebrisChunks(boolean hidden, int amount, float radius, float yOffset, int phase) {
        this(hidden, amount, radius, yOffset, 80, 20, 0.3f, phase);
    }

    private void clean() {
        List<DebrisChunk> chunks = (List<DebrisChunk>)(List)Lists.newArrayList(this.chunks);
        int i = 0;
        while (true) {
            if (i >= chunks.size()) break;
            DebrisChunk chunk = (DebrisChunk)chunks.get(i);
            if (chunk.distanceFromCenter >= 0.3f) {
                i++;
                continue;
            }
            this.chunks.remove(chunk);
            i++;
        }
    }

    public List<DebrisChunk> getChunks() {
        return (List<DebrisChunk>)(List)this.chunks;
    }

    public float getRadius() {
        return this.radius;
    }

    public float getYOffset() {
        return this.yOffset;
    }

    public int getRequiredPhase() {
        return this.phase;
    }
}
