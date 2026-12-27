/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.TentacleModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.ThreeHeadedWitherStormModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormEvolvedDevourerModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.mass.LowResTornEvolvedDevourerBodyModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.mass.TornEvolvedDevourerBodyModel;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class WitherStormTornEvolvedDevourerModel<T extends WitherStormEntity>
extends WitherStormEvolvedDevourerModel<T> {
    public WitherStormTornEvolvedDevourerModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createLayerDefinition() {
        PartPose[] tmp0 = new PartPose[3];
        tmp0[0] = PartPose.m_171419_(-22f, -65f, -40f);
        tmp0[1] = PartPose.m_171419_(0f, -32f, -23f);
        tmp0[2] = PartPose.m_171419_(32f, -60f, -24f);
        MeshDefinition mesh = ThreeHeadedWitherStormModel.createMesh(tmp0);
        PartDefinition root = mesh.m_171576_();
        TornEvolvedDevourerBodyModel.createBodyModel(root, 0.2f);
        LowResTornEvolvedDevourerBodyModel.createBodyModel(root, 0.3f);
        PartDefinition tentacles = root.m_171597_("tentacles");
        int[] tmp1 = new int[6];
        tmp1[0] = 18;
        tmp1[1] = 24;
        tmp1[2] = 24;
        tmp1[3] = 28;
        tmp1[4] = 28;
        tmp1[5] = 32;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle0", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp1, (PartPose)PartPose.m_171419_(-20f, -25f, 5f));
        int[] tmp2 = new int[6];
        tmp2[0] = 18;
        tmp2[1] = 24;
        tmp2[2] = 24;
        tmp2[3] = 24;
        tmp2[4] = 28;
        tmp2[5] = 38;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle1", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp2, (PartPose)PartPose.m_171419_(20f, -27.5f, 7f));
        int[] tmp3 = new int[6];
        tmp3[0] = 18;
        tmp3[1] = 24;
        tmp3[2] = 24;
        tmp3[3] = 28;
        tmp3[4] = 32;
        tmp3[5] = 28;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle2", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp3, (PartPose)PartPose.m_171419_(-10f, -30f, -10f));
        int[] tmp4 = new int[6];
        tmp4[0] = 18;
        tmp4[1] = 18;
        tmp4[2] = 24;
        tmp4[3] = 24;
        tmp4[4] = 24;
        tmp4[5] = 28;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle3", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp4, (PartPose)PartPose.m_171419_(8f, -34f, -6f));
        int[] tmp5 = new int[6];
        tmp5[0] = 18;
        tmp5[1] = 18;
        tmp5[2] = 24;
        tmp5[3] = 28;
        tmp5[4] = 32;
        tmp5[5] = 32;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle4", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp5, (PartPose)PartPose.m_171419_(-8f, -25f, 16f));
        int[] tmp6 = new int[6];
        tmp6[0] = 18;
        tmp6[1] = 20;
        tmp6[2] = 26;
        tmp6[3] = 28;
        tmp6[4] = 32;
        tmp6[5] = 28;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle5", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp6, (PartPose)PartPose.m_171419_(10f, -23f, 19f));
        int[] tmp7 = new int[6];
        tmp7[0] = 18;
        tmp7[1] = 20;
        tmp7[2] = 26;
        tmp7[3] = 28;
        tmp7[4] = 28;
        tmp7[5] = 24;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle6", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp7, (PartPose)PartPose.m_171419_(-2f, 0f, 0f));
        int[] tmp8 = new int[6];
        tmp8[0] = 16;
        tmp8[1] = 20;
        tmp8[2] = 24;
        tmp8[3] = 28;
        tmp8[4] = 32;
        tmp8[5] = 28;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacleLarge0", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp8, (PartPose)PartPose.m_171419_(-24f, -28f, 0f));
        int[] tmp9 = new int[6];
        tmp9[0] = 20;
        tmp9[1] = 20;
        tmp9[2] = 24;
        tmp9[3] = 24;
        tmp9[4] = 28;
        tmp9[5] = 32;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacleLarge1", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp9, (PartPose)PartPose.m_171419_(28f, -28f, 2f));
        return LayerDefinition.m_171565_(mesh, 160, 160);
    }

    public void renderMassDecal(T entity, PoseStack stack, MultiBufferSource buffer, int packedLight, int overlayCoords, float r, float g, float b, float a) {
        stack.m_85836_();
        VertexConsumer builder = buffer.m_6299_(RenderType.m_110502_());
        PoseStack.Pose entry = stack.m_85850_();
        Matrix4f matrix4f = entry.m_252922_();
        Matrix3f matrix3f = entry.m_252943_();
        float aR = 0.5f;
        float aG = 0.3f;
        float aB = 0.8f;
        float aA = a * 0.2f;
        float size = 0.35f;
        float topZOffset = 0.4f;
        float stretch = 1.1f;
        if (this.lowResModelsEnabled(entity)) {
            topZOffset = 0.45f;
            stretch = 1.4f;
            stack.m_85837_(-0.12, -2.0, -0.8);
        } else {
            stack.m_85837_(-0.12, -2.0, -0.9);
        }
        builder.m_252986_(matrix4f, size * stretch, size, 0f).m_85950_(aR, aG, aB, aA).m_7421_(0f, 0f).m_86008_(OverlayTexture.f_118083_).m_85969_(packedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
        builder.m_252986_(matrix4f, size * stretch, -size, -topZOffset).m_85950_(aR, aG, aB, aA).m_7421_(0f, 0f).m_86008_(OverlayTexture.f_118083_).m_85969_(packedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
        builder.m_252986_(matrix4f, -size * stretch, -size, -topZOffset).m_85950_(aR, aG, aB, aA).m_7421_(0f, 0f).m_86008_(OverlayTexture.f_118083_).m_85969_(packedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
        builder.m_252986_(matrix4f, -size * stretch, size, 0f).m_85950_(aR, aG, aB, aA).m_7421_(0f, 0f).m_86008_(OverlayTexture.f_118083_).m_85969_(packedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
        builder.m_252986_(matrix4f, -size * stretch, size, 0f).m_85950_(aR, aG, aB, aA).m_7421_(0f, 0f).m_86008_(OverlayTexture.f_118083_).m_85969_(packedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
        builder.m_252986_(matrix4f, -size * stretch, -size, -topZOffset).m_85950_(aR, aG, aB, aA).m_7421_(0f, 0f).m_86008_(OverlayTexture.f_118083_).m_85969_(packedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
        builder.m_252986_(matrix4f, size * stretch, -size, -topZOffset).m_85950_(aR, aG, aB, aA).m_7421_(0f, 0f).m_86008_(OverlayTexture.f_118083_).m_85969_(packedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
        builder.m_252986_(matrix4f, size * stretch, size, 0f).m_85950_(aR, aG, aB, aA).m_7421_(0f, 0f).m_86008_(OverlayTexture.f_118083_).m_85969_(packedLight).m_252939_(matrix3f, 0f, -1f, 0f).m_5752_();
        stack.m_85849_();
    }
}
