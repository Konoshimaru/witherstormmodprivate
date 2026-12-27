/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity.model.sickenedentity;

import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.VillagerHeadModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import nonamecrackers2.witherstormmod.common.entity.SickenedVillager;

public class SickenedVillagerModel<T extends SickenedVillager>
extends HumanoidModel<T>
implements VillagerHeadModel {
    private final ModelPart hatRim = this.f_102809_.m_171324_("hat_rim");

    public SickenedVillagerModel(ModelPart part) {
        super(part);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = HumanoidModel.m_170681_(CubeDeformation.f_171458_, 0f);
        PartDefinition partdefinition = meshdefinition.m_171576_();
        partdefinition.m_171599_("head", new CubeListBuilder().m_171514_(0, 0).m_171481_(-4f, -10f, -4f, 8f, 10f, 8f).m_171514_(24, 0).m_171481_(-1f, -3f, -6f, 2f, 4f, 2f), PartPose.f_171404_);
        PartDefinition partdefinition1 = partdefinition.m_171599_("hat", CubeListBuilder.m_171558_().m_171514_(32, 0).m_171488_(-4f, -10f, -4f, 8f, 10f, 8f, new CubeDeformation(0.5f)), PartPose.f_171404_);
        partdefinition1.m_171599_("hat_rim", CubeListBuilder.m_171558_().m_171514_(30, 47).m_171481_(-8f, -8f, -6f, 16f, 16f, 1f), PartPose.m_171430_(-1.5707964f, 0f, 0f));
        partdefinition.m_171599_("body", CubeListBuilder.m_171558_().m_171514_(16, 20).m_171481_(-4f, 0f, -3f, 8f, 12f, 6f).m_171514_(0, 38).m_171488_(-4f, 0f, -3f, 8f, 18f, 6f, new CubeDeformation(0.05f)), PartPose.f_171404_);
        partdefinition.m_171599_("right_arm", CubeListBuilder.m_171558_().m_171514_(44, 22).m_171481_(-3f, -2f, -2f, 4f, 12f, 4f), PartPose.m_171419_(-5f, 2f, 0f));
        partdefinition.m_171599_("left_arm", CubeListBuilder.m_171558_().m_171514_(44, 22).m_171480_().m_171481_(-1f, -2f, -2f, 4f, 12f, 4f), PartPose.m_171419_(5f, 2f, 0f));
        partdefinition.m_171599_("right_leg", CubeListBuilder.m_171558_().m_171514_(0, 22).m_171481_(-2f, 0f, -2f, 4f, 12f, 4f), PartPose.m_171419_(-2f, 12f, 0f));
        partdefinition.m_171599_("left_leg", CubeListBuilder.m_171558_().m_171514_(0, 22).m_171480_().m_171481_(-2f, 0f, -2f, 4f, 12f, 4f), PartPose.m_171419_(2f, 12f, 0f));
        return LayerDefinition.m_171565_(meshdefinition, 64, 64);
    }

    public static LayerDefinition createArmorLayer(CubeDeformation deformation) {
        MeshDefinition meshdefinition = HumanoidModel.m_170681_(deformation, 0f);
        PartDefinition partdefinition = meshdefinition.m_171576_();
        partdefinition.m_171599_("head", CubeListBuilder.m_171558_().m_171514_(0, 0).m_171488_(-4f, -10f, -4f, 8f, 8f, 8f, deformation), PartPose.f_171404_);
        partdefinition.m_171599_("body", CubeListBuilder.m_171558_().m_171514_(16, 16).m_171488_(-4f, 0f, -2f, 8f, 12f, 4f, deformation.m_171469_(0.1f)), PartPose.f_171404_);
        partdefinition.m_171599_("right_leg", CubeListBuilder.m_171558_().m_171514_(0, 16).m_171488_(-2f, 0f, -2f, 4f, 12f, 4f, deformation.m_171469_(0.1f)), PartPose.m_171419_(-2f, 12f, 0f));
        partdefinition.m_171599_("left_leg", CubeListBuilder.m_171558_().m_171514_(0, 16).m_171480_().m_171488_(-2f, 0f, -2f, 4f, 12f, 4f, deformation.m_171469_(0.1f)), PartPose.m_171419_(2f, 12f, 0f));
        partdefinition.m_171597_("hat").m_171599_("hat_rim", CubeListBuilder.m_171558_(), PartPose.f_171404_);
        return LayerDefinition.m_171565_(meshdefinition, 64, 32);
    }

    public void setupAnim(T entity, float p_104176_, float p_104177_, float p_104178_, float p_104179_, float p_104180_) {
        super.m_6973_(entity, p_104176_, p_104177_, p_104178_, p_104179_, p_104180_);
        AnimationUtils.m_102102_(this.f_102812_, this.f_102811_, entity.m_5912_(), this.f_102608_, p_104178_);
    }

    public void m_7491_(boolean flag) {
        this.f_102808_.f_104207_ = flag;
        this.f_102809_.f_104207_ = flag;
        this.hatRim.f_104207_ = flag;
    }
}
