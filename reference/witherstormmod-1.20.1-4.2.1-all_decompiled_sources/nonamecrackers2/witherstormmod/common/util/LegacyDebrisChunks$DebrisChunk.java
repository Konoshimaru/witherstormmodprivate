/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.util;

import java.util.Random;
import net.minecraft.world.phys.Vec2;

public class LegacyDebrisChunks$DebrisChunk {
    private final Random random;
    private final float orbitOffset;
    private final float distanceFromCenter;
    private final float verticalOffset;
    private final float radius;
    private final Vec2 motion;
    public float speed;
    public float xRot;
    public float yRot;
    public float xRotO;
    public float yRotO;
    public float orbitalAngle;
    public float orbitalAngleO;
    public boolean disabled;

    public LegacyDebrisChunks$DebrisChunk(Random random) {
        this(random, 80, 20);
    }

    public LegacyDebrisChunks$DebrisChunk(Random random, int verticalOffset, int distanceFromCenter) {
        this.random = random;
        this.orbitOffset = (float)this.random.nextInt(360);
        this.distanceFromCenter = (float)((double)this.random.nextInt(distanceFromCenter) * 0.1 / 2.0);
        this.verticalOffset = (float)(this.random.nextInt(verticalOffset) / 2);
        this.radius = Math.max(0f, this.random.nextFloat() - 0.5f);
        this.motion = new Vec2((float)((this.random.nextInt(60) - 30) / 2), (float)((this.random.nextInt(60) - 30) / 2));
        this.speed = this.random.nextFloat() * 6f - 3f;
    }

    public float getOrbitOffset() {
        return this.orbitOffset;
    }

    public float distanceFromCenter() {
        return this.distanceFromCenter;
    }

    public float verticalOffset() {
        return this.verticalOffset;
    }

    public float getRadius() {
        return this.radius;
    }

    public Vec2 getMotion() {
        return this.motion;
    }

    public void setRotation(float x, float y) {
        this.xRotO = this.xRot;
        this.yRotO = this.yRot;
        this.xRot = x % 360f;
        this.yRot = y % 360f;
    }

    public void setOrbitalAngle(float angle) {
        this.orbitalAngleO = this.orbitalAngle;
        this.orbitalAngle = angle % 360f;
    }
}
