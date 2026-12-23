package nonamecrackers2.witherstormmod.client.model;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.IronGolemModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;
import nonamecrackers2.witherstormmod.common.entity.SickenedIronGolem;

/** Original iron-golem silhouette with the Sickened variant's arm and leg animation. */
public final class SickenedIronGolemModel<T extends SickenedIronGolem> extends HierarchicalModel<T> {
   private final ModelPart root;
   private final ModelPart head;
   private final ModelPart rightArm;
   private final ModelPart leftArm;
   private final ModelPart rightLeg;
   private final ModelPart leftLeg;

   public SickenedIronGolemModel(ModelPart root) {
      this.root = root;
      this.head = root.getChild("head");
      this.rightArm = root.getChild("right_arm");
      this.leftArm = root.getChild("left_arm");
      this.rightLeg = root.getChild("right_leg");
      this.leftLeg = root.getChild("left_leg");
   }

   public static LayerDefinition createBodyLayer() {
      return IronGolemModel.createBodyLayer();
   }

   @Override
   public ModelPart root() {
      return this.root;
   }

   @Override
   public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
         float netHeadYaw, float headPitch) {
      this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
      this.head.xRot = headPitch * Mth.DEG_TO_RAD;
      this.rightLeg.xRot = -1.5F * Mth.cos(limbSwing * 0.6662F) * limbSwingAmount;
      this.leftLeg.xRot = 1.5F * Mth.cos(limbSwing * 0.6662F) * limbSwingAmount;
      this.rightLeg.yRot = 0.0F;
      this.leftLeg.yRot = 0.0F;
   }

   @Override
   public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) {
      super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
      int attackTick = entity.getAttackAnimationTick();
      if (attackTick > 0) {
         this.rightArm.xRot = -2.0F + 1.5F * Mth.sin((attackTick - partialTick) * 0.1F);
         this.leftArm.xRot = -2.0F + 1.5F * Mth.sin((attackTick - partialTick) * 0.1F);
      } else {
         this.rightArm.xRot = (-0.2F + 1.5F * Mth.cos(limbSwing * 0.6662F)) * limbSwingAmount;
         this.leftArm.xRot = (-0.2F - 1.5F * Mth.cos(limbSwing * 0.6662F)) * limbSwingAmount;
      }
   }
}
