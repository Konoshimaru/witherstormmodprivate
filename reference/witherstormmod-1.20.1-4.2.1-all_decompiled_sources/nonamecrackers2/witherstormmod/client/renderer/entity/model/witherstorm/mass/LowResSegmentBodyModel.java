/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.mass;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class LowResSegmentBodyModel {
    public static PartDefinition createBodyModel(PartDefinition root, float texScale) {
        PartDefinition body = root.m_171599_("lowResMass", CubeListBuilder.m_171558_().m_171514_(17, 40).m_171496_(-6f, -0.5f, -10.5f, 3f, 2f, 1f, new CubeDeformation(0f), texScale, texScale).m_171514_(17, 40).m_171496_(-3f, -0.5f, -10.5f, 2f, 1f, 1f, new CubeDeformation(0f), texScale, texScale).m_171514_(17, 40).m_171496_(0f, -0.5f, -10.5f, 3f, 1f, 1f, new CubeDeformation(0f), texScale, texScale).m_171514_(17, 40).m_171496_(-3f, 0.5f, -10.5f, 5f, 2f, 1f, new CubeDeformation(0f), texScale, texScale), PartPose.m_171419_(2f, -4f, 0f));
        body.m_171599_("part1", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171496_(-3f, -10f, -6f, 7f, 9f, 7f, new CubeDeformation(0f), texScale, texScale), PartPose.m_171423_(0f, 2.5f, -0.5f, 0f, 0.2618f, 0.0436f));
        body.m_171599_("part2", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171496_(-7f, -4.3f, -9f, 12f, 5f, 2f, new CubeDeformation(0f), texScale, texScale), PartPose.m_171423_(0f, 2.5f, -0.5f, 0f, 0f, -0.0436f));
        body.m_171599_("part3", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171496_(-7f, -7f, -7f, 14f, 9f, 7f, new CubeDeformation(0f), texScale, texScale), PartPose.m_171423_(0f, 2.5f, -0.5f, 0f, 0f, -0.2182f));
        body.m_171599_("part4", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171496_(-2.1745f, -3.0038f, 4f, 5f, 7f, 6f, new CubeDeformation(0f), texScale, texScale).m_171514_(0, 24).m_171496_(-2.1745f, -6.0038f, -1f, 6f, 7f, 7f, new CubeDeformation(0f), texScale, texScale), PartPose.m_171423_(0f, 0.5f, -0.5f, 0f, 0.2618f, 0.1309f));
        body.m_171599_("part5", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171496_(-10f, -5f, -3.2f, 5f, 6f, 7f, new CubeDeformation(0f), texScale, texScale), PartPose.m_171423_(0f, 4.5f, -0.5f, -2.4771f, 1.2923f, -2.5016f));
        body.m_171599_("part6", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171496_(-10f, -5f, -5f, 11f, 6f, 7f, new CubeDeformation(0f), texScale, texScale), PartPose.m_171423_(0f, 4.5f, -0.5f, -0.2618f, 0f, -0.0436f));
        body.m_171599_("part7", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171496_(-4f, -5f, 0f, 11f, 7f, 7f, new CubeDeformation(0f), texScale, texScale), PartPose.m_171423_(0f, 4.5f, -0.5f, 0f, 0f, -0.0436f));
        body.m_171599_("part8", CubeListBuilder.m_171558_().m_171514_(0, 24).m_171496_(-1.5f, -9f, -0.5f, 3f, 8f, 3f, new CubeDeformation(0f), texScale, texScale), PartPose.m_171423_(2.5f, 11.5f, 10f, 0.7854f, 0f, 0f));
        return body;
    }
}
