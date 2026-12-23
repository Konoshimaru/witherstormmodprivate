/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.WitherStormMod;

public class SantaHatModel
extends Model {
    public static final ResourceLocation TEXTURE = WitherStormMod.id("textures/misc/santa_hat.png");
    private final ModelPart root;

    public SantaHatModel(ModelPart root) {
        super(RenderType::m_110458_);
        this.root = root;
    }

    public void m_7695_(PoseStack stack, VertexConsumer consumer, int packedLight, int overlayTexture, float r, float g, float b, float alpha) {
        this.root.m_104306_(stack, consumer, packedLight, overlayTexture, r, g, b, alpha);
    }

    public static LayerDefinition createLayerDefinition() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.m_171576_();
        PartDefinition base = partdefinition.m_171599_("base", CubeListBuilder.m_171558_().m_171514_(0, 0).m_171488_(-6f, -3f, -6f, 12f, 3f, 12f, new CubeDeformation(0f)), PartPose.m_171419_(0f, -4f, 6.1f));
        PartDefinition segment1 = base.m_171599_("segment1", CubeListBuilder.m_171558_().m_171514_(0, 15).m_171488_(-5f, -3f, -5f, 10f, 4f, 10f, new CubeDeformation(0f)), PartPose.m_171423_(0f, -3f, 0f, 0f, 0f, -0.1222f));
        PartDefinition segment2 = segment1.m_171599_("segment2", CubeListBuilder.m_171558_().m_171514_(0, 29).m_171488_(-4f, -3f, -4f, 8f, 5f, 8f, new CubeDeformation(0f)), PartPose.m_171423_(0f, -2f, 0f, 0f, 0f, -0.6196f));
        PartDefinition segment3 = segment2.m_171599_("segment3", CubeListBuilder.m_171558_().m_171514_(30, 15).m_171488_(-3f, -3f, -3f, 6f, 4f, 6f, new CubeDeformation(0f)), PartPose.m_171423_(0f, -3f, 0f, 0f, 0f, -0.3229f));
        PartDefinition segment4 = segment3.m_171599_("segment4", CubeListBuilder.m_171558_().m_171514_(24, 29).m_171488_(-2f, -2f, -2f, 4f, 3f, 4f, new CubeDeformation(0f)), PartPose.m_171423_(0.25f, -3f, 0f, 0f, 0f, -0.4887f));
        segment4.m_171599_("tip", CubeListBuilder.m_171558_().m_171514_(0, 0).m_171488_(-1f, -2f, -1f, 2f, 2f, 2f, new CubeDeformation(0f)), PartPose.m_171423_(0f, -1.7f, 0f, 0f, 0f, -0.5672f));
        return LayerDefinition.m_171565_(meshdefinition, 64, 64);
    }
}
