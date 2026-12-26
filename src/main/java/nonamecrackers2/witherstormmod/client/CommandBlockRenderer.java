package nonamecrackers2.witherstormmod.client;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
public class CommandBlockRenderer extends EntityRenderer<CommandBlockEntity>{
 private static final ResourceLocation RIBCAGE=ResourceLocation.fromNamespaceAndPath("witherstormmod","textures/entity/command_block/ribcage.png");
 private final BlockRenderDispatcher blocks;private final RibcageModel ribcage;
 public CommandBlockRenderer(EntityRendererProvider.Context c){super(c);blocks=c.getBlockRenderDispatcher();ribcage=new RibcageModel(RibcageModel.createLayerDefinition().bakeRoot());}
 @Override public void render(CommandBlockEntity e,float yaw,float pt,PoseStack stack,MultiBufferSource buffer,int light){
  if(e.hasRibs()){stack.pushPose();stack.scale(-1.0F,-1.0F,1.0F);stack.mulPose(Axis.YN.rotationDegrees(-Mth.rotLerp(pt,e.yRotO,e.getYRot())+90.0F));ribcage.setupAnim(e,0.0F,pt,0.0F,0.0F,0.0F);ribcage.renderToBuffer(stack,buffer.getBuffer(ribcage.renderType(RIBCAGE)),light,OverlayTexture.NO_OVERLAY,-1);stack.popPose();}
  BlockState state=Blocks.COMMAND_BLOCK.defaultBlockState();stack.pushPose();stack.translate(-0.5,e.getProtectionYOffset(pt),-0.5);blocks.renderSingleBlock(state,stack,buffer,light,OverlayTexture.NO_OVERLAY);
  int hits=e.getHits();if(hits>0&&hits<5){VertexConsumer cracks=new SheetedDecalTextureGenerator(buffer.getBuffer(ModelBakery.DESTROY_TYPES.get(hits*2)),stack.last(),1.0F);blocks.renderBreakingTexture(state,e.blockPosition(),e.level(),stack,cracks);}
  stack.popPose();super.render(e,yaw,pt,stack,buffer,light);
 }
 @Override public ResourceLocation getTextureLocation(CommandBlockEntity e){return RIBCAGE;}
}
