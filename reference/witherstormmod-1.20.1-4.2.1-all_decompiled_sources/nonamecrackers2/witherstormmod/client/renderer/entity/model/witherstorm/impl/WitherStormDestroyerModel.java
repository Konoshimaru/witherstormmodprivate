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
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.mass.DestroyerBodyModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.mass.LowResDestroyerBodyModel;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

public class WitherStormDestroyerModel<T extends WitherStormEntity>
extends ThreeHeadedWitherStormModel<T> {
    public WitherStormDestroyerModel(ModelPart root) {
        super(root, 3f);
    }

    public static LayerDefinition createLayerDefinition() {
        PartPose[] tmp0 = new PartPose[3];
        tmp0[0] = PartPose.m_171419_(-22f, -65f, -40f);
        tmp0[1] = PartPose.m_171419_(0f, -32f, -23f);
        tmp0[2] = PartPose.m_171419_(32f, -60f, -24f);
        MeshDefinition mesh = ThreeHeadedWitherStormModel.createMesh(tmp0);
        PartDefinition root = mesh.m_171576_();
        DestroyerBodyModel.createBodyModel(root, 0.2f);
        LowResDestroyerBodyModel.createBodyModel(root, 0.3f);
        PartDefinition tentacles = root.m_171597_("tentacles");
        int[] tmp1 = new int[6];
        tmp1[0] = 23;
        tmp1[1] = 28;
        tmp1[2] = 28;
        tmp1[3] = 28;
        tmp1[4] = 32;
        tmp1[5] = 32;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle0", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp1, (PartPose)PartPose.m_171419_(-10f, -30f, 0f));
        int[] tmp2 = new int[6];
        tmp2[0] = 23;
        tmp2[1] = 28;
        tmp2[2] = 28;
        tmp2[3] = 28;
        tmp2[4] = 32;
        tmp2[5] = 32;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle1", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp2, (PartPose)PartPose.m_171419_(30f, -115f, -10f));
        int[] tmp3 = new int[6];
        tmp3[0] = 23;
        tmp3[1] = 28;
        tmp3[2] = 28;
        tmp3[3] = 28;
        tmp3[4] = 32;
        tmp3[5] = 32;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle2", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp3, (PartPose)PartPose.m_171419_(10f, -40f, 10f));
        int[] tmp4 = new int[6];
        tmp4[0] = 23;
        tmp4[1] = 28;
        tmp4[2] = 28;
        tmp4[3] = 28;
        tmp4[4] = 32;
        tmp4[5] = 32;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle3", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp4, (PartPose)PartPose.m_171419_(-50f, -100f, 0f));
        int[] tmp5 = new int[6];
        tmp5[0] = 23;
        tmp5[1] = 28;
        tmp5[2] = 28;
        tmp5[3] = 28;
        tmp5[4] = 32;
        tmp5[5] = 32;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle4", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp5, (PartPose)PartPose.m_171419_(-10f, -95f, 15f));
        return LayerDefinition.m_171565_(mesh, 160, 160);
    }

    protected void configureHeads(ModelPart part, float headScale) {
        super.configureHeads(part, headScale);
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
        this.tentacles = new TentacleModel[5];
        this.tentacles[0] = new TentacleModel(root.m_171324_("tentacle0"), 2f);
        this.tentacles[0].animationSpeed = 0.6f;
        this.tentacles[0].yRotationalOffset = 1.57f;
        this.tentacles[0].xRotationalOffset = 0.3925f;
        this.tentacles[0].xAngularOffset = -0.19625f;
        this.tentacles[0].yAngularOffset = -0.19625f;
        this.tentacles[0].reach = 2f;
        this.tentacles[1] = new TentacleModel(root.m_171324_("tentacle1"), 2f);
        this.tentacles[1].animationSpeed = 0.6f;
        this.tentacles[1].yRotationalOffset = -0.3925f;
        this.tentacles[1].xRotationalOffset = -0.628f;
        this.tentacles[1].xAngularOffset = 0.3925f;
        this.tentacles[1].yAngularOffset = -0.2616667f;
        this.tentacles[1].reach = 2f;
        this.tentacles[1].animationOffset = 20f;
        this.tentacles[2] = new TentacleModel(root.m_171324_("tentacle2"), 2f);
        this.tentacles[2].animationSpeed = 0.6f;
        this.tentacles[2].yRotationalOffset = -1.7444445f;
        this.tentacles[2].xAngularOffset = 0.3925f;
        this.tentacles[2].yAngularOffset = -0.19625f;
        this.tentacles[2].reach = 2f;
        this.tentacles[2].animationOffset = 10f;
        this.tentacles[3] = new TentacleModel(root.m_171324_("tentacle3"), 2f);
        this.tentacles[3].animationSpeed = 0.6f;
        this.tentacles[3].yRotationalOffset = 1.256f;
        this.tentacles[3].xAngularOffset = -0.5233334f;
        this.tentacles[3].yAngularOffset = 0.3925f;
        this.tentacles[3].animationOffset = 30f;
        this.tentacles[3].reach = 2f;
        this.tentacles[4] = new TentacleModel(root.m_171324_("tentacle4"), 2f);
        this.tentacles[4].animationSpeed = 0.6f;
        this.tentacles[4].yRotationalOffset = -0.19625f;
        this.tentacles[4].xRotationalOffset = -1.0466667f;
        this.tentacles[4].xAngularOffset = 0.2616667f;
        this.tentacles[4].yAngularOffset = 0.098125f;
        this.tentacles[4].animationOffset = 40f;
        this.tentacles[4].reach = 2f;
    }
}
