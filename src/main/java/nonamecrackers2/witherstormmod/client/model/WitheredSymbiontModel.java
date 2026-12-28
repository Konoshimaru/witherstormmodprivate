package nonamecrackers2.witherstormmod.client.model;

import net.minecraft.client.model.AnimationUtils;
import net.minecraft.util.Mth;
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

      // The original replaces the mirrored humanoid left leg with its own texture area.
      root.addOrReplaceChild("left_leg",
         CubeListBuilder.create().texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
         PartPose.offset(1.9F, 12.0F, 0.0F));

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

   private float crouchAnim;

   @Override
   public void prepareMobModel(WitheredSymbiontEntity entity, float limbSwing, float limbSwingAmount, float partialTick) {
      super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
      float time = entity.isVulnerable() ? 0.0F : entity.tickCount + partialTick;
      float walk = entity.walkAnimation.position(partialTick);
      animate(tentacle1, tentacle1A, tentacle1B, tentacle1C, tentacle1D, time, walk, 0.0F, -30.0F, 10.0F);
      animate(tentacle2, tentacle2A, tentacle2B, tentacle2C, tentacle2D, time, walk, 20.0F, 40.0F, 15.0F);
      animate(tentacle3, tentacle3A, tentacle3B, tentacle3C, tentacle3D, time, walk, 40.0F, -10.0F, 50.0F);
      crouchAnim = entity.getVulnerableAnim(partialTick);
   }

   @Override
   public void setupAnim(WitheredSymbiontEntity entity, float limbSwing, float limbSwingAmount,
         float ageInTicks, float netHeadYaw, float headPitch) {
      super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
      hat.visible = false;
      float swing = Mth.sin(attackTime * Mth.PI);
      float ease = Mth.sin((1.0F - (1.0F - attackTime) * (1.0F - attackTime)) * Mth.PI);
      rightArm.zRot = 0.0F;
      leftArm.zRot = 0.0F;
      rightArm.yRot = -(0.1F - swing * 0.6F);
      leftArm.yRot = 0.1F - swing * 0.6F;
      float raise = -Mth.PI / (entity.isAggressive() ? 1.5F : 2.25F);
      rightArm.xRot = raise + swing * 1.2F - ease * 0.4F;
      leftArm.xRot = raise + swing * 1.2F - ease * 0.4F;
      AnimationUtils.bobArms(rightArm, leftArm, entity.isVulnerable() ? 0.0F : ageInTicks);
      body.xRot += crouchAnim;
      rightArm.xRot += crouchAnim;
      leftArm.xRot += crouchAnim;
      rightLeg.z += crouchAnim * 10.5F;
      leftLeg.z += crouchAnim * 10.5F;
      rightLeg.y += crouchAnim * 0.4F;
      leftLeg.y += crouchAnim * 0.4F;
      head.y += crouchAnim * 2.0F;
      body.y += crouchAnim * 3.0F;
      leftArm.y += crouchAnim * 3.0F;
      rightArm.y += crouchAnim * 3.0F;
      leftArm.z += crouchAnim * 2.0F;
      rightArm.z += crouchAnim * 2.0F;
      if (entity.isCastingSpell() || entity.isSummoningMobs() || entity.isDeadOrDying() || entity.hasAttackDelay()) {
         leftArm.yRot = -0.4F - 0.8F * Mth.sin(ageInTicks * 0.5F);
         rightArm.yRot = -0.4F + 0.8F * Mth.sin(ageInTicks * 0.5F);
         leftArm.xRot = -2.5F;
         rightArm.xRot = -2.5F;
      }
   }

   private static void animate(ModelPart base, ModelPart one, ModelPart two, ModelPart three, ModelPart four,
         float time, float walk, float offset, float yawAngle, float pitchAngle) {
      float f = Mth.cos((time + offset * 10.0F) * 0.04F) * 1.5F + Mth.cos(walk);
      float s = Mth.sin((time + offset * 10.0F) * 0.02F) * 1.5F + Mth.sin(walk);
      float pitch = pitchAngle * Mth.DEG_TO_RAD;
      float yaw = yawAngle * Mth.DEG_TO_RAD;
      base.yRot = s * f * 0.05F;
      base.xRot = f * s * 0.05F;
      one.xRot = f * -0.1F;
      two.xRot = f * 0.1F + pitch;
      three.xRot = f * 0.075F + pitch;
      four.xRot = f * 0.05F + pitch;
      one.yRot = s * 0.1F + yaw;
      two.yRot = s * 0.075F + yaw;
      three.yRot = s * 0.05F + yaw;
      four.yRot = s * 0.01F + yaw;
   }
}
