package nonamecrackers2.witherstormmod.client;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
public class RibcageModel extends EntityModel<CommandBlockEntity> {
 private static final float[][] OFFSETS={{0,68},{0,-68},{42,-57},{42,57},{-42,57},{-42,-57}};
 private final ModelPart[][] ribs=new ModelPart[6][5];
 public RibcageModel(ModelPart root){for(int i=0;i<6;i++){ribs[i][0]=root.getChild("rib"+i);for(int j=1;j<5;j++)ribs[i][j]=ribs[i][j-1].getChild("segment"+j);}}
 public static LayerDefinition createLayerDefinition(){
  MeshDefinition mesh=new MeshDefinition();
  for(int i=0;i<6;i++){
   boolean mirror=i>=4;
   PartDefinition base=mesh.getRoot().addOrReplaceChild("rib"+i,CubeListBuilder.create(),PartPose.offset(OFFSETS[i][0],24.0F,OFFSETS[i][1]));
   PartDefinition one=base.addOrReplaceChild("segment1",CubeListBuilder.create().texOffs(0,0).mirror(mirror).addBox(-6.5F,-21.0F,-4.0F,13.0F,21.0F,13.0F),PartPose.ZERO);
   PartDefinition two=one.addOrReplaceChild("segment2",CubeListBuilder.create().texOffs(0,34).mirror(mirror).addBox(-5.5F,-29.0F,-4.0F,11.0F,29.0F,10.0F),PartPose.offset(0.0F,-21.0F,0.0F));
   PartDefinition three=two.addOrReplaceChild("segment3",CubeListBuilder.create().texOffs(0,73).mirror(mirror).addBox(-4.5F,-29.0F,-3.0F,9.0F,29.0F,8.0F),PartPose.offset(0.0F,-29.0F,-1.0F));
   three.addOrReplaceChild("segment4",CubeListBuilder.create().texOffs(52,0).mirror(mirror).addBox(-3.5F,-32.0F,-3.0F,7.0F,32.0F,6.0F),PartPose.offset(0.0F,-29.0F,0.0F));
  }
  return LayerDefinition.create(mesh,128,128);
 }
 @Override public void setupAnim(CommandBlockEntity e,float a,float pt,float age,float yaw,float pitch){
  float[] scale={0.4F,0.4F,0.8F,1.0F};
  for(int i=0;i<6;i++){var h=e.getRibStructure().get(i);ribs[i][0].xRot=h.baseXRot(pt)*Mth.DEG_TO_RAD;ribs[i][0].yRot=h.baseYRot(pt)*Mth.DEG_TO_RAD;
   for(int j=1;j<5;j++){ribs[i][j].xRot=h.xRot(pt)*scale[j-1]*Mth.DEG_TO_RAD;ribs[i][j].yRot=h.yRot(pt)*scale[j-1]*Mth.DEG_TO_RAD;}}
 }
 @Override public void renderToBuffer(PoseStack stack,VertexConsumer buffer,int light,int overlay,int color){stack.pushPose();stack.translate(0.0,-1.5,0.0);for(ModelPart[] rib:ribs)rib[0].render(stack,buffer,light,overlay,color);stack.popPose();}
}
