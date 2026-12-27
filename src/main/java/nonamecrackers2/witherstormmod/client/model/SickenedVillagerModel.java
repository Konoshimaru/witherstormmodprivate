package nonamecrackers2.witherstormmod.client.model;

import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.VillagerHeadModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import nonamecrackers2.witherstormmod.common.entity.SickenedVillager;

/** Original custom zombie-villager-shaped Sickened model, adapted to 1.21.1. */
public class SickenedVillagerModel<T extends SickenedVillager> extends HumanoidModel<T> implements VillagerHeadModel {
   private final ModelPart hatRim;

   public SickenedVillagerModel(ModelPart root) {
      super(root);
      this.hatRim = this.hat.getChild("hat_rim");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
      PartDefinition root = mesh.getRoot();

      root.addOrReplaceChild("head",
         CubeListBuilder.create()
            .texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F)
            .texOffs(24, 0).addBox(-1.0F, -3.0F, -6.0F, 2.0F, 4.0F, 2.0F),
         PartPose.ZERO);

      PartDefinition hat = root.addOrReplaceChild("hat",
         CubeListBuilder.create().texOffs(32, 0)
            .addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.5F)),
         PartPose.ZERO);
      hat.addOrReplaceChild("hat_rim",
         CubeListBuilder.create().texOffs(30, 47)
            .addBox(-8.0F, -8.0F, -6.0F, 16.0F, 16.0F, 1.0F),
         PartPose.rotation(-Mth.HALF_PI, 0.0F, 0.0F));

      root.addOrReplaceChild("body",
         CubeListBuilder.create()
            .texOffs(16, 20).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F)
            .texOffs(0, 38).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 18.0F, 6.0F, new CubeDeformation(0.05F)),
         PartPose.ZERO);

      root.addOrReplaceChild("right_arm",
         CubeListBuilder.create().texOffs(44, 22)
            .addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
         PartPose.offset(-5.0F, 2.0F, 0.0F));
      root.addOrReplaceChild("left_arm",
         CubeListBuilder.create().texOffs(44, 22).mirror()
            .addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
         PartPose.offset(5.0F, 2.0F, 0.0F));
      root.addOrReplaceChild("right_leg",
         CubeListBuilder.create().texOffs(0, 22)
            .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
         PartPose.offset(-2.0F, 12.0F, 0.0F));
      root.addOrReplaceChild("left_leg",
         CubeListBuilder.create().texOffs(0, 22).mirror()
            .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
         PartPose.offset(2.0F, 12.0F, 0.0F));

      return LayerDefinition.create(mesh, 64, 64);
   }

   public static LayerDefinition createArmorLayer(CubeDeformation deformation) {
      MeshDefinition mesh = HumanoidModel.createMesh(deformation, 0.0F);
      PartDefinition root = mesh.getRoot();

      root.addOrReplaceChild("head",
         CubeListBuilder.create().texOffs(0, 0)
            .addBox(-4.0F, -10.0F, -4.0F, 8.0F, 8.0F, 8.0F, deformation),
         PartPose.ZERO);
      root.addOrReplaceChild("body",
         CubeListBuilder.create().texOffs(16, 16)
            .addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, deformation.extend(0.1F)),
         PartPose.ZERO);
      root.addOrReplaceChild("right_leg",
         CubeListBuilder.create().texOffs(0, 16)
            .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, deformation.extend(0.1F)),
         PartPose.offset(-2.0F, 12.0F, 0.0F));
      root.addOrReplaceChild("left_leg",
         CubeListBuilder.create().texOffs(0, 16).mirror()
            .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, deformation.extend(0.1F)),
         PartPose.offset(2.0F, 12.0F, 0.0F));
      root.getChild("hat").addOrReplaceChild("hat_rim", CubeListBuilder.create(), PartPose.ZERO);

      return LayerDefinition.create(mesh, 64, 32);
   }

   @Override
   public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
         float netHeadYaw, float headPitch) {
      super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
      AnimationUtils.animateZombieArms(this.leftArm, this.rightArm, entity.isAggressive(), this.attackTime, ageInTicks);
   }

   @Override
   public void hatVisible(boolean visible) {
      this.head.visible = visible;
      this.hat.visible = visible;
      this.hatRim.visible = visible;
   }
}
