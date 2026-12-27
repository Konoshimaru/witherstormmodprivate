package nonamecrackers2.witherstormmod.client.model;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.IronGolemModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;
import nonamecrackers2.witherstormmod.common.entity.SickenedIronGolem;

/**
 * Sickened Iron Golem animator from the original model.
 *
 * The original deliberately reused the vanilla Iron Golem mesh, but provided
 * its own arm and leg animation. Keeping this model separate preserves that
 * animation without duplicating vanilla geometry.
 */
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

   @Override
   public ModelPart root() {
      return this.root;
   }

   public static LayerDefinition createBodyLayer() {
      return IronGolemModel.createBodyLayer();
   }

   @Override
   public void setupAnim(T entity, float limbSwing, float limbSwingAmount,
         float ageInTicks, float netHeadYaw, float headPitch) {
      this.head.yRot = netHeadYaw * ((float)Math.PI / 180.0F);
      this.head.xRot = headPitch * ((float)Math.PI / 180.0F);
      float legSwing = Mth.triangleWave(limbSwing, 13.0F);
      this.rightLeg.xRot = -1.5F * legSwing * limbSwingAmount;
      this.leftLeg.xRot = 1.5F * legSwing * limbSwingAmount;
      this.rightLeg.yRot = 0.0F;
      this.leftLeg.yRot = 0.0F;
   }

   @Override
   public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) {
      int attackTick = entity.getAttackAnimationTick();
      if (attackTick > 0) {
         float attackSwing = Mth.triangleWave((float)attackTick - partialTick, 10.0F);
         this.rightArm.xRot = -2.0F + 1.5F * attackSwing;
         this.leftArm.xRot = -2.0F + 1.5F * attackSwing;
      } else {
         float walkSwing = Mth.triangleWave(limbSwing, 13.0F);
         this.rightArm.xRot = (-0.2F + 1.5F * walkSwing) * limbSwingAmount;
         this.leftArm.xRot = (-0.2F - 1.5F * walkSwing) * limbSwingAmount;
      }
   }
}
