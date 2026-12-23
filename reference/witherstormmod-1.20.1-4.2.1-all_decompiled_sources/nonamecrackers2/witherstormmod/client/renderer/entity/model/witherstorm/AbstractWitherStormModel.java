/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.RandomSource;
import nonamecrackers2.crackerslib.common.compat.CompatHelper;
import nonamecrackers2.witherstormmod.client.instancing.RenderBufferer;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.HeadModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.TentacleModel;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.mixin.IMixinModelPart;

public abstract class AbstractWitherStormModel<T extends WitherStormEntity> {
    public static final String MASS = "mass";
    public static final String LOWRESMASS = "lowResMass";
    public static final String TENTACLES = "tentacles";
    public static final String HEADSROOT = "heads";
    public static final String[] HEADS = new String[]{"head0", "head1", "head2"};
    protected ModelPart body;
    protected ModelPart lowResBody;
    protected TentacleModel[] tentacles = new TentacleModel[0];
    public final Int2ObjectMap<HeadModel<T>> heads = new Int2ObjectOpenHashMap();
    public final float headScale;

    protected AbstractWitherStormModel(ModelPart root, float headScale) {
        this.body = root.m_171324_(MASS);
        this.lowResBody = root.m_171324_(LOWRESMASS);
        this.configureTentacles((ModelPart)root.m_171324_(TENTACLES));
        this.configureHeads((ModelPart)root.m_171324_("heads"), headScale);
        this.headScale = headScale;
    }

    protected abstract void configureTentacles(ModelPart var1);

    protected abstract void configureHeads(ModelPart var1, float var2);

