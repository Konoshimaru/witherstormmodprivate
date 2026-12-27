/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.AbstractWitherStormModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormCommandBlockModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.mass.HunchbackBodyModel;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

public class WitherStormHunchbackModel<T extends WitherStormEntity>
extends AbstractWitherStormModel<T> {
    private final ModelPart base;
    private final ModelPart centerHead;
    private final ModelPart rightHead;
    private final ModelPart leftHead;
    private final ModelPart ribcage;
    private final ModelPart tail;

    public WitherStormHunchbackModel(ModelPart root) {
        super(root, 1f);
        this.base = root.m_171324_("witherBase");
        this.ribcage = this.base.m_171324_("ribcage");
        this.tail = this.base.m_171324_("tail");
        this.centerHead = this.base.m_171324_("center_head");
        this.rightHead = this.base.m_171324_("right_head");
        this.leftHead = this.base.m_171324_("left_head");
    }

    protected void configureHeads(ModelPart root, float scale) {
    }

    protected void configureTentacles(ModelPart root) {
    }

    public static LayerDefinition createLayerDefinition(CubeDeformation def) {
        MeshDefinition mesh = WitherStormCommandBlockModel.createBaseMesh(AbstractWitherStormModel.createMesh(), def, true, true, true);
        HunchbackBodyModel.createBodyModel(mesh.m_171576_(), 1f);
        return LayerDefinition.m_171565_(mesh, 160, 160);
    }

    public void setupAnimations(T entity, float partialTicks, float tickCount, float yRot, float xRot) {
        super.setupAnimations(entity, partialTicks, tickCount, yRot, xRot);
        float f = Mth.m_14089_(tickCount * 0.1f);
        this.ribcage.f_104203_ = (0.065f + 0.05f * f) * 3.1415927f;
        this.tail.m_104227_(-2f, 6.9f + Mth.m_14089_(this.ribcage.f_104203_) * 10f, -0.5f + Mth.m_14031_(this.ribcage.f_104203_) * 10f);
        this.tail.f_104203_ = (0.265f + 0.1f * f) * 3.1415927f;
        this.centerHead.f_104204_ = yRot * 0.017453292f;
        this.centerHead.f_104203_ = xRot * 0.017453292f;
        WitherStormCommandBlockModel.setupHeadRotation(entity, this.leftHead, 1, partialTicks);
        WitherStormCommandBlockModel.setupHeadRotation(entity, this.rightHead, 2, partialTicks);
    }

    protected void renderExtra(PoseStack stack, VertexConsumer consumer, int packedLight, int overlayTexture, float r, float g, float b, float a) {
        this.base.m_104306_(stack, consumer, packedLight, overlayTexture, r, g, b, a);
    }

    public void scaleMass(PoseStack stack) {
    }
}
