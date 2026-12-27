/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.resources.color;

import java.awt.Color;
import nonamecrackers2.witherstormmod.client.resources.color.SkyColorSet;

public record ColorSet(Color tractorBeamColor, Color tractorBeamNightColor, Color nightShineColor, SkyColorSet skyColors) {
    public static final ColorSet DEFAULT = new ColorSet(new Color(128, 77, 204), new Color(128, 77, 204), new Color(150, 59, 255, 75), SkyColorSet.DEFAULT_SKY_COLORS);

    public static Builder builder() {
        return new Builder();
    }
}
