/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.resources.texture;

import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.renderer.entity.AbstractWitherStormRenderer;
import nonamecrackers2.witherstormmod.client.resources.texture.TextureSet;

public class TextureSet$Builder {
    private ResourceLocation invulnerable = AbstractWitherStormRenderer.WITHER_STORM_INVULNERABLE_LOCATION;
    private ResourceLocation main = AbstractWitherStormRenderer.WITHER_STORM_LOCATION;
    private ResourceLocation emissiveDecal = AbstractWitherStormRenderer.EMISSIVE_DECAL;
    private ResourceLocation debrisRing = AbstractWitherStormRenderer.DEBRIS_RING;

    private TextureSet$Builder() {
    }

    public TextureSet.Builder setInvulnerable(ResourceLocation invulnerable) {
        this.invulnerable = invulnerable;
        return this;
    }

    public TextureSet.Builder setMain(ResourceLocation main) {
        this.main = main;
        return this;
    }

    public TextureSet.Builder setEmissiveDecal(ResourceLocation emissiveDecal) {
        this.emissiveDecal = emissiveDecal;
        return this;
    }

    public TextureSet.Builder setDebrisRing(ResourceLocation debrisRing) {
        this.debrisRing = debrisRing;
        return this;
    }

    public TextureSet build() {
        return new TextureSet(this.invulnerable, this.main, this.emissiveDecal, this.debrisRing);
    }
}
