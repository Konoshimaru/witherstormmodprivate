/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity.model;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Collection;
import java.util.List;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import nonamecrackers2.witherstormmod.common.entity.TentacleEntity;
import nonamecrackers2.witherstormmod.common.entity.part.TentaclePartEntity;

public class TentacleModel
extends EntityModel<TentacleEntity> {
    private final List<ModelPart> segments;
    private final ModelPart base;
    private final ModelPart segment;
    private final ModelPart segment2;
    private final ModelPart segment3;
    private final ModelPart segment4;
    private final ModelPart segment5;

    public TentacleModel(ModelPart root) {
        this.base = root;
        this.segment = this.base.m_171324_("segment");
        this.segment2 = this.segment.m_171324_("segment2");
        this.segment3 = this.segment2.m_171324_("segment3");
        this.segment4 = this.segment3.m_171324_("segment4");
        this.segment5 = this.segment4.m_171324_("segment5");
        ModelPart[] tmp0 = new ModelPart[5];
        tmp0[0] = this.segment;
        tmp0[1] = this.segment2;
        tmp0[2] = this.segment3;
        tmp0[3] = this.segment4;
        tmp0[4] = this.segment5;
        this.segments = (List<ModelPart>)(List)Lists.newArrayList(tmp0);
    }

    public static LayerDefinition createLayerDefinition() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition base = mesh.m_171576_();
        PartDefinition segment = base.m_171599_("segment", CubeListBuilder.m_171558_().m_171514_(0, 0).m_171506_(-6f, -12f, -6f, 12f, 12f, 12f, false), PartPose.f_171404_);
        PartDefinition segment2 = segment.m_171599_("segment2", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171506_(-5f, -16f, -5f, 10f, 16f, 10f, false), PartPose.m_171419_(0f, -12f, 0f));
        PartDefinition segment3 = segment2.m_171599_("segment3", CubeListBuilder.m_171558_().m_171514_(40, 16).m_171506_(-4f, -20f, -4f, 8f, 20f, 8f, false), PartPose.m_171419_(0f, -16f, 0f));
        PartDefinition segment4 = segment3.m_171599_("segment4", CubeListBuilder.m_171558_().m_171514_(34, 44).m_171506_(-3f, -24f, -3f, 6f, 24f, 6f, false), PartPose.m_171419_(0f, -20f, 0f));
        segment4.m_171599_("segment5", CubeListBuilder.m_171558_().m_171514_(0, 50).m_171506_(-2f, -24f, -2f, 4f, 24f, 4f, false), PartPose.m_171419_(0f, -24f, 0f));
        return LayerDefinition.m_171565_(mesh, 128, 128);
    }

    public void setupAnim(TentacleEntity entity, float partialTicks, float p_225597_3_, float p_225597_4_, float p_225597_5_, float p_225597_6_) {
        float offset = 90f;
        TentaclePartEntity<TentacleEntity> part = (TentaclePartEntity<TentacleEntity>)(TentaclePartEntity)entity.getTentacle();
        TentaclePartEntity[] tmp0 = new TentaclePartEntity[1];
        tmp0[0] = part;
        List<TentaclePartEntity<TentacleEntity>> chained = (List<TentaclePartEntity<TentacleEntity>>)(List)Lists.newArrayList(tmp0);
        chained.addAll((Collection)part.getChained());
        TentaclePartEntity<TentacleEntity> previous = null;
        int j = 0;
        while (true) {
            if (j >= this.segments.size()) break;
            TentaclePartEntity<TentacleEntity> chain = (TentaclePartEntity<TentacleEntity>)(TentaclePartEntity)(TentaclePartEntity)chained.get(j);
            float prevXRot = 0f;
            float prevYRot = 0f;
            if (previous != null) {
                prevXRot = Mth.m_14179_(partialTicks, previous.f_19860_, previous.m_146909_()) + offset;
                prevYRot = Mth.m_14179_(partialTicks, previous.f_19859_, previous.m_146908_());
            }
            ModelPart segment = (ModelPart)this.segments.get(j);
            segment.f_104203_ = -(Mth.m_14179_(partialTicks, chain.f_19860_, chain.m_146909_()) - prevXRot + offset) * 0.017453292f;
            segment.f_104204_ = (Mth.m_14179_(partialTicks, chain.f_19859_, chain.m_146908_()) - prevYRot) * 0.017453292f;
            previous = chain;
            j++;
        }
    }

    public void m_7695_(PoseStack stack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.base.m_104301_(stack, buffer, packedLight, packedOverlay);
    }
}
