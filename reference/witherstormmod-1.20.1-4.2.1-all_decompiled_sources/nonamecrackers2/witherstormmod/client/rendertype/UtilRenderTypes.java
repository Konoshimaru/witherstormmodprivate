/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.rendertype;

import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.init.WitherStormModShaders;

public class UtilRenderTypes {
    private static final RenderStateShard.ShaderStateShard ENTITY_DECAL_SHADER = new RenderStateShard.ShaderStateShard(GameRenderer::m_172688_);
    private static final RenderStateShard.ShaderStateShard EYES_SHADER = new RenderStateShard.ShaderStateShard(GameRenderer::m_172700_);
    private static final RenderStateShard.TransparencyStateShard TRANSLUCENT_TRANSPARENCY = new RenderStateShard.TransparencyStateShard("translucent_transparency", UtilRenderTypes::lambda$static$0, UtilRenderTypes::lambda$static$1);
    private static final RenderStateShard.TransparencyStateShard ADDITIVE_TRANSPARENCY = new RenderStateShard.TransparencyStateShard("additive_transparency", UtilRenderTypes::lambda$static$2, UtilRenderTypes::lambda$static$3);
    protected static final RenderStateShard.TransparencyStateShard NO_TRANSPARENCY = new RenderStateShard.TransparencyStateShard("no_transparency", UtilRenderTypes::lambda$static$4, UtilRenderTypes::lambda$static$5);
    private static final RenderStateShard.CullStateShard NO_CULL = new RenderStateShard.CullStateShard(false);
    private static final RenderStateShard.CullStateShard CULL = new RenderStateShard.CullStateShard(false);
    private static final RenderStateShard.LightmapStateShard LIGHTMAP = new RenderStateShard.LightmapStateShard(true);
    private static final RenderStateShard.OverlayStateShard OVERLAY = new RenderStateShard.OverlayStateShard(true);
    private static final RenderStateShard.DepthTestStateShard EQUAL_DEPTH_TEST = new RenderStateShard.DepthTestStateShard("==", 514);
    private static final RenderStateShard.WriteMaskStateShard COLOR_WRITE = new RenderStateShard.WriteMaskStateShard(true, false);
    private static final RenderStateShard.ShaderStateShard WITHER_STORM_SHADER = new RenderStateShard.ShaderStateShard(WitherStormModShaders::getWitherStormShader);
    private static final RenderStateShard.ShaderStateShard WITHER_STORM_DISSOLVE_SHADER = new RenderStateShard.ShaderStateShard(WitherStormModShaders::getWitherStormDissolveShader);
    private static final Function<ResourceLocation, RenderType> ENTITY_DECAL_TRANSLUCENT = Util.m_143827_(UtilRenderTypes::lambda$static$6);
    private static final Function<ResourceLocation, RenderType> EMISSIVE_NO_CULL = Util.m_143827_(UtilRenderTypes::lambda$static$7);
    private static final Function<ResourceLocation, RenderType> EMISSIVE_TRANSLUCENT = Util.m_143827_(UtilRenderTypes::lambda$static$8);
    private static final Function<ResourceLocation, RenderType> WITHER_STORM = Util.m_143827_(UtilRenderTypes::lambda$static$9);
    private static final Function<ResourceLocation, RenderType> WITHER_STORM_DISSOLVE = Util.m_143827_(UtilRenderTypes::lambda$static$10);
    private static final Function<ResourceLocation, RenderType> WITHER_STORM_DECAL = Util.m_143827_(UtilRenderTypes::lambda$static$11);

    public static RenderType entityDecalTranslucent(ResourceLocation tex) {
        return (RenderType)ENTITY_DECAL_TRANSLUCENT.apply(tex);
    }

    public static RenderType emissiveNoCull(ResourceLocation tex) {
        return (RenderType)EMISSIVE_NO_CULL.apply(tex);
    }

    public static RenderType emissiveTranslucent(ResourceLocation tex) {
        return (RenderType)EMISSIVE_TRANSLUCENT.apply(tex);
    }

    public static RenderType witherStorm(ResourceLocation tex) {
        return (RenderType)WITHER_STORM.apply(tex);
    }

    public static RenderType witherStormDissolve(ResourceLocation tex) {
        return (RenderType)WITHER_STORM_DISSOLVE.apply(tex);
    }

    public static RenderType witherStormDecal(ResourceLocation tex) {
        return (RenderType)WITHER_STORM_DECAL.apply(tex);
    }
}
