/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.TentacleModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.ThreeHeadedWitherStormModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.mass.EvolvedDestroyerBodyModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.mass.LowResEvolvedDestroyerBodyModel;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

public class WitherStormEvolvedDestroyerModel<T extends WitherStormEntity>
extends ThreeHeadedWitherStormModel<T> {
    public WitherStormEvolvedDestroyerModel(ModelPart part) {
        super(part, 3f);
    }

    public static LayerDefinition createLayerDefinition() {
        PartPose[] tmp0 = new PartPose[3];
        tmp0[0] = PartPose.m_171419_(-22f, -65f, -40f);
        tmp0[1] = PartPose.m_171419_(0f, -32f, -23f);
        tmp0[2] = PartPose.m_171419_(32f, -60f, -24f);
        MeshDefinition mesh = ThreeHeadedWitherStormModel.createMesh(tmp0);
        PartDefinition root = mesh.m_171576_();
        EvolvedDestroyerBodyModel.createBodyModel(root, 0.2f);
        LowResEvolvedDestroyerBodyModel.createBodyModel(root, 0.3f);
        PartDefinition tentacles = root.m_171597_("tentacles");
        int[] tmp1 = new int[6];
        tmp1[0] = 18;
        tmp1[1] = 24;
        tmp1[2] = 24;
        tmp1[3] = 28;
        tmp1[4] = 28;
        tmp1[5] = 32;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle0", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp1, (PartPose)PartPose.m_171419_(-20f, -50f, 0f));
        int[] tmp2 = new int[6];
        tmp2[0] = 18;
        tmp2[1] = 24;
        tmp2[2] = 24;
        tmp2[3] = 24;
        tmp2[4] = 28;
        tmp2[5] = 38;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle1", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp2, (PartPose)PartPose.m_171419_(20f, -55f, 0f));
        int[] tmp3 = new int[6];
        tmp3[0] = 18;
        tmp3[1] = 24;
        tmp3[2] = 24;
        tmp3[3] = 28;
        tmp3[4] = 32;
        tmp3[5] = 28;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle2", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp3, (PartPose)PartPose.m_171419_(-10f, -40f, -10f));
        int[] tmp4 = new int[6];
        tmp4[0] = 18;
        tmp4[1] = 18;
        tmp4[2] = 24;
        tmp4[3] = 24;
        tmp4[4] = 24;
        tmp4[5] = 28;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle3", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp4, (PartPose)PartPose.m_171419_(8f, -45f, -10f));
        int[] tmp5 = new int[6];
        tmp5[0] = 18;
        tmp5[1] = 18;
        tmp5[2] = 24;
        tmp5[3] = 28;
        tmp5[4] = 32;
        tmp5[5] = 32;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle4", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp5, (PartPose)PartPose.m_171419_(-8f, -50f, 12f));
        int[] tmp6 = new int[6];
        tmp6[0] = 18;
        tmp6[1] = 20;
        tmp6[2] = 26;
        tmp6[3] = 28;
        tmp6[4] = 32;
        tmp6[5] = 28;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle5", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp6, (PartPose)PartPose.m_171419_(10f, -45f, 12f));
        int[] tmp7 = new int[6];
        tmp7[0] = 18;
        tmp7[1] = 20;
        tmp7[2] = 26;
        tmp7[3] = 28;
        tmp7[4] = 28;
        tmp7[5] = 24;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle6", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp7, (PartPose)PartPose.m_171419_(-2f, 0f, 0f));
        return LayerDefinition.m_171565_(mesh, 160, 160);
    }

    protected void configureHeads(ModelPart root, float headScale) {
        super.configureHeads(root, headScale);
        this.rightHead.tractorBeamDistance = 90f;
        this.rightHead.tractorBeamStartSize = 0.1f;
        this.rightHead.tractorBeamEndSize = 5f;
        this.rightHead.tractorBeamXOffset = 0f;
        this.rightHead.tractorBeamYOffset = 8f;
        this.rightHead.tractorBeamZOffset = 0f;
        this.rightHead.animationOffset = 100f;
        this.rightHead.pivotOffsetX = -4f;
        this.rightHead.pivotOffsetY = 0.325f;
        this.rightHead.pivotOffsetZ = 0f;
        this.middleHead.tractorBeamDistance = 90f;
        this.middleHead.tractorBeamStartSize = 0.1f;
        this.middleHead.tractorBeamEndSize = 5f;
        this.middleHead.tractorBeamXOffset = 0f;
        this.middleHead.tractorBeamYOffset = 8f;
        this.middleHead.tractorBeamZOffset = 0f;
        this.middleHead.pivotOffsetX = -4f;
        this.middleHead.pivotOffsetY = 0.325f;
        this.middleHead.pivotOffsetZ = 0f;
        this.leftHead.tractorBeamDistance = 90f;
        this.leftHead.tractorBeamStartSize = 0.1f;
        this.leftHead.tractorBeamEndSize = 5f;
        this.leftHead.tractorBeamXOffset = 0f;
        this.leftHead.tractorBeamYOffset = 8f;
        this.leftHead.tractorBeamZOffset = 0f;
        this.leftHead.animationOffset = 175f;
        this.leftHead.pivotOffsetX = -4f;
        this.leftHead.pivotOffsetY = 0.325f;
        this.leftHead.pivotOffsetZ = 0f;
    }

    protected void configureTentacles(ModelPart root) {
        this.tentacles = new TentacleModel[7];
        this.tentacles[0] = new TentacleModel(root.m_171324_("tentacle0"), 3f);
        this.tentacles[0].animationSpeed = 0.2f;
        this.tentacles[0].yRotationalOffset = (float)Math.toRadians(90.0);
        this.tentacles[0].xRotationalOffset = (float)Math.toRadians(90.0);
        this.tentacles[0].xAngularOffset = -0.3925f;
        this.tentacles[0].yAngularOffset = 0.17444445f;
        this.tentacles[0].reach = 2f;
        this.tentacles[1] = new TentacleModel(root.m_171324_("tentacle1"), 3f);
        this.tentacles[1].animationOffset = 8f;
        this.tentacles[1].animationSpeed = 0.4f;
        this.tentacles[1].yRotationalOffset = (float)Math.toRadians(270.0);
        this.tentacles[1].xRotationalOffset = (float)Math.toRadians(90.0);
        this.tentacles[1].xAngularOffset = -0.3925f;
        this.tentacles[1].yAngularOffset = -0.17444445f;
        this.tentacles[1].reach = 1f;
        this.tentacles[2] = new TentacleModel(root.m_171324_("tentacle2"), 3f);
        this.tentacles[2].animationOffset = 16f;
        this.tentacles[2].animationSpeed = 0.2f;
        this.tentacles[2].xRotationalOffset = (float)Math.toRadians(100.0);
        this.tentacles[2].xAngularOffset = -0.3925f;
        this.tentacles[2].yAngularOffset = 0.2616667f;
        this.tentacles[2].reach = 1.5f;
        this.tentacles[3] = new TentacleModel(root.m_171324_("tentacle3"), 3f);
        this.tentacles[3].animationOffset = 9f;
        this.tentacles[3].animationSpeed = 0.2f;
        this.tentacles[3].yRotationalOffset = (float)Math.toRadians(320.0);
        this.tentacles[3].xRotationalOffset = (float)Math.toRadians(90.0);
        this.tentacles[3].xAngularOffset = -0.3925f;
        this.tentacles[3].yAngularOffset = -0.13083334f;
        this.tentacles[3].reach = 1.75f;
        this.tentacles[4] = new TentacleModel(root.m_171324_("tentacle4"), 3f);
        this.tentacles[4].animationOffset = 12f;
        this.tentacles[4].animationSpeed = 0.2f;
        this.tentacles[4].yRotationalOffset = (float)Math.toRadians(120.0);
        this.tentacles[4].xRotationalOffset = (float)Math.toRadians(70.0);
        this.tentacles[4].xAngularOffset = -0.3925f;
        this.tentacles[4].yAngularOffset = 0.2616667f;
        this.tentacles[4].reach = 2f;
        this.tentacles[5] = new TentacleModel(root.m_171324_("tentacle5"), 3f);
        this.tentacles[5].animationOffset = 20f;
        this.tentacles[5].animationSpeed = 0.4f;
        this.tentacles[5].yRotationalOffset = (float)Math.toRadians(220.0);
        this.tentacles[5].xRotationalOffset = (float)Math.toRadians(70.0);
        this.tentacles[5].xAngularOffset = -0.44857144f;
        this.tentacles[5].yAngularOffset = -0.2616667f;
        this.tentacles[5].reach = 1.5f;
        this.tentacles[6] = new TentacleModel(root.m_171324_("tentacle6"), 3f);
        this.tentacles[6].animationOffset = 24f;
        this.tentacles[6].animationSpeed = 0.15f;
        this.tentacles[6].yRotationalOffset = (float)Math.toRadians(45.0);
        this.tentacles[6].xRotationalOffset = (float)Math.toRadians(90.0);
        this.tentacles[6].xAngularOffset = 0.2616667f;
        this.tentacles[6].yAngularOffset = 0.3925f;
        this.tentacles[6].reach = 2f;
    }
}
