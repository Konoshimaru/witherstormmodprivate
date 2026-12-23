package nonamecrackers2.witherstormmod.client.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;

/** Custom irregular body and three animated four-section tentacles. */
public final class WitheredSymbiontModel extends HumanoidModel<WitheredSymbiontEntity> {
   private final ModelPart tentacle1;
   private final ModelPart tentacle1A;
   private final ModelPart tentacle1B;
   private final ModelPart tentacle1C;
   private final ModelPart tentacle1D;
   private final ModelPart tentacle2;
   private final ModelPart tentacle2A;
   private final ModelPart tentacle2B;
   private final ModelPart tentacle2C;
   private final ModelPart tentacle2D;
   private final ModelPart tentacle3;
   private final ModelPart tentacle3A;
   private final ModelPart tentacle3B;
   private final ModelPart tentacle3C;
   private final ModelPart tentacle3D;
   private float crouchAnim;

   public WitheredSymbiontModel(ModelPart root) {
      super(root);
      ModelPart body = root.getChild("body");
      this.tentacle1 = body.getChild("tentacle1");
      this.tentacle1A = this.tentacle1.getChild("segment1");
      this.tentacle1B = this.tentacle1A.getChild("segment2");
      this.tentacle1C = this.tentacle1B.getChild("segment3");
      this.tentacle1D = this.tentacle1C.getChild("segment4");
      this.tentacle2 = body.getChild("tentacle2");
      this.tentacle2A = this.tentacle2.getChild("segment1");
      this.tentacle2B = this.tentacle2A.getChild("segment2");
      this.tentacle2C = this.tentacle2B.getChild("segment3");
      this.tentacle2D = this.tentacle2C.getChild("segment4");
      this.tentacle3 = body.getChild("tentacle3");
      this.tentacle3A = this.tentacle3.getChild("segment1");
      this.tentacle3B = this.tentacle3A.getChild("segment2");
      this.tentacle3C = this.tentacle3B.getChild("segment3");
      this.tentacle3D = this.tentacle3C.getChild("segment4");
   }

   public static LayerDefinition createLayerDefinition() {
      MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
      PartDefinition root = mesh.getRoot();
      PartDefinition body = root.getChild("body");
      PartDefinition head = root.getChild("head");
      PartDefinition rightArm = root.getChild("right_arm");
      PartDefinition rightLeg = root.getChild("right_leg");

      body.addOrReplaceChild("mass1",
         CubeListBuilder.create().texOffs(36, 32).addBox(-4.5F, -4.5F, -1.5F, 6.0F, 9.0F, 3.0F),
         PartPose.offsetAndRotation(1.2478F, 5.7655F, 2.1684F, -0.0783F, -0.1909F, -0.2221F));
      body.addOrReplaceChild("mass2",
         CubeListBuilder.create().texOffs(32, 4).addBox(-3.5F, -2.5F, -2.5F, 7.0F, 9.0F, 3.0F),
         PartPose.offsetAndRotation(-0.6213F, 2.8595F, -1.0036F, 0.2661F, -0.1641F, 0.244F));
      body.addOrReplaceChild("mass3",
         CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
         PartPose.offsetAndRotation(-2.0355F, 9.8385F, 1.8323F, -2.5517F, -0.5708F, 1.7651F));
      body.addOrReplaceChild("mass4",
         CubeListBuilder.create().texOffs(16, 32).addBox(-2.5F, -0.5F, -4.5F, 5.0F, 5.0F, 5.0F),
         PartPose.offsetAndRotation(1.5F, 6.5F, -1.5F, 0.6346F, -0.678F, -0.4326F));

      rightLeg.addOrReplaceChild("mass5",
         CubeListBuilder.create().texOffs(16, 32).addBox(-2.5F, -2.5F, 1.5F, 5.0F, 5.0F, 5.0F),
         PartPose.offsetAndRotation(-1.5F, 7.5F, -1.5F, 0.0406F, 0.4854F, -1.2322F));
      rightLeg.addOrReplaceChild("mass6",
         CubeListBuilder.create().texOffs(16, 32).addBox(-2.5F, -2.5F, -2.5F, 5.0F, 5.0F, 5.0F),
         PartPose.offsetAndRotation(-1.5F, 7.5F, -1.5F, 0.6929F, 0.4557F, 0.3503F));
      rightLeg.addOrReplaceChild("mass7",
         CubeListBuilder.create().texOffs(16, 32).addBox(-1.5F, -3.5F, -2.5F, 5.0F, 5.0F, 5.0F),
         PartPose.offsetAndRotation(-1.5F, 3.5F, -1.5F, 0.432F, -0.8648F, -0.6805F));
      rightArm.addOrReplaceChild("mass8",
         CubeListBuilder.create().texOffs(0, 32).addBox(-2.5F, -1.5F, -1.5F, 4.0F, 4.0F, 4.0F),
         PartPose.offsetAndRotation(-1.2211F, 4.1554F, 1.9027F, 1.6619F, -0.8156F, -1.5077F));
      rightArm.addOrReplaceChild("mass9",
         CubeListBuilder.create().texOffs(16, 32).addBox(-2.0F, 2.0F, 21.0F, 5.0F, 5.0F, 5.0F),
         PartPose.offsetAndRotation(5.0F, 22.0F, 0.0F, 1.7759F, 0.1628F, -0.3449F));
      rightArm.addOrReplaceChild("mass10",
         CubeListBuilder.create().texOffs(16, 32).addBox(-2.0F, -15.0F, 12.0F, 5.0F, 5.0F, 5.0F),
         PartPose.offsetAndRotation(5.0F, 22.0F, 0.0F, 0.9318F, -0.52F, -0.4963F));
      head.addOrReplaceChild("mass11",
         CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
         PartPose.offsetAndRotation(-5.2146F, -1.96F, 2.8784F, 3.1231F, -0.7686F, -1.9387F));
      head.addOrReplaceChild("mass12",
         CubeListBuilder.create().texOffs(16, 32).addBox(-1.5F, -2.5F, -2.5F, 5.0F, 5.0F, 5.0F),
         PartPose.offsetAndRotation(-4.7943F, -4.4645F, -3.6255F, -2.4784F, -0.4058F, -2.4209F));
      head.addOrReplaceChild("mass13",
         CubeListBuilder.create().texOffs(16, 32).addBox(-1.5F, -2.5F, -2.5F, 5.0F, 5.0F, 5.0F),
         PartPose.offsetAndRotation(-2.5F, -7.5F, 2.5F, -2.4343F, -0.4891F, 2.7597F));

      addTentacle(body, "tentacle1", -3.5F, 9.5F, 0.0F, 54, 30);
      addTentacle(body, "tentacle2", 2.5F, 10.5F, 0.0F, 54, 30);
      addTentacle(body, "tentacle3", -0.5F, 0.5F, 0.0F, 54, 30);
      return LayerDefinition.create(mesh, 96, 96);
   }

