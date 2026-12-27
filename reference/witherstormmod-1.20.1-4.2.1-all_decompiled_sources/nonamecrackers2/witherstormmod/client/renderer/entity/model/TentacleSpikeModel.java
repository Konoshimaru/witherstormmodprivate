/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity.model;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import nonamecrackers2.witherstormmod.common.entity.TentacleSpike;

public class TentacleSpikeModel<T extends TentacleSpike>
extends HierarchicalModel<T> {
    private final ModelPart root;
    private final ModelPart base;
    private final ModelPart middle;
    private final ModelPart end;

    public TentacleSpikeModel(ModelPart root) {
        this.root = root;
        this.base = root.m_171324_("base");
        this.middle = this.base.m_171324_("middle");
        this.end = this.middle.m_171324_("end");
    }

    public static LayerDefinition createLayerDefinition() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.m_171576_();
        PartDefinition base = partdefinition.m_171599_("base", CubeListBuilder.m_171558_().m_171514_(0, 0).m_171488_(-3f, -7f, -3f, 6f, 7f, 6f, new CubeDeformation(0f)), PartPose.f_171404_);
        PartDefinition middle = base.m_171599_("middle", CubeListBuilder.m_171558_().m_171514_(0, 13).m_171488_(-2f, -9f, -2f, 4f, 9f, 4f, new CubeDeformation(0f)), PartPose.m_171419_(0f, -7f, 0f));
        middle.m_171599_("end", CubeListBuilder.m_171558_().m_171514_(16, 13).m_171488_(-1f, -11f, -1f, 2f, 11f, 2f, new CubeDeformation(0f)), PartPose.m_171419_(0f, -9f, 0f));
        return LayerDefinition.m_171565_(meshdefinition, 32, 32);
    }

    public void setupAnim(T entity, float anim, float f, float f1, float yRot, float xRot) {
        float sway = anim * (3f - anim) + RandomSource.m_216335_((long)entity.m_19879_()).m_188501_() * 1000f;
        float zSway = Mth.m_14089_(sway) * 0.1f;
        float xSway = Mth.m_14031_(sway) * 0.1f;
        this.base.f_104205_ = zSway;
        this.base.f_104203_ = xSway;
        this.middle.f_104205_ = zSway;
        this.middle.f_104203_ = xSway;
        this.end.f_104205_ = zSway;
        this.end.f_104203_ = xSway;
    }

    public ModelPart m_142109_() {
        return this.root;
    }
}
