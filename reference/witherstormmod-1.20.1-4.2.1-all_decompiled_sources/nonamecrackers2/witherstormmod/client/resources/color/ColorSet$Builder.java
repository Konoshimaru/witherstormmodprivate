/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.resources.color;

import java.awt.Color;
import nonamecrackers2.witherstormmod.client.resources.color.ColorSet;
import nonamecrackers2.witherstormmod.client.resources.color.SkyColorSet;

public class ColorSet$Builder {
    private Color tractorBeamColor = ColorSet.DEFAULT.tractorBeamColor;
    private Color tractorBeamNightColor = ColorSet.DEFAULT.tractorBeamNightColor;
    private Color nightShineColor = ColorSet.DEFAULT.nightShineColor;
    private SkyColorSet skyColors = ColorSet.DEFAULT.skyColors;

    private ColorSet$Builder() {
    }

    public Color getTractorBeamColor() {
        return this.tractorBeamColor;
    }

    public Color getTractorBeamNightColor() {
        return this.tractorBeamNightColor;
    }

    public Color getNightShineColor() {
        return this.nightShineColor;
    }

    public SkyColorSet getSkyColors() {
        return this.skyColors;
    }

    public ColorSet.Builder setTractorBeamColor(Color color) {
        this.tractorBeamColor = color;
        this.tractorBeamNightColor = color;
        return this;
    }

    public ColorSet.Builder setTractorBeamNightColor(Color color) {
        this.tractorBeamNightColor = color;
        return this;
    }

    public ColorSet.Builder setNightShineColor(Color color) {
        this.nightShineColor = color;
        return this;
    }

    public ColorSet.Builder setSkyColors(SkyColorSet colors) {
        this.skyColors = colors;
        return this;
    }

    public ColorSet.Builder copy() {
        return new ColorSet.Builder().setTractorBeamColor(this.tractorBeamColor).setNightShineColor(this.nightShineColor).setTractorBeamNightColor(this.tractorBeamNightColor).setSkyColors(this.skyColors);
    }

    public ColorSet build() {
        return new ColorSet(this.tractorBeamColor, this.tractorBeamNightColor, this.nightShineColor, this.skyColors);
    }
}