   private static void addTentacle(PartDefinition body, String name, float x, float y, float z, int u, int v) {
      PartDefinition base = body.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.offset(x, y, z));
      PartDefinition one = base.addOrReplaceChild("segment1",
         CubeListBuilder.create().texOffs(u, v).addBox(-1.5F, -1.5F, 1.0F, 3.0F, 3.0F, 8.0F),
         PartPose.ZERO);
      PartDefinition two = one.addOrReplaceChild("segment2",
         CubeListBuilder.create().texOffs(u + 18, v + 3).addBox(-1.3F, -1.3F, 0.0F, 2.6F, 2.6F, 9.0F),
         PartPose.offset(0.0F, 0.0F, 9.0F));
      PartDefinition three = two.addOrReplaceChild("segment3",
         CubeListBuilder.create().texOffs(u + 14, v - 11).addBox(-0.9F, -0.9F, 0.0F, 1.8F, 1.8F, 11.0F),
         PartPose.offset(0.0F, 0.0F, 9.0F));
      three.addOrReplaceChild("segment4",
         CubeListBuilder.create().texOffs(u + 4, v - 30).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 16.0F),
         PartPose.offset(0.0F, 0.0F, 11.0F));
   }

   @Override
   public void prepareMobModel(WitheredSymbiontEntity entity, float limbSwing, float limbSwingAmount, float partialTick) {
      super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
      this.crouchAnim = entity.getVulnerableAnim(partialTick);
   }

   @Override
   public void setupAnim(WitheredSymbiontEntity entity, float limbSwing, float limbSwingAmount,
         float ageInTicks, float netHeadYaw, float headPitch) {
      super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
      animate(this.tentacle1, this.tentacle1A, this.tentacle1B, this.tentacle1C, this.tentacle1D, ageInTicks, 0.0F, -30.0F, 10.0F);
      animate(this.tentacle2, this.tentacle2A, this.tentacle2B, this.tentacle2C, this.tentacle2D, ageInTicks, 20.0F, 40.0F, 15.0F);
      animate(this.tentacle3, this.tentacle3A, this.tentacle3B, this.tentacle3C, this.tentacle3D, ageInTicks, 40.0F, -10.0F, 50.0F);
      this.body.xRot += this.crouchAnim;
      this.rightArm.xRot += this.crouchAnim;
      this.leftArm.xRot += this.crouchAnim;
      this.rightLeg.yRot += this.crouchAnim * 10.5F;
      this.leftLeg.yRot += this.crouchAnim * 10.5F;
      this.rightLeg.zRot += this.crouchAnim * 0.4F;
      this.leftLeg.zRot += this.crouchAnim * 0.4F;
      this.head.zRot += this.crouchAnim * 2.0F;
      this.body.zRot += this.crouchAnim * 3.0F;
      this.rightArm.zRot += this.crouchAnim * 3.0F;
      this.leftArm.zRot += this.crouchAnim * 3.0F;
      this.rightArm.yRot += this.crouchAnim * 2.0F;
      this.leftArm.yRot += this.crouchAnim * 2.0F;
   }

   private static void animate(ModelPart base, ModelPart one, ModelPart two, ModelPart three, ModelPart four,
         float time, float offset, float xAngle, float yAngle) {
      float phase = (time + offset * 10.0F) * 0.06F;
      float sway = (float)Math.sin(phase) * 1.5F;
      float lift = (float)Math.cos(phase * 0.5F) * 1.5F;
      base.xRot = (float)Math.toRadians(yAngle) + sway * 0.05F;
      base.yRot = (float)Math.toRadians(xAngle) + sway * 0.05F;
      one.xRot = -sway * 0.1F;
      two.xRot = sway * 0.1F + (float)Math.toRadians(xAngle);
      three.xRot = sway * 0.075F + (float)Math.toRadians(xAngle);
      one.yRot = lift * 0.1F;
      two.yRot = lift * 0.075F;
      three.yRot = lift * 0.05F;
      four.xRot = sway * 0.05F;
      four.yRot = lift * 0.01F;
   }
}
