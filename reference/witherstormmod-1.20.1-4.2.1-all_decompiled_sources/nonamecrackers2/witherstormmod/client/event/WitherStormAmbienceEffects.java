/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.event;

import java.awt.Color;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.client.capability.WitherStormDistantRenderer;
import nonamecrackers2.witherstormmod.client.init.WitherStormModClientCapabilities;
import nonamecrackers2.witherstormmod.client.renderer.entity.AbstractWitherStormRenderer;
import nonamecrackers2.witherstormmod.client.resources.WitherStormResourceConfigManager;
import nonamecrackers2.witherstormmod.client.resources.color.SkyColorSet;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

public class WitherStormAmbienceEffects {
    private static final int COLOR_TRANSITION = 40;
    private final Minecraft mc;
    private float alpha = 1f;
    private float alphaO = 1f;
    private int colorTransitionTime;
    private SkyColorSet current = SkyColorSet.DEFAULT_SKY_COLORS;
    private SkyColorSet previous = SkyColorSet.DEFAULT_SKY_COLORS;

    public WitherStormAmbienceEffects(Minecraft mc) {
        this.mc = mc;
    }

    public void tick() {
        if (((Boolean)WitherStormModConfig.CLIENT.renderSkyAmbienceEffects.get()).booleanValue()) {
            List<WitherStormEntity> storms = (List<WitherStormEntity>)(List)WitherStormAmbienceEffects.getApplicableEntities(this.mc.f_91073_);
            Vec3 cameraPos = this.mc.f_91063_.m_109153_().m_90583_();
            WitherStormEntity storm = (WitherStormEntity)storms.stream().sorted(Comparator.comparingInt(WitherStormEntity::getConsumedEntities).reversed()).findFirst().orElse(null);
            this.alphaO = this.alpha;
            if (storm != null && !storm.isDeadOrPlayingDead()) {
                float alpha = WitherStormAmbienceEffects.modifyEffectMagnitude(storm, Mth.m_14036_((float)(cameraPos.m_82554_((Vec3)storm.m_20182_()) - 200.0) * 0.005f, 0f, 1f));
                this.alpha = this.alpha + (alpha - this.alpha) / 25f;
                SkyColorSet set = WitherStormResourceConfigManager.INSTANCE.getColorSetByPhase(storm.getPhase()).skyColors();
                if (set != null) {
                    if (!set.equals(this.current)) {
                        this.previous = this.current;
                        this.current = set;
                        this.colorTransitionTime = 40;
                    }
                }
            } else {
                this.alpha = this.alpha + (1f - this.alpha) / 100f;
            }
            if (this.colorTransitionTime > 0) {
                this.colorTransitionTime = this.colorTransitionTime - 1;
            }
        }
    }

    public float lerpAlpha(float partialTicks) {
        return Mth.m_14179_(partialTicks, this.alphaO, this.alpha);
    }

    public Color lerpColorsByTransition(Function<SkyColorSet, Color> dayColorGetter, Function<SkyColorSet, Color> nightColorGetter, float partialTicks) {
        float lerp = Mth.m_14036_(((float)this.colorTransitionTime - partialTicks) / 40f, 0f, 1f);
        Color previous = WitherStormAmbienceEffects.lerpNightColors((Color)dayColorGetter.apply(this.previous), (Color)nightColorGetter.apply(this.previous), partialTicks);
        Color current = WitherStormAmbienceEffects.lerpNightColors((Color)dayColorGetter.apply(this.current), (Color)nightColorGetter.apply(this.current), partialTicks);
        int r = Mth.m_14143_(Mth.m_14179_(lerp, (float)current.getRed(), (float)previous.getRed()));
        int g = Mth.m_14143_(Mth.m_14179_(lerp, (float)current.getGreen(), (float)previous.getGreen()));
        int b = Mth.m_14143_(Mth.m_14179_(lerp, (float)current.getBlue(), (float)previous.getBlue()));
        int a = Mth.m_14143_(Mth.m_14179_(lerp, (float)current.getAlpha(), (float)previous.getAlpha()));
        return new Color(r, g, b, a);
    }