    protected static MeshDefinition createMesh() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.m_171576_();
        root.m_171599_(MASS, CubeListBuilder.m_171558_(), PartPose.f_171404_);
        root.m_171599_(LOWRESMASS, CubeListBuilder.m_171558_(), PartPose.f_171404_);
        root.m_171599_(TENTACLES, CubeListBuilder.m_171558_(), PartPose.f_171404_);
        root.m_171599_("heads", CubeListBuilder.m_171558_(), PartPose.f_171404_);
        return mesh;
    }

    public void setupAnimations(T entity, float partialTicks, float tickCount, float yRot, float xRot) {
        ObjectIterator var6 = this.heads.int2ObjectEntrySet().iterator();
        while (true) {
            if (!var6.hasNext()) break;
            Int2ObjectMap.Entry<HeadModel<T>> entry = (Int2ObjectMap.Entry<HeadModel<T>>)(Int2ObjectMap.Entry)(Int2ObjectMap.Entry)var6.next();
            ((HeadModel)entry.getValue()).setupAnimations(entity, partialTicks, tickCount, yRot, xRot, entry.getIntKey());
        }
        for (int i = 0; i < this.tentacles.length; i++) {
            this.tentacles[i].setupAnimations(entity.getTentacleAnimation(partialTicks), partialTicks);
        }
    }

    public void renderHeads(T entity, PoseStack stack, VertexConsumer consumer, int overlayTexture, int packedLight, float r, float g, float b, float a) {
        this.renderHeads(AbstractWitherStormModel::lambda$renderHeads$0, entity, stack, consumer, overlayTexture, packedLight, r, g, b, a);
    }

    public void renderHeads(Predicate<Integer> canRender, T entity, PoseStack stack, VertexConsumer consumer, int overlayTexture, int packedLight, float r, float g, float b, float a) {
        ObjectIterator var11 = this.heads.int2ObjectEntrySet().iterator();
        while (true) {
            if (!var11.hasNext()) break;
            Int2ObjectMap.Entry<HeadModel<T>> entry = (Int2ObjectMap.Entry<HeadModel<T>>)(Int2ObjectMap.Entry)(Int2ObjectMap.Entry)var11.next();
            if (!canRender.test(Integer.valueOf(entry.getIntKey()))) {
                continue;
            }
            if (entity.areOtherHeadsDisabled()) {
                if (!entity.areOtherHeadsDisabled()) {
                    continue;
                }
                if (entry.getIntKey() != 0) {
                    continue;
                }
            }
            this.renderHead(entry.getIntKey(), entity, stack, consumer, overlayTexture, packedLight, r, g, b, a);
        }
    }

    public void renderHead(int head, T entity, PoseStack stack, VertexConsumer consumer, int overlayTexture, int packedLight, float r, float g, float b, float a) {
        HeadModel<T> headModel = (HeadModel<T>)(HeadModel)(HeadModel)this.heads.get(head);
        stack.m_85836_();
        headModel.scale(stack);
        int hurtDir = entity.getHeadManager().getHead(head).getHeadHurtDuration();
        int overlay = hurtDir > 0 ? 3 : overlayTexture;
        if (!entity.areOtherHeadsDisabled() || head == 0) {
            headModel.root().m_104306_(stack, consumer, packedLight, overlay, r, g, b, a);
        }
        stack.m_85849_();
    }

    public void render(T entity, PoseStack stack, MultiBufferSource source, RenderType type, @Nullable RenderType emissiveType, @Nullable RenderType massEmissiveType, @Nullable RenderType hurtOverlayType, int packedLight, int overlayTexture, float r, float g, float b, float alpha) {
        stack.m_85836_();
        VertexConsumer consumer = source.m_6299_(type);
        this.renderHeads(entity, stack, consumer, overlayTexture, packedLight, r, g, b, alpha);
        stack.m_85836_();
        this.transformForMirrored(stack, entity.isMirrored());
        for (int i = 0; i < this.tentacles.length; i++) {
            stack.m_85836_();
            this.scaleTentacles(stack, this.tentacles[i]);
            this.tentacles[i].tentacle.m_104306_(stack, consumer, packedLight, overlayTexture, 1f, 1f, 1f, alpha);
            stack.m_85849_();
        }
        this.renderExtra(stack, consumer, packedLight, overlayTexture, r, g, b, alpha);
        stack.m_85849_();
        if (hurtOverlayType != null) {
            this.renderHeads(AbstractWitherStormModel::lambda$render$1 /* captured: entity */, entity, stack, (VertexConsumer)source.m_6299_(hurtOverlayType), overlayTexture, packedLight, r, g, b, alpha);
        }
        if (!entity.m_20096_() || !entity.isDeadOrPlayingDead()) {
            if (!entity.shouldFlicker()) {
                if (emissiveType != null) {
                    VertexConsumer emissive = source.m_6299_(emissiveType);
                    this.renderHeads(AbstractWitherStormModel::lambda$render$2 /* captured: entity */, entity, stack, emissive, overlayTexture, packedLight, r, g, b, alpha);
                }
            }
        }
        stack.m_85836_();
        this.transformForMirrored(stack, entity.isMirrored());
        this.scaleMass(stack);
        RenderBufferer.pushCullFaces();
        if (entity.isMirrored()) {
            RenderBufferer.pushFlipFaces();
        }
        boolean flag = RenderBufferer.shouldUse();
        if (flag && entity.m_21224_() && CompatHelper.areShadersRunning()) {
            flag = false;
        }
        ModelPart tmp0 = this.getMassModel(entity);
        Objects.requireNonNull(tmp0);
        RenderBufferer.buildAndOrRender(this + ", " + type + ", " + this.lowResModelsEnabled(entity), type, AbstractWitherStormModel::lambda$render$3, tmp0::m_104306_, stack, packedLight, overlayTexture, 1f, 1f, 1f, alpha, flag);
        if (flag && emissiveType != null) {
            RenderBufferer.pushNoFog();
            ModelPart tmp1 = this.getMassModel(entity);
            Objects.requireNonNull(tmp1);
            RenderBufferer.buildAndOrRender(this + ", " + massEmissiveType + ", " + this.lowResModelsEnabled(entity) + ", emissive", massEmissiveType, AbstractWitherStormModel::lambda$render$4, tmp1::m_104306_, stack, packedLight, overlayTexture, 1f, 1f, 1f, alpha, true);
        }
        RenderBufferer.popFlipFaces();
        RenderBufferer.popCullFaces();
        if (!entity.m_21224_()) {
            this.renderMassDecal(entity, stack, source, packedLight, overlayTexture, r, g, b, alpha);
        }
        stack.m_85849_();
        stack.m_85849_();
    }

    protected void transformForMirrored(PoseStack stack, boolean mirrored) {
        stack.m_85841_(mirrored ? -1f : 1f, 1f, 1f);
    }

    protected void renderExtra(PoseStack stack, VertexConsumer consumer, int packedLight, int overlayTexture, float r, float g, float b, float a) {
    }

    public ModelPart getMassModel(T entity) {
        if (this.lowResMassPresent()) {
            return this.lowResModelsEnabled(entity) ? this.lowResBody : this.body;
        }
        return this.body;
    }

    public boolean lowResModelsEnabled(T entity) {
        return !(!this.lowResMassPresent()) && ((((Boolean)WitherStormModConfig.CLIENT.lowResModels.get()).booleanValue()) || (!(!((Boolean)WitherStormModConfig.CLIENT.witherStormLOD.get()).booleanValue()) && (!(!entity.isOnDistantRenderer()))));
    }

    public void scaleMass(PoseStack stack) {
        stack.m_85841_(10f, 10f, 10f);
    }

    public void scaleTentacles(PoseStack stack, TentacleModel model) {
        stack.m_85841_(model.scale, model.scale, model.scale);
    }

    public boolean massPresent() {
        return this.body != null;
    }

    public boolean lowResMassPresent() {
        return !this.lowResBody.m_171326_();
    }

    public ModelPart getRandomPart(T entity, RandomSource random) {
        ModelPart model = this.getMassModel(entity);
        List<ModelPart> children = new ArrayList(((IMixinModelPart)model).getChildren().values());
        if (!children.isEmpty()) {
            ModelPart potential = (ModelPart)children.get(random.m_188503_(children.size()));
            if (!potential.m_171326_()) {
                model = potential;
            }
        }
        return model;
    }

    public void renderMassDecal(T entity, PoseStack stack, MultiBufferSource buffer, int packedLight, int overlayCoords, float r, float g, float b, float a) {
    }
}
