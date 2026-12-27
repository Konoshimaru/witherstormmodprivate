/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.resources.color;

import java.awt.Color;
import javax.annotation.Nullable;

public record SkyColorSet(Color skyColor, Color cloudColor, Color fogColor, @Nullable Color nightSkyColor, @Nullable Color nightCloudColor, @Nullable Color nightFogColor) {
    public static final SkyColorSet DEFAULT_SKY_COLORS = new SkyColorSet(new Color(20, 0, 19), new Color(28, 10, 27), new Color(133, 69, 62));

    public SkyColorSet(Color skyColor, Color cloudColor, Color fogColor) {
        this(skyColor, cloudColor, fogColor, null, null, null);
    }

    public SkyColorSet(Color skyColor, Color cloudColor, Color fogColor, @Nullable Color nightSkyColor, @Nullable Color nightCloudColor, @Nullable Color nightFogColor) {
        this.skyColor = skyColor;
        this.cloudColor = cloudColor;
        this.fogColor = fogColor;
        this.nightSkyColor = nightSkyColor;
        this.nightCloudColor = nightCloudColor;
        this.nightFogColor = nightFogColor;
    }

    public static Builder builder() {
        return new Builder();
    }

    public @Nullable Color nightSkyColor() {
        return this.nightSkyColor;
    }

    public @Nullable Color nightCloudColor() {
        return this.nightCloudColor;
    }

    public @Nullable Color nightFogColor() {
        return this.nightFogColor;
    }
}
