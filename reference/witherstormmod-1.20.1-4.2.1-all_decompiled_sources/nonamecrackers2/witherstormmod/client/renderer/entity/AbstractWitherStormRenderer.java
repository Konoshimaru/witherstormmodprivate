/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.crackerslib.common.compat.CompatHelper;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.client.init.WitherStormModRenderers;
import nonamecrackers2.witherstormmod.client.instancing.RenderBufferer;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.SantaHatModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.AbstractWitherStormModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.HeadModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormCommandBlockModel;
import nonamecrackers2.witherstormmod.client.rendertype.UtilRenderTypes;
import nonamecrackers2.witherstormmod.client.resources.WitherStormResourceConfigManager;
import nonamecrackers2.witherstormmod.client.resources.color.ColorSet;
import nonamecrackers2.witherstormmod.client.resources.texture.TextureSet;
import nonamecrackers2.witherstormmod.client.util.SpecialDay;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.MainHead;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.WitherStormHead;
import nonamecrackers2.witherstormmod.common.entity.section.Section;
import nonamecrackers2.witherstormmod.common.util.DebrisCluster;
import nonamecrackers2.witherstormmod.common.util.DebrisRingSettings;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public abstract class AbstractWitherStormRenderer<T extends WitherStormEntity, M extends AbstractWitherStormModel<T>>
extends EntityRenderer<T> {
    private static final Color MAIN_HEAD_COLOR = new Color(1f, 0.6f, 0f);
    private static final Color EXTRA_HEAD_COLOR = new Color(1f, 1f, 0f);
    public static final ResourceLocation WITHER_STORM_INVULNERABLE_LOCATION = new ResourceLocation("witherstormmod", "textures/entity/wither_storm/wither_storm_invulnerable.png");
    public static final ResourceLocation WITHER_STORM_LOCATION = new ResourceLocation("witherstormmod", "textures/entity/wither_storm/wither_storm.png");
    public static final ResourceLocation WITHER_STORM_EXPLODING_LOCATION = new ResourceLocation("witherstormmod", "textures/entity/wither_storm/wither_storm_exploding.png");
    public static final ResourceLocation EMISSIVE_DECAL = new ResourceLocation("witherstormmod", "textures/entity/wither_storm/wither_storm_emissive_decal.png");
    public static final ResourceLocation HURT_OVERLAY = new ResourceLocation("witherstormmod", "textures/entity/wither_storm/wither_storm_hurt_overlay.png");
    public static final ResourceLocation PULSE = new ResourceLocation("witherstormmod", "textures/entity/wither_storm/wither_storm_pulse.png");
    public static final ResourceLocation DEBRIS_RING = new ResourceLocation("witherstormmod", "textures/entity/wither_storm/debris.png");
    public static final ResourceLocation SHINE = new ResourceLocation("witherstormmod", "textures/entity/wither_storm/shine.png");
    public static final ResourceLocation PINK_WITHER_STORM_LOCATION = new ResourceLocation("witherstormmod", "textures/misc/pink_wither_storm.png");
    public static final ResourceLocation WITHER_ARMOR_LOCATION = new ResourceLocation("textures/entity/wither/wither_armor.png");
    protected final SantaHatModel santaHat;
    @Nullable
    protected final SpecialDay specialDay;
    protected M model;
    protected WitherStormCommandBlockModel<T> swirlModel;

    public AbstractWitherStormRenderer(EntityRendererProvider.Context context, M model) {
        super(context);
        this.model = model;
        this.swirlModel = new WitherStormCommandBlockModel(context.m_174023_(WitherStormModRenderers.WITHER_STORM_ARMOR));
        this.santaHat = new SantaHatModel(context.m_174023_(WitherStormModRenderers.SANTA_HAT));
        this.specialDay = SpecialDay.getForCurrentDate();
    }

    public void updateModel(T entity) {
        this.model = (M)this.fetchModel(entity);
    }

    public M getModel() {
        return this.model;
    }

    public abstract M fetchModel(T var1);

    protected int getBlockLightLevel(T entity, BlockPos pos) {
        return Math.max(0, (int)((100f - entity.getFadeAnimation()) / 4f - 10f));
    }

    public void render(T entity, float yRot, float partialTicks, PoseStack stack, MultiBufferSource buffer, int packedLight) {
        stack.m_85836_();
        this.updateModel(entity);
        AbstractWitherStormRenderer.renderDebrisClusters((ResourceLocation)this.getTextureLocation(entity), entity, stack, buffer, partialTicks, packedLight);
        float yBodyRot = Mth.m_14189_(partialTicks, entity.f_20884_, entity.f_20883_);
        float xBodyRot = Mth.m_14189_(partialTicks, entity.xBodyRotO, entity.xBodyRot);
        float yHeadRot = Mth.m_14189_(partialTicks, entity.f_20886_, entity.f_20885_);
        float netRot = yHeadRot - yBodyRot;
        float xRot = Mth.m_14179_(partialTicks, entity.f_19860_, entity.m_146909_());
        float bob = (float)entity.f_19797_ + partialTicks;
        this.setupRotations(entity, stack, xBodyRot, yBodyRot, partialTicks);
        stack.m_85841_(-1f, -1f, 1f);
        this.scale(entity, stack, partialTicks);
        stack.m_252880_(0f, -1.501f, 0f);
        this.model.setupAnimations(entity, partialTicks, bob, netRot, xRot);
        int i = LivingEntityRenderer.m_115338_(entity, 0f);
        boolean shadersEnabled = CompatHelper.areShadersRunning();
        RenderType emissive = ((Boolean)WitherStormModConfig.CLIENT.renderEmissiveDecalForHeads.get()).booleanValue() ? UtilRenderTypes.emissiveTranslucent(this.getEmissiveDecalLocation(entity)) : RenderType.m_110452_(this.getEmissiveDecalLocation(entity));
        RenderType massEmissive = RenderType.m_110488_(this.getEmissiveDecalLocation(entity));
        RenderType hurtOverlay = RenderType.m_110473_(HURT_OVERLAY);
        if (entity.getDeathTime() > 0) {
            float fade = Math.min((float)entity.getDeathTime(), 400f) / 400f;
            RenderType explodingType = shadersEnabled ? RenderType.m_173235_(this.getExplodingTextureLocation(entity)) : UtilRenderTypes.witherStormDissolve(this.getExplodingTextureLocation(entity));
            this.model.render(entity, stack, buffer, explodingType, null, null, hurtOverlay, packedLight, OverlayTexture.f_118083_, 1f, 1f, 1f, fade);
            RenderType decalType = shadersEnabled ? RenderType.m_110479_(this.getTextureLocation(entity)) : UtilRenderTypes.witherStormDecal(this.getTextureLocation(entity));
            this.model.render(entity, stack, buffer, decalType, emissive, massEmissive, hurtOverlay, packedLight, i, 1f, 1f, 1f, 1f);
        } else {
            this.model.render(entity, stack, buffer, shadersEnabled ? RenderType.m_110458_(this.getTextureLocation(entity)) : UtilRenderTypes.witherStorm(this.getTextureLocation(entity)), emissive, massEmissive, hurtOverlay, packedLight, i, 1f, 1f, 1f, 1f);
        }
        if (entity.m_7090_()) {
            this.renderEnergyShield(entity, stack, buffer, partialTicks, bob, netRot, xRot, packedLight, i);
        }
        if (this.specialDay == SpecialDay.CHRISTMAS) {
            this.renderChristmasFestivities(entity, stack, buffer, packedLight, i);
        }
        if (((Boolean)WitherStormModConfig.CLIENT.renderPulse.get()).booleanValue() && entity.isBeingTornApart() && !entity.m_21224_()) {
            this.renderPulsing(entity, stack, buffer, partialTicks, packedLight, i);
        }
        stack.m_85849_();
        super.m_7392_(entity, yRot, partialTicks, stack, buffer, packedLight);
    }

    protected void renderEnergyShield(T entity, PoseStack stack, MultiBufferSource bufferSource, float partialTicks, float bob, float yRot, float xRot, int packedLight, int overlayTexture) {
        this.swirlModel.setupAnimations(entity, partialTicks, bob, yRot, xRot);
        float xOffset = Mth.m_14089_(bob * 0.02f) * 3f;
        RenderType type = RenderType.m_110436_(WITHER_ARMOR_LOCATION, xOffset % 1f, bob * 0.01f % 1f);
        this.swirlModel.render(entity, stack, bufferSource, type, null, null, null, packedLight, overlayTexture, 1f, 1f, 1f, 1f);
    }

    protected void renderChristmasFestivities(T entity, PoseStack stack, MultiBufferSource bufferSource, int packedLight, int overlayTexture) {
        ObjectIterator var6 = ((M)this.getModel()).heads.int2ObjectEntrySet().iterator();
        while (true) {
            if (!var6.hasNext()) break;
            Int2ObjectMap.Entry<HeadModel<T>> entry = (Int2ObjectMap.Entry<HeadModel<T>>)(Int2ObjectMap.Entry)(Int2ObjectMap.Entry)var6.next();
            if (!entity.areOtherHeadsDisabled() || entry.getIntKey() == 0) {
                stack.m_85836_();
                HeadModel<T> model = (HeadModel<T>)(HeadModel)(HeadModel)entry.getValue();
                model.scale(stack);
                model.root().m_104299_(stack);
                this.santaHat.m_7695_(stack, (VertexConsumer)bufferSource.m_6299_(this.santaHat.m_103119_(SantaHatModel.TEXTURE)), packedLight, overlayTexture, 1f, 1f, 1f, 1f);
                stack.m_85849_();
            }
        }
    }

    protected void renderPulsing(T entity, PoseStack stack, MultiBufferSource bufferSource, float partialTicks, int packedLight, int overlayTexture) {
        if (this.model.getMassModel(entity) != null) {
            VertexConsumer builder = bufferSource.m_6299_(RenderType.m_110473_(this.getPulseTextureLocation(entity)));
            int k = 0;
            while (true) {
                if (k >= this.getPulseAmount(entity)) break;
                float tick = (float)(entity.f_19797_ + k) + partialTicks;
                long seed = (long)(tick / 20f);
                RandomSource random = RandomSource.m_216335_(seed + (long)((double)k * 3.141592653589793));
                ModelPart part = this.model.getRandomPart(entity, random);
                Vector3f pos = AbstractWitherStormRenderer.getRandomPointOnCubeSurface(part.m_233558_(random), random);
                ModelPart mirror = new ModelPart((List)CubeListBuilder.m_171558_().m_171514_(random.m_188503_(28), Math.max(16, random.m_188503_(30))).m_171488_(pos.x(), pos.y(), pos.z(), 1f, 1f, 1f, new CubeDeformation(0.01f)).m_171557_().stream().map(AbstractWitherStormRenderer::lambda$renderPulsing$0).collect(Collectors.toList()), Maps.newHashMap());
                ModelPart mass = this.model.getMassModel(entity);
                mirror.f_104200_ = mass.f_104200_;
                mirror.f_104201_ = mass.f_104201_;
                mirror.f_104202_ = mass.f_104202_;
                if (part != mass) {
                    mirror.f_104200_ = mirror.f_104200_ + part.f_104200_;
                    mirror.f_104201_ = mirror.f_104201_ + part.f_104201_;
                    mirror.f_104202_ = mirror.f_104202_ + part.f_104202_;
                }
                mirror.f_104203_ = part.f_104203_;
                mirror.f_104204_ = part.f_104204_;
                mirror.f_104205_ = part.f_104205_;
                stack.m_85836_();
                stack.m_85841_(entity.isMirrored() ? -1f : 1f, 1f, 1f);
                this.model.scaleMass(stack);
                float fade = 1f - tick % 20f * 0.1f / 2f;
                int overlayCoords = LivingEntityRenderer.m_115338_(entity, 0f);
                mirror.m_104306_(stack, builder, packedLight, overlayCoords, 1f, 1f, 1f, fade);
                stack.m_85849_();
                k++;
            }
        }
    }

    public void renderTractorBeams(T entity, PoseStack stack, MultiBufferSource buffer, float partialTicks, int packedLight) {
        ObjectIterator var6 = ((M)this.getModel()).heads.int2ObjectEntrySet().iterator();
        while (true) {
            if (!var6.hasNext()) break;
            Int2ObjectMap.Entry<HeadModel<T>> entry = (Int2ObjectMap.Entry<HeadModel<T>>)(Int2ObjectMap.Entry)(Int2ObjectMap.Entry)var6.next();
            HeadModel<T> head = (HeadModel<T>)(HeadModel)(HeadModel)entry.getValue();
            stack.m_85836_();
            if (head.shouldRenderTractorBeam(entity, entry.getIntKey())) {
                Minecraft mc = Minecraft.m_91087_();
                Vec3 pos = mc.f_91063_.m_109153_().m_90583_();
                double distance = pos.m_82554_((Vec3)entity.m_20182_());
                float renderDistance = (float)((Integer)mc.f_91066_.m_231984_().m_231551_()).intValue() / 16f;
                float distLerp = AbstractWitherStormRenderer.getDistanceLerp(distance, renderDistance);
                float nightLerp = AbstractWitherStormRenderer.getNightTimeLerp((Level)entity.m_9236_(), partialTicks);
                float alpha = distLerp * (1f - nightLerp);
                boolean rainbow = !(!entity.m_8077_()) && (!(!entity.m_7755_().getString().equals("jeb_")));
                if (!rainbow) {
                    if (entity instanceof WitherStormSegmentEntity) {
                        WitherStormSegmentEntity segment = (WitherStormSegmentEntity)entity;
                        WitherStormEntity parent = segment.getParent();
                        if (parent != null) {
                            if (parent.m_8077_()) {
                                if (parent.m_7755_().getString().equals("jeb_")) {
                                    rainbow = true;
                                }
                            }
                        }
                    }
                }
                float r;
                float g;
                float b;
                if (rainbow) {
                    float[] rainbowColor = AbstractWitherStormRenderer.getRainbowColor(entity, entry.getIntKey(), partialTicks);
                    r = rainbowColor[0];
                    g = rainbowColor[1];
                    b = rainbowColor[2];
                } else {
                    if (this.specialDay != null) {
                        Color color = this.specialDay.getColor(entity, partialTicks, entry.getIntKey());
                        r = (float)color.getRed() / 255f;
                        g = (float)color.getGreen() / 255f;
                        b = (float)color.getBlue() / 255f;
                    } else {
                        ColorSet set = WitherStormResourceConfigManager.INSTANCE.getColorSetByPhase(entity.getPhase());
                        Color color = set.tractorBeamColor();
                        Color night = set.tractorBeamNightColor();
                        r = Mth.m_14179_(nightLerp, (float)color.getRed(), (float)night.getRed()) / 255f;
                        g = Mth.m_14179_(nightLerp, (float)color.getGreen(), (float)night.getGreen()) / 255f;
                        b = Mth.m_14179_(nightLerp, (float)color.getBlue(), (float)night.getBlue()) / 255f;
                    }
                }
                if (((Boolean)WitherStormModConfig.CLIENT.distantFog.get()).booleanValue()) {
                    float rDelta = 0.3f - r;
                    float gDelta = 0.3f - g;
                    float bDelta = 0.3f - b;
                    r = r + rDelta * alpha;
                    g = g + gDelta * alpha;
                    b = b + bDelta * alpha;
                }
                double cutoff = entity.getTractorBeamCutoffDistance(entry.getIntKey());
                if (cutoff != -1.0) {
                    cutoff = cutoff / (double)this.model.headScale + 10.0;
                }
                head.renderTractorBeam(entity, stack, buffer, packedLight, r, g, b, 0.5f, partialTicks, cutoff, 0.5f * (1f - distLerp));
            }
            stack.m_85849_();
        }
    }

    private static float[] getRainbowColor(WitherStormEntity entity, int offset, float partialTicks) {
        int tickCount = entity.f_19797_ / 25 + entity.m_19879_() + offset;
        int allDyeColors = DyeColor.values().length;
        int k = tickCount % allDyeColors;
        int l = (tickCount + 1) % allDyeColors;
        float f3 = ((float)(entity.f_19797_ % 25) + partialTicks) / 25f;
        float[] afloat1 = Sheep.m_29829_(DyeColor.m_41053_(k));
        float[] afloat2 = Sheep.m_29829_(DyeColor.m_41053_(l));
        float r = afloat1[0] * (1f - f3) + afloat2[0] * f3;
        float g = afloat1[1] * (1f - f3) + afloat2[1] * f3;
        float b = afloat1[2] * (1f - f3) + afloat2[2] * f3;
        float[] tmp0 = new float[3];
        tmp0[0] = r;
        tmp0[1] = g;
        tmp0[2] = b;
        return tmp0;
    }

    public void prepareHeadAnimsForTractorBeams(T entity, float partialTicks) {
        ObjectIterator var3 = this.model.heads.int2ObjectEntrySet().iterator();
        while (true) {
            if (!var3.hasNext()) break;
            Int2ObjectMap.Entry<HeadModel<T>> entry = (Int2ObjectMap.Entry<HeadModel<T>>)(Int2ObjectMap.Entry)(Int2ObjectMap.Entry)var3.next();
            HeadModel<T> head = (HeadModel<T>)(HeadModel)(HeadModel)entry.getValue();
            float yBodyRot = Mth.m_14189_(partialTicks, entity.f_20884_, entity.f_20883_);
            float yHeadRot = Mth.m_14189_(partialTicks, entity.f_20886_, entity.f_20885_);
            float yRot = yHeadRot - yBodyRot;
            float xRot = Mth.m_14179_(partialTicks, entity.f_19860_, entity.m_146909_());
            float bob = (float)entity.f_19797_ + partialTicks;
            head.setupAnimations(entity, partialTicks, bob, yRot, xRot, entry.getIntKey());
        }
    }

    public boolean shouldRender(T entity, Frustum clipping, double x, double y, double z) {
        if (!entity.m_6000_(x, y, z)) {
            return false;
        }
        if (!(entity.isOnDistantRenderer()) && (!(!entity.f_19811_))) {
            return true;
        }
        AABB box = entity.m_6921_().m_82400_(0.5);
        if (box.m_82392_() || box.m_82309_() == 0.0) {
            box = new AABB(entity.m_20185_() - 2.0, entity.m_20186_() - 2.0, entity.m_20189_() - 2.0, entity.m_20185_() + 2.0, entity.m_20186_() + 2.0, entity.m_20189_() + 2.0);
        }
        return clipping.m_113029_(box);
    }

    protected boolean shouldShowName(T entity) {
        return !(!super.m_6512_(entity)) && ((entity.m_6052_()) || (!(!entity.m_8077_()) && (!(entity != this.f_114476_.f_114359_))));
    }

    public void renderDebrisRings(WitherStormEntity entity, PoseStack stack, MultiBufferSource buffer, float partialTicks, int packedLightIn) {
        Minecraft mc = Minecraft.m_91087_();
        Vec3 pos = mc.f_91063_.m_109153_().m_90583_();
        double distance = pos.m_82554_((Vec3)entity.m_20182_());
        float baseAlpha = Mth.m_14036_((float)(400.0 - distance) * 0.005f, 0.2f, 0.5f);
        ResourceLocation tex = WitherStormResourceConfigManager.INSTANCE.getTextureSetByPhase(entity.getPhase()).debrisRing();
        VertexConsumer debrisBuilder = buffer.m_6299_(RenderType.m_110470_(tex));
        Iterator var13 = entity.getDebrisRings().iterator();
        while (true) {
            if (!var13.hasNext()) break;
            DebrisRingSettings settings = (DebrisRingSettings)var13.next();
            if (settings.alpha() <= 0f) {
                continue;
            }
            if (entity.getPhase() < settings.getPhaseRequirement()) {
                continue;
            }
            stack.m_85836_();
            int segments = settings.getSegments();
            float bottomRadius = settings.getBottomRadius();
            float topRadius = settings.getTopRadius();
            float y = settings.getY();
            float height = settings.getHeight();
            float alpha = settings.alpha() * baseAlpha;
            PoseStack.Pose entry = stack.m_85850_();
            Matrix4f matrix4f = entry.m_252922_();
            Matrix3f matrix3f = entry.m_252943_();
            float u = 0f;
            float v = 0f;
            float uMax = 1f;
            float vMax = 1f;
            float tickCount = ((float)entity.f_19797_ + partialTicks) * (settings.getSpeedModifier() * (settings.clockwise() ? 1f : -1f));
            for (int i = 0; i < segments; i++) {
                float theta = (float)(6.283185307179586 / (double)segments);
                float angle = theta * (float)i + tickCount;
                float x = Mth.m_14089_(angle);
                float z = Mth.m_14031_(angle);
                float angle2 = theta * (float)(i + 1) + tickCount;
                float x2 = Mth.m_14089_(angle2);
                float z2 = Mth.m_14031_(angle2);
                debrisBuilder.m_252986_(matrix4f, x * bottomRadius, y, z * bottomRadius).m_85950_(1f, 1f, 1f, alpha).m_7421_(u, v).m_86008_(OverlayTexture.f_118083_).m_85969_(packedLightIn).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
                debrisBuilder.m_252986_(matrix4f, x * topRadius, height, z * topRadius).m_85950_(1f, 1f, 1f, alpha).m_7421_(u, vMax).m_86008_(OverlayTexture.f_118083_).m_85969_(packedLightIn).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
                debrisBuilder.m_252986_(matrix4f, x2 * topRadius, height, z2 * topRadius).m_85950_(1f, 1f, 1f, alpha).m_7421_(uMax, vMax).m_86008_(OverlayTexture.f_118083_).m_85969_(packedLightIn).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
                debrisBuilder.m_252986_(matrix4f, x2 * bottomRadius, y, z2 * bottomRadius).m_85950_(1f, 1f, 1f, alpha).m_7421_(uMax, v).m_86008_(OverlayTexture.f_118083_).m_85969_(packedLightIn).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
                debrisBuilder.m_252986_(matrix4f, x2 * bottomRadius, y, z2 * bottomRadius).m_85950_(1f, 1f, 1f, alpha).m_7421_(uMax, vMax).m_86008_(OverlayTexture.f_118083_).m_85969_(packedLightIn).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
                debrisBuilder.m_252986_(matrix4f, x2 * topRadius, height, z2 * topRadius).m_85950_(1f, 1f, 1f, alpha).m_7421_(uMax, v).m_86008_(OverlayTexture.f_118083_).m_85969_(packedLightIn).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
                debrisBuilder.m_252986_(matrix4f, x * topRadius, height, z * topRadius).m_85950_(1f, 1f, 1f, alpha).m_7421_(u, v).m_86008_(OverlayTexture.f_118083_).m_85969_(packedLightIn).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
                debrisBuilder.m_252986_(matrix4f, x * bottomRadius, y, z * bottomRadius).m_85950_(1f, 1f, 1f, alpha).m_7421_(u, vMax).m_86008_(OverlayTexture.f_118083_).m_85969_(packedLightIn).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            }
            stack.m_85849_();
        }
    }

    public static void renderDebrisClusters(ResourceLocation tex, WitherStormEntity entity, PoseStack stack, MultiBufferSource bufferSource, float partialTicks, int packedLight) {
        block399: {
            if (!((Boolean)WitherStormModConfig.CLIENT.renderDebrisCloud.get()).booleanValue()) break block399;
            if (((Boolean)WitherStormModConfig.CLIENT.renderDistantDebris.get()).booleanValue() || entity.isOnDistantRenderer()) {
                if (!((Boolean)WitherStormModConfig.CLIENT.renderDistantDebris.get()).booleanValue()) break block399;
            }
            Iterator var6 = entity.getDebrisClusters().iterator();
            while (true) {
                if (!var6.hasNext()) break;
                DebrisCluster cluster = (DebrisCluster)var6.next();
                if (cluster.isDisabled()) {
                    continue;
                }
                if (cluster.getRenderPhase() > entity.getPhase()) {
                    continue;
                }
                float orbitalAngle = cluster.getOrbitalAngle(partialTicks);
                stack.m_85836_();
                stack.m_85837_(0.0, (double)cluster.getVerticalOffset(), 0.0);
                stack.m_252781_((Quaternionf)Axis.f_252436_.m_252977_(orbitalAngle));
                stack.m_85837_((double)cluster.getRadiusFromCenter(), 0.0, 0.0);
                stack.m_252781_((Quaternionf)Axis.f_252529_.m_252977_(cluster.getXRot(partialTicks)));
                stack.m_252781_((Quaternionf)Axis.f_252436_.m_252977_(cluster.getYRot(partialTicks)));
                boolean flag = !((!cluster.isGlowing() || entity.getPhase() <= 5) && !cluster.isForcedGlowing());
                float u;
                float v;
                float uMax;
                float vMax;
                if (flag) {
                    u = 0.3125f;
                    v = 0.3125f;
                    uMax = 0.375f;
                    vMax = 0.375f;
                } else {
                    u = 0.9f;
                    v = 0.8f;
                    uMax = 1f;
                    vMax = 0.9f;
                }
                RenderBufferer.pushCullFaces();
                if (flag) {
                    RenderBufferer.pushNoFog();
                }
                RenderBufferer.buildAndOrRender(cluster.toString() + flag + tex, (RenderType)RenderType.m_110452_(tex), AbstractWitherStormRenderer::lambda$renderDebrisClusters$1 /* captured: cluster, u, v, uMax, vMax */, stack, packedLight, OverlayTexture.f_118083_, 1f, 1f, 1f, 1f);
                if (flag) {
                    RenderBufferer.pushNoFog();
                    RenderBufferer.buildAndOrRender(cluster.toString() + ", " + flag + ", emissive" + tex, (RenderType)RenderType.m_110488_(tex), AbstractWitherStormRenderer::lambda$renderDebrisClusters$2 /* captured: cluster, u, v, uMax, vMax */, stack, packedLight, OverlayTexture.f_118083_, 1f, 1f, 1f, 1f);
                }
                RenderBufferer.popCullFaces();
                stack.m_85849_();
                continue;
            }
        }
    }

    private static void renderPieces(DebrisCluster cluster, PoseStack bstack, VertexConsumer consumer, float br, float bg, float bb, float ba, int boverlayTexture, int bpackedLight, float u, float v, float uMax, float vMax) {
        Iterator var13 = cluster.getPieces().iterator();
        while (true) {
            if (!var13.hasNext()) break;
            DebrisCluster.Piece piece = (DebrisCluster.Piece)var13.next();
            bstack.m_85836_();
            bstack.m_252880_(piece.x(), piece.y(), piece.z());
            Matrix4f matrix4f = bstack.m_85850_().m_252922_();
            Matrix3f matrix3f = bstack.m_85850_().m_252943_();
            float startSize = piece.size();
            float endSize = -piece.size();
            consumer.m_252986_(matrix4f, startSize, startSize, endSize).m_85950_(br, bg, bb, ba).m_7421_(u, v).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            consumer.m_252986_(matrix4f, startSize, endSize, endSize).m_85950_(br, bg, bb, ba).m_7421_(u, vMax).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            consumer.m_252986_(matrix4f, endSize, endSize, endSize).m_85950_(br, bg, bb, ba).m_7421_(uMax, vMax).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            consumer.m_252986_(matrix4f, endSize, startSize, endSize).m_85950_(br, bg, bb, ba).m_7421_(uMax, v).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            consumer.m_252986_(matrix4f, endSize, startSize, endSize).m_85950_(br, bg, bb, ba).m_7421_(u, v).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            consumer.m_252986_(matrix4f, endSize, endSize, endSize).m_85950_(br, bg, bb, ba).m_7421_(u, vMax).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            consumer.m_252986_(matrix4f, endSize, endSize, startSize).m_85950_(br, bg, bb, ba).m_7421_(uMax, vMax).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            consumer.m_252986_(matrix4f, endSize, startSize, startSize).m_85950_(br, bg, bb, ba).m_7421_(uMax, v).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            consumer.m_252986_(matrix4f, startSize, startSize, startSize).m_85950_(br, bg, bb, ba).m_7421_(u, v).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            consumer.m_252986_(matrix4f, startSize, endSize, startSize).m_85950_(br, bg, bb, ba).m_7421_(u, vMax).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            consumer.m_252986_(matrix4f, startSize, endSize, endSize).m_85950_(br, bg, bb, ba).m_7421_(uMax, vMax).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            consumer.m_252986_(matrix4f, startSize, startSize, endSize).m_85950_(br, bg, bb, ba).m_7421_(uMax, v).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            consumer.m_252986_(matrix4f, endSize, startSize, startSize).m_85950_(br, bg, bb, ba).m_7421_(u, v).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            consumer.m_252986_(matrix4f, endSize, endSize, startSize).m_85950_(br, bg, bb, ba).m_7421_(u, vMax).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            consumer.m_252986_(matrix4f, startSize, endSize, startSize).m_85950_(br, bg, bb, ba).m_7421_(uMax, vMax).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            consumer.m_252986_(matrix4f, startSize, startSize, startSize).m_85950_(br, bg, bb, ba).m_7421_(uMax, v).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            consumer.m_252986_(matrix4f, startSize, startSize, startSize).m_85950_(br, bg, bb, ba).m_7421_(u, v).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            consumer.m_252986_(matrix4f, startSize, startSize, endSize).m_85950_(br, bg, bb, ba).m_7421_(u, vMax).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            consumer.m_252986_(matrix4f, endSize, startSize, endSize).m_85950_(br, bg, bb, ba).m_7421_(uMax, vMax).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            consumer.m_252986_(matrix4f, endSize, startSize, startSize).m_85950_(br, bg, bb, ba).m_7421_(uMax, v).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            consumer.m_252986_(matrix4f, startSize, endSize, startSize).m_85950_(br, bg, bb, ba).m_7421_(u, v).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            consumer.m_252986_(matrix4f, endSize, endSize, startSize).m_85950_(br, bg, bb, ba).m_7421_(u, vMax).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            consumer.m_252986_(matrix4f, endSize, endSize, endSize).m_85950_(br, bg, bb, ba).m_7421_(uMax, vMax).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            consumer.m_252986_(matrix4f, startSize, endSize, endSize).m_85950_(br, bg, bb, ba).m_7421_(uMax, v).m_86008_(boverlayTexture).m_85969_(bpackedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
            bstack.m_85849_();
        }
    }

    public ResourceLocation getTextureLocation(T entity) {
        TextureSet set = WitherStormResourceConfigManager.INSTANCE.getTextureSetByPhase(entity.getPhase());
        boolean flag = !(!WitherStormMod.isAprilFools()) && (!(!((Boolean)WitherStormModConfig.CLIENT.aprilFools.get()).booleanValue()));
        int i = entity.getInvulnerableTicks();
        return !(i <= 0) && ((i > 80) || (!(i / 5 % 2 == 1))) ? set.invulnerable() : (flag ? PINK_WITHER_STORM_LOCATION : set.main());
    }

    public ResourceLocation getExplodingTextureLocation(T entity) {
        return WITHER_STORM_EXPLODING_LOCATION;
    }

    public ResourceLocation getPulseTextureLocation(T entity) {
        return PULSE;
    }

    public ResourceLocation getEmissiveDecalLocation(T entity) {
        return WitherStormResourceConfigManager.INSTANCE.getTextureSetByPhase(entity.getPhase()).emissiveDecal();
    }

    protected void scale(T entity, PoseStack stack, float partialTicks) {
        float f = 2f;
        int i = entity.getInvulnerableTicks();
        int j = Math.max(0, i - 750);
        if (j > 0) {
            f = f - ((float)j - partialTicks) / (float)Math.max(0, entity.getStartingInvulnerableTicks() - 750) * 0.5f;
        }
        stack.m_85841_(f, f, f);
    }

    protected void setupRotations(T entity, PoseStack stack, float xBodyRot, float yBodyRot, float partialTicks) {
        stack.m_252781_((Quaternionf)Axis.f_252436_.m_252977_(180f - yBodyRot));
        stack.m_252781_((Quaternionf)Axis.f_252529_.m_252977_(xBodyRot));
    }

    public int getPulseAmount(T entity) {
        return (int)((float)entity.getPhase() * 15f / 2f * (((Boolean)WitherStormModConfig.CLIENT.lowResModels.get()).booleanValue() ? 3f : 1f));
    }

    public static <T extends WitherStormEntity, M extends AbstractWitherStormModel<T>> @Nullable AbstractWitherStormRenderer<T, M> getRenderer(T storm, EntityRenderDispatcher manager) {
        EntityRenderer<? super T> raw = (EntityRenderer<? super T>)(EntityRenderer)manager.m_114382_(storm);
        if (raw instanceof AbstractWitherStormRenderer) {
            return (AbstractWitherStormRenderer<T, M>)(AbstractWitherStormRenderer)(AbstractWitherStormRenderer)raw;
        }
        return null;
    }

    public static void renderShine(WitherStormEntity storm, PoseStack stack, float partialTicks, Camera camera, MultiBufferSource buffer) {
        Minecraft mc = Minecraft.m_91087_();
        Color configColor = WitherStormResourceConfigManager.INSTANCE.getColorSetByPhase(storm.getPhase()).nightShineColor();
        boolean rainbow = !(!storm.m_8077_()) && (!(!storm.m_7755_().getString().equals("jeb_")));
        if (!rainbow) {
            if (storm instanceof WitherStormSegmentEntity) {
                WitherStormSegmentEntity segment = (WitherStormSegmentEntity)storm;
                WitherStormEntity parent = segment.getParent();
                if (parent != null) {
                    if (parent.m_8077_()) {
                        if (parent.m_7755_().getString().equals("jeb_")) {
                            rainbow = true;
                        }
                    }
                }
            }
        }
        int[] color;
        if (!rainbow) {
            int[] tmp0 = new int[4];
            tmp0[0] = configColor.getRed();
            tmp0[1] = configColor.getGreen();
            tmp0[2] = configColor.getBlue();
            tmp0[3] = configColor.getAlpha();
            color = tmp0;
        } else {
            float[] rainbowColor = AbstractWitherStormRenderer.getRainbowColor(storm, 0, partialTicks);
            int[] tmp0 = new int[4];
            tmp0[0] = (int)(rainbowColor[0] * 255f);
            tmp0[1] = (int)(rainbowColor[1] * 255f);
            tmp0[2] = (int)(rainbowColor[2] * 255f);
            tmp0[3] = 75;
            color = tmp0;
        }
        float distanceLerp = 1f;
        if (storm.getPhase() > 5 || storm.getConsumptionAmountForPhase(5) <= storm.getConsumedEntities()) {
            distanceLerp = AbstractWitherStormRenderer.getDistanceLerp(storm.m_146892_().m_82554_((Vec3)camera.m_90583_()), (float)((Integer)mc.f_91066_.m_231984_().m_231551_()).intValue() / 8f);
        }
        float f1 = AbstractWitherStormRenderer.getNightTimeLerp((Level)storm.m_9236_(), partialTicks) * distanceLerp * storm.getShineAlpha(partialTicks);
        color[3] = Mth.m_14143_((float)color[3] * f1);
        if (color[3] > 0) {
            VertexConsumer consumer = buffer.m_6299_(RenderType.m_110473_(SHINE));
            Matrix4f matrix = stack.m_85850_().m_252922_();
            Vec3 dir = camera.m_90583_().m_82546_(storm.m_20299_(partialTicks)).m_82541_();
            float pitch = (float)Math.asin(dir.f_82480_);
            float yaw = (float)Math.atan2(dir.f_82479_, dir.f_82481_);
            stack.m_252781_((Quaternionf)Axis.f_252392_.m_252977_(180f));
            stack.m_252781_((Quaternionf)Axis.f_252436_.m_252961_(yaw));
            stack.m_252781_((Quaternionf)Axis.f_252529_.m_252961_(pitch));
            float scale = storm.getShineScale();
            float xStretch = scale * (storm.getPhase() > 5 ? 1.5f : 1f);
            stack.m_252880_(-xStretch / 2f, storm.getUnmodifiedHeight() / 2f - scale / 2f, scale / 2f);
            stack.m_85841_(xStretch, scale, 1f);
            consumer.m_252986_(matrix, 0f, 0f, 0f).m_6122_(color[0], color[1], color[2], color[3]).m_7421_(0f, 0f).m_86008_(OverlayTexture.f_118083_).m_85969_(15728880).m_5601_(0f, 1f, 1f).m_5752_();
            consumer.m_252986_(matrix, 0f, 1f, 0f).m_6122_(color[0], color[1], color[2], color[3]).m_7421_(0f, 1f).m_86008_(OverlayTexture.f_118083_).m_85969_(15728880).m_5601_(0f, 1f, 1f).m_5752_();
            consumer.m_252986_(matrix, 1f, 1f, 0f).m_6122_(color[0], color[1], color[2], color[3]).m_7421_(1f, 1f).m_86008_(OverlayTexture.f_118083_).m_85969_(15728880).m_5601_(0f, 1f, 1f).m_5752_();
            consumer.m_252986_(matrix, 1f, 0f, 0f).m_6122_(color[0], color[1], color[2], color[3]).m_7421_(1f, 0f).m_86008_(OverlayTexture.f_118083_).m_85969_(15728880).m_5601_(0f, 1f, 1f).m_5752_();
        }
    }

    public static float getNightTimeLerp(Level level, float partialTicks) {
        float f1 = Mth.m_14089_(level.m_46942_(partialTicks) * 6.2831855f) * 2f + 0.5f;
        return 1f - Mth.m_14036_(f1 + 0.5f, 0f, 1f);
    }

    public static float getDistanceLerp(double distance, float renderDistance) {
        return Mth.m_14036_((float)(distance - (double)(200f * renderDistance)) * 0.005f, 0f, 1f);
    }

    public static Vector3f getRandomPointOnCubeSurface(ModelPart.Cube box, RandomSource random) {
        Vector3f pos = new Vector3f(box.f_104335_, box.f_104336_, box.f_104337_);
        float xDif = box.f_104338_ - pos.x();
        float yDif = box.f_104339_ - pos.y();
        float zDif = box.f_104340_ - pos.z();
        boolean flag = !(xDif <= 0f) && (!(yDif <= 0f) && (!(zDif <= 0f)));
        if (flag) {
            Direction direction = Direction.m_235672_(random);
            if (direction.m_122434_().equals(Direction.Axis.X)) {
                pos.set(direction.equals(Direction.WEST) ? box.f_104335_ : box.f_104338_ - 1f, pos.y, pos.z);
                pos.set(pos.x, pos.y() + (float)random.m_188503_((int)yDif), pos.z);
                pos.set(pos.x, pos.y, pos.z() + (float)random.m_188503_((int)zDif));
            } else {
                if (direction.m_122434_().equals(Direction.Axis.Y)) {
                    pos.set(pos.x() + (float)random.m_188503_((int)xDif), pos.y, pos.z);
                    pos.set(pos.x, direction.equals(Direction.DOWN) ? box.f_104336_ : box.f_104339_ - 1f, pos.z);
                    pos.set(pos.x, pos.y, pos.z() + (float)random.m_188503_((int)zDif));
                } else {
                    if (direction.m_122434_().equals(Direction.Axis.Z)) {
                        pos.set(pos.x() + (float)random.m_188503_((int)xDif), pos.y, pos.z);
                        pos.set(pos.x, pos.y() + (float)random.m_188503_((int)yDif), pos.z);
                        pos.set(pos.x, pos.y, direction.equals(Direction.NORTH) ? box.f_104337_ : box.f_104340_ - 1f);
                    }
                }
            }
        }
        return pos;
    }

    public static void renderExtraHitboxes(PoseStack stack, VertexConsumer consumer, WitherStormEntity storm, float partialTick) {
        Iterator var4 = storm.getHeadManager().getHeads().iterator();
        while (true) {
            if (!var4.hasNext()) break;
            WitherStormHead head = (WitherStormHead)var4.next();
            stack.m_85836_();
            stack.m_85837_(-storm.m_20185_(), -storm.m_20186_(), -storm.m_20189_());
            if (head.getBoundingBox() != null) {
                AABB box = head.getBoundingBox();
                Color col = EXTRA_HEAD_COLOR;
                if (head instanceof MainHead) {
                    col = MAIN_HEAD_COLOR;
                }
                LevelRenderer.m_109646_(stack, consumer, box, (float)col.getRed() / 255f, (float)col.getGreen() / 255f, (float)col.getBlue() / 255f, 1f);
                Vec3 viewVector = storm.getViewVector(head.getHeadXRot(partialTick), head.getHeadYRot(partialTick), (float)box.m_82309_());
                Vec3 eyePos = head.getHeadPos();
                Matrix4f matrix4f = stack.m_85850_().m_252922_();
                Matrix3f matrix3f = stack.m_85850_().m_252943_();
                consumer.m_252986_(matrix4f, (float)eyePos.f_82479_, (float)eyePos.f_82480_, (float)eyePos.f_82481_).m_6122_(0, 0, 255, 255).m_252939_(matrix3f, (float)viewVector.f_82479_, (float)viewVector.f_82480_, (float)viewVector.f_82481_).m_5752_();
                consumer.m_252986_(matrix4f, (float)eyePos.f_82479_ + (float)viewVector.f_82479_, (float)eyePos.f_82480_ + (float)viewVector.f_82480_, (float)eyePos.f_82481_ + (float)viewVector.f_82481_).m_6122_(0, 0, 255, 255).m_252939_(matrix3f, (float)viewVector.f_82479_, (float)viewVector.f_82480_, (float)viewVector.f_82481_).m_5752_();
            }
            if (storm.getPhase() > 4) {
                if (!storm.partsEnabled) {
                    stack.m_85849_();
                    continue;
                }
                Section[] var6 = storm.getSections();
                int var7 = var6.length;
                int var8 = 0;
                while (var8 < var7) {
                    Section part = var6[var8];
                    if (!part.isActive()) {
                        var8++;
                        continue;
                    }
                    LevelRenderer.m_109646_(stack, consumer, (AABB)part.getBoundingBox(), part.getColor()[0], part.getColor()[1], part.getColor()[2], 1f);
                    var8++;
                }
            }
            stack.m_85849_();
        }
    }
}
