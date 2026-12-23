/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.HeadModel;
import nonamecrackers2.witherstormmod.common.entity.WitherStormHeadEntity;

public class WitherStormHeadModel
extends EntityModel<WitherStormHeadEntity> {
    private final HeadModel<WitherStormHeadEntity> head;

    public WitherStormHeadModel(ModelPart root) {
        this.head = new HeadModel(root, 3f);
        this.head.tractorBeamDistance = 20f;
        this.head.tractorBeamStartSize = 0.1f;
        this.head.tractorBeamEndSize = 2f;
        this.head.tractorBeamXOffset = 0f;
        this.head.tractorBeamYOffset = 8f;
        this.head.tractorBeamZOffset = 0f;
        this.head.pivotOffsetX = -4f;
        this.head.pivotOffsetY = 0.325f;
        this.head.pivotOffsetZ = 0f;
    }

    public static LayerDefinition createLayerDefinition() {
        MeshDefinition mesh = new MeshDefinition();
        HeadModel.populateDefinition((PartDefinition)mesh.m_171576_());
        return LayerDefinition.m_171565_(mesh, 160, 160);
    }

    public void setupAnim(WitherStormHeadEntity entity, float walkAnimPos, float walkAnimSpeed, float bob, float yRot, float xRot) {
        this.head.setupAnimations(entity, Minecraft.m_91087_().getPartialTick(), bob, yRot, xRot, 0);
    }

    public void m_7695_(PoseStack stack, VertexConsumer builder, int p_225598_3_, int p_225598_4_, float p_225598_5_, float p_225598_6_, float p_225598_7_, float p_225598_8_) {
        stack.m_85836_();
        this.head.scale(stack);
        this.head.root().m_104301_(stack, builder, p_225598_3_, p_225598_4_);
        stack.m_85849_();
    }

    public HeadModel<WitherStormHeadEntity> getHead() {
        return (HeadModel<WitherStormHeadEntity>)(HeadModel)this.head;
    }
}