    private static Color lerpNightColors(Color day, @Nullable Color night, float partialTicks) {
        if (night != null) {
            float nightLerp = AbstractWitherStormRenderer.getNightTimeLerp(Minecraft.m_91087_().f_91073_, partialTicks);
            int r = Mth.m_14143_(Mth.m_14179_(nightLerp, (float)day.getRed(), (float)night.getRed()));
            int g = Mth.m_14143_(Mth.m_14179_(nightLerp, (float)day.getGreen(), (float)night.getGreen()));
            int b = Mth.m_14143_(Mth.m_14179_(nightLerp, (float)day.getBlue(), (float)night.getBlue()));
            int a = Mth.m_14143_(Mth.m_14179_(nightLerp, (float)day.getAlpha(), (float)night.getAlpha()));
            return new Color(r, g, b, a);
        }
        return day;
    }

    private static List<WitherStormEntity> getApplicableEntities(ClientLevel level) {
        return (List)WitherStormDistantRenderer.getAllStorms(level).stream().filter(WitherStormAmbienceEffects::lambda$getApplicableEntities$0).collect(Collectors.toList());
    }

    public static float modifyEffectMagnitude(WitherStormEntity storm, float alpha) {
        if (storm.getPhase() < 5) {
            return 1f;
        }
        if (storm.getPhase() == 5) {
            return Math.min(alpha + Mth.m_14036_(1f - storm.getPhaseProgress(), 0.15f, 1f), 1f);
        }
        return Math.min(alpha + 0.15f, 1f);
    }

    public static Vec3 modifySkyColor(Minecraft mc, Vec3 original, Vec3 cameraPos, float partialTicks) {
        return WitherStormAmbienceEffects.transitionColor(mc, cameraPos, original, SkyColorSet::skyColor, SkyColorSet::nightSkyColor, 200.0, partialTicks);
    }

    public static float modifySkyDarken(Minecraft mc, Vec3 cameraPos, float original, float partialTicks) {
        WitherStormAmbienceEffects effects = (WitherStormAmbienceEffects)mc.f_91073_.getCapability(WitherStormModClientCapabilities.AMBIENT_EFFECTS).orElse(null);
        if (effects != null) {
            return original * Math.min(effects.lerpAlpha(partialTicks) + 0.4f, 1f);
        }
        return original;
    }

    public static Vec3 modifyCloudColors(Minecraft mc, Vec3 cameraPos, Vec3 original, float partialTicks) {
        return WitherStormAmbienceEffects.transitionColor(mc, cameraPos, original, SkyColorSet::cloudColor, SkyColorSet::nightCloudColor, 200.0, partialTicks);
    }

    private static Vec3 transitionColor(Minecraft mc, Vec3 cameraPos, Vec3 original, Function<SkyColorSet, Color> dayColorGetter, Function<SkyColorSet, Color> nightColorGetter, double distance, float partialTicks) {
        WitherStormAmbienceEffects effects = (WitherStormAmbienceEffects)mc.f_91073_.getCapability(WitherStormModClientCapabilities.AMBIENT_EFFECTS).orElse(null);
        if (effects != null) {
            float alpha = effects.lerpAlpha(partialTicks);
            Color col = effects.lerpColorsByTransition(dayColorGetter, nightColorGetter, partialTicks);
            int[] tmp0 = new int[3];
            tmp0[0] = col.getRed();
            tmp0[1] = col.getGreen();
            tmp0[2] = col.getBlue();
            int[] color = tmp0;
            double rDelta = original.f_82479_ * 255.0 - (double)color[0];
            double gDelta = original.f_82480_ * 255.0 - (double)color[1];
            double bDelta = original.f_82481_ * 255.0 - (double)color[2];
            color[0] = (int)((double)color[0] + rDelta * (double)alpha);
            color[1] = (int)((double)color[1] + gDelta * (double)alpha);
            color[2] = (int)((double)color[2] + bDelta * (double)alpha);
            return new Vec3((double)color[0] / 255.0, (double)color[1] / 255.0, (double)color[2] / 255.0);
        }
        return original;
    }
}
