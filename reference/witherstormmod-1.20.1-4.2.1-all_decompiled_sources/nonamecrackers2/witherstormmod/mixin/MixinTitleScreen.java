/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.mixin;

import net.minecraft.Util;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.client.renderer.PanoramaRenderer;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={TitleScreen.class})
public class MixinTitleScreen {
    private static final CubeMap WITHERSTORMMOD_CUBE_MAP = (CubeMap)Util.m_137469_(new CubeMap(new ResourceLocation("textures/gui/title/background/panorama")), MixinTitleScreen::lambda$static$0);
    private final PanoramaRenderer witherstormmodPanorama;

    public MixinTitleScreen() {
        this.witherstormmodPanorama = new PanoramaRenderer(WITHERSTORMMOD_CUBE_MAP);
    }

    @Redirect(method={"render"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/renderer/PanoramaRenderer;render(FF)V"))
    public void render_overridePanorama(PanoramaRenderer panorama, float partialTicks, float alpha) {
        if (((Boolean)WitherStormModConfig.CLIENT.customPanorama.get()).booleanValue()) {
            this.witherstormmodPanorama.m_110003_(partialTicks, alpha);
        } else {
            panorama.m_110003_(partialTicks, alpha);
        }
    }
}
