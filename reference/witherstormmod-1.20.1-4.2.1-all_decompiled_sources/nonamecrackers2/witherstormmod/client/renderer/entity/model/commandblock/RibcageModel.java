/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.renderer.entity.model.commandblock;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.List;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.commandblock.RibModel;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.util.StructureAnimationHelper;

public class RibcageModel
extends EntityModel<CommandBlockEntity> {
    private final Int2ObjectMap<RibModel> ribs;
    private final RibModel rib;
    private final RibModel rib2;
    private final RibModel rib3;
    private final RibModel rib4;
    private final RibModel rib5;
    private final RibModel rib6;

    public RibcageModel(ModelPart root) {
        Int2ObjectMap<RibModel> ribs = new Int2ObjectOpenHashMap();
        this.rib = new RibModel(root.m_171324_("rib"));
        this.rib2 = new RibModel(root.m_171324_("rib2"));
        this.rib3 = new RibModel(root.m_171324_("rib3"));
        this.rib4 = new RibModel(root.m_171324_("rib4"));
        this.rib5 = new RibModel(root.m_171324_("rib5"));
        this.rib6 = new RibModel(root.m_171324_("rib6"));
        ribs.put(0, this.rib);
        ribs.put(1, this.rib2);
        ribs.put(2, this.rib3);
        ribs.put(3, this.rib4);
        ribs.put(4, this.rib5);
        ribs.put(5, this.rib6);
        this.ribs = ribs;
    }

    public static LayerDefinition createLayerDefinition() {
        MeshDefinition definition = new MeshDefinition();
        PartDefinition root = definition.m_171576_();
        RibModel.populateDefinition((PartDefinition)root.m_171599_("rib", CubeListBuilder.m_171558_(), PartPose.f_171404_), (PartPose)PartPose.m_171419_(0f, 24f, 68f), false);
        RibModel.populateDefinition((PartDefinition)root.m_171599_("rib2", CubeListBuilder.m_171558_(), PartPose.f_171404_), (PartPose)PartPose.m_171419_(0f, 24f, -68f), false);
        RibModel.populateDefinition((PartDefinition)root.m_171599_("rib3", CubeListBuilder.m_171558_(), PartPose.f_171404_), (PartPose)PartPose.m_171419_(42f, 24f, -57f), false);
        RibModel.populateDefinition((PartDefinition)root.m_171599_("rib4", CubeListBuilder.m_171558_(), PartPose.f_171404_), (PartPose)PartPose.m_171419_(42f, 24f, 57f), false);
        RibModel.populateDefinition((PartDefinition)root.m_171599_("rib5", CubeListBuilder.m_171558_(), PartPose.f_171404_), (PartPose)PartPose.m_171419_(-42f, 24f, 57f), true);
        RibModel.populateDefinition((PartDefinition)root.m_171599_("rib6", CubeListBuilder.m_171558_(), PartPose.f_171404_), (PartPose)PartPose.m_171419_(-42f, 24f, -57f), true);
        return LayerDefinition.m_171565_(definition, 128, 128);
    }

    public void m_7695_(PoseStack stack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        stack.m_85836_();
        stack.m_85837_(0.0, -1.5, 0.0);
        ObjectIterator var9 = this.ribs.int2ObjectEntrySet().iterator();
        while (true) {
            if (!var9.hasNext()) break;
            Int2ObjectMap.Entry<RibModel> entry = (Int2ObjectMap.Entry<RibModel>)(Int2ObjectMap.Entry)(Int2ObjectMap.Entry)var9.next();
            ((RibModel)entry.getValue()).rib.m_104301_(stack, buffer, packedLight, packedOverlay);
        }
        stack.m_85849_();
    }

    public void setupAnim(CommandBlockEntity entity, float animation, float partialTicks, float p_225597_4_, float p_225597_5_, float p_225597_6_) {
        ObjectIterator var7 = this.ribs.int2ObjectEntrySet().iterator();
        while (true) {
            if (!var7.hasNext()) break;
            Int2ObjectMap.Entry<RibModel> entry = (Int2ObjectMap.Entry<RibModel>)(Int2ObjectMap.Entry)(Int2ObjectMap.Entry)var7.next();
            RibModel model = (RibModel)entry.getValue();
            int key = entry.getIntKey();
            List<StructureAnimationHelper> structure = (List<StructureAnimationHelper>)(List)entity.getRibStructure();
            if (key >= structure.size()) {
                continue;
            }
            StructureAnimationHelper helper = (StructureAnimationHelper)structure.get(key);
            model.rib.f_104203_ = (float)Math.toRadians((double)helper.getBaseXRot(partialTicks));
            model.rib.f_104204_ = (float)Math.toRadians((double)helper.getBaseYRot(partialTicks));
            model.segmentOne.f_104203_ = (float)Math.toRadians((double)(helper.getXRot(partialTicks) * 0.4f));
            model.segmentOne.f_104204_ = (float)Math.toRadians((double)(helper.getYRot(partialTicks) * 0.4f));
            model.segmentTwo.f_104203_ = (float)Math.toRadians((double)(helper.getXRot(partialTicks) * 0.4f));
            model.segmentTwo.f_104204_ = (float)Math.toRadians((double)(helper.getYRot(partialTicks) * 0.4f));
            model.segmentThree.f_104203_ = (float)Math.toRadians((double)(helper.getXRot(partialTicks) * 0.8f));
            model.segmentThree.f_104204_ = (float)Math.toRadians((double)(helper.getYRot(partialTicks) * 0.8f));
            model.segmentFour.f_104203_ = (float)Math.toRadians((double)helper.getXRot(partialTicks));
            model.segmentFour.f_104204_ = (float)Math.toRadians((double)helper.getYRot(partialTicks));
        }
    }

    public void setRotationAngle(ModelPart modelRenderer, float x, float y, float z) {
        modelRenderer.f_104203_ = x;
        modelRenderer.f_104204_ = y;
        modelRenderer.f_104205_ = z;
    }
}
