/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.SingleHeadWitherStormModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormCommandBlockModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.mass.GrowingHunchbackMassModel;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

public class WitherStormGrowingHunchbackModel<T extends WitherStormEntity>
extends SingleHeadWitherStormModel<T> {
    private final ModelPart base;
    private final ModelPart rightHead;
    private final ModelPart leftHead;
    private final ModelPart ribcage;
    private final ModelPart tail;

    public WitherStormGrowingHunchbackModel(ModelPart root) {
        super(root, 0.7f);
        this.base = root.m_171324_("witherBase");
        this.ribcage = this.base.m_171324_("ribcage");
        this.tail = this.base.m_171324_("tail");
        this.rightHead = this.base.m_171324_("right_head");
        this.leftHead = this.base.m_171324_("left_head");
    }

    public static LayerDefinition createLayerDefinition(CubeDeformation def) {
        MeshDefinition mesh = WitherStormCommandBlockModel.createBaseMesh(SingleHeadWitherStormModel.createMesh(PartPose.f_171404_), def, false, true, true);
        GrowingHunchbackMassModel.createMassModel(mesh.m_171576_(), 1f);
        return LayerDefinition.m_171565_(mesh, 160, 160);
    }

    protected void configureTentacles(ModelPart root) {
    }

    protected void renderExtra(PoseStack stack, VertexConsumer consumer, int packedLight, int overlayTexture, float r, float g, float b, float a) {
        this.base.m_104306_(stack, consumer, packedLight, overlayTexture, r, g, b, a);
    }

    public void setupAnimations(T entity, float partialTicks, float tickCount, float yRot, float xRot) {
        super.setupAnimations(entity, partialTicks, tickCount, yRot, xRot);
        float f = Mth.m_14089_(tickCount * 0.1f);
        this.ribcage.f_104203_ = (0.065f + 0.05f * f) * 3.1415927f;
        this.tail.m_104227_(-2f, 6.9f + Mth.m_14089_(this.ribcage.f_104203_) * 10f, -0.5f + Mth.m_14031_(this.ribcage.f_104203_) * 10f);
        this.tail.f_104203_ = (0.265f + 0.1f * f) * 3.1415927f;
        WitherStormCommandBlockModel.setupHeadRotation(entity, this.leftHead, 1, partialTicks);
        WitherStormCommandBlockModel.setupHeadRotation(entity, this.rightHead, 2, partialTicks);
    }

    public void scaleMass(PoseStack stack) {
        stack.m_85841_(1.001f, 1.001f, 1.001f);
    }
}
