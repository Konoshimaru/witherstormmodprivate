/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.mass;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class LowResDestroyerBodyModel {
    public static PartDefinition createBodyModel(PartDefinition root, float texScale) {
        PartDefinition body = root.m_171599_("lowResMass", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171496_(-3f, -6f, -3f, 5f, 18f, 6f, new CubeDeformation(0f), texScale, texScale).m_171514_(0, 24).m_171496_(-3f, 12f, -3f, 5f, 3f, 6f, new CubeDeformation(0f), texScale, texScale).m_171514_(0, 24).m_171496_(-2f, 16f, 0f, 1f, 5f, 1f, new CubeDeformation(0f), texScale, texScale).m_171514_(0, 24).m_171496_(0f, 15f, 0f, 1f, 7f, 1f, new CubeDeformation(0f), texScale, texScale).m_171514_(0, 24).m_171496_(-1f, 16f, -2f, 1f, 3f, 1f, new CubeDeformation(0f), texScale, texScale).m_171514_(0, 24).m_171496_(-1f, 16f, -3f, 1f, 1f, 1f, new CubeDeformation(0f), texScale, texScale).m_171514_(0, 24).m_171496_(-1f, 15f, -3f, 1f, 1f, 3f, new CubeDeformation(0f), texScale, texScale).m_171514_(0, 24).m_171496_(-2f, 15f, -3f, 1f, 1f, 1f, new CubeDeformation(0f), texScale, texScale).m_171514_(0, 24).m_171496_(-3f, 15f, 0f, 1f, 3f, 1f, new CubeDeformation(0f), texScale, texScale).m_171514_(0, 24).m_171496_(-2f, 15f, 0f, 1f, 1f, 3f, new CubeDeformation(0f), texScale, texScale).m_171514_(0, 24).m_171496_(1f, 15f, -2f, 1f, 1f, 2f, new CubeDeformation(0f), texScale, texScale).m_171514_(0, 24).m_171496_(0f, 15f, -2f, 1f, 1f, 1f, new CubeDeformation(0f), texScale, texScale).m_171514_(0, 24).m_171496_(1f, 16f, -2f, 1f, 1f, 1f, new CubeDeformation(0f), texScale, texScale).m_171514_(0, 24).m_171496_(-1f, 15f, 2f, 1f, 3f, 1f, new CubeDeformation(0f), texScale, texScale).m_171514_(0, 24).m_171496_(0f, 15f, 1f, 2f, 1f, 1f, new CubeDeformation(0f), texScale, texScale), PartPose.m_171419_(0f, -15f, 0f));
        body.m_171599_("part1", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171496_(-1.5f, -3f, -1f, 3f, 5f, 2f, new CubeDeformation(0f), texScale, texScale), PartPose.m_171423_(-0.5f, 4f, -6f, 0.1309f, 0f, 0f));
        body.m_171599_("part2", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171496_(-2.5f, -14f, -2f, 5f, 14f, 6f, new CubeDeformation(0f), texScale, texScale), PartPose.m_171423_(-0.5f, 9f, -1f, 0f, 0f, 0.3927f));
        body.m_171599_("part3", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171480_().m_171496_(-2.4965f, -8.2953f, -1f, 5f, 8f, 5f, new CubeDeformation(0f), texScale, texScale).m_171555_(false), PartPose.m_171423_(4.5f, -2f, -1f, 1.2519f, -0.2368f, 0.8109f));
        body.m_171599_("part4", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171480_().m_171496_(-3.4965f, -4.2953f, -2f, 11f, 4f, 6f, new CubeDeformation(0f), texScale, texScale).m_171555_(false), PartPose.m_171423_(4.5f, -2f, -1f, 0f, 0f, -1.1345f));
        body.m_171599_("part5", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171480_().m_171496_(-4.4965f, -7.2953f, -2f, 7f, 8f, 6f, new CubeDeformation(0f), texScale, texScale).m_171555_(false), PartPose.m_171423_(4.5f, -2f, -1f, 0f, 0f, 0.6981f));
        body.m_171599_("part6", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171480_().m_171496_(-2.0341f, -3.1877f, -4.5034f, 5f, 7f, 13f, new CubeDeformation(0f), texScale, texScale).m_171555_(false), PartPose.m_171423_(0.5f, 0f, -3f, 1.9222f, -0.318f, 0.8876f));
        body.m_171599_("part7", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171496_(-3.4217f, -10.2414f, -9.7983f, 6f, 7f, 13f, new CubeDeformation(0f), texScale, texScale), PartPose.m_171423_(-7.5f, -5f, -1f, 2.2689f, 0f, -1.0036f));
        body.m_171599_("part8", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171496_(-3.4217f, -10.2414f, -5.7983f, 6f, 9f, 6f, new CubeDeformation(0f), texScale, texScale), PartPose.m_171423_(-7.5f, -5f, -1f, 1.4399f, 0f, -1.0036f));
        body.m_171599_("part9", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171496_(-2.5035f, -8.2953f, -2f, 6f, 10f, 7f, new CubeDeformation(0f), texScale, texScale), PartPose.m_171423_(-4.5f, -2f, -1f, 1.0036f, 0f, -1.0036f));
        body.m_171599_("part10", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171496_(-1.5035f, -7.2953f, -2f, 5f, 9f, 6f, new CubeDeformation(0f), texScale, texScale), PartPose.m_171423_(-4.5f, -2f, -1f, 0f, 0f, -0.5672f));
        body.m_171599_("part11", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171480_().m_171496_(-3.4965f, -6.2953f, -2f, 5f, 7f, 9f, new CubeDeformation(0f), texScale, texScale).m_171555_(false), PartPose.m_171423_(4.5f, -2f, -1f, -1.0943f, 0.0603f, 0.8873f));
        body.m_171599_("part12", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171496_(-2.5035f, -6.2953f, -2f, 6f, 8f, 9f, new CubeDeformation(0f), texScale, texScale), PartPose.m_171423_(-4.5f, -2f, -1f, -1.0908f, 0f, -1.0036f));
        body.m_171599_("part13", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171496_(-2.5035f, -7.2953f, -2f, 6f, 9f, 6f, new CubeDeformation(0f), texScale, texScale), PartPose.m_171423_(-4.5f, -2f, -1f, 0f, 0f, -1.0036f));
        body.m_171599_("part14", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171496_(-2.5f, -14f, -2f, 5f, 14f, 6f, new CubeDeformation(0f), texScale, texScale), PartPose.m_171423_(-0.5f, 9f, -1f, 0f, 0f, -0.4363f));
        body.m_171599_("part15", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171496_(-0.5f, -8.8659f, -2.4041f, 3f, 9f, 6f, new CubeDeformation(0f), texScale, texScale), PartPose.m_171423_(-2.5f, 6.5f, -3f, 0.3295f, 0.1172f, -0.3295f));
        body.m_171599_("part16", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171496_(-2.5f, -14f, -3f, 5f, 13f, 6f, new CubeDeformation(0f), texScale, texScale), PartPose.m_171423_(-0.5f, 13f, 0f, 0.3491f, 0f, 0f));
        body.m_171599_("part17", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171496_(-2.5f, -2f, -2f, 5f, 2f, 5f, new CubeDeformation(0f), texScale, texScale).m_171514_(0, 24).m_171496_(-2.5f, -21f, -2f, 5f, 19f, 5f, new CubeDeformation(0f), texScale, texScale), PartPose.m_171423_(-0.5f, 15f, 0f, -0.2182f, 0f, 0f));
        return body;
    }
}
