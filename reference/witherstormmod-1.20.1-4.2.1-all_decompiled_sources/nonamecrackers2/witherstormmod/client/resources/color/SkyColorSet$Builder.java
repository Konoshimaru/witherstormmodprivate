/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.resources.color;

import java.awt.Color;
import javax.annotation.Nullable;
import nonamecrackers2.witherstormmod.client.resources.color.SkyColorSet;

public class SkyColorSet$Builder {
    private Color skyDarkenColor = SkyColorSet.DEFAULT_SKY_COLORS.skyColor();
    private Color skyDarkenCloudColor = SkyColorSet.DEFAULT_SKY_COLORS.cloudColor();
    private Color skyDarkenFogColor = SkyColorSet.DEFAULT_SKY_COLORS.fogColor();
    @Nullable
    private Color nightSkyDarkenColor;
    @Nullable
    private Color nightSkyDarkenCloudColor;
    @Nullable
    private Color nightSkyDarkenFogColor;

    private SkyColorSet$Builder() {
    }

    public SkyColorSet.Builder setSkyColor(Color color) {
        this.skyDarkenColor = color;
        return this;
    }

    public SkyColorSet.Builder setCloudColor(Color color) {
        this.skyDarkenCloudColor = color;
        return this;
    }

    public SkyColorSet.Builder setFogColor(Color color) {
        this.skyDarkenFogColor = color;
        return this;
    }

    public SkyColorSet.Builder setNightSkyColor(Color color) {
        this.nightSkyDarkenColor = color;
        return this;
    }

    public SkyColorSet.Builder setNightCloudColor(Color color) {
        this.nightSkyDarkenCloudColor = color;
        return this;
    }

    public SkyColorSet.Builder setNightFogColor(Color color) {
        this.nightSkyDarkenFogColor = color;
        return this;
    }

    public SkyColorSet build() {
        return new SkyColorSet(this.skyDarkenColor, this.skyDarkenCloudColor, this.skyDarkenFogColor, this.nightSkyDarkenColor, this.nightSkyDarkenCloudColor, this.nightSkyDarkenFogColor);
    }
}
