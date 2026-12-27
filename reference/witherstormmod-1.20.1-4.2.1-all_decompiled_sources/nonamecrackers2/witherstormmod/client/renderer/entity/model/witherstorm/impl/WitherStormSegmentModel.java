/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.TentacleModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.ThreeHeadedWitherStormModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.mass.LowResSegmentBodyModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.mass.SegmentBodyModel;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

public class WitherStormSegmentModel<T extends WitherStormEntity>
extends ThreeHeadedWitherStormModel<T> {
    public WitherStormSegmentModel(ModelPart root) {
        super(root, 3f);
    }

    public static LayerDefinition createLayerDefinition() {
        PartPose[] tmp0 = new PartPose[3];
        tmp0[0] = PartPose.m_171419_(16f, -20f, -30f);
        tmp0[1] = PartPose.m_171419_(0f, -23f, -35f);
        tmp0[2] = PartPose.m_171419_(-16f, -20f, -30f);
        MeshDefinition mesh = ThreeHeadedWitherStormModel.createMesh(tmp0);
        PartDefinition root = mesh.m_171576_();
        SegmentBodyModel.createBodyModel(root, 0.2f);
        LowResSegmentBodyModel.createBodyModel(root, 0.3f);
        PartDefinition tentacles = root.m_171597_("tentacles");
        int[] tmp1 = new int[6];
        tmp1[0] = 18;
        tmp1[1] = 24;
        tmp1[2] = 24;
        tmp1[3] = 28;
        tmp1[4] = 28;
        tmp1[5] = 32;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle0", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp1, (PartPose)PartPose.m_171419_(20f, 5f, 0f));
        int[] tmp2 = new int[6];
        tmp2[0] = 24;
        tmp2[1] = 28;
        tmp2[2] = 28;
        tmp2[3] = 28;
        tmp2[4] = 32;
        tmp2[5] = 32;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle1", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp2, (PartPose)PartPose.m_171419_(5f, 0f, 5f));
        int[] tmp3 = new int[6];
        tmp3[0] = 24;
        tmp3[1] = 24;
        tmp3[2] = 24;
        tmp3[3] = 28;
        tmp3[4] = 28;
        tmp3[5] = 32;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle2", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp3, (PartPose)PartPose.m_171419_(-27.5f, -15f, -15f));
        int[] tmp4 = new int[6];
        tmp4[0] = 20;
        tmp4[1] = 24;
        tmp4[2] = 24;
        tmp4[3] = 28;
        tmp4[4] = 28;
        tmp4[5] = 28;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle3", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp4, (PartPose)PartPose.m_171419_(-10f, -20f, -5f));
        int[] tmp5 = new int[6];
        tmp5[0] = 24;
        tmp5[1] = 24;
        tmp5[2] = 28;
        tmp5[3] = 28;
        tmp5[4] = 32;
        tmp5[5] = 32;
        TentacleModel.populateDefinition((PartDefinition)tentacles.m_171599_("tentacle4", CubeListBuilder.m_171558_(), PartPose.f_171404_), tmp5, (PartPose)PartPose.m_171419_(35f, -20f, 40f));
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
        this.tentacles = new TentacleModel[5];
        this.tentacles[0] = new TentacleModel(root.m_171324_("tentacle0"), 3f);
        this.tentacles[0].animationSpeed = 0.2f;
        this.tentacles[0].yRotationalOffset = -(float)Math.toRadians(90.0);
        this.tentacles[0].xRotationalOffset = (float)Math.toRadians(80.0);
        this.tentacles[0].xAngularOffset = -0.2616667f;
        this.tentacles[0].yAngularOffset = -0.2616667f;
        this.tentacles[0].reach = 2f;
        this.tentacles[1] = new TentacleModel(root.m_171324_("tentacle1"), 2f);
        this.tentacles[1].animationSpeed = 0.5f;
        this.tentacles[1].yRotationalOffset = (float)Math.toRadians(80.0);
        this.tentacles[1].xRotationalOffset = (float)Math.toRadians(60.0);
        this.tentacles[1].xAngularOffset = -0.3925f;
        this.tentacles[1].yAngularOffset = -0.2616667f;
        this.tentacles[1].reach = 1f;
        this.tentacles[2] = new TentacleModel(root.m_171324_("tentacle2"), 2.5f);
        this.tentacles[2].animationSpeed = 0.2f;
        this.tentacles[2].yRotationalOffset = (float)Math.toRadians(80.0);
        this.tentacles[2].xRotationalOffset = (float)Math.toRadians(0.0);
        this.tentacles[2].xAngularOffset = -0.19625f;
        this.tentacles[2].yAngularOffset = -0.2616667f;
        this.tentacles[2].reach = 3f;
        this.tentacles[3] = new TentacleModel(root.m_171324_("tentacle3"), 3f);
        this.tentacles[3].animationSpeed = 0.2f;
        this.tentacles[3].yRotationalOffset = (float)Math.toRadians(60.0);
        this.tentacles[3].xRotationalOffset = -(float)Math.toRadians(110.0);
        this.tentacles[3].xAngularOffset = -0.2616667f;
        this.tentacles[3].yAngularOffset = -0.17444445f;
        this.tentacles[3].reach = 2f;
        this.tentacles[4] = new TentacleModel(root.m_171324_("tentacle4"), 2f);
        this.tentacles[4].animationSpeed = 0.2f;
        this.tentacles[4].yRotationalOffset = (float)Math.toRadians(270.0);
        this.tentacles[4].xRotationalOffset = (float)Math.toRadians(20.0);
        this.tentacles[4].xAngularOffset = -0.2616667f;
        this.tentacles[4].yAngularOffset = 0.17444445f;
        this.tentacles[4].reach = 2f;
    }

    protected void transformForMirrored(PoseStack stack, boolean mirrored) {
        super.transformForMirrored(stack, mirrored);
        this.tentacles[0].animationOffset = mirrored ? 0f : 10f;
        this.tentacles[1].animationOffset = mirrored ? 5f : 15f;
        this.tentacles[2].animationOffset = mirrored ? 10f : 29f;
        this.tentacles[3].animationOffset = mirrored ? 15f : 32f;
        this.tentacles[4].animationOffset = mirrored ? 25f : 57f;
    }
}
